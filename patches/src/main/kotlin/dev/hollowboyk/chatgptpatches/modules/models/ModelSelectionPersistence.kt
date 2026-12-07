package dev.hollowboyk.chatgptpatches.modules.models

import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

/** Stores a preference, not model entitlement or an unauthorized model identifier. */
data class ModelSelectionSnapshot(val selectedModelId: String)

object ModelSelectionSnapshotCodec {
    private const val VERSION = "1"
    private const val MAX_ID_CHARS = 256

    fun encode(snapshot: ModelSelectionSnapshot): String {
        require(snapshot.selectedModelId.isNotBlank() && snapshot.selectedModelId.length <= MAX_ID_CHARS) {
            "Selected model identifier is invalid"
        }
        val properties = Properties().apply {
            setProperty("schemaVersion", VERSION)
            setProperty("selectedModelId", snapshot.selectedModelId)
        }
        return StringWriter().also { properties.store(it, "Model selection preference") }.toString()
    }

    fun decode(encoded: String): ModelSelectionSnapshot? = try {
        val properties = Properties().apply { load(StringReader(encoded)) }
        if (properties.getProperty("schemaVersion") != VERSION) return null
        val id = properties.getProperty("selectedModelId") ?: return null
        if (id.isBlank() || id.length > MAX_ID_CHARS) return null
        ModelSelectionSnapshot(id)
    } catch (_: Exception) {
        null
    }
}

interface ModelSelectionSnapshotStore {
    fun read(): String?
    fun write(encodedSnapshot: String)
}

/** Restores a saved preference only when the current account-provided catalog still allows it. */
class ModelSelectionPersistence(private val store: ModelSelectionSnapshotStore) {
    fun save(selected: VisibleModel) {
        require(selected.enabled && selected.id.isNotBlank())
        store.write(ModelSelectionSnapshotCodec.encode(ModelSelectionSnapshot(selected.id)))
    }

    fun restore(catalog: VisibleModelCatalog): VisibleModel? {
        val snapshot = store.read()?.let(ModelSelectionSnapshotCodec::decode) ?: return null
        return catalog.select(snapshot.selectedModelId)
    }
}
