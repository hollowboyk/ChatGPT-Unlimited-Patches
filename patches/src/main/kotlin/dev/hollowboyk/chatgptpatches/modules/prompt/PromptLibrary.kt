package dev.hollowboyk.chatgptpatches.modules.prompt

/**
 * In-memory manager for built-in and user-created prompt templates.
 *
 * This class deliberately has no Android or ChatGPT dependencies. A future
 * storage adapter can persist its state after the app integration is verified.
 */
class PromptLibrary(
    builtInTemplates: List<PromptTemplate> = PromptCatalog.all
) {
    private val builtIns = builtInTemplates.associateBy { it.id }
    private val customTemplates = LinkedHashMap<String, PromptTemplate>()
    private val favoriteIds = LinkedHashSet<String>()

    /** Returns built-in and custom templates, preserving insertion order. */
    fun all(): List<PromptTemplate> =
        builtIns.values.toList() + customTemplates.values.toList()

    fun findById(id: String): PromptTemplate? =
        customTemplates[id] ?: builtIns[id]

    fun search(query: String): List<PromptTemplate> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return all()

        val matchingBuiltIns = PromptCatalog.search(normalized)
            .filter { builtIns.containsKey(it.id) }
        val matchingCustom = customTemplates.values.filter { template ->
            template.title.contains(normalized, ignoreCase = true) ||
                template.description.contains(normalized, ignoreCase = true) ||
                template.category.label.contains(normalized, ignoreCase = true) ||
                template.content.contains(normalized, ignoreCase = true)
        }
        return matchingBuiltIns + matchingCustom
    }

    /**
     * Adds a custom template. Returns false for invalid or duplicate IDs.
     * Custom IDs are namespaced with "custom-" to avoid built-in collisions.
     */
    fun addCustom(template: PromptTemplate): Boolean {
        val id = template.id.trim()
        if (!id.startsWith("custom-") || id.length <= "custom-".length) return false
        if (template.title.isBlank() || template.content.isBlank()) return false
        if (builtIns.containsKey(id) || customTemplates.containsKey(id)) return false

        customTemplates[id] = template.copy(id = id)
        return true
    }

    /** Updates an existing custom template without changing its stable ID. */
    fun updateCustom(id: String, replacement: PromptTemplate): Boolean {
        if (!customTemplates.containsKey(id)) return false
        if (replacement.title.isBlank() || replacement.content.isBlank()) return false

        customTemplates[id] = replacement.copy(id = id)
        return true
    }

    /** Built-in templates cannot be deleted from the library. */
    fun deleteCustom(id: String): Boolean {
        val removed = customTemplates.remove(id) != null
        if (removed) favoriteIds.remove(id)
        return removed
    }

    fun setFavorite(id: String, favorite: Boolean): Boolean {
        if (findById(id) == null) return false
        if (favorite) favoriteIds.add(id) else favoriteIds.remove(id)
        return true
    }

    fun isFavorite(id: String): Boolean = favoriteIds.contains(id)

    fun favorites(): List<PromptTemplate> =
        all().filter { favoriteIds.contains(it.id) }
}
