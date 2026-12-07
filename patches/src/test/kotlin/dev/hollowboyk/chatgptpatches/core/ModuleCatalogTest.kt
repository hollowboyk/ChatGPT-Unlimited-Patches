package dev.hollowboyk.chatgptpatches.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModuleCatalogTest {
    @Test
    fun catalogContainsAllFourteenUniqueModules() {
        assertEquals(14, ModuleCatalog.all.size)
        assertEquals(ModuleCatalog.all.size, ModuleCatalog.all.map { it.id }.toSet().size)
    }

    @Test
    fun everyCatalogEntryCanBeFoundByStableId() {
        ModuleCatalog.all.forEach { module ->
            assertEquals(module, ModuleCatalog.findById(module.id))
        }
        assertNull(ModuleCatalog.findById("not-a-real-module"))
    }

    @Test
    fun implementedLocalFoundationsAreMarkedInDevelopment() {
        val prompt = ModuleCatalog.findById("unlimited-prompt")
        assertNotNull(prompt)
        assertEquals(ImplementationStatus.IN_DEVELOPMENT, prompt?.implementationStatus)

        val backup = ModuleCatalog.findById("unlimited-backup")
        assertNotNull(backup)
        assertEquals(ImplementationStatus.IN_DEVELOPMENT, backup?.implementationStatus)

        val translator = ModuleCatalog.findById("unlimited-translator")
        assertNotNull(translator)
        assertEquals(ImplementationStatus.IN_DEVELOPMENT, translator?.implementationStatus)

        listOf("unlimited-research", "unlimited-images", "unlimited-voice", "unlimited-code", "unlimited-files", "unlimited-memory", "unlimited-agent", "unlimited-gpts", "unlimited-model-switcher", "unlimited-pdf", "unlimited-web").forEach { id ->
            val module = ModuleCatalog.findById(id)
            assertNotNull(module)
            assertEquals(ImplementationStatus.IN_DEVELOPMENT, module?.implementationStatus)
        }
    }
}
