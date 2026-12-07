package dev.hollowboyk.chatgptpatches.modules.backup

import dev.hollowboyk.chatgptpatches.modules.prompt.PromptLibrary
import dev.hollowboyk.chatgptpatches.modules.prompt.PromptLibrarySnapshotCodec

/**
 * Backup adapter for the project's own prompt library.
 *
 * Exports only custom prompt templates and favorite IDs represented by the
 * library snapshot. Built-in templates are part of the installed code and
 * are not duplicated in a user backup.
 */
object PromptLibraryBackup {
    private const val ITEM_ID = "prompt-library"
    private const val MEDIA_TYPE = "application/x-properties"

    fun export(library: PromptLibrary): ByteArray {
        val encodedSnapshot = PromptLibrarySnapshotCodec.encode(library.snapshot())
        return BackupArchive.encode(
            BackupSnapshot(
                listOf(BackupItem(ITEM_ID, MEDIA_TYPE, encodedSnapshot.toByteArray(Charsets.UTF_8)))
            )
        )
    }

    /**
     * Validates the complete archive and snapshot before changing the library.
     * Returns false for unrelated, malformed, or invalid backup data.
     */
    fun restore(library: PromptLibrary, archiveBytes: ByteArray): Boolean {
        val archive = BackupArchive.decode(archiveBytes) ?: return false
        if (archive.items.size != 1) return false
        val item = archive.items.single()
        if (item.id != ITEM_ID || item.mediaType != MEDIA_TYPE) return false

        val encodedSnapshot = try {
            item.content.toString(Charsets.UTF_8)
        } catch (_: Exception) {
            return false
        }
        val snapshot = PromptLibrarySnapshotCodec.decode(encodedSnapshot) ?: return false
        return library.restoreSnapshot(snapshot)
    }
}
