package com.r3ap3redit.anisurgex.platform

/** JVM heaps capped below this (bytes) get the low-memory download limits. */
private const val LOW_MEMORY_MAX_HEAP_BYTES = 512L * 1024 * 1024

actual fun isLowMemoryDevice(): Boolean = Runtime.getRuntime().maxMemory() < LOW_MEMORY_MAX_HEAP_BYTES
