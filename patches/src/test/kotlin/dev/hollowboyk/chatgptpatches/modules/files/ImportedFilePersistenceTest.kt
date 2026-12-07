package dev.hollowboyk.chatgptpatches.modules.files

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportedFilePersistenceTest {
    private class MemoryStore(var value: String? = null) : ImportedFileSnapshotStore {
        override fun read(): String? = value
        override fun write(encodedSnapshot: String) { value = encodedSnapshot }
    }

    private fun sample(id: String = "file-1") = ImportedFile(
        id = id, displayName = "Relatório 📄.pdf", mediaType = "application/pdf",
        sizeBytes = 4096, addedAtEpochMillis = 1_700_000_000_000,
        tags = listOf("trabalho", "PDF"), note = "Documento de referência"
    )

    @Test fun catalogSupportsAddUpdateSearchAndRemove() {
        val catalog = ImportedFileCatalog()
        assertTrue(catalog.add(sample()))
        assertFalse(catalog.add(sample()))
        assertEquals(1, catalog.find("referência").size)
        assertTrue(catalog.update("file-1", sample().copy(note = "Atualizado")))
        assertEquals("Atualizado", catalog.find("Atualizado").single().note)
        assertTrue(catalog.remove("file-1"))
        assertTrue(catalog.all().isEmpty())
    }

    @Test fun replacementIsAtomicAndRejectsInvalidRecords() {
        val catalog = ImportedFileCatalog()
        assertTrue(catalog.add(sample()))
        assertFalse(catalog.replaceWith(listOf(sample("valid"), sample("../bad"))))
        assertEquals(listOf("file-1"), catalog.all().map { it.id })
        assertFalse(catalog.add(sample("bad").copy(sizeBytes = -1)))
    }

    @Test fun codecRoundTripsUnicodeAndOptionalFields() {
        val files = listOf(sample(), sample("file-2").copy(mediaType = null, sizeBytes = null, tags = emptyList(), note = ""))
        val decoded = ImportedFileSnapshotCodec.decode(ImportedFileSnapshotCodec.encode(ImportedFileSnapshot(files)))
        assertEquals(files, decoded?.files)
    }

    @Test fun codecRejectsUnsupportedVersionMalformedAndDuplicateIds() {
        assertNull(ImportedFileSnapshotCodec.decode("schemaVersion=2\nfiles.count=0"))
        assertNull(ImportedFileSnapshotCodec.decode("schemaVersion=1\nfiles.count=1\nfiles.0.id=x"))
        val duplicate = ImportedFileSnapshot(listOf(sample(), sample()))
        try {
            ImportedFileSnapshotCodec.encode(duplicate)
            throw AssertionError("Expected duplicate IDs to be rejected")
        } catch (_: IllegalArgumentException) { }
    }

    @Test fun persistenceRestoresFileBackedCatalog() {
        val directory = Files.createTempDirectory("imported-files").toFile()
        try {
            val file = File(directory, "catalog.properties")
            val catalog = ImportedFileCatalog()
            assertTrue(catalog.add(sample()))
            ImportedFilePersistence(FileImportedFileSnapshotStore(file)).save(catalog)
            val restored = ImportedFilePersistence(FileImportedFileSnapshotStore(file)).restore()
            assertEquals(catalog.all(), restored?.all())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun memoryStoreCanRestoreCatalog() {
        val store = MemoryStore()
        val catalog = ImportedFileCatalog()
        assertTrue(catalog.add(sample()))
        ImportedFilePersistence(store).save(catalog)
        assertEquals(catalog.all(), ImportedFilePersistence(store).restore()?.all())
    }
}
