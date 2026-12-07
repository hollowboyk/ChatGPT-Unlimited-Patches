package dev.hollowboyk.chatgptpatches.modules.translator

/** Local translation UI preferences; these do not select or configure a provider. */
data class TranslationPreferences(
    val sourceLanguageTag: String = AUTO_DETECT,
    val targetLanguageTag: String = "en",
    val favoriteLanguageTags: List<String> = emptyList()
) {
    fun validate(): List<String> = buildList {
        if (sourceLanguageTag != AUTO_DETECT && !LanguageTags.isValid(sourceLanguageTag)) {
            add("Source language tag is invalid")
        }
        if (!LanguageTags.isValid(targetLanguageTag)) add("Target language tag is invalid")
        if (sourceLanguageTag != AUTO_DETECT &&
            sourceLanguageTag.equals(targetLanguageTag, ignoreCase = true)) {
            add("Source and target languages must differ")
        }
        if (favoriteLanguageTags.size > MAX_FAVORITES) add("Too many favorite languages")
        if (favoriteLanguageTags.any { !LanguageTags.isValid(it) }) {
            add("Favorite language tags must be valid")
        }
        if (favoriteLanguageTags.distinctBy { it.lowercase() }.size != favoriteLanguageTags.size) {
            add("Favorite language tags must be unique")
        }
    }

    companion object {
        const val AUTO_DETECT = "auto"
        const val MAX_FAVORITES = 100
    }
}
