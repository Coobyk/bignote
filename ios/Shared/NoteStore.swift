import Foundation

enum NoteStore {
    static let appGroupID = "group.com.coobyk.bignote"
    private static let noteKey = "text"

    static var defaults: UserDefaults {
        UserDefaults(suiteName: appGroupID) ?? .standard
    }

    static var text: String {
        get { defaults.string(forKey: noteKey) ?? "" }
        set {
            defaults.set(newValue, forKey: noteKey)
            defaults.synchronize()
        }
    }
}
