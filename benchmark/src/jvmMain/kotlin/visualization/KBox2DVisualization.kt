class KBox2DVisualization : PhysicsVisualization() {
    override val name = "kbox2d"
    override val benchmark = KBox2DBenchmark()
    private var trackedAngle = 0f

    override fun setup(bodyCount: Int) {
        trackedAngle = 0f
        super.setup(bodyCount)
    }
    override fun step() {
        super.step()
        trackedAngle += BenchmarkConfig.tumblerAngularVelocity * (1f / 60f)
    }
    override fun getPositions() = benchmark.bodies.map { it.position.x to it.position.y }
    override fun getContainerAngle() = trackedAngle
}
