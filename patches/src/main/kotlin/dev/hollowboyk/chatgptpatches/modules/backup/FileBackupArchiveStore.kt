package dev.hollowboyk.chatgptpatches.modules.backup

import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * File-backed archive storage. The caller must supply an app-private or
 * user-selected destination; this class never scans or chooses directories.
 */
class FileBackupArchiveStore(private val destination: File) {
    fun save(snapshot: BackupSnapshot) {
        val archive = BackupArchive.encode(snapshot)
        writeAtomically(archive)
    }

    /** Returns null when no archive exists or when the archive is invalid. */
    fun restore(): BackupSnapshot? {
        if (!destination.exists()) return null
        if (!destination.isFile || destination.length() > BackupArchive.MAX_ARCHIVE_BYTES) {
            return null
        }
        return BackupArchive.decode(destination.readBytes())
    }

    private fun writeAtomically(bytes: ByteArray) {
        val parent = destination.absoluteFile.parentFile
            ?: throw IOException("Backup destination has no parent directory")
        if (!parent.exists() && !parent.mkdirs()) {
            throw IOException("Unable to create backup directory")
        }
        if (!parent.isDirectory) throw IOException("Backup parent is not a directory")

        val temporary = File(parent, destination.name + ".tmp")
        val previous = File(parent, destination.name + ".bak")
        if (temporary.exists() && !temporary.delete()) {
            throw IOException("Unable to remove stale temporary backup")
        }
        if (previous.exists() && !previous.delete()) {
            throw IOException("Unable to remove stale previous backup")
        }

        try {
            FileOutputStream(temporary).use { output ->
                output.write(bytes)
                output.fd.sync()
            }
            val hadPrevious = destination.exists()
            if (hadPrevious && !destination.renameTo(previous)) {
                throw IOException("Unable to preserve previous backup")
            }
            if (!temporary.renameTo(destination)) {
                if (hadPrevious && !previous.renameTo(destination)) {
                    throw IOException("Backup update failed and previous archive could not be restored")
                }
                throw IOException("Unable to install new backup archive")
            }
            if (previous.exists()) previous.delete()
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }
}
