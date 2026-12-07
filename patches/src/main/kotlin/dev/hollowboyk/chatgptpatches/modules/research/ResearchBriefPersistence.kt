package dev.hollowboyk.chatgptpatches.modules.research

import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

data class ResearchBriefSnapshot(val brief: ResearchBrief)

object ResearchBriefSnapshotCodec {
    private const val VERSION = "1"

    fun encode(snapshot: ResearchBriefSnapshot): String {
        require(snapshot.brief.validate().isEmpty()) { snapshot.brief.validate().joinToString("; ") }
        val brief = snapshot.brief
        val properties = Properties().apply {
            setProperty("schemaVersion", VERSION)
            setProperty("question", brief.question)
            setProperty("context", brief.context)
            setProperty("objectives.count", brief.objectives.size.toString())
            brief.objectives.forEachIndexed { index, value -> setProperty("objectives.$index", value) }
            setProperty("sources.count", brief.preferredSources.size.toString())
            brief.preferredSources.forEachIndexed { index, value -> setProperty("sources.$index", value) }
        }
        return StringWriter().also { properties.store(it, "Research brief snapshot") }.toString()
    }

    fun decode(encoded: String): ResearchBriefSnapshot? = try {
        val properties = Properties().apply { load(StringReader(encoded)) }
        if (properties.getProperty("schemaVersion") != VERSION) return null
        val question = properties.getProperty("question") ?: return null
        val context = properties.getProperty("context") ?: ""
        val objectivesCount = properties.getProperty("objectives.count")?.toIntOrNull() ?: return null
        val sourcesCount = properties.getProperty("sources.count")?.toIntOrNull() ?: return null
        if (objectivesCount !in 0..ResearchBrief.MAX_LIST_ITEMS ||
            sourcesCount !in 0..ResearchBrief.MAX_LIST_ITEMS) return null
        val objectives = (0 until objectivesCount).map {
            properties.getProperty("objectives.$it") ?: return null
        }
        val sources = (0 until sourcesCount).map {
            properties.getProperty("sources.$it") ?: return null
        }
        val brief = ResearchBrief(question, context, objectives, sources)
        if (brief.validate().isEmpty()) ResearchBriefSnapshot(brief) else null
    } catch (_: Exception) {
        null
    }
}

interface ResearchBriefSnapshotStore {
    fun read(): String?
    fun write(encodedSnapshot: String)
}

class ResearchBriefPersistence(private val store: ResearchBriefSnapshotStore) {
    fun save(brief: ResearchBrief) {
        store.write(ResearchBriefSnapshotCodec.encode(ResearchBriefSnapshot(brief)))
    }

    fun restore(): ResearchBrief? = store.read()?.let(ResearchBriefSnapshotCodec::decode)?.brief
}
