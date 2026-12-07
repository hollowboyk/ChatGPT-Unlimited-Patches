package dev.hollowboyk.chatgptpatches.modules.translator

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationPreferencesTest {
    private class MemoryStore(var value: String? = null) : TranslationPreferencesSnapshotStore {
        override fun read(): String? = value
        override fun write(encodedSnapshot: String) { value = encodedSnapshot }
    }

    @Test fun acceptsAutoDetectAndValidTarget() {
        assertTrue(TranslationPreferences().validate().isEmpty())
        assertTrue(TranslationPreferences("pt-BR", "en", listOf("es", "ja")).validate().isEmpty())
    }

    @Test fun rejectsSameLanguagesInvalidTagsAndDuplicateFavorites() {
        assertFalse(TranslationPreferences("pt-BR", "PT-br").validate().isEmpty())
        assertFalse(TranslationPreferences("invalid_tag", "en").validate().isEmpty())
        assertFalse(TranslationPreferences("auto", "en", listOf("pt-BR", "pt-br")).validate().isEmpty())
    }

    @Test fun codecRoundTripsAndRejectsInvalidSnapshots() {
        val preferences = TranslationPreferences("pt-BR", "ja", listOf("en", "zh-Hans"))
        val encoded = TranslationPreferencesSnapshotCodec.encode(TranslationPreferencesSnapshot(preferences))
        assertEquals(preferences, TranslationPreferencesSnapshotCodec.decode(encoded)?.preferences)
        assertNull(TranslationPreferencesSnapshotCodec.decode("schemaVersion=2"))
        assertNull(TranslationPreferencesSnapshotCodec.decode("schemaVersion=1\nsourceLanguageTag=auto\ntargetLanguageTag=\nfavorites.count=0"))
        assertNull(TranslationPreferencesSnapshotCodec.decode("schemaVersion=1\nsourceLanguageTag=auto\ntargetLanguageTag=en\nfavorites.count=101"))
    }

    @Test fun persistenceRestoresPreferencesFromFile() {
        val directory = Files.createTempDirectory("translation-preferences").toFile()
        try {
            val file = File(directory, "preferences.properties")
            val preferences = TranslationPreferences("pt-BR", "en", listOf("es"))
            TranslationPreferencesPersistence(FileTranslationPreferencesSnapshotStore(file)).save(preferences)
            val restored = TranslationPreferencesPersistence(FileTranslationPreferencesSnapshotStore(file)).restore()
            assertEquals(preferences, restored)
            assertTrue(file.isFile)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun memoryStoreRoundTrips() {
        val store = MemoryStore()
        val preferences = TranslationPreferences("auto", "fr")
        TranslationPreferencesPersistence(store).save(preferences)
        assertEquals(preferences, TranslationPreferencesPersistence(store).restore())
    }
}
