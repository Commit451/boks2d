import kotlinx.cinterop.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
private fun currentTimestamp(): String = memScoped {
    val tVar = alloc<time_tVar>()
    time(tVar.ptr)
    val tmPtr = localtime(tVar.ptr) ?: return@memScoped "unknown"
    val buf = allocArray<ByteVar>(20)
    strftime(buf, 20uL, "%Y-%m-%d_%H-%M-%S", tmPtr)
    buf.toKString()
}

@OptIn(ExperimentalForeignApi::class)
actual fun getRunId(): String =
    getenv("BENCHMARK_RUN_ID")?.toKString() ?: currentTimestamp()

@OptIn(ExperimentalForeignApi::class)
actual fun writeCsv(dirPath: String, filename: String, content: String) {
    // mkdir -p equivalent (handles both absolute and relative paths)
    var current = if (dirPath.startsWith("/")) "/" else ""
    for (part in dirPath.split("/")) {
        if (part.isEmpty()) continue
        current = if (current == "/" || current.isEmpty()) "$current$part" else "$current/$part"
        mkdir(current, 493u) // 0755, ignores error if already exists
    }
    val file = fopen("$dirPath/$filename", "w") ?: run {
        println("ERROR: Cannot write to $dirPath/$filename")
        return
    }
    fputs(content, file)
    fclose(file)
}

@OptIn(ExperimentalForeignApi::class)
actual val platformName: String =
    if (getenv("SIMULATOR_DEVICE_NAME") != null) "ios-simulator" else "ios-device"

@OptIn(ExperimentalForeignApi::class)
actual val resultsBaseDir: String =
    getenv("BENCHMARK_RESULTS_DIR")?.toKString() ?: "results"
