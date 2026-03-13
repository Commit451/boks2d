import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

actual fun getRunId(): String =
    System.getProperty("benchmark.runId")
        ?: LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"))

actual fun writeCsv(dirPath: String, filename: String, content: String) {
    val dir = File(dirPath)
    dir.mkdirs()
    File(dir, filename).writeText(content)
}

actual val platformName: String = "jvm"

actual val resultsBaseDir: String =
    System.getProperty("benchmark.resultsDir") ?: "results"
