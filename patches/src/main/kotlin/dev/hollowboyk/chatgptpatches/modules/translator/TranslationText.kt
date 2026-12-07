package dev.hollowboyk.chatgptpatches.modules.translator

/**
 * A translation request prepared for an explicitly selected translation
 * provider. This module does not contact a service or claim to translate text
 * on its own.
 */
data class TranslationRequest(
    val text: String,
    val sourceLanguageTag: String,
    val targetLanguageTag: String
) {
    fun isValid(): Boolean =
        text.isNotBlank() &&
            LanguageTags.isValid(sourceLanguageTag) &&
            LanguageTags.isValid(targetLanguageTag) &&
            !sourceLanguageTag.equals(targetLanguageTag, ignoreCase = true)
}

/** Conservative BCP-47-like validation for common language tags. */
object LanguageTags {
    private val pattern = Regex("^[A-Za-z]{2,8}(-[A-Za-z0-9]{1,8})*$")

    fun isValid(tag: String): Boolean =
        tag.length in 2..35 && pattern.matches(tag)
}

/**
 * Splits long text into bounded, lossless chunks for services with input-size
 * limits. Concatenating the returned chunks reproduces the original text
 * exactly, including whitespace and line breaks.
 */
object TranslationTextChunker {
    fun split(text: String, maxChars: Int): List<String> {
        require(maxChars >= 2) { "Chunk size must be at least 2 characters" }
        if (text.isEmpty()) return emptyList()

        val chunks = ArrayList<String>()
        var start = 0
        while (start < text.length) {
            var end = minOf(start + maxChars, text.length)
            if (end < text.length) {
                // Do not split a UTF-16 surrogate pair.
                if (Character.isHighSurrogate(text[end - 1]) &&
                    Character.isLowSurrogate(text[end])
                ) {
                    end--
                }

                val preferred = findPreferredBoundary(text, start, end)
                if (preferred > start) end = preferred
            }

            if (end <= start) end = minOf(start + 1, text.length)
            chunks += text.substring(start, end)
            start = end
        }
        return chunks
    }

    private fun findPreferredBoundary(text: String, start: Int, end: Int): Int {
        val window = text.substring(start, end)
        val paragraph = window.lastIndexOf("\n\n")
        if (paragraph >= 0) return start + paragraph + 2

        val sentence = window.lastIndexOf(". ")
        if (sentence >= 0) return start + sentence + 2

        for (index in end - 1 downTo start) {
            if (text[index].isWhitespace()) return index + 1
        }
        return end
    }
}
