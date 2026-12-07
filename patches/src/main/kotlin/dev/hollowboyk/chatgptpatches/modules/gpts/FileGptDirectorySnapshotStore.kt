package dev.hollowboyk.chatgptpatches.modules.gpts

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.nio.charset.Charset

/** Caller supplies an app-private or user-selected destination. */
class FileGptDirectorySnapshotStore(
    private val destination: File,
    private val charset: Charset = Charsets.UTF_8
) : GptDirectorySnapshotStore {
    override fun read(): String? {
        if (!destination.exists()) return null
        if (!destination.isFile) throw IOException("GPT directory destination is not a file")
        if (destination.length() > MAX_BYTES) throw IOException("GPT directory snapshot exceeds size limit")
        return destination.readText(charset)
    }

    override fun write(encodedSnapshot: String) {
        require(encodedSnapshot.toByteArray(charset).size <= MAX_BYTES) {
            "GPT directory snapshot exceeds size limit"
        }
        val parent = destination.absoluteFile.parentFile
            ?: throw IOException("Destination has no parent directory")
        if (!parent.exists() && !parent.mkdirs()) throw IOException("Unable to create snapshot directory")
        if (!parent.isDirectory) throw IOException("Snapshot parent is not a directory")

        val temporary = File(parent, destination.name + ".tmp")
        val backup = File(parent, destination.name + ".bak")
        if (temporary.exists() && !temporary.delete()) throw IOException("Unable to clear temporary snapshot")
        if (backup.exists() && !backup.delete()) throw IOException("Unable to clear backup snapshot")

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
                throw IOException("Unable to preserve previous GPT directory snapshot")
            }
            if (!temporary.renameTo(destination)) {
                if (hadPrevious && !backup.renameTo(destination)) {
                    throw IOException("Snapshot update failed and previous snapshot could not be restored")
                }
                throw IOException("Unable to install new GPT directory snapshot")
            }
            if (backup.exists()) backup.delete()
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    private companion object { const val MAX_BYTES = 8 * 1024 * 1024 }
}
