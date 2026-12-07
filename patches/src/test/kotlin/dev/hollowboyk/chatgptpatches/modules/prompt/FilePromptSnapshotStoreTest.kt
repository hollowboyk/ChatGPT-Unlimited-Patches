package dev.hollowboyk.chatgptpatches.modules.prompt

import java.io.File
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FilePromptSnapshotStoreTest {
    @Test
    fun missingSnapshotReturnsNull() {
        val directory = createTempDirectory()
        try {
            assertNull(FilePromptSnapshotStore(File(directory, "prompts.properties")).read())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun writeAndReadRoundTripUtf8Content() {
        val directory = createTempDirectory()
        try {
            val file = File(directory, "prompts.properties")
            val store = FilePromptSnapshotStore(file)
            val snapshot = "titulo=Revisão\nconteudo=ação, informação e café"

            store.write(snapshot)

            assertEquals(snapshot, store.read())
            assertTrue(file.isFile)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun repeatedWriteReplacesPreviousSnapshot() {
        val directory = createTempDirectory()
        try {
            val store = FilePromptSnapshotStore(File(directory, "prompts.properties"))
            store.write("version=one")
            store.write("version=two")

            assertEquals("version=two", store.read())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun oversizedSnapshotIsRejectedBeforeWriting() {
        val directory = createTempDirectory()
        try {
            val file = File(directory, "prompts.properties")
            val store = FilePromptSnapshotStore(file)
            val oversized = "x".repeat(8 * 1024 * 1024 + 1)

            try {
                store.write(oversized)
                throw AssertionError("Expected oversized snapshot to be rejected")
            } catch (_: IllegalArgumentException) {
                assertFalse(file.exists())
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun directoryCannotBeReadAsSnapshotFile() {
        val directory = createTempDirectory()
        try {
            val store = FilePromptSnapshotStore(directory)
            try {
                store.read()
                throw AssertionError("Expected directory read to fail")
            } catch (_: IOException) {
                // Expected: callers must provide a file path.
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    private fun createTempDirectory(): File =
        kotlin.io.path.createTempDirectory("prompt-store-test").toFile()
}
