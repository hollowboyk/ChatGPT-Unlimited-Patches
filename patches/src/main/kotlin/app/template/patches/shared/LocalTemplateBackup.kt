package app.template.patches.shared

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Versioned backup for templates explicitly supplied by the caller.
 *
 * The archive contains only these local templates. It does not read or export
 * ChatGPT conversations, account information, credentials, or application data.
 */
object LocalTemplateBackup {
    private const val FORMAT_VERSION = "1"
    private const val ENTRY_NAME = "templates.properties"
    private const val MAX_ARCHIVE_BYTES = 10 * 1024 * 1024
    private const val MAX_TEMPLATES = 2_000
    private const val MAX_FIELD_LENGTH = 100_000
    private const val SEPARATOR = "."

    fun export(templates: List<LocalTemplate>, destination: File) {
        require(destination.isAbsolute) { "Backup destination must be an absolute path" }
        require(templates.size <= MAX_TEMPLATES) { "Too many templates to back up" }
        require(templates.map { it.id }.toSet().size == templates.size) {
            "Template IDs must be unique"
        }
        templates.forEach(::validate)

        val properties = Properties().apply {
            setProperty("formatVersion", FORMAT_VERSION)
            setProperty("templateCount", templates.size.toString())
            templates.forEachIndexed { index, item ->
                val fields = listOf(
                    item.id, item.title, item.content, item.category,
                    item.updatedAtEpochMillis.toString(),
                )
                setProperty("template.$index", fields.joinToString(SEPARATOR) {
                    encode(it)
                })
            }
        }
        val bytes = ByteArrayOutputStream().use { output ->
            properties.store(output, "Local template backup")
            output.toByteArray()
        }
        require(bytes.size <= MAX_ARCHIVE_BYTES) { "Backup exceeds the local size limit" }

        val parent = destination.parentFile
            ?: throw IllegalArgumentException("Backup destination must have a parent")
        if (!parent.exists() && !parent.mkdirs()) {
            throw IllegalStateException("Could not create backup directory")
        }
        val temporary = File(parent, destination.name + ".tmp")
        try {
            ZipOutputStream(FileOutputStream(temporary)).use { zip ->
                zip.putNextEntry(ZipEntry(ENTRY_NAME))
                zip.write(bytes)
                zip.closeEntry()
            }
            if (destination.exists() && !destination.delete()) {
                throw IllegalStateException("Could not replace existing backup")
            }
            if (!temporary.renameTo(destination)) {
                throw IllegalStateException("Could not finalize backup")
            }
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    fun read(backup: File): List<LocalTemplate> {
        require(backup.isFile && backup.canRead()) { "Backup file is not readable" }
        require(backup.length() <= MAX_ARCHIVE_BYTES) { "Backup exceeds the local size limit" }

        val propertiesBytes = FileInputStream(backup).use { input ->
            ZipInputStream(input).use { zip ->
                var found: ByteArray? = null
                var entry = zip.nextEntry
                while (entry != null) {
                    require(entry.name == ENTRY_NAME) { "Unexpected backup entry" }
                    require(found == null) { "Backup contains duplicate data entries" }
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(8_192)
                    var total = 0
                    while (true) {
                        val count = zip.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= MAX_ARCHIVE_BYTES) { "Backup data is too large" }
                        output.write(buffer, 0, count)
                    }
                    found = output.toByteArray()
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
                found ?: throw IllegalArgumentException("Backup data is missing")
            }
        }

        val properties = Properties().apply {
            ByteArrayInputStream(propertiesBytes).use { load(it) }
        }
        require(properties.getProperty("formatVersion") == FORMAT_VERSION) {
            "Unsupported backup format"
        }
        val count = properties.getProperty("templateCount")?.toIntOrNull()
            ?: throw IllegalArgumentException("Invalid backup template count")
        require(count in 0..MAX_TEMPLATES) { "Invalid backup template count" }

        val result = ArrayList<LocalTemplate>(count)
        repeat(count) { index ->
            val encoded = properties.getProperty("template.$index")
                ?: throw IllegalArgumentException("Backup template record is missing")
            val fields = encoded.split(SEPARATOR).map(::decode)
            require(fields.size == 5) { "Invalid backup template record" }
            val item = LocalTemplate(
                id = fields[0],
                title = fields[1],
                content = fields[2],
                category = fields[3],
                updatedAtEpochMillis = fields[4].toLongOrNull()
                    ?: throw IllegalArgumentException("Invalid template timestamp"),
            )
            validate(item)
            result.add(item)
        }
        require(result.map { it.id }.toSet().size == result.size) {
            "Backup contains duplicate template IDs"
        }
        return result
    }

    private fun validate(item: LocalTemplate) {
        require(item.id.matches(Regex("[A-Za-z0-9._-]{1,80}"))) { "Invalid template ID" }
        require(item.title.isNotBlank() && item.title.length <= 120) { "Invalid template title" }
        require(item.content.isNotBlank() && item.content.length <= MAX_FIELD_LENGTH) {
            "Invalid template content"
        }
        require(item.category.isNotBlank() && item.category.length <= 40) {
            "Invalid template category"
        }
    }

    private fun encode(value: String): String =
        Base64.getEncoder().encodeToString(value.toByteArray(StandardCharsets.UTF_8))

    private fun decode(value: String): String =
        String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8)
}
