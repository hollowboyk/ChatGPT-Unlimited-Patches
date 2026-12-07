package dev.hollowboyk.chatgptpatches.modules.voice

object VoiceText {
    /** Normalize line endings and repeated horizontal whitespace without removing words. */
    fun normalizeTranscript(input: String, maxChars: Int = 100_000): String {
        require(maxChars >= 0) { "Maximum length cannot be negative" }
        require(input.length <= maxChars) { "Transcript exceeds the size limit" }
        return input.replace("\r\n", "\n").replace('\r', '\n')
            .lines()
            .map { it.trim().replace(Regex("[\\t ]+"), " ") }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
    }
}
