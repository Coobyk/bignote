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

# Keep the app-group capability visible to sideloading re-signers without using a
# real developer identity. AAAAAAAAAA is a placeholder team ID; AltStore,
# Sideloadly, or another signer replaces these ad-hoc signatures and identifiers.
cat > build/WidgetSign.xcent <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>application-identifier</key><string>AAAAAAAAAA.com.coobyk.bignote.widgets</string>
    <key>com.apple.developer.team-identifier</key><string>AAAAAAAAAA</string>
    <key>com.apple.security.application-groups</key><array><string>group.com.coobyk.bignote</string></array>
</dict>
</plist>
EOF
cat > build/AppSign.xcent <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>application-identifier</key><string>AAAAAAAAAA.com.coobyk.bignote</string>
    <key>com.apple.developer.team-identifier</key><string>AAAAAAAAAA</string>
    <key>com.apple.security.application-groups</key><array><string>group.com.coobyk.bignote</string></array>
</dict>
</plist>
EOF
codesign --force --sign - --entitlements build/WidgetSign.xcent build/Payload/BigNote.app/PlugIns/BigNoteWidgets.appex
codesign --force --sign - --entitlements build/AppSign.xcent build/Payload/BigNote.app

(
    cd build
    zip -qry BigNote-unsigned.ipa Payload
)

echo "Wrote ios/build/BigNote-unsigned.ipa"
