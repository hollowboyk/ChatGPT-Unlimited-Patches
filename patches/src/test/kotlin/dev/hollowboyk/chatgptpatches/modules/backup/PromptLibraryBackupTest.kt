package dev.hollowboyk.chatgptpatches.modules.backup

import dev.hollowboyk.chatgptpatches.modules.prompt.PromptCategory
import dev.hollowboyk.chatgptpatches.modules.prompt.PromptLibrary
import dev.hollowboyk.chatgptpatches.modules.prompt.PromptTemplate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptLibraryBackupTest {
    @Test
    fun customPromptsAndFavoritesSurviveExportAndRestore() {
        val original = PromptLibrary()
        val custom = PromptTemplate(
            id = "custom-backup-example",
            title = "Exemplo de backup",
            category = PromptCategory.DAILY,
            description = "Teste de exportação.",
            content = "Organize {{goal}}."
        )
        assertTrue(original.addCustom(custom))
        assertTrue(original.setFavorite(custom.id, true))

        val archive = PromptLibraryBackup.export(original)
        val restored = PromptLibrary()

        assertTrue(PromptLibraryBackup.restore(restored, archive))
        assertEquals(custom, restored.findById(custom.id))
        assertTrue(restored.isFavorite(custom.id))
    }

    @Test
    fun invalidArchiveDoesNotChangeExistingLibrary() {
        val library = PromptLibrary()
        val existing = PromptTemplate(
            id = "custom-existing",
            title = "Existente",
            category = PromptCategory.WRITING,
            description = "Não deve ser perdido.",
            content = "Texto"
        )
        assertTrue(library.addCustom(existing))
        val before = library.snapshot()

        assertFalse(PromptLibraryBackup.restore(library, byteArrayOf(0, 1, 2)))
        assertEquals(before, library.snapshot())
    }

    @Test
    fun restoringBackupReplacesCustomLibraryState() {
        val source = PromptLibrary()
        val replacement = PromptTemplate(
            id = "custom-replacement",
            title = "Substituição",
            category = PromptCategory.STUDY,
            description = "Novo estado.",
            content = "Estude {{topic}}."
        )
        assertTrue(source.addCustom(replacement))
        val archive = PromptLibraryBackup.export(source)

        val target = PromptLibrary()
        assertTrue(target.addCustom(replacement.copy(id = "custom-old", title = "Antigo")))
        assertTrue(PromptLibraryBackup.restore(target, archive))

        assertEquals(null, target.findById("custom-old"))
        assertEquals(replacement, target.findById(replacement.id))
    }
}
