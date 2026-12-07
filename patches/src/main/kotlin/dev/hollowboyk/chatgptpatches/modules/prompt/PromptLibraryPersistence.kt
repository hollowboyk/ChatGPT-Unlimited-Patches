package dev.hollowboyk.chatgptpatches.modules.prompt

/**
 * Platform-neutral boundary for storing an encoded prompt-library snapshot.
 *
 * An Android/Morphe integration must provide the concrete implementation.
 * Implementations should use app-private storage and must not expose prompt
 * contents to logs, analytics, or remote services.
 */
interface PromptSnapshotStore {
    /** Returns the stored snapshot text, or null when no snapshot exists. */
    fun read(): String?

    /** Replaces the stored snapshot text. */
    fun write(encodedSnapshot: String)
}

/**
 * Coordinates snapshot encoding and restoration without depending on Android.
 *
 * The library is changed only after the full snapshot has decoded and passed
 * PromptLibrary's validation. A missing or invalid snapshot returns false.
 */
class PromptLibraryPersistence(
    private val library: PromptLibrary,
    private val store: PromptSnapshotStore
) {
    /** Encodes the current library and writes the complete snapshot. */
    fun save() {
        val encoded = PromptLibrarySnapshotCodec.encode(library.snapshot())
        store.write(encoded)
    }

    /**
     * Restores the stored snapshot.
     *
     * @return false if no snapshot exists, decoding fails, or validation fails.
     */
    fun restore(): Boolean {
        val encoded = store.read() ?: return false
        val snapshot = PromptLibrarySnapshotCodec.decode(encoded) ?: return false
        return library.restoreSnapshot(snapshot)
    }
}
