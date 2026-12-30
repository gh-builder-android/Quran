#!/usr/bin/env bash
# Needs: ANDROID_JAR, KEYSTORE, KEYSTORE_PASSWORD, and aapt2/zipalign/apksigner/d8 on PATH.
set -euo pipefail
cd "$(dirname "$0")"
sha256sum -c checksums.sha256
rm -rf build && mkdir -p build/gen build/classes build/dex
aapt2 compile --dir res -o build/res.zip
aapt2 link -o build/base.apk -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A assets \
  --java build/gen --min-sdk-version 24 --target-sdk-version 35 \
  --version-code "${VERSION_CODE:-1}" --version-name "${VERSION_NAME:-1.0}" build/res.zip
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -d build/classes \
  $(find src build/gen -name '*.java')
if command -v d8 >/dev/null; then
  d8 --release --min-api 24 --lib "$ANDROID_JAR" --output build/dex $(find build/classes -name '*.class')
else
  dalvik-exchange --dex --min-sdk-version=24 --output=build/dex/classes.dex build/classes
fi
(cd build/dex && zip -q ../base.apk classes*.dex)
zipalign -f -p 4 build/base.apk build/aligned.apk
apksigner sign --ks "$KEYSTORE" --ks-key-alias quran --ks-pass env:KEYSTORE_PASSWORD \
  --key-pass env:KEYSTORE_PASSWORD --out build/Quran.apk build/aligned.apk
apksigner verify --print-certs build/Quran.apk
