package com.r3ap3redit.anisurgex.platform

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class RecapCardExportTest {
    @Test
    fun suggestedNameIsAPortableBasenameWithOnePngExtension() {
        assertEquals("card", recapCardExportBaseName("../../card.png"))
        assertEquals("card", recapCardExportBaseName("C:\\private\\card.PNG.png"))
        assertEquals("my-card", recapCardExportBaseName("my\u0000card?.png"))
        assertEquals("mizuki-wrapped", recapCardExportBaseName("../"))
        assertEquals("mizuki-wrapped", recapCardExportBaseName("..."))
        assertEquals("mizuki-CON", recapCardExportBaseName("CON.png"))
        assertEquals("mizuki-lpt9", recapCardExportBaseName("lpt9.png"))
        assertTrue(recapCardExportBaseName("card".repeat(200)).length <= 80)
    }

    @Test
    fun unauthorizedExportDoesNotEncodeOrOpenPicker() = runBlocking {
        val result = exportRecapCardPng<Unit>(
            isAuthorized = { false },
            encodePng = { error("Must not encode") },
            chooseDestination = { error("Must not open picker") },
            writePng = { _, _, _ -> error("Must not write") },
        )
        assertEquals(RecapCardExportResult.Unauthorized, result)
    }

    @Test
    fun authorizationIsRecheckedAfterEncodingBeforePicker() = runBlocking {
        var authorized = true
        val result = exportRecapCardPng<Unit>(
            isAuthorized = { authorized },
            encodePng = {
                authorized = false
                byteArrayOf(1)
            },
            chooseDestination = { error("Must not open picker after revocation") },
            writePng = { _, _, _ -> error("Must not write") },
        )
        assertEquals(RecapCardExportResult.Unauthorized, result)
    }

    @Test
    fun pickerCancellationIsNotAnErrorAndDoesNotWrite() = runBlocking {
        val result = exportRecapCardPng<Unit>(
            isAuthorized = { true },
            encodePng = { byteArrayOf(1) },
            chooseDestination = { null },
            writePng = { _, _, _ -> error("Must not write") },
            discardDestination = { error("No document was created") },
        )
        assertEquals(RecapCardExportResult.Cancelled, result)
    }

    @Test
    fun authorizationChangedWhilePickerWasOpenDiscardsDocumentWithoutWriting() = runBlocking {
        var authorized = true
        var discarded = false
        val result = exportRecapCardPng(
            isAuthorized = { authorized },
            encodePng = { byteArrayOf(1) },
            chooseDestination = {
                authorized = false
                "synthetic-document"
            },
            writePng = { _, _, _ -> error("Must not open or truncate the destination") },
            discardDestination = { discarded = true },
        )
        assertEquals(RecapCardExportResult.Unauthorized, result)
        assertTrue(discarded)
    }

    @Test
    fun writeGuardRechecksAfterABlockingProviderOpen() = runBlocking {
        var authorized = true
        var discarded = false
        val result = exportRecapCardPng(
            isAuthorized = { authorized },
            encodePng = { byteArrayOf(1) },
            chooseDestination = { "synthetic-document" },
            writePng = { _, _, guard ->
                authorized = false
                guard()
                error("Must not write bytes after revocation")
            },
            discardDestination = { discarded = true },
        )
        assertEquals(RecapCardExportResult.Unauthorized, result)
        assertTrue(discarded)
    }

    @Test
    fun encoderFailureIsNotCancellationAndCannotCreateADocument() = runBlocking {
        val failure = IllegalStateException("Synthetic encoder failure")
        val thrown = assertFailsWith<IllegalStateException> {
            exportRecapCardPng<Unit>(
                isAuthorized = { true },
                encodePng = { throw failure },
                chooseDestination = { error("Must not create document") },
                writePng = { _, _, _ -> error("Must not write") },
            )
        }
        assertOriginalOrRecoveredFailure(failure, thrown)
    }

    @Test
    fun emptyEncodingFailsBeforePicker() = runBlocking<Unit> {
        assertFailsWith<IllegalStateException> {
            exportRecapCardPng<Unit>(
                isAuthorized = { true },
                encodePng = { byteArrayOf() },
                chooseDestination = { error("Must not create document") },
                writePng = { _, _, _ -> error("Must not write") },
            )
        }
    }

    @Test
    fun writeFailureDiscardsDocumentAndKeepsOriginalError() = runBlocking {
        val failure = IllegalStateException("Synthetic write failure")
        val cleanupFailure = IllegalArgumentException("Synthetic provider cleanup failure")
        val thrown = assertFailsWith<IllegalStateException> {
            exportRecapCardPng(
                isAuthorized = { true },
                encodePng = { byteArrayOf(1) },
                chooseDestination = { "synthetic-document" },
                writePng = { _, _, _ -> throw failure },
                discardDestination = { throw cleanupFailure },
            )
        }
        assertOriginalOrRecoveredFailure(failure, thrown)
        assertTrue(thrown.suppressedExceptions.contains(cleanupFailure))
    }

    @Test
    fun coroutineCancellationFromPickerPropagates() = runBlocking {
        val cancellation = CancellationException("Synthetic picker cancellation")
        val thrown = assertFailsWith<CancellationException> {
            exportRecapCardPng<Unit>(
                isAuthorized = { true },
                encodePng = { byteArrayOf(1) },
                chooseDestination = { throw cancellation },
                writePng = { _, _, _ -> error("Must not write") },
            )
        }
        assertSame(cancellation, thrown)
    }

    @Test
    fun cancellationAfterPickerDiscardsDocumentEvenInCancelledContext() = runBlocking {
        val exportJob = Job()
        var discarded = false
        assertFailsWith<CancellationException> {
            withContext(exportJob) {
                exportRecapCardPng(
                    isAuthorized = { true },
                    encodePng = { byteArrayOf(1) },
                    chooseDestination = {
                        exportJob.cancel()
                        "synthetic-document"
                    },
                    writePng = { _, _, _ -> error("Must not write") },
                    discardDestination = { discarded = true },
                )
            }
        }
        assertTrue(discarded)
    }

    @Test
    fun cancellationDuringWritePropagatesAndDiscardsDocument() = runBlocking {
        var discarded = false
        val cancellation = CancellationException("Synthetic write cancellation")
        val thrown = assertFailsWith<CancellationException> {
            exportRecapCardPng(
                isAuthorized = { true },
                encodePng = { byteArrayOf(1) },
                chooseDestination = { "synthetic-document" },
                writePng = { _, _, _ -> throw cancellation },
                discardDestination = { discarded = true },
            )
        }
        assertOriginalOrRecoveredFailure(cancellation, thrown)
        assertTrue(discarded)
    }

    @Test
    fun completedExportIsSavedAndNotDiscarded() = runBlocking {
        val events = mutableListOf<String>()
        val bytes = byteArrayOf(1, 2, 3)
        val caller = currentCoroutineContext()
        val result = exportRecapCardPng(
            isAuthorized = { true },
            encodePng = {
                events += "encode"
                bytes
            },
            chooseDestination = {
                assertEquals(caller, currentCoroutineContext())
                events += "choose"
                "synthetic-document"
            },
            writePng = { destination, encoded, guard ->
                guard()
                assertEquals("synthetic-document", destination)
                assertContentEquals(bytes, encoded)
                events += "write"
            },
            discardDestination = { error("Must not discard a completed file") },
        )
        assertEquals(RecapCardExportResult.Saved, result)
        assertEquals(listOf("encode", "choose", "write"), events)
    }

    @Test
    fun completeFileIsNotDeletedIfCallerCancelsOnDispatcherReturn() = runBlocking {
        val exportJob = Job()
        var discarded = false
        assertFailsWith<CancellationException> {
            withContext(exportJob) {
                exportRecapCardPng(
                    isAuthorized = { true },
                    encodePng = { byteArrayOf(1) },
                    chooseDestination = { "synthetic-document" },
                    writePng = { _, _, _ -> exportJob.cancel() },
                    discardDestination = { discarded = true },
                )
            }
        }
        assertFalse(discarded)
    }

    private fun assertOriginalOrRecoveredFailure(expected: Throwable, actual: Throwable) {
        // Coroutine debug/stacktrace recovery may copy an exception at a dispatcher
        // boundary. It must preserve its exact type/message and keep the original as
        // a cause; simply comparing messages would allow an unrelated failure to pass.
        assertEquals(expected::class, actual::class)
        assertEquals(expected.message, actual.message)
        var candidate: Throwable? = actual
        val visited = mutableListOf<Throwable>()
        while (candidate != null && visited.none { it === candidate }) {
            if (candidate === expected) return
            visited += candidate
            candidate = candidate.cause
        }
        assertTrue(false, "The thrown exception must retain the original failure in its cause chain")
    }
}
