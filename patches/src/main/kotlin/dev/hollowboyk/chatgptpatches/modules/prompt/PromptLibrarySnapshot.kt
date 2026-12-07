package dev.hollowboyk.chatgptpatches.modules.prompt

import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

/**
 * Serializable state for custom prompts and favorites.
 *
 * Built-in templates are intentionally not copied into the snapshot: they are
 * supplied by the current app version and can evolve independently.
 */
data class PromptLibrarySnapshot(
    val customTemplates: List<PromptTemplate>,
    val favoriteIds: Set<String>
)

/**
 * Versioned, dependency-free text codec for prompt-library snapshots.
 *
 * The codec does not choose a file path or perform disk I/O. A later adapter
 * can store the returned text in app-private storage after the supported
 * Morphe runtime storage API has been verified.
 */
object PromptLibrarySnapshotCodec {
    private const val SCHEMA_VERSION = "1"
    private const val MAX_ENTRIES = 10_000

    fun encode(snapshot: PromptLibrarySnapshot): String {
        require(snapshot.customTemplates.size <= MAX_ENTRIES) {
            "Too many custom templates"
        }
        require(snapshot.favoriteIds.size <= MAX_ENTRIES) {
            "Too many favorites"
        }

        val properties = Properties().apply {
            setProperty("schemaVersion", SCHEMA_VERSION)
            setProperty("custom.count", snapshot.customTemplates.size.toString())
            snapshot.customTemplates.forEachIndexed { index, template ->
                val prefix = "custom.$index."
                setProperty(prefix + "id", template.id)
                setProperty(prefix + "title", template.title)
                setProperty(prefix + "category", template.category.name)
                setProperty(prefix + "description", template.description)
                setProperty(prefix + "content", template.content)
            }
            val favorites = snapshot.favoriteIds.toList().sorted()
            setProperty("favorites.count", favorites.size.toString())
            favorites.forEachIndexed { index, id ->
                setProperty("favorites.$index", id)
            }
        }

        return StringWriter().also { properties.store(it, "Prompt library snapshot") }.toString()
    }

    /**
     * Returns null for unsupported versions or malformed/incomplete data.
     * Invalid data is never partially accepted.
     */
    fun decode(encoded: String): PromptLibrarySnapshot? {
        return try {
            val properties = Properties().apply { load(StringReader(encoded)) }
            if (properties.getProperty("schemaVersion") != SCHEMA_VERSION) return null

            val customCount = properties.getProperty("custom.count")?.toIntOrNull()
                ?: return null
            val favoriteCount = properties.getProperty("favorites.count")?.toIntOrNull()
                ?: return null
            if (customCount !in 0..MAX_ENTRIES || favoriteCount !in 0..MAX_ENTRIES) return null

            val custom = ArrayList<PromptTemplate>(customCount)
            val customIds = HashSet<String>()
            repeat(customCount) { index ->
                val prefix = "custom.$index."
                val id = properties.getProperty(prefix + "id") ?: return null
                val title = properties.getProperty(prefix + "title") ?: return null
                val categoryName = properties.getProperty(prefix + "category") ?: return null
                val category = PromptCategory.values().firstOrNull { it.name == categoryName }
                    ?: return null
                val description = properties.getProperty(prefix + "description") ?: return null
                val content = properties.getProperty(prefix + "content") ?: return null

                if (!id.startsWith("custom-") || id.length <= "custom-".length) return null
                if (title.isBlank() || content.isBlank() || !customIds.add(id)) return null
                custom += PromptTemplate(id, title, category, description, content)
            }

            val favorites = LinkedHashSet<String>()
            repeat(favoriteCount) { index ->
                val id = properties.getProperty("favorites.$index") ?: return null
                if (id.isBlank() || !favorites.add(id)) return null
            }

            PromptLibrarySnapshot(custom, favorites)
        } catch (_: Exception) {
            null
        }
    }
}
