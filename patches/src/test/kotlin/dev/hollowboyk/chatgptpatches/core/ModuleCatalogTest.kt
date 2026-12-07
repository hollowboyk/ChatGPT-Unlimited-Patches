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
    fun promptBackupAndTranslatorModulesAreMarkedInDevelopment() {
        val prompt = ModuleCatalog.findById("unlimited-prompt")
        assertNotNull(prompt)
        assertEquals(ImplementationStatus.IN_DEVELOPMENT, prompt?.implementationStatus)

        val backup = ModuleCatalog.findById("unlimited-backup")
        assertNotNull(backup)
        assertEquals(ImplementationStatus.IN_DEVELOPMENT, backup?.implementationStatus)

        val translator = ModuleCatalog.findById("unlimited-translator")
        assertNotNull(translator)
        assertEquals(ImplementationStatus.IN_DEVELOPMENT, translator?.implementationStatus)
    }
}
