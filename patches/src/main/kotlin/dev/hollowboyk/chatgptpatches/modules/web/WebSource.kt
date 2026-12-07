package dev.hollowboyk.chatgptpatches.modules.web

import java.net.URI
import java.util.Locale

data class WebSource(
    val title: String,
    val url: String,
    val description: String = "",
    val tags: List<String> = emptyList()
)

object WebSourceValidator {
    fun validate(source: WebSource): Boolean {
        if (source.title.isBlank() || source.title.length > MAX_TITLE_CHARS ||
            source.description.length > MAX_DESCRIPTION_CHARS ||
            source.url.isBlank() || source.url.length > MAX_URL_CHARS ||
            source.url.any { it.isWhitespace() || it.isISOControl() } ||
            source.tags.size > MAX_TAGS ||
            source.tags.any { it.isBlank() || it.length > MAX_TAG_CHARS }) return false
        return try {
            val uri = URI(source.url)
            val scheme = uri.scheme?.lowercase(Locale.ROOT)
            (scheme == "https" || scheme == "http") &&
                !uri.host.isNullOrBlank() && uri.userInfo == null &&
                uri.port in -1..65535 && uri.rawAuthority != null
        } catch (_: Exception) { false }
    }

    fun canonicalKey(source: WebSource): String? {
        if (!validate(source)) return null
        return try {
            val uri = URI(source.url).normalize()
            val scheme = uri.scheme.lowercase(Locale.ROOT)
            val host = uri.host.lowercase(Locale.ROOT)
            val port = when {
                scheme == "https" && uri.port == 443 -> -1
                scheme == "http" && uri.port == 80 -> -1
                else -> uri.port
            }
            URI(scheme, null, host, port, uri.path.ifEmpty { "/" }, uri.query, null).toASCIIString()
        } catch (_: Exception) { null }
    }

    const val MAX_TITLE_CHARS = 200
    const val MAX_DESCRIPTION_CHARS = 2_000
    const val MAX_URL_CHARS = 2_048
    const val MAX_TAGS = 20
    const val MAX_TAG_CHARS = 40
}

class WebSourceList {
    private val sources = LinkedHashMap<String, WebSource>()

    fun add(source: WebSource): Boolean {
        val key = WebSourceValidator.canonicalKey(source) ?: return false
        if (key in sources || sources.size >= MAX_SOURCES) return false
        sources[key] = source.copy(tags = source.tags.distinct())
        return true
    }

    fun remove(url: String): Boolean {
        val key = WebSourceValidator.canonicalKey(WebSource("remove", url)) ?: return false
        return sources.remove(key) != null
    }

    fun update(url: String, replacement: WebSource): Boolean {
        val oldKey = WebSourceValidator.canonicalKey(WebSource("remove", url)) ?: return false
        val newKey = WebSourceValidator.canonicalKey(replacement) ?: return false
        if (oldKey !in sources || (newKey != oldKey && newKey in sources)) return false
        sources.remove(oldKey)
        sources[newKey] = replacement.copy(tags = replacement.tags.distinct())
        return true
    }

    fun find(query: String): List<WebSource> {
        val needle = query.trim()
        if (needle.isEmpty()) return all()
        return sources.values.filter { source ->
            source.title.contains(needle, ignoreCase = true) ||
                source.url.contains(needle, ignoreCase = true) ||
                source.description.contains(needle, ignoreCase = true) ||
                source.tags.any { it.contains(needle, ignoreCase = true) }
        }
    }

    fun all(): List<WebSource> = sources.values.toList()

    fun replaceWith(replacement: List<WebSource>): Boolean {
        if (replacement.size > MAX_SOURCES) return false
        val candidate = LinkedHashMap<String, WebSource>()
        replacement.forEach { source ->
            val key = WebSourceValidator.canonicalKey(source) ?: return false
            if (key in candidate) return false
            candidate[key] = source.copy(tags = source.tags.distinct())
        }
        sources.clear()
        sources.putAll(candidate)
        return true
    }

    private companion object { const val MAX_SOURCES = 300 }
}
