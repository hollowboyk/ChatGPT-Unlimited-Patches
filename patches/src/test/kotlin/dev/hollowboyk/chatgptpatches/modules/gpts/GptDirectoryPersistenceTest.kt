package dev.hollowboyk.chatgptpatches.modules.gpts

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GptDirectoryPersistenceTest {
    private class MemoryStore(var value: String? = null) : GptDirectorySnapshotStore {
        override fun read(): String? = value
        override fun write(encodedSnapshot: String) { value = encodedSnapshot }
    }

    @Test fun codecRoundTripsEntriesFavoritesAndUnicode() {
        val directory = GptDirectory()
        assertTrue(directory.add(GptEntry("helper", "Assistente 🌟", "Escrita e revisão", "https://example.org/gpt")))
        assertTrue(directory.favorite("helper", true))
        val decoded = GptDirectorySnapshotCodec.decode(GptDirectorySnapshotCodec.encode(directory.snapshot()))
        assertEquals(directory.snapshot(), decoded)
    }

    @Test fun rejectsUnsupportedVersionDuplicateEntriesAndUnknownFavorites() {
        assertNull(GptDirectorySnapshotCodec.decode("schemaVersion=7\nentries.count=0\nfavorites.count=0"))
        val duplicate = GptDirectorySnapshot(listOf(
            GptEntry("same", "Primeiro"), GptEntry("same", "Segundo")
        ), emptySet())
        try {
            GptDirectorySnapshotCodec.encode(duplicate)
            throw AssertionError("Expected duplicate IDs to be rejected")
        } catch (_: IllegalArgumentException) { }
        val unknownFavorite = GptDirectorySnapshot(listOf(GptEntry("known", "Conhecido")), setOf("missing"))
        try {
            GptDirectorySnapshotCodec.encode(unknownFavorite)
            throw AssertionError("Expected unknown favorite to be rejected")
        } catch (_: IllegalArgumentException) { }
    }

    @Test fun restoreIsAtomicAndPersistsAcrossNewDirectoryInstance() {
        val store = MemoryStore()
        val persistence = GptDirectoryPersistence(store)
        val source = GptDirectory()
        source.add(GptEntry("one", "Primeiro"))
        source.favorite("one", true)
        persistence.save(source)

        val restored = GptDirectory()
        assertTrue(GptDirectoryPersistence(store).restore(restored))
        assertEquals(source.snapshot(), restored.snapshot())

        store.value = "schemaVersion=1\nentries.count=1\nentries.0.id=bad\nentries.0.name=\nfavorites.count=0"
        assertFalse(persistence.restore(restored))
        assertEquals(source.snapshot(), restored.snapshot())
    }

    @Test fun fileStoreRoundTripsDirectory() {
        val directory = Files.createTempDirectory("gpt-directory").toFile()
        try {
            val file = File(directory, "directory.properties")
            val source = GptDirectory()
            source.add(GptEntry("offline", "GPT local"))
            GptDirectoryPersistence(FileGptDirectorySnapshotStore(file)).save(source)

            val restored = GptDirectory()
            assertTrue(GptDirectoryPersistence(FileGptDirectorySnapshotStore(file)).restore(restored))
            assertEquals(source.snapshot(), restored.snapshot())
        } finally {
            directory.deleteRecursively()
        }
    }
}
