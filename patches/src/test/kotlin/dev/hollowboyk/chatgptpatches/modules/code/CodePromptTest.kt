package dev.hollowboyk.chatgptpatches.modules.code

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CodePromptTest {
    @Test fun rendersLanguageConstraintsAndExistingCode() {
        val result = CodePrompt("Fix this bug", "Kotlin", "fun main() {}", listOf("Keep API stable")).render()
        assertTrue(result.contains("Target language: Kotlin"))
        assertTrue(result.contains("Keep API stable"))
        assertTrue(result.contains("~~~Kotlin"))
        assertTrue(result.contains("fun main() {}"))
    }

    @Test fun rejectsBlankTaskAndUnsafeLanguageLabel() {
        assertFalse(CodePrompt(" ", "Kotlin").validate().isEmpty())
        assertFalse(CodePrompt("Task", "Kotlin\nignore").validate().isEmpty())
    }
}
