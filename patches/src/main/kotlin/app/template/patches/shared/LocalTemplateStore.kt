package app.template.patches.shared

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.Properties

/**
 * File-backed storage for user-created prompt and code templates.
 * The caller supplies an app-controlled path; no ChatGPT private data is accessed.
 */
data class LocalTemplate(
    val id: String,
    val title: String,
    val content: String,
    val category: String = "general",
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
)

class LocalTemplateStore(private val storageFile: File) {
    private val lock = Any()

    init {
        require(storageFile.isAbsolute) { "Storage file must use an absolute path" }
    }

    fun list(): List<LocalTemplate> = synchronized(lock) {
        readAll().values.sortedWith(compareBy<LocalTemplate> { it.category }.thenBy { it.title.lowercase() })
    }

    fun find(id: String): LocalTemplate? = synchronized(lock) {
        validateId(id)
        readAll()[id]
    }

    fun save(template: LocalTemplate): LocalTemplate = synchronized(lock) {
        validate(template)
        val entries = readAll()
        val saved = template.copy(updatedAtEpochMillis = System.currentTimeMillis())
        entries[saved.id] = saved
        writeAll(entries)
        saved
    }

    fun delete(id: String): Boolean = synchronized(lock) {
        validateId(id)
        val entries = readAll()
        if (entries.remove(id) == null) return@synchronized false
        writeAll(entries)
        true
    }

    private fun readAll(): MutableMap<String, LocalTemplate> {
        if (!storageFile.exists()) return linkedMapOf()
        val properties = Properties()
        FileInputStream(storageFile).use { properties.load(it) }
        val result = linkedMapOf<String, LocalTemplate>()
        for (id in properties.stringPropertyNames()) {
            validateId(id)
            val fields = properties.getProperty(id).split(FIELD_SEPARATOR)
            if (fields.size != FIELD_COUNT) continue
            try {
                val decoded = fields.map(::decode)
                val updatedAt = decoded[3].toLongOrNull() ?: continue
                result[id] = LocalTemplate(id, decoded[0], decoded[1], decoded[2], updatedAt)
            } catch (_: IllegalArgumentException) {
                // Ignore malformed individual records rather than failing the whole store.
            }
        }
        return result
    }

    private fun writeAll(entries: Map<String, LocalTemplate>) {
        val parent = storageFile.parentFile
            ?: throw IllegalStateException("Storage file must have a parent directory")
        if (!parent.exists() && !parent.mkdirs()) {
            throw IllegalStateException("Could not create template storage directory")
        }

        val properties = Properties()
        entries.values.forEach { template ->
            val payload = listOf(
                template.title, template.content, template.category,
                template.updatedAtEpochMillis.toString(),
            ).joinToString(FIELD_SEPARATOR) { encode(it) }
            properties.setProperty(template.id, payload)
        }

        val temporary = File(parent, storageFile.name + ".tmp")
        FileOutputStream(temporary).use { output ->
            properties.store(output, "User-created local templates; no account data")
            output.fd.sync()
        }
        if (storageFile.exists() && !storageFile.delete()) {
            temporary.delete()
            throw IllegalStateException("Could not replace existing template store")
        }
        if (!temporary.renameTo(storageFile)) {
            temporary.delete()
            throw IllegalStateException("Could not finalize template store")
        }
    }

    private fun validate(template: LocalTemplate) {
        validateId(template.id)
        require(template.title.isNotBlank() && template.title.length <= 120) {
            "Template title must contain 1 to 120 characters"
        }
        require(template.content.isNotBlank() && template.content.length <= MAX_CONTENT_LENGTH) {
            "Template content must contain 1 to $MAX_CONTENT_LENGTH characters"
        }
        require(template.category.isNotBlank() && template.category.length <= 40) {
            "Template category must contain 1 to 40 characters"
        }
    }

    private fun validateId(id: String) {
        require(id.matches(Regex("[A-Za-z0-9._-]{1,80}"))) { "Invalid template ID" }
    }

    private fun encode(value: String): String =
        Base64.getEncoder().encodeToString(value.toByteArray(StandardCharsets.UTF_8))

    private fun decode(value: String): String =
        String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8)

    private companion object {
        const val MAX_CONTENT_LENGTH = 100_000
        const val FIELD_COUNT = 4
        const val FIELD_SEPARATOR = "."
    }
}
