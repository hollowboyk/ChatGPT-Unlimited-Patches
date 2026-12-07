package dev.hollowboyk.chatgptpatches.modules.files

import java.util.Locale

/** Metadata for a file the user selected through an authorized system picker. */
data class ImportedFile(
    val id: String,
    val displayName: String,
    val mediaType: String?,
    val sizeBytes: Long?,
    val addedAtEpochMillis: Long,
    val tags: List<String> = emptyList(),
    val note: String = ""
)

object ImportedFileValidator {
    private val idPattern = Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,79}")

    fun validate(file: ImportedFile): Boolean {
        if (!idPattern.matches(file.id)) return false
        if (file.displayName.isBlank() || file.displayName.length > MAX_NAME_CHARS) return false
        if (file.displayName.any { it.isISOControl() }) return false
        if (file.sizeBytes != null && file.sizeBytes < 0) return false
        if (file.addedAtEpochMillis < 0) return false
        if (file.tags.size > MAX_TAGS || file.tags.any { it.isBlank() || it.length > MAX_TAG_CHARS || it.any(Char::isISOControl) }) return false
        if (file.note.length > MAX_NOTE_CHARS || file.note.any { it.isISOControl() && it != '\n' && it != '\t' }) return false
        val type = file.mediaType?.trim()?.lowercase(Locale.ROOT)
        if (type != null && (type.isBlank() || type.length > MAX_MEDIA_TYPE_CHARS ||
                !Regex("[a-z0-9][a-z0-9!#$&^_.+-]*/[a-z0-9][a-z0-9!#$&^_.+-]*").matches(type))) return false
        return true
    }

    const val MAX_NAME_CHARS = 240
    const val MAX_TAGS = 30
    const val MAX_TAG_CHARS = 48
    const val MAX_NOTE_CHARS = 2_000
    const val MAX_MEDIA_TYPE_CHARS = 127
}

/** In-memory metadata catalog; it never opens or uploads the referenced file. */
class ImportedFileCatalog {
    private val entries = LinkedHashMap<String, ImportedFile>()

    fun add(file: ImportedFile): Boolean {
        if (!ImportedFileValidator.validate(file) || file.id in entries || entries.size >= MAX_ENTRIES) return false
        entries[file.id] = file.copy(tags = file.tags.distinct())
        return true
    }

    fun update(id: String, replacement: ImportedFile): Boolean {
        if (id !in entries || replacement.id != id || !ImportedFileValidator.validate(replacement)) return false
        entries[id] = replacement.copy(tags = replacement.tags.distinct())
        return true
    }

    fun remove(id: String): Boolean = entries.remove(id) != null

    fun find(query: String): List<ImportedFile> {
        val needle = query.trim()
        if (needle.isEmpty()) return all()
        return entries.values.filter { file ->
            file.displayName.contains(needle, ignoreCase = true) ||
                file.mediaType.orEmpty().contains(needle, ignoreCase = true) ||
                file.note.contains(needle, ignoreCase = true) ||
                file.tags.any { it.contains(needle, ignoreCase = true) }
        }
    }

    fun all(): List<ImportedFile> = entries.values.toList()

    /** Validates the entire replacement before changing the current catalog. */
    fun replaceWith(files: List<ImportedFile>): Boolean {
        if (files.size > MAX_ENTRIES) return false
        val candidate = LinkedHashMap<String, ImportedFile>()
        files.forEach { file ->
            if (!ImportedFileValidator.validate(file) || file.id in candidate) return false
            candidate[file.id] = file.copy(tags = file.tags.distinct())
        }
        entries.clear()
        entries.putAll(candidate)
        return true
    }

    private companion object { const val MAX_ENTRIES = 500 }
}
