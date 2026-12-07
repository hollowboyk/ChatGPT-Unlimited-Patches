package dev.hollowboyk.chatgptpatches.modules.pdf

/** Conservative preflight checks before a PDF is handed to a real PDF parser. */
data class PdfPreflightResult(
    val accepted: Boolean,
    val sizeBytes: Int,
    val reason: String? = null
)

object PdfPreflight {
    const val MAX_PDF_BYTES = 25 * 1024 * 1024
    private val header = "%PDF-".toByteArray(Charsets.US_ASCII)
    private val eof = "%%EOF".toByteArray(Charsets.US_ASCII)

    fun inspect(bytes: ByteArray): PdfPreflightResult {
        if (bytes.isEmpty()) return PdfPreflightResult(false, 0, "PDF is empty")
        if (bytes.size > MAX_PDF_BYTES) return PdfPreflightResult(false, bytes.size, "PDF exceeds the size limit")
        if (bytes.size < header.size + eof.size) return PdfPreflightResult(false, bytes.size, "PDF is too short")
        if (!bytes.copyOfRange(0, header.size).contentEquals(header)) {
            return PdfPreflightResult(false, bytes.size, "PDF header is missing")
        }
        val tailStart = maxOf(0, bytes.size - 1024)
        val hasEof = indexOf(bytes, eof, tailStart) >= 0
        if (!hasEof) return PdfPreflightResult(false, bytes.size, "PDF end marker is missing")
        return PdfPreflightResult(true, bytes.size)
    }

    private fun indexOf(source: ByteArray, target: ByteArray, start: Int): Int {
        if (target.isEmpty()) return start
        for (i in start..source.size - target.size) {
            var matches = true
            for (j in target.indices) if (source[i + j] != target[j]) { matches = false; break }
            if (matches) return i
        }
        return -1
    }
}
