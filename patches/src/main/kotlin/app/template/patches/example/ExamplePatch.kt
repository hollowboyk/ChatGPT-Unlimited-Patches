package app.template.patches.example

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CHATGPT

/**
 * Compatibility-only smoke test.
 *
 * Intentionally performs no bytecode/resource edits. A real ChatGPT patch must
 * replace this entry only after its fingerprint is verified against the exact APK.
 */
@Suppress("unused")
val chatGptCompatibilityCheck = patch(
    name = "ChatGPT compatibility check (no-op)",
    description = "Checks the target package/version metadata only; no app behavior is modified.",
    default = true
) {
    compatibleWith(COMPATIBILITY_CHATGPT)
}
