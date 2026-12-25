#!/usr/bin/env bash
# Checks the built release APK and AAB, and the store texts, against what Google Play asks for. Run after
# `:composeApp:assembleRelease :composeApp:bundleRelease`; needs ANDROID_HOME with build-tools 36.0.0.
# A permission this list does not name fails the check: the store's answers (docs/store/play-console.md) name them all.
set -euo pipefail
cd "$(dirname "$0")/../.."
bt="$ANDROID_HOME/build-tools/36.0.0"
apk=$(ls composeApp/build/outputs/apk/release/*.apk)
aab=$(ls composeApp/build/outputs/bundle/release/*.aab)
kt=shared/src/commonMain/kotlin/io/github/mbaliga/clavis/core/ClavisVersion.kt
name=$(sed -n 's/.*const val NAME = "\([^"]*\)".*/\1/p' "$kt")
code=$(sed -n 's/.*const val CODE = \([0-9_]*\).*/\1/p' "$kt" | tr -d _)
status=0
fail() { echo "::error::$1"; status=1; }

badging=$("$bt/aapt2" dump badging "$apk")
head -1 <<< "$badging"
grep -q "^package: name='com.asoc.clavis' versionCode='$code' versionName='$name'" <<< "$badging" || fail "package, versionCode or versionName is not com.asoc.clavis / $code / $name"
grep -q "^targetSdkVersion:'36'" <<< "$badging" || fail "targetSdkVersion is not 36, which Play requires since 2026-08-31"
if grep -q '^application-debuggable' <<< "$badging"; then fail "the release APK is debuggable"; fi

want=$(printf '%s\n' android.permission.INTERNET com.asoc.clavis.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION | sort)
have=$(sed -n "s/^uses-permission: name='\([^']*\)'.*/\1/p" <<< "$badging" | sort -u)
echo "permissions: $(tr '\n' ' ' <<< "$have")"
[ "$have" = "$want" ] || fail "permissions changed; expected only: $(tr '\n' ' ' <<< "$want") - update docs/store/play-console.md and PRIVACY.md with the reason first"

"$bt/zipalign" -c -P 16 -v 4 "$apk" | tail -1

# Play's limit is 200 MB of compressed download for the base module. The whole bundle is an upper bound for it.
limit=$((200 * 1000 * 1000))
for f in "$apk" "$aab"; do
  size=$(stat -c %s "$f")
  echo "$(basename "$f"): $((size / 1000000)) MB"
  [ "$size" -lt "$limit" ] || fail "$(basename "$f") is over Play's 200 MB; move packs into an asset pack"
done

# Store texts: characters, not bytes.
meta=fastlane/metadata/android/en-US
len() { python3 -I -c 'import sys; print(len(open(sys.argv[1], encoding="utf-8").read().strip()))' "$1"; }
check() { local n; [ -s "$1" ] || { fail "$1 is missing"; return; }; n=$(len "$1"); echo "$1: $n of $2 characters"; [ "$n" -le "$2" ] || fail "$1 is over $2 characters"; }
check "$meta/title.txt" 30
check "$meta/short_description.txt" 80
check "$meta/full_description.txt" 4000
check "$meta/changelogs/$code.txt" 500
exit $status
