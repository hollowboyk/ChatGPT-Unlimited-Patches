package dev.hollowboyk.chatgptpatches.modules.prompt

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptLibrarySnapshotTest {
    private val customPrompt = PromptTemplate(
        id = "custom-weekly-plan",
        title = "Plano semanal",
        category = PromptCategory.DAILY,
        description = "Organiza a semana.",
        content = "Organize {{goal}} em tarefas."
    )

    @Test
    fun snapshotCodecRoundTripsCustomPromptsAndFavorites() {
        val snapshot = PromptLibrarySnapshot(
            customTemplates = listOf(customPrompt),
            favoriteIds = setOf("study-explainer", customPrompt.id)
        )

        val decoded = PromptLibrarySnapshotCodec.decode(
            PromptLibrarySnapshotCodec.encode(snapshot)
        )

        assertEquals(snapshot, decoded)
    }

    @Test
    fun decoderRejectsUnsupportedSchemaVersion() {
        val encoded = PromptLibrarySnapshotCodec.encode(
            PromptLibrarySnapshot(emptyList(), emptySet())
        ).replace("schemaVersion=1", "schemaVersion=99")

        assertNull(PromptLibrarySnapshotCodec.decode(encoded))
    }

    @Test
    fun decoderRejectsInvalidCustomIdsAndBlankRequiredFields() {
        val invalidId = PromptLibrarySnapshot(
            customTemplates = listOf(customPrompt.copy(id = "not-custom")),
            favoriteIds = emptySet()
        )
        val blankTitle = PromptLibrarySnapshot(
            customTemplates = listOf(customPrompt.copy(title = "  ")),
            favoriteIds = emptySet()
        )

        assertNull(PromptLibrarySnapshotCodec.decode(PromptLibrarySnapshotCodec.encode(invalidId)))
        assertNull(PromptLibrarySnapshotCodec.decode(PromptLibrarySnapshotCodec.encode(blankTitle)))
    }

    @Test
    fun restoreSnapshotRejectsUnknownFavoriteWithoutChangingCurrentLibrary() {
        val library = PromptLibrary()
        assertTrue(library.addCustom(customPrompt))
        assertTrue(library.setFavorite(customPrompt.id, true))
        val before = library.snapshot()

        val invalid = PromptLibrarySnapshot(
            customTemplates = emptyList(),
            favoriteIds = setOf("missing-prompt")
        )

        assertFalse(library.restoreSnapshot(invalid))
        assertEquals(before, library.snapshot())
    }

    @Test
    fun restoreSnapshotReplacesCustomDataAndFavorites() {
        val library = PromptLibrary()
        assertTrue(library.addCustom(customPrompt))

        val replacement = PromptLibrarySnapshot(
            customTemplates = listOf(customPrompt.copy(title = "Novo título")),
            favoriteIds = setOf("study-explainer")
        )

        assertTrue(library.restoreSnapshot(replacement))
        assertEquals("Novo título", library.findById(customPrompt.id)?.title)
        assertTrue(library.isFavorite("study-explainer"))
        assertFalse(library.isFavorite(customPrompt.id))
    }

    @Test
    fun deletingCustomPromptAlsoRemovesFavorite() {
        val library = PromptLibrary()
        assertTrue(library.addCustom(customPrompt))
        assertTrue(library.setFavorite(customPrompt.id, true))

        assertTrue(library.deleteCustom(customPrompt.id))
        assertFalse(library.isFavorite(customPrompt.id))
        assertNull(library.findById(customPrompt.id))
    }
}
