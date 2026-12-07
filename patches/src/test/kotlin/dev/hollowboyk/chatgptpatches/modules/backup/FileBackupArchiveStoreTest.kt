package dev.hollowboyk.chatgptpatches.modules.backup

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FileBackupArchiveStoreTest {
    @Test
    fun saveAndRestoreRoundTripFromFile() {
        val directory = kotlin.io.path.createTempDirectory("backup-store-test").toFile()
        try {
            val store = FileBackupArchiveStore(File(directory, "user-backup.mpb"))
            val snapshot = BackupSnapshot(
                listOf(BackupItem("settings", "text/plain", "volume=low".toByteArray()))
            )

            store.save(snapshot)

            val restored = store.restore()
            assertEquals(1, restored?.items?.size)
            assertEquals("settings", restored?.items?.single()?.id)
            assertTrue(File(directory, "user-backup.mpb").isFile)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun missingOrInvalidArchiveReturnsNull() {
        val directory = kotlin.io.path.createTempDirectory("backup-store-invalid").toFile()
        try {
            val file = File(directory, "user-backup.mpb")
            val store = FileBackupArchiveStore(file)
            assertNull(store.restore())

            file.writeBytes(byteArrayOf(1, 2, 3))
            assertNull(store.restore())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun laterSaveReplacesEarlierArchive() {
        val directory = kotlin.io.path.createTempDirectory("backup-store-replace").toFile()
        try {
            val store = FileBackupArchiveStore(File(directory, "user-backup.mpb"))
            store.save(BackupSnapshot(listOf(BackupItem("first", "text/plain", byteArrayOf(1)))))
            store.save(BackupSnapshot(listOf(BackupItem("second", "text/plain", byteArrayOf(2)))))

            assertEquals("second", store.restore()?.items?.single()?.id)
        } finally {
            directory.deleteRecursively()
        }
    }
}
