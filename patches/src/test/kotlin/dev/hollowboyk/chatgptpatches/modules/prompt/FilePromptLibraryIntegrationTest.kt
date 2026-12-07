package dev.hollowboyk.chatgptpatches.modules.prompt

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FilePromptLibraryIntegrationTest {
    @Test
    fun customPromptsAndFavoritesSurviveFileBackedRestart() {
        val directory = kotlin.io.path.createTempDirectory("prompt-library-integration").toFile()
        try {
            val store = FilePromptSnapshotStore(File(directory, "prompt-library.properties"))
            val original = PromptLibrary()
            val custom = PromptTemplate(
                id = "custom-project-brief",
                title = "Brief do projeto",
                category = PromptCategory.WRITING,
                description = "Estrutura um projeto.",
                content = "Crie um brief para {{project}}."
            )
            assertTrue(original.addCustom(custom))
            assertTrue(original.setFavorite(custom.id, true))

            PromptLibraryPersistence(original, store).save()

            val restored = PromptLibrary()
            assertTrue(PromptLibraryPersistence(restored, store).restore())
            assertEquals(custom, restored.findById(custom.id))
            assertTrue(restored.isFavorite(custom.id))
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun corruptedFileDoesNotPartiallyModifyLibrary() {
        val directory = kotlin.io.path.createTempDirectory("prompt-library-corrupt").toFile()
        try {
            val store = FilePromptSnapshotStore(File(directory, "prompt-library.properties"))
            store.write("schemaVersion=unsupported")
            val library = PromptLibrary()
            val before = library.snapshot()

            assertFalse(PromptLibraryPersistence(library, store).restore())
            assertEquals(before, library.snapshot())
        } finally {
            directory.deleteRecursively()
        }
    }
}
