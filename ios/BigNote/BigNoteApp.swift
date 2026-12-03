import SwiftUI
import WidgetKit

@main
struct BigNoteApp: App {
    var body: some Scene {
        WindowGroup {
            NoteEditorView()
        }
    }
}

struct NoteEditorView: View {
    @State private var text = NoteStore.text
    @FocusState private var editorFocused: Bool

    var body: some View {
        ZStack(alignment: .topLeading) {
            Color(.systemBackground)
                .ignoresSafeArea()

            TextEditor(text: $text)
                .font(.system(size: 36, weight: .regular))
                .lineSpacing(8)
                .focused($editorFocused)
                .scrollContentBackground(.hidden)
                .padding(.horizontal, 36)
                .padding(.vertical, 36)
                .foregroundStyle(Color(.label))
                .onChange(of: text) { newValue in
                    NoteStore.text = newValue
                    WidgetCenter.shared.reloadAllTimelines()
                }

            if text.isEmpty {
                Text("Write it down…")
                    .font(.system(size: 36, weight: .regular))
                    .foregroundStyle(Color(.secondaryLabel))
                    .padding(.horizontal, 45)
                    .padding(.vertical, 44)
                    .allowsHitTesting(false)
            }
        }
        .onAppear {
            editorFocused = true
        }
    }
}
