package dev.hollowboyk.chatgptpatches.modules.gpts

import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

data class GptDirectorySnapshot(val entries: List<GptEntry>, val favoriteIds: Set<String>)

object GptDirectorySnapshotCodec {
    private const val VERSION = "1"

    fun encode(snapshot: GptDirectorySnapshot): String {
        require(isValid(snapshot)) { "Invalid GPT directory snapshot" }
        val properties = Properties().apply {
            setProperty("schemaVersion", VERSION)
            setProperty("entries.count", snapshot.entries.size.toString())
            snapshot.entries.forEachIndexed { index, entry ->
                setProperty("entries.$index.id", entry.id)
                setProperty("entries.$index.name", entry.name)
                setProperty("entries.$index.description", entry.description)
                entry.sourceUrl?.let { setProperty("entries.$index.sourceUrl", it) }
            }
            setProperty("favorites.count", snapshot.favoriteIds.size.toString())
            snapshot.favoriteIds.sorted().forEachIndexed { index, id ->
                setProperty("favorites.$index", id)
            }
        }
        return StringWriter().also { properties.store(it, "GPT directory snapshot") }.toString()
    }

    fun decode(encoded: String): GptDirectorySnapshot? = try {
        val properties = Properties().apply { load(StringReader(encoded)) }
        if (properties.getProperty("schemaVersion") != VERSION) return null
        val count = properties.getProperty("entries.count")?.toIntOrNull() ?: return null
        if (count !in 0..GptDirectory.MAX_ENTRIES) return null
        val entries = (0 until count).map { index ->
            val prefix = "entries.$index."
            GptEntry(
                id = properties.getProperty(prefix + "id") ?: return null,
                name = properties.getProperty(prefix + "name") ?: return null,
                description = properties.getProperty(prefix + "description") ?: "",
                sourceUrl = properties.getProperty(prefix + "sourceUrl")
            )
        }
        val favoriteCount = properties.getProperty("favorites.count")?.toIntOrNull() ?: return null
        if (favoriteCount !in 0..count) return null
        val favorites = (0 until favoriteCount).map {
            properties.getProperty("favorites.$it") ?: return null
        }.toSet()
        if (favorites.size != favoriteCount) return null
        val snapshot = GptDirectorySnapshot(entries, favorites)
        if (isValid(snapshot)) snapshot else null
    } catch (_: Exception) {
        null
    }

    private fun isValid(snapshot: GptDirectorySnapshot): Boolean {
        if (snapshot.entries.size > GptDirectory.MAX_ENTRIES) return false
        val directory = GptDirectory()
        if (snapshot.entries.any { !directory.add(it) }) return false
        val ids = snapshot.entries.map(GptEntry::id).toSet()
        return snapshot.favoriteIds.all { it in ids }
    }
}

interface GptDirectorySnapshotStore {
    fun read(): String?
    fun write(encodedSnapshot: String)
}

class GptDirectoryPersistence(private val store: GptDirectorySnapshotStore) {
    fun save(directory: GptDirectory) {
        store.write(GptDirectorySnapshotCodec.encode(directory.snapshot()))
    }

    fun restore(directory: GptDirectory): Boolean {
        val decoded = store.read()?.let(GptDirectorySnapshotCodec::decode) ?: return false
        return directory.restoreSnapshot(decoded)
    }
}
