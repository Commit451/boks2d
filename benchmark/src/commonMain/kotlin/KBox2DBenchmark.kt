import org.jbox2d.collision.shapes.CircleShape
import org.jbox2d.collision.shapes.PolygonShape
import org.jbox2d.common.Vec2
import org.jbox2d.dynamics.*
import kotlin.math.sqrt

class KBox2DBenchmark : BenchmarkScenario {
    override val name = "kbox2d"
    private var world: World? = null
    internal val bodies = mutableListOf<Body>()

    override fun setup(bodyCount: Int) {
        val w = World(Vec2(0f, BenchmarkConfig.gravityY))
        w.isSleepingAllowed = false
        world = w

        val halfSize = BenchmarkConfig.tumblerHalfSize(bodyCount)
        val thick = BenchmarkConfig.wallThickness / 2f

        val containerDef = BodyDef()
        containerDef.type = BodyType.KINEMATIC
        containerDef.angularVelocity = BenchmarkConfig.tumblerAngularVelocity
        val container = w.createBody(containerDef)

        fun addWall(hx: Float, hy: Float, cx: Float, cy: Float) {
            val shape = PolygonShape()
            shape.set(arrayOf(Vec2(cx - hx, cy - hy), Vec2(cx + hx, cy - hy), Vec2(cx + hx, cy + hy), Vec2(cx - hx, cy + hy)), 4)
            val fixtureDef = FixtureDef()
            fixtureDef.shape = shape
            fixtureDef.friction = BenchmarkConfig.friction
            container.createFixture(fixtureDef)
        }
        addWall(halfSize + thick, thick,  0f,  halfSize + thick)
        addWall(halfSize + thick, thick,  0f, -(halfSize + thick))
        addWall(thick, halfSize, -(halfSize + thick), 0f)
        addWall(thick, halfSize,   halfSize + thick,  0f)

        val cols = sqrt(bodyCount.toDouble()).toInt().coerceAtLeast(1)
        val rows = (bodyCount + cols - 1) / cols
        val xOffset = (cols - 1) * BenchmarkConfig.bodySpacing / 2f
        val yOffset = (rows - 1) * BenchmarkConfig.bodySpacing / 2f
        repeat(bodyCount) { i ->
            val x = (i % cols) * BenchmarkConfig.bodySpacing - xOffset
            val y = (i / cols) * BenchmarkConfig.bodySpacing - yOffset
            val bodyDef = BodyDef()
            bodyDef.type = BodyType.DYNAMIC
            bodyDef.position.set(x, y)
            val body = w.createBody(bodyDef)
            val shape = CircleShape()
            shape.radius = BenchmarkConfig.bodyRadius
            val fixtureDef = FixtureDef()
            fixtureDef.shape = shape
            fixtureDef.density = BenchmarkConfig.density
            fixtureDef.friction = BenchmarkConfig.friction
            fixtureDef.restitution = BenchmarkConfig.restitution
            body.createFixture(fixtureDef)
            bodies.add(body)
        }
    }

    override fun step() { world?.step(1f / 60f, 8, 3) }

    override fun teardown() {
        world = null
        bodies.clear()
    }
}
