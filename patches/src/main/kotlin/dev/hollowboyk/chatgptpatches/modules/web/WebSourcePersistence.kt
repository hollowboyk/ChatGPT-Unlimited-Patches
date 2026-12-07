package dev.hollowboyk.chatgptpatches.modules.web

import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

data class WebSourceSnapshot(val sources: List<WebSource>)

object WebSourceSnapshotCodec {
    private const val VERSION = "1"
    private const val MAX_SOURCES = 300

    fun encode(snapshot: WebSourceSnapshot): String {
        require(snapshot.sources.size <= MAX_SOURCES) { "Too many web sources" }
        val catalog = WebSourceList()
        require(catalog.replaceWith(snapshot.sources)) { "Web source snapshot contains invalid or duplicate entries" }
        val properties = Properties().apply {
            setProperty("schemaVersion", VERSION)
            setProperty("sources.count", snapshot.sources.size.toString())
            snapshot.sources.forEachIndexed { index, source ->
                val prefix = "sources.$index."
                setProperty(prefix + "title", source.title)
                setProperty(prefix + "url", source.url)
                setProperty(prefix + "description", source.description)
                setProperty(prefix + "tags.count", source.tags.size.toString())
                source.tags.distinct().forEachIndexed { tagIndex, tag ->
                    setProperty(prefix + "tags.$tagIndex", tag)
                }
            }
        }
        return StringWriter().also { properties.store(it, "Web source catalog snapshot") }.toString()
    }

    fun decode(encoded: String): WebSourceSnapshot? = try {
        val properties = Properties().apply { load(StringReader(encoded)) }
        if (properties.getProperty("schemaVersion") != VERSION) return null
        val count = properties.getProperty("sources.count")?.toIntOrNull() ?: return null
        if (count !in 0..MAX_SOURCES) return null
        val sources = (0 until count).map { index ->
            val prefix = "sources.$index."
            val title = properties.getProperty(prefix + "title") ?: return null
            val url = properties.getProperty(prefix + "url") ?: return null
            val description = properties.getProperty(prefix + "description") ?: ""
            val tagCount = properties.getProperty(prefix + "tags.count")?.toIntOrNull() ?: return null
            if (tagCount !in 0..WebSourceValidator.MAX_TAGS) return null
            val tags = (0 until tagCount).map { tagIndex ->
                properties.getProperty(prefix + "tags.$tagIndex") ?: return null
            }
            WebSource(title, url, description, tags)
        }
        val catalog = WebSourceList()
        if (catalog.replaceWith(sources)) WebSourceSnapshot(catalog.all()) else null
    } catch (_: Exception) { null }
}

interface WebSourceSnapshotStore {
    fun read(): String?
    fun write(encodedSnapshot: String)
}

class WebSourcePersistence(private val store: WebSourceSnapshotStore) {
    fun save(catalog: WebSourceList) {
        store.write(WebSourceSnapshotCodec.encode(WebSourceSnapshot(catalog.all())))
    }

    fun restore(): WebSourceList? {
        val snapshot = store.read()?.let(WebSourceSnapshotCodec::decode) ?: return null
        return WebSourceList().takeIf { it.replaceWith(snapshot.sources) }
    }
}
