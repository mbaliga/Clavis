#!/usr/bin/env bash
#
# Assembles the directory Clickable packages into the native Clavis click:
#   stage.sh [--app-image DIR] [--out DIR]
# --app-image: output of `./gradlew :composeApp:createDistributable` (bin/Clavis, lib/).
# --out:       stage directory (default build/ubuntu-touch/stage). Recreated on every run.
# Pure file copying; no network. Does not build the click.
set -euo pipefail

here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
app_image="composeApp/build/compose/binaries/main/app/Clavis"
out="build/ubuntu-touch/stage"
while [ $# -gt 0 ]; do
  case "$1" in
    --app-image) [ $# -ge 2 ] || { echo "stage.sh: --app-image needs a directory" >&2; exit 2; }
                 app_image="$2"; shift 2 ;;
    --out) [ $# -ge 2 ] || { echo "stage.sh: --out needs a directory" >&2; exit 2; }
           out="$2"; shift 2 ;;
    -h|--help) sed -n '4,8p' "$0" | sed 's/^# \{0,1\}//'; exit 0 ;;
    *) echo "stage.sh: unknown argument $1" >&2; exit 2 ;;
  esac
done

[ -x "$app_image/bin/Clavis" ] || { echo "stage.sh: $app_image/bin/Clavis is not an executable app-image" >&2; exit 1; }
[ -d "$app_image/lib" ] || { echo "stage.sh: $app_image/lib missing" >&2; exit 1; }

rm -rf "$out"
mkdir -p "$out/assets"
cp -a "$app_image" "$out/clavis"
# A click version is Debian-shaped: 0.1.0-rc.2 becomes 0.1.0~rc.2, which sorts before 0.1.0.
version="$(sed -n 's/.*const val NAME = "\([^"]*\)".*/\1/p' "$here/../../shared/src/commonMain/kotlin/io/github/mbaliga/clavis/core/ClavisVersion.kt")"
[ -n "$version" ] || { echo "stage.sh: no version in ClavisVersion.kt" >&2; exit 1; }
sed "s/@APP_VERSION@/$(printf %s "$version" | sed 's/-/~/')/" "$here/manifest.json" > "$out/manifest.json"
cp "$here/clavis.apparmor.json" "$here/clavis.desktop" "$out/"
cp "$here/clavis-launch.sh" "$here/clickable.yaml" "$out/"
cp "$here/../assets/icon.png" "$out/assets/icon.png"
chmod +x "$out/clavis-launch.sh"
echo "staged $(du -sh "$out" | cut -f1) into $out"
