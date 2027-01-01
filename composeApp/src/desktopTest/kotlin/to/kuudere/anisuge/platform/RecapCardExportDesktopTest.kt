package com.r3ap3redit.anisurgex.platform

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class RecapCardExportDesktopTest {
    @Test
    fun encodingAndWritingRunOffTheCallingThread() = runBlocking {
        val caller = Thread.currentThread()
        val result = exportRecapCardPng(
            isAuthorized = { true },
            encodePng = {
                assertNotEquals(caller, Thread.currentThread())
                byteArrayOf(1)
            },
            chooseDestination = {
                assertSame(caller, Thread.currentThread())
                "synthetic-document"
            },
            writePng = { _, _, guard ->
                assertNotEquals(caller, Thread.currentThread())
                guard()
            },
        )
        assertEquals(RecapCardExportResult.Saved, result)
    }

    @Test
    fun writesToExactChosenPngAndRemovesStagingFile() = withTemporaryDirectory { directory ->
        val target = directory.resolve("synthetic-card.png")
        val bytes = byteArrayOf(1, 2, 3)
        writeRecapPngFile(target, bytes) {}
        assertContentEquals(bytes, Files.readAllBytes(target))
        assertEquals(listOf("synthetic-card.png"), childNames(directory))
    }

    @Test
    fun atomicallyReplacesExistingChosenFile() = withTemporaryDirectory { directory ->
        val target = directory.resolve("synthetic-card.png")
        Files.write(target, byteArrayOf(9, 8, 7, 6))
        writeRecapPngFile(target, byteArrayOf(1, 2)) {}
        assertContentEquals(byteArrayOf(1, 2), Files.readAllBytes(target))
        assertEquals(listOf("synthetic-card.png"), childNames(directory))
    }

    @Test
    fun rejectsNonPngWithoutSilentlyChangingTheChosenPath() = withTemporaryDirectory { directory ->
        val target = directory.resolve("synthetic-card.jpg")
        assertFailsWith<IOException> { writeRecapPngFile(target, byteArrayOf(1)) {} }
        assertTrue(childNames(directory).isEmpty())
    }

    @Test
    fun rejectsDirectoryWithoutLeavingStagingFile() = withTemporaryDirectory { directory ->
        val target = Files.createDirectory(directory.resolve("directory.png"))
        assertFailsWith<IOException> { writeRecapPngFile(target, byteArrayOf(1)) {} }
        assertEquals(listOf("directory.png"), childNames(directory))
    }

    @Test
    fun rejectsSymlinkWithoutChangingItsTarget() = withTemporaryDirectory { directory ->
        val target = directory.resolve("synthetic-card.png")
        val link = directory.resolve("link.png")
        Files.write(target, byteArrayOf(9))
        try {
            Files.createSymbolicLink(link, target.fileName)
        } catch (_: UnsupportedOperationException) {
            return@withTemporaryDirectory
        } catch (_: IOException) {
            // Windows can require privileges to create a symlink.
            return@withTemporaryDirectory
        }
        assertFailsWith<IOException> { writeRecapPngFile(link, byteArrayOf(1)) {} }
        assertContentEquals(byteArrayOf(9), Files.readAllBytes(target))
    }

    @Test
    fun cancellationAtEveryWriteBoundaryPreservesExistingFile() = withTemporaryDirectory { directory ->
        val target = directory.resolve("synthetic-card.png")
        val original = byteArrayOf(9, 8, 7)
        Files.write(target, original)
        var totalChecks = 0
        writeRecapPngFile(target, original) { totalChecks++ }
        assertTrue(totalChecks >= 4)
        for (cancelAt in 1..totalChecks) {
            var checks = 0
            val cancellation = CancellationException("Synthetic cancellation at $cancelAt")
            val thrown = assertFailsWith<CancellationException> {
                writeRecapPngFile(target, byteArrayOf(1, 2, 3)) {
                    if (++checks == cancelAt) throw cancellation
                }
            }
            assertSame(cancellation, thrown)
            assertContentEquals(original, Files.readAllBytes(target))
            assertEquals(listOf("synthetic-card.png"), childNames(directory))
        }
    }

    @Test
    fun changedDestinationIsNeverReplaced() = withTemporaryDirectory { directory ->
        val target = directory.resolve("synthetic-card.png")
        Files.write(target, byteArrayOf(9))
        var checks = 0
        assertFailsWith<IOException> {
            writeRecapPngFile(target, byteArrayOf(1)) {
                // The 4th guard runs after opening staging, before its bytes are written.
                if (++checks == 4) Files.write(target, byteArrayOf(7, 8, 9))
            }
        }
        assertContentEquals(byteArrayOf(7, 8, 9), Files.readAllBytes(target))
        assertEquals(listOf("synthetic-card.png"), childNames(directory))
    }

    @Test
    fun newlyAppearedDestinationIsNeverReplaced() = withTemporaryDirectory { directory ->
        val target = directory.resolve("synthetic-card.png")
        var checks = 0
        assertFailsWith<IOException> {
            writeRecapPngFile(target, byteArrayOf(1)) {
                if (++checks == 4) Files.write(target, byteArrayOf(7, 8, 9))
            }
        }
        assertContentEquals(byteArrayOf(7, 8, 9), Files.readAllBytes(target))
        assertEquals(listOf("synthetic-card.png"), childNames(directory))
    }

    private fun childNames(directory: Path): List<String> = Files.list(directory).use { children ->
        children.map { it.fileName.toString() }.sorted().toList()
    }

    private fun withTemporaryDirectory(test: (Path) -> Unit) {
        val directory = Files.createTempDirectory("mizuki-recap-export-test-")
        try {
            test(directory)
        } finally {
            Files.walk(directory).use { paths ->
                paths.sorted(Comparator.reverseOrder()).forEach { Files.deleteIfExists(it) }
            }
        }
    }
}
