package dev.hollowboyk.chatgptpatches.modules.web

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WebSourcePersistenceTest {
    private class MemoryStore(var value: String? = null) : WebSourceSnapshotStore {
        override fun read(): String? = value
        override fun write(encodedSnapshot: String) { value = encodedSnapshot }
    }

    @Test fun codecRoundTripsMetadataAndUnicode() {
        val source = WebSource("Pesquisa ☀️", "https://example.com/research", "Fontes oficiais", listOf("ciência", "dados"))
        val catalog = WebSourceList()
        assertTrue(catalog.add(source))
        val decoded = WebSourceSnapshotCodec.decode(WebSourceSnapshotCodec.encode(WebSourceSnapshot(catalog.all())))
        assertEquals(listOf(source), decoded?.sources)
    }

    @Test fun rejectsInvalidVersionCountsAndUrls() {
        assertNull(WebSourceSnapshotCodec.decode("schemaVersion=2\nsources.count=0"))
        assertNull(WebSourceSnapshotCodec.decode("schemaVersion=1\nsources.count=301"))
        assertNull(WebSourceSnapshotCodec.decode("schemaVersion=1\nsources.count=1\nsources.0.title=Bad\nsources.0.url=javascript:alert(1)\nsources.0.tags.count=0"))
    }

    @Test fun persistenceRestoresFileCatalog() {
        val directory = Files.createTempDirectory("web-sources").toFile()
        try {
            val file = File(directory, "sources.properties")
            val catalog = WebSourceList()
            assertTrue(catalog.add(WebSource("Example", "https://example.com", tags = listOf("reference"))))
            WebSourcePersistence(FileWebSourceSnapshotStore(file)).save(catalog)
            val restored = WebSourcePersistence(FileWebSourceSnapshotStore(file)).restore()
            assertEquals(catalog.all(), restored?.all())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun memoryStoreRoundTrips() {
        val store = MemoryStore()
        val catalog = WebSourceList()
        catalog.add(WebSource("Docs", "https://docs.example.com"))
        WebSourcePersistence(store).save(catalog)
        assertEquals(catalog.all(), WebSourcePersistence(store).restore()?.all())
    }
}
