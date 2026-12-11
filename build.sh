#!/bin/sh
set -e
export PATH="$HOME/jdk17/bin:$PATH" JAVA_HOME="$HOME/jdk17"
cd "$(dirname "$0")"
SDK="$HOME/android-sdk"; BT="$SDK/build-tools/34.0.0"; PLAT="$SDK/platforms/android-34/android.jar"
KS_PASS=$(grep '^BRIOCHE_STORE_PASSWORD=' KEYSTORE_NOTE.txt | cut -d= -f2-)
KEY_PASS=$(grep '^BRIOCHE_KEY_PASSWORD=' KEYSTORE_NOTE.txt | cut -d= -f2-)
rm -rf build && mkdir -p build/gen build/obj build/dex
"$BT/aapt2" compile --dir res -o build/compiled.zip
"$BT/aapt2" link -o build/unsigned.apk --manifest AndroidManifest.xml -I "$PLAT" build/compiled.zip --java build/gen --auto-add-overlay -A assets
find src build/gen -name '*.java' > build/sources.txt
"$HOME/jdk17/bin/javac" -encoding UTF-8 -source 8 -target 8 -cp "$PLAT" -d build/obj @build/sources.txt
"$BT/d8" --lib "$PLAT" --min-api 26 --output build/dex $(find build/obj -name '*.class')
cd build/dex && zip -q ../unsigned.apk classes.dex && cd ../..
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
"$BT/apksigner" sign --v1-signing-enabled false --v2-signing-enabled true --ks brioche-crumb.keystore --ks-key-alias briochecrumb --ks-pass "pass:$KS_PASS" --key-pass "pass:$KEY_PASS" --out build/Fluffiepie-v3.5.apk build/aligned.apk
"$BT/apksigner" verify --verbose build/Fluffiepie-v3.5.apk
"$BT/aapt2" dump badging build/Fluffiepie-v3.5.apk | head -5
cp build/Fluffiepie-v3.5.apk "$HOME/workspace/your_files/Fluffiepie-v3.5.apk"
ls -lh "$HOME/workspace/your_files/Fluffiepie-v3.5.apk"
