#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
SDK="${HOME}/android-sdk"
BT="${SDK}/build-tools/36.0.0"
JAR="${SDK}/platforms/android-36/android.jar"
BUILD="${ROOT}/build"
OUT="${ROOT}/Ryzentronz.apk"

rm -rf "${BUILD}"
mkdir -p "${BUILD}/gen" "${BUILD}/classes" "${BUILD}/dex" "${BUILD}/res"

cp -r "${ROOT}/res/." "${BUILD}/res/"
mkdir -p "${BUILD}/assets"
cp "${ROOT}/index.html" "${BUILD}/assets/index.html"
cp "${ROOT}/easter.mp4" "${BUILD}/assets/easter.mp4"
cp "${ROOT}/easter_night.mp4" "${BUILD}/assets/easter_night.mp4"
cp "${ROOT}/manifest.webmanifest" "${BUILD}/assets/manifest.webmanifest"
cp "${ROOT}/sw.js" "${BUILD}/assets/sw.js"
cp -r "${ROOT}/icons" "${BUILD}/assets/icons"
if [ -f "${ROOT}/brainwash.mp4" ]; then
  cp "${ROOT}/brainwash.mp4" "${BUILD}/assets/brainwash.mp4"
  if [ -f "${ROOT}/brainwash_poster.jpg" ]; then
    cp "${ROOT}/brainwash_poster.jpg" "${BUILD}/assets/brainwash_poster.jpg"
  fi
else
  echo "WARN: brainwash.mp4 missing in repo root — header video will be blank until maker adds it" >&2
fi

"${BT}/aapt2" compile --dir "${BUILD}/res" -o "${BUILD}/compiled.zip"
"${BT}/aapt2" link \
  -o "${BUILD}/base.apk" -I "${JAR}" \
  --manifest "${ROOT}/AndroidManifest.xml" \
  --java "${BUILD}/gen" \
  -A "${BUILD}/assets" \
  --min-sdk-version 21 --target-sdk-version 30 \
  "${BUILD}/compiled.zip"

javac -source 8 -target 8 -classpath "${JAR}" -d "${BUILD}/classes" \
  "${BUILD}/gen/com/example/classtimetable/R.java" \
  "${ROOT}/src/com/example/classtimetable/Schedule.java" \
  "${ROOT}/src/com/example/classtimetable/ClassWidget.java" \
  "${ROOT}/src/com/example/classtimetable/MainActivity.java" \
  "${ROOT}/src/com/example/classtimetable/DownloadCompleteReceiver.java" \
  "${ROOT}/src/com/example/classtimetable/ReminderReceiver.java" \
  "${ROOT}/src/com/example/classtimetable/BootReceiver.java" 2>/dev/null

"${BT}/d8" --lib "${JAR}" --min-api 21 --output "${BUILD}/dex" \
  $(find "${BUILD}/classes" -name '*.class')
cp "${BUILD}/base.apk" "${BUILD}/final.apk"
(cd "${BUILD}/dex" && zip -q -u "${BUILD}/final.apk" classes.dex)
"${BT}/zipalign" -f -p 4 "${BUILD}/final.apk" "${BUILD}/aligned.apk"

KS="${ROOT}/debug.jks"
if [ ! -f "${KS}" ]; then cp "${ROOT}/../ClassScheduleWidget/debug.jks" "${KS}"; fi
"${BT}/apksigner" sign --ks "${KS}" --ks-pass pass:android --key-pass pass:android \
  --out "${OUT}" "${BUILD}/aligned.apk"
echo "DONE: ${OUT}"
ls -lh "${OUT}"
