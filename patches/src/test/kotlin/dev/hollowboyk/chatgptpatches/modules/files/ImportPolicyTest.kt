package dev.hollowboyk.chatgptpatches.modules.files

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportPolicyTest {
    @Test fun acceptsSupportedUserSelectedFile() {
        assertTrue(ImportPolicy.evaluate(ImportCandidate("notes.txt", "text/plain", 100)).accepted)
    }

    @Test fun rejectsOversizedAndUnsupportedFiles() {
        assertFalse(ImportPolicy.evaluate(ImportCandidate("large.pdf", "application/pdf", ImportPolicy.DEFAULT_MAX_BYTES + 1)).accepted)
        assertFalse(ImportPolicy.evaluate(ImportCandidate("app.apk", "application/vnd.android.package-archive", 100)).accepted)
    }

    @Test fun stripsPathAndControlCharactersFromDisplayName() {
        val result = ImportPolicy.evaluate(ImportCandidate("../../private/\u0000report.pdf", "application/pdf", 10))
        assertEquals("report.pdf", result.safeDisplayName)
    }

    @Test fun acceptsUnknownSizeButRejectsNegativeSize() {
        assertTrue(ImportPolicy.evaluate(ImportCandidate("a.txt", null, null)).accepted)
        assertFalse(ImportPolicy.evaluate(ImportCandidate("a.txt", null, -1)).accepted)
    }
}
