package io.github.joaomcl.boks2d

internal actual fun loadNativeLibrary() {
    // On Android the JNI library is packaged in the APK's lib/{abi}/ directory.
    // Android host tests run on a desktop JVM and find it via java.library.path,
    // which the Gradle test tasks configure.
    System.loadLibrary("boks2d")
}
