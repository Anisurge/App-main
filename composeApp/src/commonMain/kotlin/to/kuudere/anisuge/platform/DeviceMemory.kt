package com.r3ap3redit.anisurgex.platform

/**
 * True on devices with a small app heap (Android low-RAM / small memoryClass). Downloads use it
 * to cut HLS segment and episode parallelism so they cannot exhaust the heap.
 */
expect fun isLowMemoryDevice(): Boolean
