package dev.hollowboyk.chatgptpatches.modules.files

import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

data class ImportedFileSnapshot(val files: List<ImportedFile>)

object ImportedFileSnapshotCodec {
    private const val VERSION = "1"
    private const val MAX_ENTRIES = 500

    fun encode(snapshot: ImportedFileSnapshot): String {
        require(snapshot.files.size <= MAX_ENTRIES) { "Too many imported files" }
        val catalog = ImportedFileCatalog()
        require(catalog.replaceWith(snapshot.files)) { "Imported-file snapshot is invalid or contains duplicate IDs" }
        val properties = Properties().apply {
            setProperty("schemaVersion", VERSION)
            setProperty("files.count", snapshot.files.size.toString())
            snapshot.files.forEachIndexed { index, file ->
                val prefix = "files.$index."
                setProperty(prefix + "id", file.id)
                setProperty(prefix + "displayName", file.displayName)
                setProperty(prefix + "mediaType", file.mediaType ?: "")
                setProperty(prefix + "sizeBytes", file.sizeBytes?.toString() ?: "")
                setProperty(prefix + "addedAtEpochMillis", file.addedAtEpochMillis.toString())
                setProperty(prefix + "note", file.note)
                setProperty(prefix + "tags.count", file.tags.distinct().size.toString())
                file.tags.distinct().forEachIndexed { tagIndex, tag ->
                    setProperty(prefix + "tags.$tagIndex", tag)
                }
            }
        }
        return StringWriter().also { properties.store(it, "Imported file metadata snapshot") }.toString()
    }

    fun decode(encoded: String): ImportedFileSnapshot? = try {
        val properties = Properties().apply { load(StringReader(encoded)) }
        if (properties.getProperty("schemaVersion") != VERSION) return null
        val count = properties.getProperty("files.count")?.toIntOrNull() ?: return null
        if (count !in 0..MAX_ENTRIES) return null
        val files = (0 until count).map { index ->
            val prefix = "files.$index."
            val id = properties.getProperty(prefix + "id") ?: return null
            val name = properties.getProperty(prefix + "displayName") ?: return null
            val mediaType = properties.getProperty(prefix + "mediaType")?.ifEmpty { null }
            val sizeText = properties.getProperty(prefix + "sizeBytes") ?: return null
            val size = if (sizeText.isEmpty()) null else sizeText.toLongOrNull() ?: return null
            val added = properties.getProperty(prefix + "addedAtEpochMillis")?.toLongOrNull() ?: return null
            val note = properties.getProperty(prefix + "note") ?: ""
            val tagCount = properties.getProperty(prefix + "tags.count")?.toIntOrNull() ?: return null
            if (tagCount !in 0..ImportedFileValidator.MAX_TAGS) return null
            val tags = (0 until tagCount).map { tagIndex ->
                properties.getProperty(prefix + "tags.$tagIndex") ?: return null
            }
            ImportedFile(id, name, mediaType, size, added, tags, note)
        }
        val catalog = ImportedFileCatalog()
        if (catalog.replaceWith(files)) ImportedFileSnapshot(catalog.all()) else null
    } catch (_: Exception) { null }
}

interface ImportedFileSnapshotStore {
    fun read(): String?
    fun write(encodedSnapshot: String)
}

class ImportedFilePersistence(private val store: ImportedFileSnapshotStore) {
    fun save(catalog: ImportedFileCatalog) {
        store.write(ImportedFileSnapshotCodec.encode(ImportedFileSnapshot(catalog.all())))
    }

    fun restore(): ImportedFileCatalog? {
        val snapshot = store.read()?.let(ImportedFileSnapshotCodec::decode) ?: return null
        return ImportedFileCatalog().takeIf { it.replaceWith(snapshot.files) }
    }
}
