package dev.hollowboyk.chatgptpatches.modules.web

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebSourceTest {
    @Test fun acceptsHttpAndHttpsSources() {
        assertTrue(WebSourceValidator.validate(WebSource("Example", "https://example.com/page")))
        assertTrue(WebSourceValidator.validate(WebSource("Local", "http://localhost/page")))
    }

    @Test fun rejectsUnsafeOrMalformedUrlsAndInvalidMetadata() {
        assertFalse(WebSourceValidator.validate(WebSource("Bad", "javascript:alert(1)")))
        assertFalse(WebSourceValidator.validate(WebSource("Bad", "https://user:pass@example.com")))
        assertFalse(WebSourceValidator.validate(WebSource("Bad", "not a url")))
        assertFalse(WebSourceValidator.validate(WebSource("Bad", "https://example.com/a b")))
        assertFalse(WebSourceValidator.validate(WebSource("Bad", "https://example.com", tags = listOf(" "))))
    }

    @Test fun storesUniqueCanonicalSourcesAndSupportsSearch() {
        val list = WebSourceList()
        val source = WebSource("Example Docs", "https://example.com/docs", "Reference site", listOf("research"))
        assertTrue(list.add(source))
        assertFalse(list.add(WebSource("Duplicate", "https://EXAMPLE.com:443/docs#section")))
        assertEquals(1, list.all().size)
        assertEquals(listOf(source), list.find("research"))
        assertEquals(listOf(source), list.find("example docs"))
    }

    @Test fun updatesAndRemovesSources() {
        val list = WebSourceList()
        assertTrue(list.add(WebSource("Old", "https://example.com")))
        assertTrue(list.update("https://example.com", WebSource("New", "https://example.org", tags = listOf("updated"))))
        assertEquals("New", list.all().single().title)
        assertTrue(list.remove("https://example.org"))
        assertTrue(list.all().isEmpty())
    }

    @Test fun replaceWithIsAtomicWhenInputIsInvalid() {
        val list = WebSourceList()
        val original = WebSource("Kept", "https://kept.example")
        assertTrue(list.add(original))
        assertFalse(list.replaceWith(listOf(WebSource("Bad", "javascript:alert(1)"))))
        assertEquals(listOf(original), list.all())
    }
}
