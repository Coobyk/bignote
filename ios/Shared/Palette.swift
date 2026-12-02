import SwiftUI

struct PaletteEntry: Hashable {
    let name: String
    let light: UInt32
    let dark: UInt32

    func color(for scheme: ColorScheme) -> Color {
        Color(hex: scheme == .dark ? dark : light)
    }
}

enum BigNotePalette {
    static let entries: [PaletteEntry] = [
        PaletteEntry(name: "source", light: 0x6750A4, dark: 0xD0BCFF),
        PaletteEntry(name: "surface", light: 0xFEF7FF, dark: 0x141218),
        PaletteEntry(name: "surfaceContainerLowest", light: 0xFFFFFF, dark: 0x0F0D13),
        PaletteEntry(name: "surfaceContainerLow", light: 0xF7F2FA, dark: 0x1D1B20),
        PaletteEntry(name: "surfaceContainer", light: 0xF2EDF6, dark: 0x211F26),
        PaletteEntry(name: "surfaceContainerHigh", light: 0xECE6F0, dark: 0x2B2930),
        PaletteEntry(name: "surfaceContainerHighest", light: 0xE6E0E9, dark: 0x36343B),
        PaletteEntry(name: "onSurface", light: 0x1D1B20, dark: 0xE6E0E9),
        PaletteEntry(name: "surfaceVariant", light: 0xE7E0EC, dark: 0x49454F),
        PaletteEntry(name: "onSurfaceVariant", light: 0x49454F, dark: 0xCAC4D0),
        PaletteEntry(name: "primaryContainer", light: 0xEADDFF, dark: 0x4F378B),
        PaletteEntry(name: "onPrimaryContainer", light: 0x21005D, dark: 0xEADDFF),
        PaletteEntry(name: "secondaryContainer", light: 0xE8DEF8, dark: 0x4A4458),
        PaletteEntry(name: "onSecondaryContainer", light: 0x1D192B, dark: 0xE8DEF8),
        PaletteEntry(name: "tertiaryContainer", light: 0xFFD8E4, dark: 0x633B48),
        PaletteEntry(name: "onTertiaryContainer", light: 0x31111D, dark: 0xFFD8E4),
    ]
}

extension Color {
    init(hex: UInt32) {
        self.init(
            red: Double((hex >> 16) & 0xff) / 255.0,
            green: Double((hex >> 8) & 0xff) / 255.0,
            blue: Double(hex & 0xff) / 255.0
        )
    }

    func isLight() -> Bool {
        #if canImport(UIKit)
        let uiColor = UIColor(self)
        var red: CGFloat = 0
        var green: CGFloat = 0
        var blue: CGFloat = 0
        var alpha: CGFloat = 0
        guard uiColor.getRed(&red, green: &green, blue: &blue, alpha: &alpha) else { return false }
        return (0.299 * red + 0.587 * green + 0.114 * blue) > 0.5
        #else
        return false
        #endif
    }
}
