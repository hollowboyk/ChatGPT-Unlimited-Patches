package dev.hollowboyk.chatgptpatches.modules.web

import java.net.URI

data class WebSource(val title: String, val url: String)

object WebSourceValidator {
    fun validate(source: WebSource): Boolean {
        if (source.title.isBlank() || source.title.length > 200 || source.url.length > 2_048) return false
        return try {
            val uri = URI(source.url)
            (uri.scheme.equals("https", true) || uri.scheme.equals("http", true)) &&
                !uri.host.isNullOrBlank() && uri.userInfo == null
        } catch (_: Exception) {
            false
        }
    }
}

class WebSourceList {
    private val sources = LinkedHashMap<String, WebSource>()
    fun add(source: WebSource): Boolean {
        if (!WebSourceValidator.validate(source)) return false
        sources.putIfAbsent(source.url, source)
        return sources[source.url] == source
    }
    fun remove(url: String): Boolean = sources.remove(url) != null
    fun all(): List<WebSource> = sources.values.toList()
}
