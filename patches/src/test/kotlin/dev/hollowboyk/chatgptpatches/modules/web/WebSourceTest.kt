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
    @Test fun rejectsUnsafeOrMalformedUrls() {
        assertFalse(WebSourceValidator.validate(WebSource("Bad", "javascript:alert(1)")))
        assertFalse(WebSourceValidator.validate(WebSource("Bad", "https://user:pass@example.com")))
        assertFalse(WebSourceValidator.validate(WebSource("Bad", "not a url")))
    }
    @Test fun storesUniqueSources() {
        val list = WebSourceList()
        val source = WebSource("Example", "https://example.com")
        assertTrue(list.add(source))
        assertTrue(list.add(source))
        assertEquals(1, list.all().size)
    }
}
