package app.template.patches.shared

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.Properties

/**
 * A small, file-backed store for user-created prompt and code templates.
 *
 * The caller chooses the storage directory. This class does not inspect or modify
 * ChatGPT private app data, credentials, cookies, or session state.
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
            val encoded = properties.getProperty(id) ?: continue
            val fields = decode(encoded).split(DELIMITER)
            if (fields.size != 4) continue
            val title = fields[0]
            val content = fields[1]
            val category = fields[2]
            val updatedAt = fields[3].toLongOrNull() ?: 0L
            result[id] = LocalTemplate(id, title, content, category, updatedAt)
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
                template.title,
                template.content,
                template.category,
                template.updatedAtEpochMillis.toString(),
            ).joinToString(DELIMITER)
            properties.setProperty(template.id, encode(payload))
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
        require(template.title.isNotBlank()) { "Template title cannot be blank" }
        require(template.title.length <= 120) { "Template title is too long" }
        require(template.content.isNotBlank()) { "Template content cannot be blank" }
        require(template.content.length <= MAX_CONTENT_LENGTH) { "Template content is too long" }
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
        const val DELIMITER = "\u001F"
    }
}
