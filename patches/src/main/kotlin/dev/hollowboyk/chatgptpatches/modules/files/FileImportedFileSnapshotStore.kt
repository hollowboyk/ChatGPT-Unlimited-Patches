package dev.hollowboyk.chatgptpatches.modules.files

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.nio.charset.Charset

/** Caller must choose an app-private or user-authorized destination. */
class FileImportedFileSnapshotStore(
    private val destination: File,
    private val charset: Charset = Charsets.UTF_8
) : ImportedFileSnapshotStore {
    override fun read(): String? {
        if (!destination.exists()) return null
        if (!destination.isFile) throw IOException("Imported-file catalog destination is not a file")
        if (destination.length() > MAX_BYTES) throw IOException("Imported-file catalog exceeds size limit")
        return destination.readText(charset)
    }

    override fun write(encodedSnapshot: String) {
        require(encodedSnapshot.toByteArray(charset).size <= MAX_BYTES) { "Imported-file catalog exceeds size limit" }
        val parent = destination.absoluteFile.parentFile ?: throw IOException("Destination has no parent directory")
        if (!parent.exists() && !parent.mkdirs()) throw IOException("Unable to create catalog directory")
        if (!parent.isDirectory) throw IOException("Catalog parent is not a directory")
        val temporary = File(parent, destination.name + ".tmp")
        val backup = File(parent, destination.name + ".bak")
        if (temporary.exists() && !temporary.delete()) throw IOException("Unable to clear temporary catalog")
        if (backup.exists() && !backup.delete()) throw IOException("Unable to clear catalog backup")

        try {
            FileOutputStream(temporary).use { output ->
                OutputStreamWriter(output, charset).use { writer ->
                    writer.write(encodedSnapshot)
                    writer.flush()
                    output.fd.sync()
                }
            }
            val hadPrevious = destination.exists()
            if (hadPrevious && !destination.renameTo(backup)) throw IOException("Unable to preserve previous catalog")
            if (!temporary.renameTo(destination)) {
                if (hadPrevious && !backup.renameTo(destination)) {
                    throw IOException("Catalog update failed and previous catalog could not be restored")
                }
                throw IOException("Unable to install new catalog")
            }
            if (backup.exists()) backup.delete()
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    private companion object { const val MAX_BYTES = 4 * 1024 * 1024 }
}
