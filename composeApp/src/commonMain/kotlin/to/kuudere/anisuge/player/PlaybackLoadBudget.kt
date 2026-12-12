package com.r3ap3redit.anisurgex.player

/**
 * How much playback may prefetch. Defaults preserve the previous behaviour of a
 * normal phone or desktop. Android replaces them from the process memory class
 * before the proxy starts, so a 192 MB heap does not run the same look-ahead as
 * a 512 MB one.
 */
internal object PlaybackLoadBudget {
    var windowSegments: Int = 5
    var maxInFlight: Int = 5
    var maxEntries: Int = 8
    var maxBytes: Long = 24L * 1024 * 1024
    var clientThreads: Int = 6
    var rangeThreads: Int = 3

    fun applyForHeapMb(memoryClassMb: Int, lowRamDevice: Boolean) {
        when {
            lowRamDevice || memoryClassMb <= 192 -> {
                windowSegments = 2
                maxInFlight = 1
                maxEntries = 2
                maxBytes = 6L * 1024 * 1024
                clientThreads = 4
                rangeThreads = 1
            }
            memoryClassMb <= 256 -> {
                windowSegments = 2
                maxInFlight = 2
                maxEntries = 3
                maxBytes = 8L * 1024 * 1024
                clientThreads = 4
                rangeThreads = 2
            }
        }
    }
}
