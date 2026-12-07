package dev.hollowboyk.chatgptpatches.modules.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AgentPlanSnapshotTest {
    private class MemoryStore(var value: String? = null) : AgentPlanSnapshotStore {
        override fun read(): String? = value
        override fun write(encodedSnapshot: String) { value = encodedSnapshot }
    }

    @Test fun codecRoundTripsUnicodeAndSteps() {
        val plan = AgentPlan("Organizar projeto 🌍", listOf("Revisar arquivos", "Criar resumo"))
        assertEquals(plan, AgentPlanSnapshotCodec.decode(AgentPlanSnapshotCodec.encode(AgentPlanSnapshot(plan)))?.plan)
    }

    @Test fun rejectsUnsupportedVersionAndMalformedPlan() {
        assertNull(AgentPlanSnapshotCodec.decode("schemaVersion=9\ngoal=Teste\nsteps.count=1\nsteps.0=Executar"))
        assertNull(AgentPlanSnapshotCodec.decode("schemaVersion=1\ngoal=\nsteps.count=1\nsteps.0=Executar"))
        assertNull(AgentPlanSnapshotCodec.decode("schemaVersion=1\ngoal=Teste\nsteps.count=31"))
    }

    @Test fun persistenceRestoresOnlyValidatedPlan() {
        val store = MemoryStore()
        val persistence = AgentPlanPersistence(store)
        val plan = AgentPlan("Preparar release", listOf("Validar build", "Revisar documentação"))
        persistence.save(plan)
        assertEquals(plan, AgentPlanPersistence(store).restore())
        store.value = "schemaVersion=1\ngoal=\nsteps.count=1\nsteps.0=Inválido"
        assertNull(persistence.restore())
    }
}
