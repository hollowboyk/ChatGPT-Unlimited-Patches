package dev.hollowboyk.chatgptpatches.modules.prompt

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptCatalogTest {
    @Test
    fun builtInPromptIdsAreUniqueAndStableLookupWorks() {
        assertEquals(
            PromptCatalog.all.size,
            PromptCatalog.all.map { it.id }.toSet().size
        )
        PromptCatalog.all.forEach { prompt ->
            assertEquals(prompt, PromptCatalog.findById(prompt.id))
        }
    }

    @Test
    fun categoryFilterReturnsOnlyMatchingPrompts() {
        val studyPrompts = PromptCatalog.byCategory(PromptCategory.STUDY)

        assertTrue(studyPrompts.isNotEmpty())
        assertTrue(studyPrompts.all { it.category == PromptCategory.STUDY })
    }

    @Test
    fun searchIgnoresCaseAndReturnsAllForBlankQuery() {
        assertTrue(PromptCatalog.search("  ").size == PromptCatalog.all.size)
        assertTrue(PromptCatalog.search("PROGRAMAÇÃO").isNotEmpty())
        assertFalse(PromptCatalog.search("texto-que-nao-existe").isNotEmpty())
    }

    @Test
    fun placeholderKeysAreDistinctAndKeepFirstAppearanceOrder() {
        val prompt = PromptTemplate(
            id = "test-placeholders",
            title = "Teste",
            category = PromptCategory.STUDY,
            description = "Teste de campos",
            content = "{{topic}} e {{level}}; novamente {{topic}}."
        )

        assertEquals(linkedSetOf("topic", "level"), prompt.placeholderKeys())
    }

    @Test
    fun missingPlaceholderKeysTreatBlankValuesAsMissing() {
        val prompt = PromptTemplate(
            id = "test-missing",
            title = "Teste",
            category = PromptCategory.STUDY,
            description = "Teste de campos ausentes",
            content = "{{topic}} {{level}} {{format}}"
        )

        assertEquals(
            linkedSetOf("level", "format"),
            prompt.missingPlaceholderKeys(mapOf("topic" to "História", "level" to "  "))
        )
    }

    @Test
    fun renderingReplacesKnownPlaceholdersAndPreservesUnknownOnes() {
        val prompt = PromptTemplate(
            id = "test-render",
            title = "Teste",
            category = PromptCategory.STUDY,
            description = "Teste de substituição",
            content = "Tema: {{topic}}. Outro: {{unknown}}."
        )

        assertEquals(
            "Tema: Matemática. Outro: {{unknown}}.",
            prompt.render(mapOf("topic" to "Matemática"))
        )
    }

    @Test
    fun renderIfCompleteRejectsMissingOrBlankRequiredValues() {
        val prompt = PromptTemplate(
            id = "test-complete-render",
            title = "Teste",
            category = PromptCategory.STUDY,
            description = "Validação de campos obrigatórios",
            content = "Tema: {{topic}}; nível: {{level}}."
        )

        assertEquals(null, prompt.renderIfComplete(mapOf("topic" to "História")))
        assertEquals(null, prompt.renderIfComplete(mapOf("topic" to "História", "level" to "  ")))
        assertEquals(
            "Tema: História; nível: iniciante.",
            prompt.renderIfComplete(mapOf("topic" to "História", "level" to "iniciante"))
        )
    }
}
