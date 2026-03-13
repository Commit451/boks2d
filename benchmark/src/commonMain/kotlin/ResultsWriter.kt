expect fun getRunId(): String
expect fun writeCsv(dirPath: String, filename: String, content: String)
expect val platformName: String
expect val resultsBaseDir: String

fun saveResults(libName: String, results: List<BenchmarkResult>) {
    val dirPath = "$resultsBaseDir/${getRunId()}/$platformName"
    val csv = buildString {
        appendLine("bodies,avg_us_per_step")
        results.forEach { r ->
            appendLine("${r.bodyCount},${r.avgUsPerStep}")
        }
    }
    writeCsv(dirPath, "$libName.csv", csv)
    println("saved: $dirPath/$libName.csv")
}
