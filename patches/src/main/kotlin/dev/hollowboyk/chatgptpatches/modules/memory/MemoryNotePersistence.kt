package dev.hollowboyk.chatgptpatches.modules.memory

/** Storage boundary; Android-specific callers must choose an app-private or user-approved location. */
interface MemoryNoteSnapshotStore {
    fun read(): String?
    fun write(encodedSnapshot: String)
}

class MemoryNotePersistence(private val store: MemoryNoteSnapshotStore) {
    fun save(collection: MemoryNoteCollection) {
        store.write(MemoryNoteSnapshotCodec.encode(MemoryNoteSnapshot(collection.all())))
    }

    /** Returns false without changing the collection when data is absent or invalid. */
    fun restoreInto(collection: MemoryNoteCollection): Boolean {
        val encoded = store.read() ?: return false
        val snapshot = MemoryNoteSnapshotCodec.decode(encoded) ?: return false
        val replacement = MemoryNoteCollection()
        if (snapshot.notes.any { !replacement.add(it) }) return false
        collection.replaceWith(replacement.all())
        return true
    }
}
