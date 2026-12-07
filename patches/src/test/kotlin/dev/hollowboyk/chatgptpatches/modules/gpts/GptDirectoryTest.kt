package dev.hollowboyk.chatgptpatches.modules.gpts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GptDirectoryTest {
    @Test fun searchesAndFavoritesOnlyAddedEntries() {
        val directory = GptDirectory()
        assertTrue(directory.add(GptEntry("helper", "Writing Helper", "Drafts and edits")))
        assertTrue(directory.favorite("helper", true))
        assertEquals(1, directory.search("writing").size)
        assertEquals("helper", directory.favorites().single().id)
    }
    @Test fun rejectsInvalidUrlAndUnknownFavorite() {
        val directory = GptDirectory()
        assertFalse(directory.add(GptEntry("bad", "Bad", sourceUrl = "javascript:alert(1)")))
        assertFalse(directory.favorite("missing", true))
    }
}
