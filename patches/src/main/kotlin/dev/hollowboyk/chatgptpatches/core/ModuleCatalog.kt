package dev.hollowboyk.chatgptpatches.core

/**
 * Stable identifiers for the modules planned for ChatGPT Unlimited Patches.
 *
 * These entries are a roadmap/catalog only. They do not imply that a feature
 * has been implemented or that server-side account limits can be bypassed.
 */
enum class PatchModule(
    val id: String,
    val displayName: String,
    val summary: String,
    val implementationStatus: ImplementationStatus
) {
    RESEARCH("unlimited-research", "Unlimited Research", "Research workflow helpers using features and services available to the signed-in account.", ImplementationStatus.IN_DEVELOPMENT),
    IMAGES("unlimited-images", "Unlimited Images", "Image workflow helpers without bypassing account quotas or service restrictions.", ImplementationStatus.IN_DEVELOPMENT),
    VOICE("unlimited-voice", "Unlimited Voice", "Voice interaction helpers within supported app and account capabilities.", ImplementationStatus.IN_DEVELOPMENT),
    CODE("unlimited-code", "Unlimited Code", "Code-focused prompt and workflow utilities.", ImplementationStatus.IN_DEVELOPMENT),
    FILES("unlimited-files", "Unlimited Files", "File organization and workflow helpers that respect app permissions and limits.", ImplementationStatus.IN_DEVELOPMENT),
    MEMORY("unlimited-memory", "Unlimited Memory", "User-controlled memory organization and export helpers where supported.", ImplementationStatus.IN_DEVELOPMENT),
    AGENT("unlimited-agent", "Unlimited Agent", "Agent workflow helpers using capabilities authorized for the account.", ImplementationStatus.IN_DEVELOPMENT),
    GPTS("unlimited-gpts", "Unlimited GPTs", "GPT discovery and organization helpers for GPTs the account can access.", ImplementationStatus.IN_DEVELOPMENT),
    MODEL_SWITCHER("unlimited-model-switcher", "Unlimited Model Switcher", "A model selector for models exposed by the installed client and authorized account.", ImplementationStatus.IN_DEVELOPMENT),
    PROMPT("unlimited-prompt", "Unlimited Prompt", "Prompt templates, editing, and reusable prompt organization.", ImplementationStatus.IN_DEVELOPMENT),
    TRANSLATOR("unlimited-translator", "Unlimited Translator", "Translation workflow helpers.", ImplementationStatus.IN_DEVELOPMENT),
    PDF("unlimited-pdf", "Unlimited PDF", "PDF preparation and workflow helpers within supported file capabilities.", ImplementationStatus.IN_DEVELOPMENT),
    WEB("unlimited-web", "Unlimited Web", "Web research workflow helpers using supported browsing capabilities.", ImplementationStatus.IN_DEVELOPMENT),
    BACKUP("unlimited-backup", "Unlimited Backup", "User-initiated export and backup helpers with clear privacy controls.", ImplementationStatus.IN_DEVELOPMENT)
}

enum class ImplementationStatus { PLANNED, IN_DEVELOPMENT, IMPLEMENTED, VERIFIED }

/** Read-only catalog shared by module discovery and documentation tooling. */
object ModuleCatalog {
    val all: List<PatchModule> = PatchModule.values().toList()
    fun findById(id: String): PatchModule? = all.firstOrNull { it.id == id }
}