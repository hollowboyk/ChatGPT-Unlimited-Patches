package dev.hollowboyk.chatgptpatches.modules.backup

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import java.security.MessageDigest

/**
 * An explicitly exported piece of user-owned module data.
 *
 * Callers decide which data is included. Authentication tokens, cookies,
 * passwords, and private ChatGPT app databases must never be passed here.
 */
data class BackupItem(
    val id: String,
    val mediaType: String,
    val content: ByteArray
)

data class BackupSnapshot(
    val items: List<BackupItem>
)

/**
 * Portable, versioned ZIP archive for user-initiated backups.
 *
 * This codec has no Android, network, or ChatGPT-private-storage dependency.
 * It validates names, sizes, schema, duplicates, and SHA-256 digests before
 * returning imported data. It does not write files or restore data itself.
 */
object BackupArchive {
    const val SCHEMA_VERSION = 1
    const val MAX_ARCHIVE_BYTES = 32 * 1024 * 1024
    const val MAX_ITEM_BYTES = 8 * 1024 * 1024
    const val MAX_ITEMS = 128

    private const val MANIFEST = "manifest.properties"
    private const val PAYLOAD_PREFIX = "payload/"

    fun encode(snapshot: BackupSnapshot): ByteArray {
        require(snapshot.items.size <= MAX_ITEMS) { "Too many backup items" }
        require(snapshot.items.map { it.id }.toSet().size == snapshot.items.size) {
            "Backup item IDs must be unique"
        }

        val manifest = Properties()
        manifest.setProperty("schemaVersion", SCHEMA_VERSION.toString())
        manifest.setProperty("itemCount", snapshot.items.size.toString())

        snapshot.items.forEachIndexed { index, item ->
            validateItem(item)
            manifest.setProperty("item.$index.id", item.id)
            manifest.setProperty("item.$index.mediaType", item.mediaType)
            manifest.setProperty("item.$index.size", item.content.size.toString())
            manifest.setProperty("item.$index.sha256", sha256(item.content))
        }

        val manifestBytes = ByteArrayOutputStream().use { output ->
            manifest.store(output, "User-created local backup; no credentials")
            output.toByteArray()
        }

        val archive = ByteArrayOutputStream()
        ZipOutputStream(archive).use { zip ->
            zip.putNextEntry(ZipEntry(MANIFEST))
            zip.write(manifestBytes)
            zip.closeEntry()

            snapshot.items.forEachIndexed { index, item ->
                zip.putNextEntry(ZipEntry("$PAYLOAD_PREFIX$index.bin"))
                zip.write(item.content)
                zip.closeEntry()
            }
        }

        val result = archive.toByteArray()
        require(result.size <= MAX_ARCHIVE_BYTES) { "Backup archive is too large" }
        return result
    }

    /**
     * Returns null for malformed, unsupported, oversized, or checksum-invalid
     * archives. No caller-owned state is changed by this operation.
     */
    fun decode(archiveBytes: ByteArray): BackupSnapshot? {
        if (archiveBytes.isEmpty() || archiveBytes.size > MAX_ARCHIVE_BYTES) return null

        return try {
            val entries = LinkedHashMap<String, ByteArray>()
            var totalUncompressed = 0L
            ZipInputStream(ByteArrayInputStream(archiveBytes)).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    if (entry.isDirectory || entries.containsKey(entry.name)) return null
                    if (entry.name != MANIFEST &&
                        !entry.name.matches(Regex("""payload/[0-9]+\.bin"""))
                    ) return null

                    val limit = if (entry.name == MANIFEST) MAX_MANIFEST_BYTES else MAX_ITEM_BYTES
                    val bytes = readLimited(zip, limit) ?: return null
                    totalUncompressed += bytes.size
                    if (totalUncompressed > MAX_ARCHIVE_BYTES) return null
                    entries[entry.name] = bytes
                    zip.closeEntry()
                }
            }

            val manifestBytes = entries.remove(MANIFEST) ?: return null
            val manifest = Properties().apply {
                ByteArrayInputStream(manifestBytes).use { load(it) }
            }
            if (manifest.getProperty("schemaVersion") != SCHEMA_VERSION.toString()) return null
            val count = manifest.getProperty("itemCount")?.toIntOrNull() ?: return null
            if (count !in 0..MAX_ITEMS || entries.size != count) return null

            val items = ArrayList<BackupItem>(count)
            val seenIds = HashSet<String>()
            repeat(count) { index ->
                val id = manifest.getProperty("item.$index.id") ?: return null
                val mediaType = manifest.getProperty("item.$index.mediaType") ?: return null
                val expectedSize = manifest.getProperty("item.$index.size")?.toIntOrNull() ?: return null
                val expectedDigest = manifest.getProperty("item.$index.sha256") ?: return null
                if (!isValidId(id) || !isValidMediaType(mediaType) || !seenIds.add(id)) return null
                if (expectedSize !in 0..MAX_ITEM_BYTES) return null

                val payload = entries.remove("$PAYLOAD_PREFIX$index.bin") ?: return null
                if (payload.size != expectedSize || !sha256(payload).equals(expectedDigest, true)) {
                    return null
                }
                items += BackupItem(id, mediaType, payload)
            }
            if (entries.isNotEmpty()) return null
            BackupSnapshot(items)
        } catch (_: Exception) {
            null
        }
    }

    private fun validateItem(item: BackupItem) {
        require(isValidId(item.id)) { "Invalid backup item ID" }
        require(isValidMediaType(item.mediaType)) { "Invalid backup media type" }
        require(item.content.size <= MAX_ITEM_BYTES) { "Backup item is too large" }
    }

    private fun isValidId(id: String): Boolean =
        id.length in 1..80 && id.matches(Regex("[A-Za-z0-9._-]+")) &&
            id != "." && id != ".."

    private fun isValidMediaType(mediaType: String): Boolean =
        mediaType.length in 1..120 &&
            mediaType.matches(Regex("[A-Za-z0-9.+_-]+/[A-Za-z0-9.+_-]+"))

    private fun readLimited(input: ZipInputStream, limit: Int): ByteArray? {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > limit) return null
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }

    private const val MAX_MANIFEST_BYTES = 64 * 1024
}
