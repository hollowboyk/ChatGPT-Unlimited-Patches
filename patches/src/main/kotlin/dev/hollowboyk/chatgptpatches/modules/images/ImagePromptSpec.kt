package dev.hollowboyk.chatgptpatches.modules.images

data class ImagePromptSpec(
    val subject: String,
    val details: String = "",
    val style: String = "",
    val aspectRatio: String = "1:1",
    val avoid: List<String> = emptyList()
) {
    fun validate(): List<String> = buildList {
        if (subject.isBlank()) add("Image subject is required")
        if (listOf(subject, details, style).any { it.length > MAX_TEXT_CHARS }) add("Prompt field is too long")
        if (aspectRatio !in SUPPORTED_RATIOS) add("Unsupported aspect ratio")
        if (avoid.size > 20 || avoid.any { it.isBlank() || it.length > 200 }) add("Invalid avoid-list entry")
    }

    fun render(): String {
        require(validate().isEmpty()) { validate().joinToString("; ") }
        return buildString {
            append(subject.trim())
            if (details.isNotBlank()) append(", ").append(details.trim())
            if (style.isNotBlank()) append(", style: ").append(style.trim())
            append(", aspect ratio: ").append(aspectRatio)
            if (avoid.isNotEmpty()) append(", avoid: ").append(avoid.joinToString(", "))
        }
    }

    companion object {
        const val MAX_TEXT_CHARS = 2_000
        val SUPPORTED_RATIOS = setOf("1:1", "3:2", "2:3", "4:3", "3:4", "16:9", "9:16")
    }
}
