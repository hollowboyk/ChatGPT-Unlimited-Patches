package dev.hollowboyk.chatgptpatches.modules.research

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResearchBriefTest {
    @Test fun rendersQuestionContextObjectivesAndSourcePreferences() {
        val brief = ResearchBrief("Compare solar options", "For a small home", listOf("Cost", "Maintenance"), listOf("Government data"))
        val prompt = brief.toPrompt()
        assertTrue(prompt.contains("Compare solar options"))
        assertTrue(prompt.contains("- Cost"))
        assertTrue(prompt.contains("- Government data"))
        assertTrue(prompt.contains("Distinguish verified facts"))
    }

    @Test fun rejectsBlankQuestionAndOversizedFields() {
        assertEquals(false, ResearchBrief(" ").validate().isEmpty())
        assertEquals(false, ResearchBrief("Q".repeat(ResearchBrief.MAX_FIELD_CHARS + 1)).validate().isEmpty())
    }

    @Test fun emptyOptionalFieldsAreAllowed() {
        assertTrue(ResearchBrief("A clear question").validate().isEmpty())
    }
}
