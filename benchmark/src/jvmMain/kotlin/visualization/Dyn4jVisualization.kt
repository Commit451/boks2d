class Dyn4jVisualization : PhysicsVisualization() {
    override val name = "dyn4j"
    override val benchmark = Dyn4jBenchmark()
    override fun getPositions() = benchmark.bodies.map { it.transform.translation.x.toFloat() to it.transform.translation.y.toFloat() }
    override fun getContainerAngle() = benchmark.container?.transform?.rotationAngle?.toFloat() ?: 0f
}
