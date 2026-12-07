package dev.hollowboyk.chatgptpatches.modules.models

data class VisibleModel(val id: String, val displayName: String, val enabled: Boolean = true)

/**
 * Selects only models explicitly supplied by the installed client/account.
 * It cannot discover or unlock hidden or unauthorized model identifiers.
 */
class VisibleModelCatalog(models: List<VisibleModel>) {
    private val available = models.filter { it.enabled && it.id.isNotBlank() && it.displayName.isNotBlank() }
        .distinctBy { it.id }

    fun options(): List<VisibleModel> = available.toList()
    fun select(id: String): VisibleModel? = available.firstOrNull { it.id == id }
}
