package dev.hollowboyk.chatgptpatches.modules.agent

import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

data class AgentPlanSnapshot(val plan: AgentPlan)

object AgentPlanSnapshotCodec {
    private const val VERSION = "1"

    fun encode(snapshot: AgentPlanSnapshot): String {
        require(snapshot.plan.validate().isEmpty()) { snapshot.plan.validate().joinToString("; ") }
        val properties = Properties().apply {
            setProperty("schemaVersion", VERSION)
            setProperty("goal", snapshot.plan.goal)
            setProperty("steps.count", snapshot.plan.steps.size.toString())
            snapshot.plan.steps.forEachIndexed { index, step -> setProperty("steps.$index", step) }
        }
        return StringWriter().also { properties.store(it, "Agent plan snapshot") }.toString()
    }

    fun decode(encoded: String): AgentPlanSnapshot? = try {
        val properties = Properties().apply { load(StringReader(encoded)) }
        if (properties.getProperty("schemaVersion") != VERSION) return null
        val goal = properties.getProperty("goal") ?: return null
        val count = properties.getProperty("steps.count")?.toIntOrNull() ?: return null
        if (count !in 1..AgentPlan.MAX_STEPS) return null
        val steps = (0 until count).map { properties.getProperty("steps.$it") ?: return null }
        val plan = AgentPlan(goal, steps)
        if (plan.validate().isNotEmpty()) null else AgentPlanSnapshot(plan)
    } catch (_: Exception) {
        null
    }
}

interface AgentPlanSnapshotStore {
    fun read(): String?
    fun write(encodedSnapshot: String)
}

class AgentPlanPersistence(private val store: AgentPlanSnapshotStore) {
    fun save(plan: AgentPlan) {
        store.write(AgentPlanSnapshotCodec.encode(AgentPlanSnapshot(plan)))
    }

    fun restore(): AgentPlan? = store.read()?.let(AgentPlanSnapshotCodec::decode)?.plan
}
