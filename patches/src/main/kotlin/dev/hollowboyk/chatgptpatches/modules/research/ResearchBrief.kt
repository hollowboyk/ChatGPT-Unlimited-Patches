package dev.hollowboyk.chatgptpatches.modules.research

/** A locally prepared research brief; it does not start a web search. */
data class ResearchBrief(
    val question: String,
    val context: String = "",
    val objectives: List<String> = emptyList(),
    val preferredSources: List<String> = emptyList()
) {
    fun validate(): List<String> = buildList {
        if (question.isBlank()) add("A research question is required")
        if (question.length > MAX_FIELD_CHARS) add("Question is too long")
        if (context.length > MAX_FIELD_CHARS) add("Context is too long")
        if (objectives.size > MAX_LIST_ITEMS) add("Too many objectives")
        if (preferredSources.size > MAX_LIST_ITEMS) add("Too many source preferences")
        if ((objectives + preferredSources).any { it.isBlank() || it.length > MAX_FIELD_CHARS }) {
            add("List entries must be non-empty and within the character limit")
        }
    }

    fun toPrompt(): String {
        require(validate().isEmpty()) { validate().joinToString("; ") }
        return buildString {
            appendLine("Research question:")
            appendLine(question.trim())
            if (context.isNotBlank()) {
                appendLine()
                appendLine("Context:")
                appendLine(context.trim())
            }
            if (objectives.isNotEmpty()) {
                appendLine()
                appendLine("Objectives:")
                objectives.forEach { appendLine("- ${it.trim()}") }
            }
            if (preferredSources.isNotEmpty()) {
                appendLine()
                appendLine("Preferred source types:")
                preferredSources.forEach { appendLine("- ${it.trim()}") }
            }
            appendLine()
            append("Distinguish verified facts, uncertainty, and interpretation. Cite sources when available.")
        }
    }

    companion object {
        const val MAX_FIELD_CHARS = 4_000
        const val MAX_LIST_ITEMS = 20
    }
}
