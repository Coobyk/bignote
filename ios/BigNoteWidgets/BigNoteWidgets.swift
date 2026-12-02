import AppIntents
import SwiftUI
import WidgetKit

struct NoteEntry: TimelineEntry {
    let date: Date
    let text: String
}

struct NoteProvider: TimelineProvider {
    func placeholder(in context: Context) -> NoteEntry {
        NoteEntry(date: Date(), text: "Write it down…")
    }

    func getSnapshot(in context: Context, completion: @escaping (NoteEntry) -> Void) {
        completion(entry())
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<NoteEntry>) -> Void) {
        let current = entry()
        let next = Date().addingTimeInterval(15 * 60)
        completion(Timeline(entries: [current], policy: .after(next)))
    }

    private func entry() -> NoteEntry {
        let text = NoteStore.text
        return NoteEntry(date: Date(), text: text.isEmpty ? "Write it down…" : text)
    }
}

struct NoteWidgetView: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.widgetFamily) private var family
    let entry: NoteEntry

    var body: some View {
        let background = BigNotePalette.entries.first { $0.name == "surfaceContainer" }!
            .color(for: colorScheme)
        let foreground = BigNotePalette.entries.first { $0.name == "onSurface" }!
            .color(for: colorScheme)

        Text(entry.text)
            .font(font)
            .foregroundStyle(foreground)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            .padding(18)
            .multilineTextAlignment(.leading)
            .lineLimit(family == .systemSmall ? 5 : 10)
            .containerBackground(background, for: .widget)
            .widgetURL(URL(string: "bignote://edit"))
    }

    private var font: Font {
        switch family {
        case .systemSmall: return .system(size: 18)
        case .systemMedium: return .system(size: 21)
        default: return .system(size: 26)
        }
    }
}

struct CycleColorIntent: AppIntent {
    static var title: LocalizedStringResource = "Cycle Color"
    static var isDiscoverable = false

    func perform() async throws -> some IntentResult {
        let key = "colorIndex"
        let index = NoteStore.defaults.object(forKey: key) as? Int ?? -1
        NoteStore.defaults.set((index + 1) % BigNotePalette.entries.count, forKey: key)
        WidgetCenter.shared.reloadAllTimelines()
        return .result()
    }
}

struct ColorEntryValue: TimelineEntry {
    let date: Date
    let paletteIndex: Int
}

struct ColorProvider: TimelineProvider {
    func placeholder(in context: Context) -> ColorEntryValue {
        ColorEntryValue(date: Date(), paletteIndex: -1)
    }

    func getSnapshot(in context: Context, completion: @escaping (ColorEntryValue) -> Void) {
        completion(entry())
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<ColorEntryValue>) -> Void) {
        completion(Timeline(entries: [entry()], policy: .after(Date().addingTimeInterval(30 * 60))))
    }

    private func entry() -> ColorEntryValue {
        ColorEntryValue(date: Date(), paletteIndex: NoteStore.defaults.object(forKey: "colorIndex") as? Int ?? -1)
    }
}

struct ColorPickerWidgetView: View {
    @Environment(\.colorScheme) private var colorScheme
    let entry: ColorEntryValue

    var body: some View {
        let selected = entry.paletteIndex >= 0 && entry.paletteIndex < BigNotePalette.entries.count
            ? BigNotePalette.entries[entry.paletteIndex]
            : nil
        let background = selected?.color(for: colorScheme)
            ?? BigNotePalette.entries.first { $0.name == "surface" }!.color(for: colorScheme)
        let foreground = background.isLight()
            ? BigNotePalette.entries.first { $0.name == "onSurface" }!.color(for: colorScheme)
            : BigNotePalette.entries.first { $0.name == "surface" }!.color(for: colorScheme)

        Button(intent: CycleColorIntent()) {
            VStack(alignment: .leading, spacing: 8) {
                Circle()
                    .fill(background)
                    .frame(width: 28, height: 28)
                    .overlay(Circle().stroke(foreground.opacity(0.25), lineWidth: 1))
                Spacer(minLength: 0)
                Text(selected?.name ?? "Tap to cycle")
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundStyle(foreground)
                    .lineLimit(2)
                    .minimumScaleFactor(0.7)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
            .padding(14)
        }
        .buttonStyle(.plain)
        .containerBackground(background, for: .widget)
    }
}

struct BigNoteNoteWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "com.coobyk.bignote.note", provider: NoteProvider()) { entry in
            NoteWidgetView(entry: entry)
        }
        .configurationDisplayName("BigNote")
        .description("Shows your note on the Home Screen.")
        .supportedFamilies([.systemSmall, .systemMedium, .systemLarge])
    }
}

struct BigNoteColorPickerWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "com.coobyk.bignote.colors", provider: ColorProvider()) { entry in
            ColorPickerWidgetView(entry: entry)
        }
        .configurationDisplayName("Material Colors")
        .description("Cycles through BigNote's palette colors.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}

@main
struct BigNoteWidgetBundle: WidgetBundle {
    var body: some Widget {
        BigNoteNoteWidget()
        BigNoteColorPickerWidget()
    }
}
