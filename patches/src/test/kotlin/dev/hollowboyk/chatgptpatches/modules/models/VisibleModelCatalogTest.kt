package dev.hollowboyk.chatgptpatches.modules.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VisibleModelCatalogTest {
    @Test fun exposesOnlyEnabledModelsProvidedByCaller() {
        val catalog = VisibleModelCatalog(listOf(
            VisibleModel("model-a", "Model A"),
            VisibleModel("model-b", "Model B", enabled = false)
        ))
        assertEquals(listOf("model-a"), catalog.options().map { it.id })
        assertNull(catalog.select("model-b"))
        assertNull(catalog.select("not-authorized"))
    }
}
