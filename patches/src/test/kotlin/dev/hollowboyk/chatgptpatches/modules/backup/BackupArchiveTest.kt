package dev.hollowboyk.chatgptpatches.modules.backup

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupArchiveTest {
    @Test
    fun archiveRoundTripsMultipleUserOwnedItems() {
        val snapshot = BackupSnapshot(
            listOf(
                BackupItem("prompt-library", "application/json", """{"title":"Revisão"}""".toByteArray()),
                BackupItem("module-settings", "text/plain", "theme=dark".toByteArray())
            )
        )

        val restored = BackupArchive.decode(BackupArchive.encode(snapshot))

        assertEquals(2, restored?.items?.size)
        assertEquals("prompt-library", restored?.items?.get(0)?.id)
        assertArrayEquals(snapshot.items[0].content, restored?.items?.get(0)?.content)
        assertArrayEquals(snapshot.items[1].content, restored?.items?.get(1)?.content)
    }

    @Test
    fun emptyBackupIsValid() {
        assertTrue(BackupArchive.decode(BackupArchive.encode(BackupSnapshot(emptyList())))?.items?.isEmpty() == true)
    }

    @Test
    fun rejectsInvalidIdsAndDuplicateIdsBeforeEncoding() {
        val traversal = BackupItem("../private", "text/plain", byteArrayOf(1))
        try {
            BackupArchive.encode(BackupSnapshot(listOf(traversal)))
            throw AssertionError("Invalid ID should be rejected")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }

        val duplicate = BackupItem("same", "text/plain", byteArrayOf(1))
        try {
            BackupArchive.encode(BackupSnapshot(listOf(duplicate, duplicate)))
            throw AssertionError("Duplicate IDs should be rejected")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }
    }

    @Test
    fun rejectsCorruptAndUnsupportedArchives() {
        assertNull(BackupArchive.decode(byteArrayOf(1, 2, 3)))
        val valid = BackupArchive.encode(BackupSnapshot(emptyList()))
        val changed = valid.copyOf().also { it[it.lastIndex] = (it.last().toInt() xor 0x7f).toByte() }
        assertNull(BackupArchive.decode(changed))
    }

    @Test
    fun rejectsOversizedInput() {
        assertNull(BackupArchive.decode(ByteArray(BackupArchive.MAX_ARCHIVE_BYTES + 1)))
    }

    @Test
    fun rejectsOversizedItemBeforeEncoding() {
        val item = BackupItem("large", "application/octet-stream", ByteArray(BackupArchive.MAX_ITEM_BYTES + 1))
        try {
            BackupArchive.encode(BackupSnapshot(listOf(item)))
            throw AssertionError("Oversized item should be rejected")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }
    }
}
