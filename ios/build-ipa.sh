#!/bin/sh
set -eu

cd "$(dirname "$0")"

if ! command -v xcodegen >/dev/null 2>&1; then
    echo "xcodegen is required: brew install xcodegen" >&2
    exit 1
fi

xcodegen generate
rm -rf build/BigNote.xcarchive build/Payload build/BigNote-unsigned.ipa
xcodebuild \
    -project BigNote.xcodeproj \
    -scheme BigNote \
    -configuration Release \
    -destination 'generic/platform=iOS' \
    -archivePath build/BigNote.xcarchive \
    archive \
    CODE_SIGNING_ALLOWED=NO

mkdir -p build/Payload
cp -R build/BigNote.xcarchive/Products/Applications/BigNote.app build/Payload/BigNote.app
(
    cd build
    zip -qry BigNote-unsigned.ipa Payload
)

echo "Wrote ios/build/BigNote-unsigned.ipa"
