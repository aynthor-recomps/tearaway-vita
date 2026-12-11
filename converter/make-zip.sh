#!/bin/bash
# The converter's download: what is committed here, and kit/ (docs/BUILD.md) -> dist/Tearaway-Converter.zip
set -euo pipefail
cd "$(dirname "$0")/.."
[ -f kit/sdl3-android/lib/libSDL3.so ] || { echo "no kit/: docs/BUILD.md says how to build it" >&2; exit 1; }
mkdir -p dist; rm -rf dist/zip dist/Tearaway-Converter.zip; D="dist/zip/Tearaway Converter"; mkdir -p "$D"
git archive HEAD | tar -x -C "$D"
COPYFILE_DISABLE=1 cp -R kit "$D/kit"
(cd dist/zip && zip -qrX ../Tearaway-Converter.zip "Tearaway Converter" -x '*/._*' '*/.DS_Store')
rm -rf dist/zip; ls -l dist/Tearaway-Converter.zip
