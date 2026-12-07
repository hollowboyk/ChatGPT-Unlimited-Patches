package dev.hollowboyk.chatgptpatches.modules.research

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResearchBriefPersistenceTest {
    private class MemoryStore(var value: String? = null) : ResearchBriefSnapshotStore {
        override fun read(): String? = value
        override fun write(encodedSnapshot: String) { value = encodedSnapshot }
    }

    @Test fun codecRoundTripsUnicodeAndAllFields() {
        val brief = ResearchBrief("Pesquisar energia solar ☀️", "Casa pequena", listOf("Custo", "Manutenção"), listOf("Fontes oficiais"))
        val decoded = ResearchBriefSnapshotCodec.decode(
            ResearchBriefSnapshotCodec.encode(ResearchBriefSnapshot(brief))
        )
        assertEquals(brief, decoded?.brief)
    }

    @Test fun rejectsUnsupportedVersionAndInvalidFields() {
        assertNull(ResearchBriefSnapshotCodec.decode("schemaVersion=2\nquestion=Q\nobjectives.count=0\nsources.count=0"))
        assertNull(ResearchBriefSnapshotCodec.decode("schemaVersion=1\nquestion=\nobjectives.count=0\nsources.count=0"))
        assertNull(ResearchBriefSnapshotCodec.decode("schemaVersion=1\nquestion=Q\nobjectives.count=21\nsources.count=0"))
    }

    @Test fun persistenceRestoresAndFileStoreSurvivesNewInstance() {
        val directory = Files.createTempDirectory("research-brief").toFile()
        try {
            val file = File(directory, "brief.properties")
            val brief = ResearchBrief("Comparar opções", objectives = listOf("Preço"))
            ResearchBriefPersistence(FileResearchBriefSnapshotStore(file)).save(brief)
            assertEquals(brief, ResearchBriefPersistence(FileResearchBriefSnapshotStore(file)).restore())
            assertTrue(file.isFile)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun memoryStoreRoundTripsThroughPersistenceCoordinator() {
        val store = MemoryStore()
        val persistence = ResearchBriefPersistence(store)
        val brief = ResearchBrief("Pergunta de pesquisa")
        persistence.save(brief)
        assertEquals(brief, persistence.restore())
    }
}
