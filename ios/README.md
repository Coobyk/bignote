# BigNote for iOS

Native SwiftUI port of BigNote with two WidgetKit widgets:

- **BigNote** mirrors the note text on the Home Screen and opens the editor when tapped.
- **Material Colors** cycles through the same Material color-role names as the Android color widget.

The app and widget extension share the note through the `group.com.coobyk.bignote` app group. iOS does not expose Android's wallpaper-based Material You palette, so the iOS port uses the standard Material 3 tonal roles as fixed light/dark colors.

## Build an unsigned IPA

Install Xcode and XcodeGen, then run:

```sh
cd ios
./build-ipa.sh
```

The output is `ios/build/BigNote-unsigned.ipa`. It has no developer signature; the binaries carry only placeholder ad-hoc signatures so the app-group capability remains visible to re-signing tools. Sign it while sideloading with AltStore, Sideloadly, or another signer. A free Apple ID can be used, subject to Apple's normal free-provisioning limits.

The bundle identifiers are:

- app: `com.coobyk.bignote`
- widgets: `com.coobyk.bignote.widgets`
- app group: `group.com.coobyk.bignote`

Your sideloading tool must provision the app group for note sharing and color state to work.
