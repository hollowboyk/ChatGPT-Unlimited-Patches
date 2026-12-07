package dev.hollowboyk.chatgptpatches.modules.translator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationTextTest {
    @Test
    fun validatesCommonLanguageTags() {
        assertTrue(LanguageTags.isValid("pt-BR"))
        assertTrue(LanguageTags.isValid("en"))
        assertTrue(LanguageTags.isValid("zh-Hans"))
        assertFalse(LanguageTags.isValid(""))
        assertFalse(LanguageTags.isValid("pt_BR"))
        assertFalse(LanguageTags.isValid("not a language"))
    }

    @Test
    fun requestRequiresTextAndDifferentValidLanguages() {
        assertTrue(TranslationRequest("Olá", "pt-BR", "en").isValid())
        assertFalse(TranslationRequest("Olá", "pt-BR", "PT-br").isValid())
        assertFalse(TranslationRequest(" ", "pt-BR", "en").isValid())
        assertFalse(TranslationRequest("Olá", "invalid_tag", "en").isValid())
    }

    @Test
    fun chunksStayWithinLimitAndReassembleExactly() {
        val text = "Primeiro parágrafo com uma frase.\n\nSegundo parágrafo com mais conteúdo e detalhes."
        val chunks = TranslationTextChunker.split(text, 24)

        assertTrue(chunks.all { it.length <= 24 })
        assertEquals(text, chunks.joinToString(""))
    }

    @Test
    fun chunkerDoesNotSplitSurrogatePairs() {
        val text = "A😀B😀C"
        val chunks = TranslationTextChunker.split(text, 2)

        assertEquals(text, chunks.joinToString(""))
        assertTrue(chunks.none { it.isNotEmpty() && Character.isHighSurrogate(it.last()) })
    }

    @Test
    fun emptyTextProducesNoChunksAndSmallLimitsAreRejected() {
        assertTrue(TranslationTextChunker.split("", 10).isEmpty())
        try {
            TranslationTextChunker.split("texto", 1)
            throw AssertionError("Chunk size below two should be rejected")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }
    }
}
