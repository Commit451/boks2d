import kotlin.time.TimeSource

interface BenchmarkScenario {
    val name: String
    fun setup(bodyCount: Int)
    fun step()
    fun teardown()
}

data class BenchmarkResult(
    val bodyCount: Int,
    val avgUsPerStep: Long
)

fun runBenchmark(
    scenario: BenchmarkScenario,
    bodyCount: Int,
    warmupSteps: Int = BenchmarkConfig.warmupSteps,
    measureSteps: Int = BenchmarkConfig.measureSteps
): BenchmarkResult {
    scenario.setup(bodyCount)
    repeat(warmupSteps) { scenario.step() }

    val mark = TimeSource.Monotonic.markNow()
    repeat(measureSteps) { scenario.step() }
    val elapsed = mark.elapsedNow()

    scenario.teardown()

    return BenchmarkResult(
        bodyCount = bodyCount,
        avgUsPerStep = elapsed.inWholeMicroseconds / measureSteps
    )
}
