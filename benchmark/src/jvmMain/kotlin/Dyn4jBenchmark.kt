import org.dyn4j.dynamics.Body
import org.dyn4j.dynamics.BodyFixture
import org.dyn4j.geometry.Circle
import org.dyn4j.geometry.MassType
import org.dyn4j.geometry.Rectangle
import org.dyn4j.geometry.Vector2
import org.dyn4j.world.World
import kotlin.math.sqrt

class Dyn4jBenchmark : BenchmarkScenario {
    override val name = "dyn4j"
    private var world: World<Body>? = null
    internal var container: Body? = null
    internal val bodies = mutableListOf<Body>()

    override fun setup(bodyCount: Int) {
        val w = World<Body>()
        w.gravity = Vector2(0.0, BenchmarkConfig.gravityY.toDouble())
        world = w

        val halfSize = BenchmarkConfig.tumblerHalfSize(bodyCount).toDouble()
        val thick = (BenchmarkConfig.wallThickness / 2f).toDouble()

        val c = Body()
        fun addWall(hx: Double, hy: Double, cx: Double, cy: Double) {
            val shape = Rectangle(hx * 2, hy * 2)
            shape.translate(cx, cy)
            val fixture = BodyFixture(shape)
            fixture.friction = BenchmarkConfig.friction.toDouble()
            c.addFixture(fixture)
        }
        addWall(halfSize + thick, thick,  0.0,  halfSize + thick)
        addWall(halfSize + thick, thick,  0.0, -(halfSize + thick))
        addWall(thick, halfSize, -(halfSize + thick), 0.0)
        addWall(thick, halfSize,   halfSize + thick,  0.0)
        c.setMass(MassType.INFINITE)
        c.angularVelocity = BenchmarkConfig.tumblerAngularVelocity.toDouble()
        c.angularDamping = 0.0
        container = c
        w.addBody(c)

        val cols = sqrt(bodyCount.toDouble()).toInt().coerceAtLeast(1)
        val rows = (bodyCount + cols - 1) / cols
        val xOffset = (cols - 1) * BenchmarkConfig.bodySpacing / 2.0
        val yOffset = (rows - 1) * BenchmarkConfig.bodySpacing / 2.0
        repeat(bodyCount) { i ->
            val x = (i % cols) * BenchmarkConfig.bodySpacing - xOffset
            val y = (i / cols) * BenchmarkConfig.bodySpacing - yOffset
            val body = Body()
            val fixture = BodyFixture(Circle(BenchmarkConfig.bodyRadius.toDouble()))
            fixture.density = BenchmarkConfig.density.toDouble()
            fixture.friction = BenchmarkConfig.friction.toDouble()
            fixture.restitution = BenchmarkConfig.restitution.toDouble()
            body.addFixture(fixture)
            body.translate(x, y)
            body.setMass(MassType.NORMAL)
            body.setAtRestDetectionEnabled(false)
            w.addBody(body)
            bodies.add(body)
        }
    }

    override fun step() { world?.update(1.0 / 60.0) }

    override fun teardown() {
        world?.removeAllBodies()
        world = null
        container = null
        bodies.clear()
    }
}
