#!/usr/bin/env bash
# Builds serfaty-news.apk with the plain Android SDK tools.
# Needs ANDROID_HOME, KEY_FILE, KEY_PASS and VERSION (a whole number that goes up with each release).
set -euo pipefail
cd "$(dirname "$0")"
newest() { ls -d "$ANDROID_HOME/$1"/* | grep -E "$2" | sort -V | tail -1; }
tools=$(newest build-tools '/[0-9.]+$')
jar=$(newest platforms '/android-[0-9.]+$')/android.jar
rm -rf out && mkdir -p out/classes
"$tools/aapt2" compile --dir res -o out/res.zip
"$tools/aapt2" link out/res.zip -I "$jar" --manifest AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 35 \
    --version-code "$VERSION" --version-name "1.$VERSION" -o out/app.apk
javac --release 11 -Xlint:-options -cp "$jar" -d out/classes $(find src -name '*.java')
"$tools/d8" --min-api 26 --lib "$jar" --output out $(find out/classes -name '*.class')
(cd out && zip -q app.apk classes.dex)
"$tools/zipalign" -f 4 out/app.apk out/aligned.apk
"$tools/apksigner" sign --ks "$KEY_FILE" --ks-type PKCS12 --ks-pass env:KEY_PASS --out out/serfaty-news.apk out/aligned.apk
"$tools/apksigner" verify --print-certs out/serfaty-news.apk
