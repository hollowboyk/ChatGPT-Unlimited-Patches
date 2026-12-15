package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    // Exact ChatGPT Android target recorded in docs/CHATGPT_ANDROID_TARGET.md.
    // This is compatibility metadata only; it does not certify any patch fingerprint.
    val COMPATIBILITY_CHATGPT = Compatibility(
        name = "ChatGPT",
        packageName = "com.openai.chatgpt",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(
                version = "1.2026.335"
            )
        )
    )
}
