#!/usr/bin/env bash
# release.sh "what changed" — publish a new version for the app's automatic update (README step 2).
#
#   1. versionCode +1, versionName 1.4 → 1.5 (VERSION=2.0 scripts/release.sh … sets the name yourself)
#   2. runs the unit tests and builds the release APK, signed with your key (android/keystore.properties)
#   3. writes dist/toolbox-<version>.apk and dist/update.json (version, notes, sha256 of the APK)
#   4. if updateUrl in android/gradle.properties is a GitHub "releases/latest/download" address, uploads both
#      to a new GitHub release with the gh command; otherwise tells you which two files to upload where.
#
#   DRY_RUN=1 scripts/release.sh "…"   steps 1–3 only, nothing is uploaded
set -euo pipefail
cd "$(dirname "$0")/.."
. scripts/find-java.sh   # ./gradlew needs Java; this finds the Java inside Android Studio if needed
NOTES=${1:-}
G=android/app/build.gradle.kts

URL=$(sed -n 's/^updateUrl=//p' android/gradle.properties | tr -d '[:space:]')
[ -n "$URL" ] || { echo "Set updateUrl in android/gradle.properties first (README step 2)."; exit 1; }
[ -f android/keystore.properties ] || { echo "No android/keystore.properties: run scripts/make-key.sh first."; exit 1; }

OLD_CODE=$(sed -nE 's/^ *versionCode = ([0-9]+).*/\1/p' $G)
OLD_NAME=$(sed -nE 's/^ *versionName = "([^"]+)".*/\1/p' $G)
CODE=$((OLD_CODE + 1))
NAME=${VERSION:-$(echo "$OLD_NAME" | awk -F. '{ $NF = $NF + 1; print }' OFS=.)}
perl -pi -e "s/versionCode = $OLD_CODE\\b/versionCode = $CODE/; s/versionName = \"\\Q$OLD_NAME\\E\"/versionName = \"$NAME\"/" $G
echo "version $OLD_NAME ($OLD_CODE) → $NAME ($CODE)"

(cd android && ./gradlew -q testDebugUnitTest assembleRelease)

mkdir -p dist
APK=toolbox-$NAME.apk
cp android/app/build/outputs/apk/release/app-release.apk "dist/$APK"
if command -v sha256sum >/dev/null; then SHA=$(sha256sum "dist/$APK" | cut -d' ' -f1); else SHA=$(shasum -a 256 "dist/$APK" | cut -d' ' -f1); fi

# GitHub: https://github.com/<owner>/<repo>/releases/latest/download/update.json
REPO=$(echo "$URL" | sed -nE 's#^https://github\.com/([^/]+/[^/]+)/releases/latest/download/update\.json$#\1#p')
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
  command -v gh >/dev/null || { echo "Install the GitHub CLI (gh) and run: gh auth login"; exit 1; }
  gh release create "v$NAME" "dist/$APK" dist/update.json --repo "$REPO" --title "$NAME" --notes "${NOTES:-$NAME}"
  echo "Published $NAME. The app finds it the next time it comes to the front (at most once an hour) or from Settings."
else
  echo "Upload dist/$APK and dist/update.json to the same folder, so that update.json is at $URL"
fi
echo "Commit the new version number: git commit -am \"Release $NAME\""
