import kotlin.test.Test

class Dyn4jBenchmarkTest {

    @Test
    fun run() {
        val results = BenchmarkConfig.bodyCounts.map { count ->
            runBenchmark(Dyn4jBenchmark(), count)
        }
        saveResults("dyn4j", results)
    }
}
