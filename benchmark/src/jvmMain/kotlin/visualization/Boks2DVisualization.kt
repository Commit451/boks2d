class Boks2DVisualization : PhysicsVisualization() {
    override val name = "boks2d"
    override val benchmark = Boks2DBenchmark()
    override fun getPositions() = benchmark.bodies.map { it.position.x to it.position.y }
    override fun getContainerAngle() = benchmark.container?.angle ?: 0f
}
