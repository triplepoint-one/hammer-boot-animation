#!/bin/bash
# Builds BootAnimation.apk without Gradle: aapt2, javac, d8, zipalign, apksigner. Needs a JDK 17 or newer,
# and platform 36 and build-tools 36.0.0 of the Android SDK. ANDROID_HOME says where the SDK is.
# The six animations are drawn first, which takes Python 3 with NumPy and Pillow. PYTHON says which one.
#
# With a file keystore.properties next to this script, the app is signed with that key (see docs/install.md).
# Without one it gets the debug key, which is made here if this computer doesn't have one.
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:?Set ANDROID_HOME to the folder of the Android SDK}"
BT="$SDK/build-tools/36.0.0"; JAR="$SDK/platforms/android-36/android.jar"
[ -x "$BT/aapt2" ] && [ -f "$JAR" ] || { echo "Missing in $SDK: platforms;android-36 or build-tools;36.0.0"; exit 1; }
W="$(mktemp -d)"; trap 'rm -rf "$W"' EXIT
mkdir -p "$W/classes" "$W/assets"
"${PYTHON:-python3}" -c 'import numpy, PIL' 2>/dev/null || { echo "Python needs NumPy and Pillow: python3 -m pip install numpy pillow"; exit 1; }
"${PYTHON:-python3}" tools/make_animations.py "$W/assets/animations"

"$BT/aapt2" compile --dir res -o "$W/res.zip"
"$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml -A "$W/assets" -0 zip -o "$W/u.apk" "$W/res.zip"
javac -nowarn -Xlint:-options -source 17 -target 17 -classpath "$JAR" -d "$W/classes" src/com/nxextras/bootanim/*.java
find "$W/classes" -name '*.class' -print0 | xargs -0 "$BT/d8" --release --min-api 29 --lib "$JAR" --output "$W"
(cd "$W" && zip -q u.apk classes.dex)
"$BT/zipalign" -f -p 4 "$W/u.apk" "$W/a.apk"

if [ -f keystore.properties ]; then
  value() { sed -n "s/^$1=//p" keystore.properties; }
  STORE="$(value storeFile)"; STORE="${STORE/#\~/$HOME}"; ALIAS="$(value keyAlias)"
  FILE_PASS="$(value storePassword)"; export STORE_PASS="${FILE_PASS:-${STORE_PASS:-}}" KEY_PASS="$(value keyPassword)"
else
  echo "No keystore.properties: signing with the debug key"
  STORE="$HOME/.android/debug.keystore"; ALIAS=androiddebugkey; export STORE_PASS=android KEY_PASS=android
  [ -f "$STORE" ] || { mkdir -p "$(dirname "$STORE")"; keytool -genkeypair -keystore "$STORE" -alias "$ALIAS" \
    -storepass android -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"; }
fi
PASS=()   # a password that isn't written down anywhere is asked for
[ -z "$STORE_PASS" ] || PASS=(--ks-pass env:STORE_PASS --key-pass env:"$([ -n "$KEY_PASS" ] && echo KEY_PASS || echo STORE_PASS)")
"$BT/apksigner" sign --ks "$STORE" --ks-key-alias "$ALIAS" ${PASS[@]+"${PASS[@]}"} \
  --v4-signing-enabled false --out BootAnimation.apk "$W/a.apk"
"$BT/apksigner" verify --print-certs BootAnimation.apk | sed -n 's/^Signer #1 certificate //p' | head -2
ls -l BootAnimation.apk
