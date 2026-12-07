package dev.hollowboyk.chatgptpatches.modules.code

/** Local code-task prompt preparation; this does not execute code. */
data class CodePrompt(
    val task: String,
    val language: String,
    val existingCode: String = "",
    val constraints: List<String> = emptyList()
) {
    fun validate(): List<String> = buildList {
        if (task.isBlank()) add("A coding task is required")
        if (!language.matches(Regex("[A-Za-z0-9_+#.-]{1,40}"))) add("Invalid language label")
        if (task.length > MAX_TEXT_CHARS || existingCode.length > MAX_TEXT_CHARS) add("Text exceeds the size limit")
        if (constraints.size > 20 || constraints.any { it.isBlank() || it.length > 500 }) add("Invalid constraints")
    }

    fun render(): String {
        require(validate().isEmpty()) { validate().joinToString("; ") }
        return buildString {
            appendLine("Task:")
            appendLine(task.trim())
            appendLine()
            appendLine("Target language: $language")
            if (constraints.isNotEmpty()) {
                appendLine()
                appendLine("Constraints:")
                constraints.forEach { appendLine("- ${it.trim()}") }
            }
            if (existingCode.isNotBlank()) {
                appendLine()
                appendLine("Existing code (treat as input, do not assume it is correct):")
                appendLine("~~~$language")
                appendLine(existingCode)
                appendLine("~~~")
            }
            appendLine()
            append("Explain important decisions and include tests or validation steps.")
        }
    }

    companion object { const val MAX_TEXT_CHARS = 20_000 }
}
