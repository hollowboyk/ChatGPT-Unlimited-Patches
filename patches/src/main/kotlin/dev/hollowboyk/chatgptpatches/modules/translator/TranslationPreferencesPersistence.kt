package dev.hollowboyk.chatgptpatches.modules.translator

import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

data class TranslationPreferencesSnapshot(val preferences: TranslationPreferences)

object TranslationPreferencesSnapshotCodec {
    private const val VERSION = "1"

    fun encode(snapshot: TranslationPreferencesSnapshot): String {
        val preferences = snapshot.preferences
        require(preferences.validate().isEmpty()) { preferences.validate().joinToString("; ") }
        val properties = Properties().apply {
            setProperty("schemaVersion", VERSION)
            setProperty("sourceLanguageTag", preferences.sourceLanguageTag)
            setProperty("targetLanguageTag", preferences.targetLanguageTag)
            setProperty("favorites.count", preferences.favoriteLanguageTags.size.toString())
            preferences.favoriteLanguageTags.forEachIndexed { index, tag ->
                setProperty("favorites.$index", tag)
            }
        }
        return StringWriter().also { properties.store(it, "Translation preferences") }.toString()
    }

    fun decode(encoded: String): TranslationPreferencesSnapshot? = try {
        val properties = Properties().apply { load(StringReader(encoded)) }
        if (properties.getProperty("schemaVersion") != VERSION) return null
        val source = properties.getProperty("sourceLanguageTag") ?: return null
        val target = properties.getProperty("targetLanguageTag") ?: return null
        val count = properties.getProperty("favorites.count")?.toIntOrNull() ?: return null
        if (count !in 0..TranslationPreferences.MAX_FAVORITES) return null
        val favorites = (0 until count).map { index ->
            properties.getProperty("favorites.$index") ?: return null
        }
        val preferences = TranslationPreferences(source, target, favorites)
        if (preferences.validate().isEmpty()) TranslationPreferencesSnapshot(preferences) else null
    } catch (_: Exception) {
        null
    }
}

interface TranslationPreferencesSnapshotStore {
    fun read(): String?
    fun write(encodedSnapshot: String)
}

class TranslationPreferencesPersistence(private val store: TranslationPreferencesSnapshotStore) {
    fun save(preferences: TranslationPreferences) {
        store.write(TranslationPreferencesSnapshotCodec.encode(TranslationPreferencesSnapshot(preferences)))
    }

    fun restore(): TranslationPreferences? =
        store.read()?.let(TranslationPreferencesSnapshotCodec::decode)?.preferences
}
