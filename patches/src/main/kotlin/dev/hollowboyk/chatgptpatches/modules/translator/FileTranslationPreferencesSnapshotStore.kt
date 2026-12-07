package dev.hollowboyk.chatgptpatches.modules.translator

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.nio.charset.Charset

/** Caller supplies an app-private or user-selected destination. */
class FileTranslationPreferencesSnapshotStore(
    private val destination: File,
    private val charset: Charset = Charsets.UTF_8
) : TranslationPreferencesSnapshotStore {
    override fun read(): String? {
        if (!destination.exists()) return null
        if (!destination.isFile) throw IOException("Translation preferences destination is not a file")
        if (destination.length() > MAX_BYTES) throw IOException("Translation preferences exceed size limit")
        return destination.readText(charset)
    }

    override fun write(encodedSnapshot: String) {
        require(encodedSnapshot.toByteArray(charset).size <= MAX_BYTES) {
            "Translation preferences exceed size limit"
        }
        val parent = destination.absoluteFile.parentFile
            ?: throw IOException("Destination has no parent directory")
        if (!parent.exists() && !parent.mkdirs()) throw IOException("Unable to create preferences directory")
        if (!parent.isDirectory) throw IOException("Preferences parent is not a directory")
        val temporary = File(parent, destination.name + ".tmp")
        val backup = File(parent, destination.name + ".bak")
        if (temporary.exists() && !temporary.delete()) throw IOException("Unable to clear temporary preferences")
        if (backup.exists() && !backup.delete()) throw IOException("Unable to clear preferences backup")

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
                throw IOException("Unable to preserve previous translation preferences")
            }
            if (!temporary.renameTo(destination)) {
                if (hadPrevious && !backup.renameTo(destination)) {
                    throw IOException("Preferences update failed and previous value could not be restored")
                }
                throw IOException("Unable to install translation preferences")
            }
            if (backup.exists()) backup.delete()
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    private companion object { const val MAX_BYTES = 64 * 1024 }
}
