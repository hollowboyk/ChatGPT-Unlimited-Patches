package dev.hollowboyk.chatgptpatches.modules.agent

data class AgentPlan(val goal: String, val steps: List<String>) {
    fun validate(): List<String> = buildList {
        if (goal.isBlank() || goal.length > 2_000) add("Goal must contain 1 to 2000 characters")
        if (steps.isEmpty() || steps.size > MAX_STEPS) add("Plan must contain 1 to $MAX_STEPS steps")
        if (steps.any { it.isBlank() || it.length > 1_000 }) add("Each step must contain 1 to 1000 characters")
    }

    fun renderChecklist(): String {
        require(validate().isEmpty()) { validate().joinToString("; ") }
        return buildString {
            appendLine("Goal: ${goal.trim()}")
            steps.forEachIndexed { index, step -> appendLine("- [ ] ${index + 1}. ${step.trim()}") }
        }.trimEnd()
    }

    companion object { const val MAX_STEPS = 30 }
}
