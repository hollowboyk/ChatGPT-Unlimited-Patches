package dev.hollowboyk.chatgptpatches.modules.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceTextTest {
    @Test fun normalizesWhitespaceAndLineEndings() {
        assertEquals("Olá mundo\nTudo bem?", VoiceText.normalizeTranscript("  Olá   mundo  \r\n\rTudo   bem? "))
    }
    @Test fun emptyTranscriptIsAllowed() {
        assertTrue(VoiceText.normalizeTranscript("  ").isEmpty())
    }
    @Test(expected = IllegalArgumentException::class)
    fun rejectsOversizedTranscript() {
        VoiceText.normalizeTranscript("12345", 4)
    }
}
