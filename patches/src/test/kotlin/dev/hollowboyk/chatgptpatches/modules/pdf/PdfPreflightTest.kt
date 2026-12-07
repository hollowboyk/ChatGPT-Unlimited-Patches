package dev.hollowboyk.chatgptpatches.modules.pdf

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfPreflightTest {
    @Test fun acceptsMinimalPdfEnvelope() {
        val bytes = "%PDF-1.7\nbody\n%%EOF".toByteArray(Charsets.US_ASCII)
        assertTrue(PdfPreflight.inspect(bytes).accepted)
    }

    @Test fun rejectsEmptyWrongHeaderAndMissingEof() {
        assertFalse(PdfPreflight.inspect(byteArrayOf()).accepted)
        assertFalse(PdfPreflight.inspect("not pdf".toByteArray()).accepted)
        assertFalse(PdfPreflight.inspect("%PDF-1.7 without terminator".toByteArray()).accepted)
    }

    @Test fun rejectsOversizedInput() {
        assertFalse(PdfPreflight.inspect(ByteArray(PdfPreflight.MAX_PDF_BYTES + 1)).accepted)
    }
}
