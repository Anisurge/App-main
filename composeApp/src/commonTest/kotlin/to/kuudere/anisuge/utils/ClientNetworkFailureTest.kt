package com.r3ap3redit.anisurgex.utils

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ClientNetworkFailureTest {
    @Test
    fun dnsAndTlsFailuresAreClientNetwork() {
        assertTrue(
            """Unable to resolve host "scrape.example": No address associated with hostname"""
                .looksLikeClientNetworkFailure(),
        )
        assertTrue("Received fatal alert: handshake_failure".looksLikeClientNetworkFailure())
        assertTrue("Software caused connection abort".looksLikeClientNetworkFailure())
    }

    @Test
    fun httpAndPlayerFailuresStayReportable() {
        assertFalse("HTTP 502 from batch_scrape".looksLikeClientNetworkFailure())
        assertFalse("Expected JSON object for stream list".looksLikeClientNetworkFailure())
    }
}
