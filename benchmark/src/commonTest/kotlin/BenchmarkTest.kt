import kotlin.test.Test

class Boks2DBenchmarkTest {

    @Test
    fun run() {
        val results = BenchmarkConfig.bodyCounts.map { count ->
            runBenchmark(Boks2DBenchmark(), count)
        }
        saveResults("boks2d", results)
    }
}

class KBox2DBenchmarkTest {

    @Test
    fun run() {
        val results = BenchmarkConfig.bodyCounts.map { count ->
            runBenchmark(KBox2DBenchmark(), count)
        }
        saveResults("kbox2d", results)
    }
}
