#!/bin/bash
# Makes build/phone-test/virtue-fast-test.apk: the release app, signed with this computer's debug key.
#
# Google Play compiles the app during installation. A file installed by hand is not compiled, which
# makes the first starts several times slower. Recent Android versions also accept a compile profile
# inside the APK, so this script adds the one that Gradle made. Not needed for the Play bundle.
#
# Run from the project folder in Git Bash, with JAVA_HOME set.
set -e
[ "$1" = "--no-build" ] || ./gradlew assembleRelease --console=plain
BT="$(cygpath -u "${ANDROID_HOME:-$LOCALAPPDATA/Android/Sdk}")/build-tools/36.0.0"
OUT=build/phone-test; mkdir -p "$OUT"
python - <<'PY'
import zipfile
release = 'app/build/outputs/apk/release/'
profile = zipfile.ZipFile(release + 'baselineProfiles/0/app-release-unsigned.dm').read('primary.prof')
source = zipfile.ZipFile(release + 'app-release-unsigned.apk')
with zipfile.ZipFile('build/phone-test/unaligned.apk', 'w') as target:
    for item in source.infolist():
        copy = zipfile.ZipInfo(item.filename, item.date_time)
        copy.compress_type = item.compress_type
        target.writestr(copy, source.read(item))
    entry = zipfile.ZipInfo('assets/art-profile/baseline.prof', (1981, 1, 1, 1, 1, 2))
    target.writestr(entry, profile)
PY
"$BT/zipalign.exe" -f -P 16 4 "$OUT/unaligned.apk" "$OUT/virtue-fast-test.apk"
rm "$OUT/unaligned.apk"
"$JAVA_HOME/bin/java" -jar "$BT/lib/apksigner.jar" sign --ks "$(cygpath -w "$HOME/.android/debug.keystore")" \
  --ks-pass pass:android "$(cygpath -w "$PWD/$OUT/virtue-fast-test.apk")"
rm -f "$OUT/virtue-fast-test.apk.idsig"
ls -la "$OUT/virtue-fast-test.apk"
