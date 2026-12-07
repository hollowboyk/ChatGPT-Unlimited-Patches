package dev.hollowboyk.chatgptpatches.modules.memory

import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

/** Versioned export format for notes explicitly created by the user. */
data class MemoryNoteSnapshot(val notes: List<MemoryNote>)

object MemoryNoteSnapshotCodec {
    private const val SCHEMA_VERSION = "1"
    private const val MAX_NOTES = 10_000

    fun encode(snapshot: MemoryNoteSnapshot): String {
        require(snapshot.notes.size <= MAX_NOTES) { "Too many memory notes" }
        val ids = HashSet<String>()
        snapshot.notes.forEach { note ->
            require(isValid(note) && ids.add(note.id)) { "Invalid or duplicate memory note" }
        }
        val properties = Properties().apply {
            setProperty("schemaVersion", SCHEMA_VERSION)
            setProperty("notes.count", snapshot.notes.size.toString())
            snapshot.notes.forEachIndexed { index, note ->
                val prefix = "notes.$index."
                setProperty(prefix + "id", note.id)
                setProperty(prefix + "title", note.title)
                setProperty(prefix + "content", note.content)
                val tags = note.tags.sorted()
                setProperty(prefix + "tags.count", tags.size.toString())
                tags.forEachIndexed { tagIndex, tag ->
                    setProperty(prefix + "tags.$tagIndex", tag)
                }
            }
        }
        return StringWriter().also { properties.store(it, "Memory notes snapshot") }.toString()
    }

    /** Rejects malformed, duplicate, oversized, or unsupported snapshots atomically. */
    fun decode(encoded: String): MemoryNoteSnapshot? = try {
        val properties = Properties().apply { load(StringReader(encoded)) }
        if (properties.getProperty("schemaVersion") != SCHEMA_VERSION) return null
        val count = properties.getProperty("notes.count")?.toIntOrNull() ?: return null
        if (count !in 0..MAX_NOTES) return null
        val notes = ArrayList<MemoryNote>(count)
        val ids = HashSet<String>()
        repeat(count) { index ->
            val prefix = "notes.$index."
            val id = properties.getProperty(prefix + "id") ?: return null
            val title = properties.getProperty(prefix + "title") ?: return null
            val content = properties.getProperty(prefix + "content") ?: return null
            val tagCount = properties.getProperty(prefix + "tags.count")?.toIntOrNull() ?: return null
            if (tagCount !in 0..20) return null
            val tags = LinkedHashSet<String>()
            repeat(tagCount) { tagIndex ->
                val tag = properties.getProperty(prefix + "tags.$tagIndex") ?: return null
                if (!tags.add(tag)) return null
            }
            val note = MemoryNote(id, title, content, tags)
            if (!isValid(note) || !ids.add(id)) return null
            notes += note
        }
        MemoryNoteSnapshot(notes)
    } catch (_: Exception) {
        null
    }

    private fun isValid(note: MemoryNote): Boolean =
        note.id.matches(Regex("[A-Za-z0-9._-]{1,80}")) &&
            note.title.isNotBlank() && note.title.length <= 160 &&
            note.content.isNotBlank() && note.content.length <= 10_000 &&
            note.tags.size <= 20 && note.tags.all { it.isNotBlank() && it.length <= 40 }
}
