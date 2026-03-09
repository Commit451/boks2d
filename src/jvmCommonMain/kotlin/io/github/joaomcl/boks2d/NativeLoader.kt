package io.github.joaomcl.boks2d

import java.nio.file.Files

internal object NativeLoader {
    private var loaded = false

    @Synchronized
    fun ensureLoaded() {
        if (loaded) return

        val osName = System.getProperty("os.name").lowercase()
        val osArch = System.getProperty("os.arch").lowercase()
        val vmName = System.getProperty("java.vm.name")?.lowercase() ?: ""
        val javaVendor = System.getProperty("java.vendor")?.lowercase() ?: ""

        // Check if running on Android
        val isAndroid = vmName.contains("dalvik") ||
                vmName.contains("art") ||
                javaVendor.contains("android")

        if (isAndroid) {
            // Android: libs must be in APK's lib/{abi}/ folder
            // Use System.loadLibrary which handles this automatically
            System.loadLibrary("boks2d")
            loaded = true
            return
        }

        // Desktop: try System.loadLibrary first (uses java.library.path),
        // then fall back to extracting from JAR resources
        val (platform, libName) = when {
            osName.contains("mac") && (osArch.contains("aarch64") || osArch.contains("arm64")) ->
                "macos-arm64" to "libboks2d.dylib"
            osName.contains("mac") ->
                "macos-x64" to "libboks2d.dylib"
            osName.contains("linux") ->
                "linux-x64" to "libboks2d.so"
            osName.contains("windows") ->
                "windows-x64" to "boks2d.dll"
            else -> throw UnsupportedOperationException(
                "Unsupported platform: $osName $osArch"
            )
        }

        try {
            // Try loading from java.library.path first (useful for development/testing)
            System.loadLibrary("boks2d")
        } catch (_: UnsatisfiedLinkError) {
            // Fall back to extracting from JAR resources (production use)
            loadFromResources(platform, libName)
        }
        loaded = true
    }

    private fun loadFromResources(platform: String, libName: String) {
        val resourcePath = "/META-INF/native/$platform/$libName"
        val inputStream = NativeLoader::class.java.getResourceAsStream(resourcePath)
            ?: throw UnsatisfiedLinkError("Native library not found: $resourcePath")

        val tempDir = Files.createTempDirectory("boks2d")
        val tempFile = tempDir.resolve(libName).toFile()
        tempFile.deleteOnExit()
        tempDir.toFile().deleteOnExit()

        inputStream.use { input ->
            tempFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        System.load(tempFile.absolutePath)
    }
}
