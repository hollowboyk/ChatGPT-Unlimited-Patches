package dev.hollowboyk.chatgptpatches.modules.models

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelSelectionPersistenceTest {
    private class MemoryStore(var value: String? = null) : ModelSelectionSnapshotStore {
        override fun read(): String? = value
        override fun write(encodedSnapshot: String) { value = encodedSnapshot }
    }

    @Test fun codecRoundTripsSelection() {
        val encoded = ModelSelectionSnapshotCodec.encode(ModelSelectionSnapshot("model-visible-1"))
        assertEquals(ModelSelectionSnapshot("model-visible-1"), ModelSelectionSnapshotCodec.decode(encoded))
    }

    @Test fun rejectsUnsupportedVersionAndInvalidIdentifiers() {
        assertNull(ModelSelectionSnapshotCodec.decode("schemaVersion=2\nselectedModelId=model-a"))
        assertNull(ModelSelectionSnapshotCodec.decode("schemaVersion=1\nselectedModelId= "))
        assertNull(ModelSelectionSnapshotCodec.decode("schemaVersion=1\nselectedModelId=" + "x".repeat(257)))
    }

    @Test fun restoreRequiresModelToRemainEnabledAndVisible() {
        val store = MemoryStore()
        val persistence = ModelSelectionPersistence(store)
        persistence.save(VisibleModel("model-a", "Model A"))
        assertEquals("model-a", persistence.restore(VisibleModelCatalog(listOf(
            VisibleModel("model-a", "Model A")
        )))?.id)
        assertNull(persistence.restore(VisibleModelCatalog(listOf(
            VisibleModel("model-a", "Model A", enabled = false)
        ))))
        assertNull(persistence.restore(VisibleModelCatalog(emptyList())))
    }

    @Test fun fileStorePersistsAcrossInstances() {
        val directory = Files.createTempDirectory("model-selection").toFile()
        try {
            val file = File(directory, "selection.properties")
            ModelSelectionPersistence(FileModelSelectionSnapshotStore(file))
                .save(VisibleModel("model-x", "Model X"))
            val restored = ModelSelectionPersistence(FileModelSelectionSnapshotStore(file))
                .restore(VisibleModelCatalog(listOf(VisibleModel("model-x", "Model X"))))
            assertEquals("model-x", restored?.id)
            assertTrue(file.isFile)
        } finally {
            directory.deleteRecursively()
        }
    }
}
