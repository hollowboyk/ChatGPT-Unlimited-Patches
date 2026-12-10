package app.template.patches.shared

/**
 * Builds translation requests for a provider selected and invoked by the user.
 *
 * This class does not call a network service, consume API keys, or bypass account
 * quotas. The generated prompt can be saved locally or pasted into an available
 * translation provider.
 */
data class TranslationOptions(
    val sourceLanguage: String = "auto-detect",
    val targetLanguage: String,
    val tone: String = "natural",
    val preserveFormatting: Boolean = true,
    val preserveNamesAndCode: Boolean = true,
)

object LocalTranslationWorkflow {
    private const val MAX_TEXT_LENGTH = 100_000
    private const val MAX_LANGUAGE_LENGTH = 60
    private const val MAX_TONE_LENGTH = 80

    fun buildPrompt(text: String, options: TranslationOptions): String {
        require(text.isNotBlank()) { "Text to translate cannot be blank" }
        require(text.length <= MAX_TEXT_LENGTH) {
            "Text exceeds the local translation limit of $MAX_TEXT_LENGTH characters"
        }
        require(options.sourceLanguage.isNotBlank() &&
            options.sourceLanguage.length <= MAX_LANGUAGE_LENGTH) {
            "Invalid source language"
        }
        require(options.targetLanguage.isNotBlank() &&
            options.targetLanguage.length <= MAX_LANGUAGE_LENGTH) {
            "Invalid target language"
        }
        require(options.tone.isNotBlank() && options.tone.length <= MAX_TONE_LENGTH) {
            "Invalid translation tone"
        }

        val formatting = if (options.preserveFormatting) {
            "Preserve paragraphs, lists, headings, tables, and other formatting."
        } else {
            "You may adjust formatting when it improves readability."
        }
        val protectedContent = if (options.preserveNamesAndCode) {
            "Keep proper names, product names, URLs, placeholders, and code identifiers unchanged unless translation is essential."
        } else {
            "Translate content naturally, including names where appropriate."
        }

        return buildString {
            appendLine("Translate the text below.")
            appendLine("Source language: ${options.sourceLanguage}.")
            appendLine("Target language: ${options.targetLanguage}.")
            appendLine("Tone: ${options.tone}.")
            appendLine(formatting)
            appendLine(protectedContent)
            appendLine("Return only the translation. If a phrase is ambiguous, preserve its meaning conservatively.")
            appendLine()
            appendLine("--- TEXT TO TRANSLATE ---")
            append(text)
        }
    }
}
