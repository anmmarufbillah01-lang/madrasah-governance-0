#!/usr/bin/env bash
# GitHub Actions-এ দুটি APK বানায়।
set -euo pipefail
: "${SIGNING_KEY:?SIGNING_KEY secret যোগ করা হয়নি (Settings → Secrets and variables → Actions)}"
BT=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
JAR=$(ls -d "$ANDROID_HOME"/platforms/android-*/android.jar | sort -V | tail -1)
W=$(mktemp -d); mkdir -p dist
echo "$SIGNING_KEY" | tr -d ' \r\n' | base64 -d > "$W/key.p12"

build() { # ফাইলের-নাম  প্যাকেজ  অ্যাপের-নাম  শুরুর-পাতা  আইকন
  local d="$W/$1"; mkdir -p "$d/res/mipmap-xxxhdpi" "$d/res/values" "$d/assets" "$d/classes" "$d/dex"
  cp "$5" "$d/res/mipmap-xxxhdpi/icon.png"
  printf '<resources><string name="app_name">%s</string><string name="start_page">%s</string></resources>\n' "$3" "$4" > "$d/res/values/strings.xml"
  cp "$4" shim.js "$d/assets/"
  cp ./*.png ./*.svg ./*.webmanifest "$d/assets/"
  "$BT/aapt2" compile --dir "$d/res" -o "$d/res.zip"
  "$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml -A "$d/assets" \
    --rename-manifest-package "$2" --min-sdk-version 29 --target-sdk-version 34 \
    --version-code "${GITHUB_RUN_NUMBER:-1}" --version-name "35.${GITHUB_RUN_NUMBER:-1}" \
    -o "$d/app.apk" "$d/res.zip"
  javac -encoding UTF-8 -source 8 -target 8 -classpath "$JAR" -d "$d/classes" MainActivity.java
  "$BT/d8" --release --min-api 29 --lib "$JAR" --output "$d/dex" $(find "$d/classes" -name '*.class')
  (cd "$d/dex" && zip -q "$d/app.apk" classes.dex)
  "$BT/zipalign" -f 4 "$d/app.apk" "$d/aligned.apk"
  "$BT/apksigner" sign --ks "$W/key.p12" --ks-pass pass:madrasah-apk --out "dist/$1.apk" "$d/aligned.apk"
  "$BT/apksigner" verify "dist/$1.apk"
}

build Madrasah-Governance bd.karkhana.madrasah.governance "Madrasah Governance" index.html icon-192.png
build Madrasah-Teacher bd.karkhana.madrasah.teacher "Madrasah Teacher" teacher-app.html teacher-icon-192.png
rm -rf "$W"
