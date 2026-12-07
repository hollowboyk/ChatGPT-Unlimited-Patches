package dev.hollowboyk.chatgptpatches.modules.memory

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

class MemoryNotePersistenceTest {
    private class MemoryStore(var value: String? = null) : MemoryNoteSnapshotStore {
        override fun read(): String? = value
        override fun write(encodedSnapshot: String) { value = encodedSnapshot }
    }

    @Test fun codecRoundTripsUnicodeAndTags() {
        val snapshot = MemoryNoteSnapshot(listOf(MemoryNote("note-1", "Projeto", "Olá, mundo 🌍", setOf("ideia", "pt-br"))))
        val decoded = MemoryNoteSnapshotCodec.decode(MemoryNoteSnapshotCodec.encode(snapshot))
        assertEquals(snapshot, decoded)
    }

    @Test fun codecRejectsUnknownVersionAndDuplicateIds() {
        assertNull(MemoryNoteSnapshotCodec.decode("schemaVersion=99\nnotes.count=0"))
        val duplicate = MemoryNoteSnapshotCodec.encode(
            MemoryNoteSnapshot(listOf(MemoryNote("same", "A", "1"), MemoryNote("other", "B", "2")))
        ).replace("notes.1.id=other", "notes.1.id=same")
        assertNull(MemoryNoteSnapshotCodec.decode(duplicate))
    }

    @Test fun saveAndRestoreReplacesCollection() {
        val store = MemoryStore()
        val persistence = MemoryNotePersistence(store)
        val original = MemoryNoteCollection()
        assertTrue(original.add(MemoryNote("n1", "Nota", "Conteúdo")))
        persistence.save(original)
        val restored = MemoryNoteCollection()
        assertTrue(restored.add(MemoryNote("old", "Antiga", "Remover")))
        assertTrue(persistence.restoreInto(restored))
        assertEquals(listOf("n1"), restored.all().map { it.id })
    }

    @Test fun invalidSnapshotDoesNotPartiallyChangeCollection() {
        val store = MemoryStore("schemaVersion=1\nnotes.count=1\nnotes.0.id=../bad")
        val collection = MemoryNoteCollection()
        assertTrue(collection.add(MemoryNote("keep", "Manter", "Conteúdo")))
        assertFalse(MemoryNotePersistence(store).restoreInto(collection))
        assertEquals(listOf("keep"), collection.all().map { it.id })
    }

    @Test fun fileStorePersistsAcrossInstancesAndEnforcesSizeLimit() {
        val directory = createTempDirectory(prefix = "memory-snapshot-test").toFile()
        try {
            val file = File(directory, "memory.properties")
            val first = FileMemoryNoteSnapshotStore(file)
            first.write("schemaVersion=1\nnotes.count=0")
            assertEquals("schemaVersion=1\nnotes.count=0", FileMemoryNoteSnapshotStore(file).read())
            try {
                first.write("x".repeat(8 * 1024 * 1024 + 1))
                throw AssertionError("Expected size limit")
            } catch (_: IllegalArgumentException) { }
        } finally {
            directory.deleteRecursively()
        }
    }
}
