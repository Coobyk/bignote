import Foundation

enum NoteStore {
    static let appGroupID = "group.com.coobyk.bignote"
    private static let noteKey = "text"

    static var defaults: UserDefaults {
        UserDefaults(suiteName: resolvedAppGroupID) ?? .standard
    }

    private static var resolvedAppGroupID: String {
        if let groups = Bundle.main.object(forInfoDictionaryKey: "ALTAppGroups") as? [String],
           let group = groups.first {
            return group
        }
        return appGroupID
    }

    static var text: String {
        get { defaults.string(forKey: noteKey) ?? "" }
        set {
            defaults.set(newValue, forKey: noteKey)
            defaults.synchronize()
        }
    }
}
