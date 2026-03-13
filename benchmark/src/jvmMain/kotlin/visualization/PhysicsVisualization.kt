abstract class PhysicsVisualization {
    abstract val name: String
    abstract val benchmark: BenchmarkScenario
    var containerHalfSize = 0f

    open fun setup(bodyCount: Int) {
        containerHalfSize = BenchmarkConfig.tumblerHalfSize(bodyCount)
        benchmark.setup(bodyCount)
    }
    open fun step() { benchmark.step() }
    fun destroy() { benchmark.teardown() }

    abstract fun getPositions(): List<Pair<Float, Float>>
    abstract fun getContainerAngle(): Float
}
