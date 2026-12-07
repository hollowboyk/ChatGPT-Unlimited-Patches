package app.template.patches.shared

/**
 * Stable identifiers for the V1 module catalogue.
 *
 * This catalogue is descriptive metadata only. A module becomes executable only
 * after a separately reviewed Morphe patch is implemented against verified
 * fingerprints from a supported ChatGPT APK.
 */
data class ModuleDescriptor(
    val id: String,
    val displayName: String,
    val localOnly: Boolean,
    val requiresVerifiedClientHooks: Boolean,
)

object ModuleCatalog {
    val all: List<ModuleDescriptor> = listOf(
        ModuleDescriptor("unlimited-research", "Unlimited Research", false, true),
        ModuleDescriptor("unlimited-images", "Unlimited Images", false, true),
        ModuleDescriptor("unlimited-voice", "Unlimited Voice", false, true),
        ModuleDescriptor("unlimited-code", "Unlimited Code", true, false),
        ModuleDescriptor("unlimited-files", "Unlimited Files", false, true),
        ModuleDescriptor("unlimited-memory", "Unlimited Memory", true, false),
        ModuleDescriptor("unlimited-agent", "Unlimited Agent", false, true),
        ModuleDescriptor("unlimited-gpts", "Unlimited GPTs", false, true),
        ModuleDescriptor("unlimited-model-switcher", "Unlimited Model Switcher", false, true),
        ModuleDescriptor("unlimited-prompt", "Unlimited Prompt", true, false),
        ModuleDescriptor("unlimited-translator", "Unlimited Translator", true, false),
        ModuleDescriptor("unlimited-pdf", "Unlimited PDF", true, false),
        ModuleDescriptor("unlimited-web", "Unlimited Web", false, true),
        ModuleDescriptor("unlimited-backup", "Unlimited Backup", true, false),
    )

    init {
        require(all.map { it.id }.toSet().size == all.size) {
            "Module IDs must be unique"
        }
        require(all.size == 14) { "The V1 catalogue must contain exactly 14 modules" }
    }

    fun find(id: String): ModuleDescriptor? = all.firstOrNull { it.id == id }
}
