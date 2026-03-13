import io.github.joaomcl.boks2d.core.*
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.*
import kotlin.math.sqrt

class Boks2DBenchmark : BenchmarkScenario {
    override val name = "boks2d"
    private var world: World? = null
    internal var container: Body? = null
    internal val bodies = mutableListOf<Body>()

    override fun setup(bodyCount: Int) {
        val w = World(WorldDef(gravity = Vec2(0f, BenchmarkConfig.gravityY), enableSleep = false))
        world = w

        val halfSize = BenchmarkConfig.tumblerHalfSize(bodyCount)
        val thick = BenchmarkConfig.wallThickness / 2f
        val wallDef = ShapeDef(density = 0f, friction = BenchmarkConfig.friction)

        val c = w.createBody(BodyDef(type = BodyType.Kinematic, angularVelocity = BenchmarkConfig.tumblerAngularVelocity))
        container = c
        c.createPolygonShape(wallDef, Polygon.makeOffsetBox(halfSize + thick, thick, Vec2(0f,  halfSize + thick)))
        c.createPolygonShape(wallDef, Polygon.makeOffsetBox(halfSize + thick, thick, Vec2(0f, -(halfSize + thick))))
        c.createPolygonShape(wallDef, Polygon.makeOffsetBox(thick, halfSize, Vec2(-(halfSize + thick), 0f)))
        c.createPolygonShape(wallDef, Polygon.makeOffsetBox(thick, halfSize, Vec2( (halfSize + thick), 0f)))

        val cols = sqrt(bodyCount.toDouble()).toInt().coerceAtLeast(1)
        val rows = (bodyCount + cols - 1) / cols
        val xOffset = (cols - 1) * BenchmarkConfig.bodySpacing / 2f
        val yOffset = (rows - 1) * BenchmarkConfig.bodySpacing / 2f
        repeat(bodyCount) { i ->
            val x = (i % cols) * BenchmarkConfig.bodySpacing - xOffset
            val y = (i / cols) * BenchmarkConfig.bodySpacing - yOffset
            val body = w.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(x, y)))
            body.createCircleShape(
                ShapeDef(density = BenchmarkConfig.density, friction = BenchmarkConfig.friction, restitution = BenchmarkConfig.restitution),
                Circle(Vec2(0f, 0f), BenchmarkConfig.bodyRadius)
            )
            bodies.add(body)
        }
    }

    override fun step() { world?.step(1f / 60f, 4) }

    override fun teardown() {
        world?.destroy()
        world = null
        container = null
        bodies.clear()
    }
}
