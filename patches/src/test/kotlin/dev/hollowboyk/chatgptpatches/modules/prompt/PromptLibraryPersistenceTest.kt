package dev.hollowboyk.chatgptpatches.modules.prompt

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptLibraryPersistenceTest {
    private class MemorySnapshotStore : PromptSnapshotStore {
        var value: String? = null

        override fun read(): String? = value

        override fun write(encodedSnapshot: String) {
            value = encodedSnapshot
        }
    }

    private val customPrompt = PromptTemplate(
        id = "custom-reading-list",
        title = "Lista de leitura",
        category = PromptCategory.STUDY,
        description = "Organiza leituras.",
        content = "Monte uma lista sobre {{subject}}."
    )

    @Test
    fun saveAndRestoreRoundTripThroughStorageBoundary() {
        val store = MemorySnapshotStore()
        val original = PromptLibrary()
        assertTrue(original.addCustom(customPrompt))
        assertTrue(original.setFavorite(customPrompt.id, true))

        PromptLibraryPersistence(original, store).save()

        val restored = PromptLibrary()
        assertTrue(PromptLibraryPersistence(restored, store).restore())
        assertEquals(customPrompt, restored.findById(customPrompt.id))
        assertTrue(restored.isFavorite(customPrompt.id))
    }

    @Test
    fun restoreReturnsFalseWhenNoSnapshotExists() {
        val library = PromptLibrary()
        val persistence = PromptLibraryPersistence(library, MemorySnapshotStore())

        assertFalse(persistence.restore())
        assertEquals(PromptLibrary().snapshot(), library.snapshot())
    }

    @Test
    fun invalidStoredSnapshotDoesNotChangeLibrary() {
        val store = MemorySnapshotStore()
        store.value = "schemaVersion=999"

        val library = PromptLibrary()
        assertTrue(library.addCustom(customPrompt))
        val before = library.snapshot()

        assertFalse(PromptLibraryPersistence(library, store).restore())
        assertEquals(before, library.snapshot())
    }
}
