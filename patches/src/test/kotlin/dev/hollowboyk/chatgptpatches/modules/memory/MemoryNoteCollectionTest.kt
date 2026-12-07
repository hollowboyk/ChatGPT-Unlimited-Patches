package dev.hollowboyk.chatgptpatches.modules.memory

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryNoteCollectionTest {
    @Test fun supportsAddSearchUpdateAndDelete() {
        val notes = MemoryNoteCollection()
        assertTrue(notes.add(MemoryNote("n1", "Projeto", "Planejar etapas", setOf("trabalho"))))
        assertEquals(1, notes.search("trabalho").size)
        assertTrue(notes.update(MemoryNote("n1", "Projeto", "Etapas concluídas")))
        assertEquals("Etapas concluídas", notes.find("n1")?.content)
        assertTrue(notes.delete("n1"))
        assertTrue(notes.all().isEmpty())
    }
    @Test fun rejectsDuplicateAndInvalidNotes() {
        val notes = MemoryNoteCollection()
        assertTrue(notes.add(MemoryNote("n1", "Título", "Conteúdo")))
        assertFalse(notes.add(MemoryNote("n1", "Outro", "Texto")))
        assertFalse(notes.add(MemoryNote("../bad", "Título", "Conteúdo")))
    }
}
