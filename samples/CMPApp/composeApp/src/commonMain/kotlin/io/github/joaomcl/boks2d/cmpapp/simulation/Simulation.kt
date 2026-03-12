package io.github.joaomcl.boks2d.cmpapp.simulation

import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.core.BodyDef
import io.github.joaomcl.boks2d.core.BodyType
import io.github.joaomcl.boks2d.core.World
import io.github.joaomcl.boks2d.core.WorldDef
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.Circle
import io.github.joaomcl.boks2d.shapes.Polygon
import io.github.joaomcl.boks2d.shapes.ShapeDef
import kotlin.random.Random
import kotlin.time.TimeSource

class Simulation(
    targetBodyCount: Int = 100,
    private val physicsTimestep: Float = 1f / 60f,
    private val subSteps: Int = 4
) {
    private val world = World(WorldDef(gravity = Vec2(0f, -10f)))
    private val dynamicBodies = mutableListOf<DynamicBodyInfo>()
    private val fpsCounter = FpsCounter()

    private var lastFrameTime = 0L
    private var accumulator = 0f

    val walls: List<WallInfo>
    val obstacleStates: List<ShapeState>

    var targetBodyCount: Int = targetBodyCount
        set(value) { field = value.coerceAtLeast(0) }

    val fps: Int get() = fpsCounter.fps
    val bodyCount: Int get() = dynamicBodies.size
    var frameTimeUs: Long = 0L
        private set

    var shapeStates: List<ShapeState> = emptyList()
        private set

    init {

        val leftWall = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(1.0f, 6f)))
        leftWall.createPolygonShape(ShapeDef(density = 0f, friction = 0.3f), Polygon.makeBox(0.5f, 30f))

        val rightWall = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(15.0f, 6f)))
        rightWall.createPolygonShape(ShapeDef(density = 0f, friction = 0.3f), Polygon.makeBox(0.5f, 30f))

        walls = listOf(
            WallInfo(1.0f, 6f, 0.5f, 30f),
            WallInfo(15.0f, 6f, 0.5f, 30f)
        )

        val squareXs = listOf(3.5f, 6.5f, 9.5f, 12.5f)
        val circleXs = listOf(5.0f, 8.0f, 11.0f)
        val squareYs = listOf(9.0f, 6.0f, 3.0f)
        val circleYs = listOf(10.5f, 7.5f, 4.5f, 1.5f)

        val obstacles = mutableListOf<ShapeState>()

        val squareRotation = Rot.fromAngle((kotlin.math.PI / 4).toFloat()) // 45 degrees

        squareYs.forEach { y ->
            squareXs.forEach { x ->
                val body = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(x, y), rotation = squareRotation))
                body.createPolygonShape(
                    ShapeDef(density = 0f, friction = 0.4f, restitution = 0.3f),
                    Polygon.makeBox(OBSTACLE_SIZE, OBSTACLE_SIZE)
                )
                obstacles.add(ShapeState.Box(x, y, squareRotation.angle, OBSTACLE_COLOR, OBSTACLE_SIZE, OBSTACLE_SIZE))
            }
        }

        circleYs.forEach { y ->
            circleXs.forEach { x ->
                val body = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(x, y)))
                body.createCircleShape(
                    ShapeDef(density = 0f, friction = 0.4f, restitution = 0.3f),
                    Circle(Vec2(0f, 0f), OBSTACLE_SIZE)
                )
                obstacles.add(ShapeState.Circle(x, y, 0f, OBSTACLE_COLOR, OBSTACLE_SIZE))
            }
        }

        obstacleStates = obstacles
    }

    fun update(frameTimeMillis: Long) {
        if (lastFrameTime == 0L) {
            lastFrameTime = frameTimeMillis
            return
        }

        val deltaTime = ((frameTimeMillis - lastFrameTime) / 1000f).coerceAtMost(MAX_DELTA_TIME)
        lastFrameTime = frameTimeMillis
        val updateStart = TimeSource.Monotonic.markNow()
        accumulator += deltaTime

        while (accumulator >= physicsTimestep) {
            world.step(physicsTimestep, subSteps)
            accumulator -= physicsTimestep
        }

        // remove bodies that fell below the screen
        val iter = dynamicBodies.iterator()
        while (iter.hasNext()) {
            val info = iter.next()
            if (info.body.position.y < EXIT_Y) {
                world.destroyBody(info.body)
                iter.remove()
            }
        }

        // spawn to maintain target count
        val needed = targetBodyCount - dynamicBodies.size
        repeat(needed.coerceAtMost(SPAWN_PER_FRAME)) { spawnBody() }

        updateStates()
        frameTimeUs = updateStart.elapsedNow().inWholeMicroseconds
        fpsCounter.frame()
    }

    fun destroy() {
        world.destroy()
    }

    private fun spawnBody() {
        val x = Random.nextFloat() * 10f + 3f
        val colorIndex = Random.nextInt(BODY_COLORS.size)

        if (Random.nextBoolean()) {
            val body = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(x, SPAWN_Y)))
            body.createCircleShape(
                ShapeDef(density = 1f, friction = 0.3f, restitution = 0.4f),
                Circle(Vec2(0f, 0f), BODY_RADIUS)
            )
            dynamicBodies.add(DynamicBodyInfo(body, BODY_COLORS[colorIndex], isCircle = true, size = BODY_RADIUS))
        } else {
            val body = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(x, SPAWN_Y)))
            body.createPolygonShape(
                ShapeDef(density = 1f, friction = 0.4f, restitution = 0.2f),
                Polygon.makeBox(BODY_HALF_SIZE, BODY_HALF_SIZE)
            )
            dynamicBodies.add(DynamicBodyInfo(body, BODY_COLORS[colorIndex], isCircle = false, size = BODY_HALF_SIZE))
        }
    }

    private fun updateStates() {
        shapeStates = dynamicBodies.map { info ->
            val pos = info.body.position
            val angle = info.body.angle
            if (info.isCircle) {
                ShapeState.Circle(pos.x, pos.y, angle, info.color, info.size)
            } else {
                ShapeState.Box(pos.x, pos.y, angle, info.color, info.size, info.size)
            }
        }
    }

    private data class DynamicBodyInfo(
        val body: Body,
        val color: Long,
        val isCircle: Boolean,
        val size: Float
    )

    data class WallInfo(
        val x: Float,
        val y: Float,
        val halfWidth: Float,
        val halfHeight: Float
    )

    companion object Companion {
        const val OBSTACLE_SIZE = 0.45f
        private const val OBSTACLE_COLOR = 0xFF37474F

        private const val BODY_HALF_SIZE = 0.2f
        private const val BODY_RADIUS = 0.2f

        private const val SPAWN_Y = 22f
        private const val EXIT_Y = -20f
        private const val SPAWN_PER_FRAME = 5

        private const val MAX_DELTA_TIME = 0.25f

        private val BODY_COLORS = listOf(
            0xFFE57373L, // Red
            0xFF81C784L, // Green
            0xFF64B5F6L, // Blue
            0xFFFFD54FL, // Yellow
            0xFFBA68C8L, // Purple
            0xFFFF8A65L, // Orange
            0xFF4DD0E1L, // Cyan
            0xFFF06292L, // Pink
            0xFFAED581L, // Light Green
            0xFF7986CBL, // Indigo
        )
    }
}
