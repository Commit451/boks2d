package io.github.joaomcl.boks2d

internal object NativeLoader {
    private var loaded = false

    @Synchronized
    fun ensureLoaded() {
        if (loaded) return
        loadNativeLibrary()
        loaded = true
    }
}

/**
 * Loads the boks2d JNI library for the current platform.
 *
 * Implemented per platform so Android only ever compiles API-21-safe code, while
 * desktop JVMs can use java.nio.file for secure temporary extraction.
 */
internal expect fun loadNativeLibrary()
