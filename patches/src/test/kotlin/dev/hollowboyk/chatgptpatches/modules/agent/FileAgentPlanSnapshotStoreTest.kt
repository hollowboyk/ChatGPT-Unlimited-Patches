package dev.hollowboyk.chatgptpatches.modules.agent

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FileAgentPlanSnapshotStoreTest {
    @Test fun readsMissingSnapshotAsNullAndRoundTripsPlan() {
        val directory = Files.createTempDirectory("agent-plan-store").toFile()
        try {
            val file = File(directory, "plan.properties")
            val store = FileAgentPlanSnapshotStore(file)
            assertNull(store.read())

            val plan = AgentPlan("Preparar versão 1.0 🚀", listOf("Executar testes", "Revisar patch"))
            val persistence = AgentPlanPersistence(store)
            persistence.save(plan)

            assertEquals(plan, AgentPlanPersistence(FileAgentPlanSnapshotStore(file)).restore())
            assertTrue(file.isFile)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun rejectsOversizedSnapshotBeforeWriting() {
        val directory = Files.createTempDirectory("agent-plan-limit").toFile()
        try {
            val file = File(directory, "plan.properties")
            val store = FileAgentPlanSnapshotStore(file)
            val oversized = "x".repeat(1024 * 1024 + 1)
            try {
                store.write(oversized)
                throw AssertionError("Expected size validation to fail")
            } catch (_: IllegalArgumentException) {
                assertTrue(!file.exists())
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun refusesDirectoryAsSnapshotDestination() {
        val directory = Files.createTempDirectory("agent-plan-dir").toFile()
        try {
            val store = FileAgentPlanSnapshotStore(directory)
            try {
                store.read()
                throw AssertionError("Expected invalid destination to fail")
            } catch (_: java.io.IOException) {
                assertTrue(directory.isDirectory)
            }
        } finally {
            directory.deleteRecursively()
        }
    }
}
