package dev.hollowboyk.chatgptpatches.modules.gpts

data class GptEntry(val id: String, val name: String, val description: String = "", val sourceUrl: String? = null)

class GptDirectory {
    private val entries = LinkedHashMap<String, GptEntry>()
    private val favorites = LinkedHashSet<String>()

    fun add(entry: GptEntry): Boolean {
        if (!valid(entry) || entries.containsKey(entry.id)) return false
        entries[entry.id] = entry
        return true
    }
    fun remove(id: String): Boolean {
        favorites.remove(id)
        return entries.remove(id) != null
    }
    fun favorite(id: String, enabled: Boolean): Boolean {
        if (!entries.containsKey(id)) return false
        if (enabled) favorites.add(id) else favorites.remove(id)
        return true
    }
    fun search(query: String): List<GptEntry> {
        val term = query.trim()
        return entries.values.filter { term.isEmpty() || it.name.contains(term, true) || it.description.contains(term, true) }
    }
    fun favorites(): List<GptEntry> = entries.values.filter { it.id in favorites }

    private fun valid(entry: GptEntry): Boolean =
        entry.id.matches(Regex("[A-Za-z0-9._-]{1,100}")) &&
            entry.name.isNotBlank() && entry.name.length <= 160 &&
            entry.description.length <= 2_000 &&
            (entry.sourceUrl == null || entry.sourceUrl.startsWith("https://"))
}
