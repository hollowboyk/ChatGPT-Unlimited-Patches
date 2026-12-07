package dev.hollowboyk.chatgptpatches.modules.memory

data class MemoryNote(val id: String, val title: String, val content: String, val tags: Set<String> = emptySet())

/** In-memory organizer for notes explicitly created by the user. */
class MemoryNoteCollection {
    private val notes = LinkedHashMap<String, MemoryNote>()

    fun add(note: MemoryNote): Boolean {
        if (!isValid(note) || notes.containsKey(note.id)) return false
        notes[note.id] = note.copy(tags = note.tags.toSet())
        return true
    }

    fun update(note: MemoryNote): Boolean {
        if (!isValid(note) || !notes.containsKey(note.id)) return false
        notes[note.id] = note.copy(tags = note.tags.toSet())
        return true
    }

    fun delete(id: String): Boolean = notes.remove(id) != null
    fun find(id: String): MemoryNote? = notes[id]?.copy(tags = notes[id]!!.tags.toSet())
    fun search(query: String): List<MemoryNote> {
        val term = query.trim()
        if (term.isEmpty()) return all()
        return notes.values.filter {
            it.title.contains(term, true) || it.content.contains(term, true) || it.tags.any { tag -> tag.contains(term, true) }
        }.map { it.copy(tags = it.tags.toSet()) }
    }
    fun all(): List<MemoryNote> = notes.values.map { it.copy(tags = it.tags.toSet()) }

    /** Replaces all notes only when the complete incoming collection is valid. */
    fun replaceWith(replacement: List<MemoryNote>): Boolean {
        val candidate = LinkedHashMap<String, MemoryNote>()
        replacement.forEach { note ->
            if (!isValid(note) || candidate.containsKey(note.id)) return false
            candidate[note.id] = note.copy(tags = note.tags.toSet())
        }
        notes.clear()
        notes.putAll(candidate)
        return true
    }

    private fun isValid(note: MemoryNote): Boolean =
        note.id.matches(Regex("[A-Za-z0-9._-]{1,80}")) &&
            note.title.isNotBlank() && note.title.length <= 160 &&
            note.content.isNotBlank() && note.content.length <= 10_000 &&
            note.tags.size <= 20 && note.tags.all { it.isNotBlank() && it.length <= 40 }
}
