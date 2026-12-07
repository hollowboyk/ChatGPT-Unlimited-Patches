package dev.hollowboyk.chatgptpatches.modules.images

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImagePromptSpecTest {
    @Test fun rendersStructuredImagePrompt() {
        val prompt = ImagePromptSpec("A mountain cabin", "snowfall", "photorealistic", "16:9", listOf("text")).render()
        assertTrue(prompt.contains("A mountain cabin"))
        assertTrue(prompt.contains("aspect ratio: 16:9"))
        assertTrue(prompt.contains("avoid: text"))
    }
    @Test fun rejectsBlankSubjectAndUnsupportedRatio() {
        assertFalse(ImagePromptSpec(" ", aspectRatio = "5:7").validate().isEmpty())
    }
}
