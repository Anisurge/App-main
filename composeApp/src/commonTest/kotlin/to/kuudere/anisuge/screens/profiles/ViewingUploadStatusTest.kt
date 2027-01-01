package com.r3ap3redit.anisurgex.screens.profiles

import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesException
import com.r3ap3redit.anisurgex.data.services.ViewingUploadStatus
import com.r3ap3redit.anisurgex.data.services.viewingUploadFailureCode
import com.r3ap3redit.anisurgex.i18n.ViewingStrings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ViewingUploadStatusTest {
    private val strings = ViewingStrings()

    @Test fun anUploadFailureIsNotPresentedAsNoRecordedPlayback() {
        val text = viewingUploadStatusText(ViewingUploadStatus(failureCode = "CATALOG_UNAVAILABLE", httpStatus = 503), strings).orEmpty()
        assertTrue(text.contains("503"))
        assertTrue(text.contains("CATALOG_UNAVAILABLE"))
        assertFalse(text.contains("No playback sessions"))
    }

    @Test fun duplicateOrRejectedIntervalsAreNotPresentedAsSuccessfulNewSessions() {
        assertEquals(strings.wrappedUploadNotAccepted, viewingUploadStatusText(ViewingUploadStatus(acceptedEvents = 0), strings))
        assertEquals(strings.wrappedUploadAccepted, viewingUploadStatusText(ViewingUploadStatus(acceptedEvents = 1), strings))
        assertEquals(null, viewingUploadStatusText(null, strings))
    }

    @Test fun rawServerMessagesNeverEscapeThroughDiagnosticCodes() {
        assertEquals("UPLOAD_REJECTED", viewingUploadFailureCode(ViewingFeaturesException("secret token https://private.example", "secret token")))
        assertEquals("UPLOAD_FAILED", viewingUploadFailureCode(IllegalStateException("private stream URL")))
        assertEquals("INVALID_EVENT_TIME", viewingUploadFailureCode(ViewingFeaturesException("INVALID_EVENT_TIME", "Clock is wrong")))
    }
}
