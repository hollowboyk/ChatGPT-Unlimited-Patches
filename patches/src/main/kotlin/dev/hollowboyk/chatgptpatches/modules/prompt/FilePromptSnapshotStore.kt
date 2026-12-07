package dev.hollowboyk.chatgptpatches.modules.prompt

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.nio.charset.Charset

/**
 * File-backed implementation of [PromptSnapshotStore].
 *
 * The caller must provide an app-private destination (for example, a file
 * below Context.filesDir). This class never chooses a shared/external path.
 * Writes use a temporary file and a rollback file so an interrupted update
 * does not silently replace a previously valid snapshot with partial data.
 */
class FilePromptSnapshotStore(
    private val destination: File,
    private val charset: Charset = Charsets.UTF_8
) : PromptSnapshotStore {

    override fun read(): String? {
        if (!destination.exists()) return null
        if (!destination.isFile) throw IOException("Snapshot destination is not a file")
        if (destination.length() > MAX_SNAPSHOT_BYTES) {
            throw IOException("Prompt snapshot exceeds the maximum supported size")
        }
        return destination.readText(charset)
    }

    override fun write(encodedSnapshot: String) {
        val bytes = encodedSnapshot.toByteArray(charset)
        require(bytes.size <= MAX_SNAPSHOT_BYTES) {
            "Prompt snapshot exceeds the maximum supported size"
        }

        val parent = destination.absoluteFile.parentFile
            ?: throw IOException("Snapshot destination has no parent directory")
        if (!parent.exists() && !parent.mkdirs()) {
            throw IOException("Unable to create snapshot directory")
        }
        if (!parent.isDirectory) throw IOException("Snapshot parent is not a directory")

        val temporary = File(parent, destination.name + ".tmp")
        val backup = File(parent, destination.name + ".bak")
        if (temporary.exists() && !temporary.delete()) {
            throw IOException("Unable to clear stale temporary snapshot")
        }
        if (backup.exists() && !backup.delete()) {
            throw IOException("Unable to clear stale backup snapshot")
        }

        try {
            FileOutputStream(temporary).use { output ->
                OutputStreamWriter(output, charset).use { writer ->
                    writer.write(encodedSnapshot)
                    writer.flush()
                    output.fd.sync()
                }
            }

            val hadPrevious = destination.exists()
            if (hadPrevious && !destination.renameTo(backup)) {
                throw IOException("Unable to preserve previous prompt snapshot")
            }

            if (!temporary.renameTo(destination)) {
                if (hadPrevious && !backup.renameTo(destination)) {
                    throw IOException("Snapshot update failed and previous snapshot could not be restored")
                }
                throw IOException("Unable to install new prompt snapshot")
            }

            if (backup.exists() && !backup.delete()) {
                // The new snapshot is valid; a stale backup is safe to leave
                // behind and will be cleaned up on the next successful write.
            }
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    private companion object {
        const val MAX_SNAPSHOT_BYTES = 8 * 1024 * 1024
    }
}
