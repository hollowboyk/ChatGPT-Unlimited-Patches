package dev.hollowboyk.chatgptpatches.modules.files

/** Validation policy for a file the user explicitly selected. */
data class ImportCandidate(
    val displayName: String,
    val mediaType: String?,
    val declaredSizeBytes: Long?
)

data class ImportDecision(val accepted: Boolean, val safeDisplayName: String, val reason: String? = null)

object ImportPolicy {
    const val DEFAULT_MAX_BYTES = 25L * 1024 * 1024
    private val allowedMediaTypes = setOf(
        "application/pdf", "text/plain", "text/markdown", "application/json",
        "image/png", "image/jpeg", "image/webp"
    )

    fun evaluate(candidate: ImportCandidate, maxBytes: Long = DEFAULT_MAX_BYTES): ImportDecision {
        require(maxBytes > 0) { "Maximum size must be positive" }
        val safeName = candidate.displayName
            .replace('\\', '/')
            .substringAfterLast('/')
            .filter { it >= ' ' && it != '\u007f' }
            .take(120)
            .ifBlank { "selected-file" }

        val size = candidate.declaredSizeBytes
        if (size != null && size < 0) return ImportDecision(false, safeName, "Invalid file size")
        if (size != null && size > maxBytes) return ImportDecision(false, safeName, "File exceeds the size limit")
        val type = candidate.mediaType?.substringBefore(';')?.trim()?.lowercase()
        if (type != null && type !in allowedMediaTypes) {
            return ImportDecision(false, safeName, "File type is not supported")
        }
        return ImportDecision(true, safeName)
    }
}
