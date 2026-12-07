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
        val unsupportedManifest = java.util.Properties().apply {
            setProperty("schemaVersion", (BackupArchive.SCHEMA_VERSION + 1).toString())
            setProperty("itemCount", "0")
        }
        val unsupportedArchive = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(unsupportedArchive).use { zip ->
            zip.putNextEntry(java.util.zip.ZipEntry("manifest.properties"))
            unsupportedManifest.store(zip, "unsupported schema")
            zip.closeEntry()
        }
        assertNull(BackupArchive.decode(unsupportedArchive.toByteArray()))
    }


    @Test
    fun rejectsPayloadWithIncorrectSha256Digest() {
        val manifest = java.util.Properties().apply {
            setProperty("schemaVersion", BackupArchive.SCHEMA_VERSION.toString())
            setProperty("itemCount", "1")
            setProperty("item.0.id", "settings")
            setProperty("item.0.mediaType", "text/plain")
            setProperty("item.0.size", "3")
            setProperty("item.0.sha256", "00")
        }
        val archive = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(archive).use { zip ->
            zip.putNextEntry(java.util.zip.ZipEntry("manifest.properties"))
            manifest.store(zip, "test")
            zip.closeEntry()
            zip.putNextEntry(java.util.zip.ZipEntry("payload/0.bin"))
            zip.write("abc".toByteArray())
            zip.closeEntry()
        }

        assertNull(BackupArchive.decode(archive.toByteArray()))
    }

    @Test
    fun rejectsUnexpectedArchivePaths() {
        val archive = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(archive).use { zip ->
            zip.putNextEntry(java.util.zip.ZipEntry("../outside.txt"))
            zip.write("not allowed".toByteArray())
            zip.closeEntry()
        }

        assertNull(BackupArchive.decode(archive.toByteArray()))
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
