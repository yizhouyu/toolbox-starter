#!/usr/bin/env bash
# make-key.sh — make your own signing key once (README step 2) and write android/keystore.properties.
#
# Android only installs an update over your app if it is signed with the same key. Lose the key and you can never
# update that install again: you have to uninstall (its data goes with it) and install fresh. So:
#   back up the .jks file AND android/keystore.properties (password manager, USB stick, a cloud drive you trust).
# Neither may go into git (.gitignore already keeps them out).
#
#   scripts/make-key.sh                  key in ~/toolbox-key/release.jks
#   KEY_DIR=/some/folder scripts/make-key.sh
set -euo pipefail
cd "$(dirname "$0")/../android"
PROPS=keystore.properties
if [ -f "$PROPS" ]; then echo "$PROPS already exists: keeping your current key."; exit 1; fi
command -v keytool >/dev/null || { echo "keytool not found: it comes with Java (JDK 17+) and with Android Studio."; exit 1; }

DIR=${KEY_DIR:-$HOME/toolbox-key}
mkdir -p "$DIR"
JKS="$DIR/release.jks"
if [ -f "$JKS" ]; then echo "$JKS already exists: not overwriting it."; exit 1; fi
PASS=$(head -c 32 /dev/urandom | od -An -tx1 | tr -d ' \n' | cut -c1-32)   # 32 random hex digits

keytool -genkeypair -keystore "$JKS" -storetype PKCS12 -alias release -keyalg RSA -keysize 4096 -validity 36500 \
  -storepass "$PASS" -keypass "$PASS" -dname "CN=Toolbox" >/dev/null
{
  echo "# Your signing key (made by scripts/make-key.sh). Not in git. Back this file up together with the .jks."
  echo "storeFile=$JKS"
  printf 'storePassword=%s\n' "$PASS"
  echo "keyAlias=release"
  printf 'keyPassword=%s\n' "$PASS"
} > "$PROPS"
chmod 600 "$PROPS" "$JKS"
echo "Made $JKS and android/$PROPS."
echo "Back up BOTH files now. Without them you cannot update the app on your phone."
echo "The next install is signed with this key: uninstall the copy from step 1 first (its data goes with it)."
