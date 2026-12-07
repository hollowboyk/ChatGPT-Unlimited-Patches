package dev.hollowboyk.chatgptpatches.modules.agent

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentPlanTest {
    @Test fun rendersChecklistWithoutExecutingSteps() {
        val rendered = AgentPlan("Organize project", listOf("Review files", "Write summary")).renderChecklist()
        assertTrue(rendered.contains("- [ ] 1. Review files"))
        assertTrue(rendered.contains("- [ ] 2. Write summary"))
    }
    @Test fun rejectsEmptyOrExcessivePlans() {
        assertFalse(AgentPlan("Goal", emptyList()).validate().isEmpty())
        assertFalse(AgentPlan("Goal", List(31) { "Step $it" }).validate().isEmpty())
    }
}
