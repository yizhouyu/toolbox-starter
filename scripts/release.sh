#!/usr/bin/env bash
# release.sh "what changed" — publish a new version: the phone installs it from the release page the first time,
# and the app updates itself after that (README).
#
#   1. versionCode +1, versionName 1.4 → 1.5 (VERSION=2.0 scripts/release.sh … sets the name yourself)
#   2. runs the unit tests and builds the release APK, signed with your key (android/keystore.properties)
#   3. writes dist/toolbox-<version>.apk and dist/update.json (version, notes, sha256 of the APK)
#   4. if updateUrl in android/gradle.properties is a GitHub "releases/latest/download" address, uploads both
#      to a new GitHub release with the gh command; otherwise tells you which two files to upload where.
#
#   DRY_RUN=1 scripts/release.sh "…"   steps 2–3 only: nothing is uploaded and the version number stays as it is
#   If something fails, the version number is put back, so you can just run it again.
set -euo pipefail
cd "$(dirname "$0")/.."
. scripts/find-java.sh   # ./gradlew needs Java; this finds the Java inside Android Studio if needed
NOTES=${1:-}
G=android/app/build.gradle.kts

URL=$(sed -n 's/^updateUrl=//p' android/gradle.properties | tr -d '[:space:]')
if [ -z "$URL" ]; then
  # suggest the line for the GitHub repo this folder is pushed to, if there is one
  ORIGIN=$(git remote get-url origin 2>/dev/null | sed -nE 's#^(https://github\.com/|git@github\.com:)([^/]+/[^/]+)$#\2#p' | sed 's/\.git$//')
  echo "updateUrl is not set yet. Add this line to android/gradle.properties:"
  echo "  updateUrl=https://github.com/${ORIGIN:-<your-user>/<your-repo>}/releases/latest/download/update.json"
  [ -n "$ORIGIN" ] || echo "(<your-user>/<your-repo>: your GitHub repo, as in its address github.com/<your-user>/<your-repo>)"
  exit 1
fi
[ -f android/keystore.properties ] || { echo "No android/keystore.properties: run scripts/make-key.sh first."; exit 1; }

# GitHub: https://github.com/<owner>/<repo>/releases/latest/download/update.json
REPO=$(echo "$URL" | sed -nE 's#^https://github\.com/([^/]+/[^/]+)/releases/latest/download/update\.json$#\1#p')
if [ -n "$REPO" ] && [ -z "${DRY_RUN:-}" ]; then
  # check GitHub before building, so nothing is half done
  command -v gh >/dev/null || { echo "Install the GitHub CLI (gh, https://cli.github.com) and run: gh auth login"; exit 1; }
  gh auth status >/dev/null 2>&1 || { echo "Log in to GitHub first: gh auth login"; exit 1; }
  VIS=$(gh repo view "$REPO" --json visibility -q .visibility 2>/dev/null) ||
    { echo "Can't find the GitHub repo $REPO (from updateUrl). Is the name right, and is the folder pushed there?"; exit 1; }
  [ "$VIS" = PUBLIC ] || { echo "$REPO is private, so the phone can't download from it. Use a public repo (README: \"Keep your code private\")."; exit 1; }
fi

OLD_CODE=$(sed -nE 's/^ *versionCode = ([0-9]+).*/\1/p' $G)
OLD_NAME=$(sed -nE 's/^ *versionName = "([^"]+)".*/\1/p' $G)
CODE=$((OLD_CODE + 1))
NAME=${VERSION:-$(echo "$OLD_NAME" | awk -F. '{ $NF = $NF + 1; print }' OFS=.)}
cp $G "$G.before-release"
# put the old version number back if anything below fails (or after a dry run)
trap 'if [ -f "$G.before-release" ]; then mv "$G.before-release" $G; echo "Version number put back to $OLD_NAME."; fi' EXIT
perl -pi -e "s/versionCode = $OLD_CODE\\b/versionCode = $CODE/; s/versionName = \"\\Q$OLD_NAME\\E\"/versionName = \"$NAME\"/" $G
echo "version $OLD_NAME ($OLD_CODE) → $NAME ($CODE)"

(cd android && ./gradlew -q testDebugUnitTest assembleRelease)

mkdir -p dist
APK=toolbox-$NAME.apk
cp android/app/build/outputs/apk/release/app-release.apk "dist/$APK"
if command -v sha256sum >/dev/null; then SHA=$(sha256sum "dist/$APK" | cut -d' ' -f1); else SHA=$(shasum -a 256 "dist/$APK" | cut -d' ' -f1); fi

if [ -n "$REPO" ]; then APK_URL="https://github.com/$REPO/releases/download/v$NAME/$APK"; else APK_URL=$APK; fi
NOTES_JSON=$(printf '%s' "$NOTES" | perl -0pe 's/\\/\\\\/g; s/"/\\"/g; s/\n/\\n/g')
cat > dist/update.json <<JSON
{
  "versionCode": $CODE,
  "versionName": "$NAME",
  "notes": "$NOTES_JSON",
  "apk": "$APK_URL",
  "sha256": "$SHA"
}
JSON
echo "wrote dist/$APK and dist/update.json (sha256 $SHA)"

if [ -n "${DRY_RUN:-}" ]; then echo "DRY_RUN: nothing uploaded."; exit 0; fi
if [ -n "$REPO" ]; then
  gh release create "v$NAME" "dist/$APK" dist/update.json --repo "$REPO" --title "$NAME" --notes "${NOTES:-$NAME}"
  rm "$G.before-release"   # published: keep the new version number
  echo "Published $NAME."
  echo "Not on your phone yet? Open https://github.com/$REPO/releases/latest in the phone's browser and tap $APK."
  echo "Already on your phone? The app shows the update the next time it comes to the front (at most once an hour),"
  echo "or right away from Settings → Check."
else
  rm "$G.before-release"
  echo "Upload dist/$APK and dist/update.json to the same folder, so that update.json is at $URL"
fi
echo "Save the new version number: git commit -am \"Release $NAME\" && git push"
