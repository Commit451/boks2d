package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.collision.CastOutput
import io.github.joaomcl.boks2d.core.*
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.*
import kotlin.math.PI
import kotlin.test.*

class ShapeTest {
    private lateinit var world: World
    private lateinit var body: Body
    private lateinit var shape: Shape

    @BeforeTest
    fun setup() {
        world = World(WorldDef())
        world.userData = 99L
        body = world.createBody(BodyDef(type = BodyType.Dynamic))
        shape = body.createCircleShape(
            ShapeDef(density = 1f, friction = 0.6f, restitution = 0.3f),
            Circle(Vec2.Zero, 1f)
        )
    }

    @AfterTest
    fun teardown() {
        world.destroy()
    }

    @Test
    fun testIsValid() {
        assertTrue(shape.isValid)
    }

    @Test
    fun testIsValidAfterWorldDestroy() {
        val localWorld = World(WorldDef())
        val localBody = localWorld.createBody(BodyDef(type = BodyType.Dynamic))
        val localShape = localBody.createCircleShape(
            ShapeDef(density = 1f),
            Circle(Vec2.Zero, 1f)
        )
        assertTrue(localShape.isValid)
        localWorld.destroy()
        assertFalse(localShape.isValid)
    }

    @Test
    fun testIsSensor() {
        assertFalse(shape.isSensor)
        val sensorShape = body.createCircleShape(
            ShapeDef(isSensor = true),
            Circle(Vec2(3f, 0f), 0.5f)
        )
        assertTrue(sensorShape.isSensor)
    }

    @Test
    fun testDensityGetSet() {
        assertEquals(1f, shape.density, 0.001f)
        shape.density = 2f
        assertEquals(2f, shape.density, 0.001f)
    }

    @Test
    fun testSetDensityWithMassUpdate() {
        val massBefore = body.mass
        shape.setDensity(5f, updateBodyMass = true)
        assertTrue(body.mass > massBefore)
    }

    @Test
    fun testFrictionGetSet() {
        assertEquals(0.6f, shape.friction, 0.001f)
        shape.friction = 0.9f
        assertEquals(0.9f, shape.friction, 0.001f)
    }

    @Test
    fun testRestitutionGetSet() {
        assertEquals(0.3f, shape.restitution, 0.001f)
        shape.restitution = 0.8f
        assertEquals(0.8f, shape.restitution, 0.001f)
    }

    @Test
    fun testFilterGetSet() {
        val filter = shape.filter
        shape.filter = Filter(categoryBits = 0x0002u, maskBits = 0x0004u, groupIndex = 1)
        assertEquals(0x0002u, shape.filter.categoryBits)
        assertEquals(0x0004u, shape.filter.maskBits)
        assertEquals(1, shape.filter.groupIndex)
        // Original filter was the default
        assertEquals(Filter.Default.categoryBits, filter.categoryBits)
    }

    @Test
    fun testTestPoint() {
        assertTrue(shape.testPoint(Vec2(0.5f, 0f)))
        assertFalse(shape.testPoint(Vec2(5f, 0f)))
    }

    @Test
    fun testShapeAABB() {
        val aabb = shape.aabb
        assertTrue(aabb.upperBound.x > aabb.lowerBound.x)
        assertTrue(aabb.upperBound.y > aabb.lowerBound.y)
        // Unit circle at origin → AABB approximately [-1,-1] to [1,1]
        assertEquals(-1f, aabb.lowerBound.x, 0.1f)
        assertEquals(-1f, aabb.lowerBound.y, 0.1f)
        assertEquals(1f, aabb.upperBound.x, 0.1f)
        assertEquals(1f, aabb.upperBound.y, 0.1f)
    }

    @Test
    fun testShapeType() {
        assertEquals(ShapeType.Circle, shape.type)
    }

    @Test
    fun testShapeBody() {
        val shapeBody = shape.body
        assertTrue(shapeBody.isValid)
        // Shape was created on the Dynamic body in setup — verify type and shape count
        assertEquals(BodyType.Dynamic, shapeBody.type)
        assertEquals(1, shapeBody.shapeCount)
    }

    @Test
    fun testDestroyShape() {
        val localWorld = World(WorldDef())
        val localBody = localWorld.createBody(BodyDef(type = BodyType.Dynamic))
        val localShape = localBody.createCircleShape(
            ShapeDef(density = 1f),
            Circle(Vec2.Zero, 1f)
        )
        assertTrue(localShape.isValid)
        localShape.destroy()
        assertFalse(localShape.isValid)
        localWorld.destroy()
    }

    @Test
    fun testEnableSensorEventsToggle() {
        // Initially disabled (ShapeDef default enableSensorEvents = false)
        assertFalse(shape.areSensorEventsEnabled)
        shape.enableSensorEvents(true)
        assertTrue(shape.areSensorEventsEnabled)
        shape.enableSensorEvents(false)
        assertFalse(shape.areSensorEventsEnabled)
    }

    @Test
    fun testEnableContactEventsToggle() {
        // Initially disabled (ShapeDef default enableContactEvents = false)
        assertFalse(shape.areContactEventsEnabled)
        shape.enableContactEvents(true)
        assertTrue(shape.areContactEventsEnabled)
        shape.enableContactEvents(false)
        assertFalse(shape.areContactEventsEnabled)
    }

    @Test
    fun testEnableHitEventsToggle() {
        // Initially disabled (ShapeDef default enableHitEvents = false)
        assertFalse(shape.areHitEventsEnabled)
        shape.enableHitEvents(true)
        assertTrue(shape.areHitEventsEnabled)
        shape.enableHitEvents(false)
        assertFalse(shape.areHitEventsEnabled)
    }

    @Test
    fun testEnablePreSolveEventsToggle() {
        // Initially disabled (ShapeDef default enablePreSolveEvents = false)
        assertFalse(shape.arePreSolveEventsEnabled)
        shape.enablePreSolveEvents(true)
        assertTrue(shape.arePreSolveEventsEnabled)
        shape.enablePreSolveEvents(false)
        assertFalse(shape.arePreSolveEventsEnabled)
    }

    @Test
    fun testGetCircle() {
        val circle = shape.getCircle()
        assertEquals(1f, circle.radius, 0.001f)
        assertEquals(0f, circle.center.x, 0.001f)
        assertEquals(0f, circle.center.y, 0.001f)
    }

    @Test
    fun testSetCircle() {
        val newCircle = Circle(Vec2(0.5f, 0.5f), 2f)
        shape.setCircle(newCircle)
        val retrieved = shape.getCircle()
        assertEquals(2f, retrieved.radius, 0.001f)
        assertEquals(0.5f, retrieved.center.x, 0.001f)
        assertEquals(0.5f, retrieved.center.y, 0.001f)
    }

    @Test
    fun testGetPolygonAndSetPolygon() {
        val polyBody = world.createBody(BodyDef(type = BodyType.Dynamic))
        val polygon = Polygon.makeBox(1f, 1f)
        val polyShape = polyBody.createPolygonShape(ShapeDef(density = 1f), polygon)
        assertEquals(ShapeType.Polygon, polyShape.type)
        val retrieved = polyShape.getPolygon()
        // Polygon is non-nullable; vertices are the real assertions.
        // makeBox produces exactly 4 vertices
        assertEquals(4, retrieved.vertices.size)
        // makeBox(1f,1f) has half-extents 1: all vertices in [-1,1]×[-1,1]
        assertTrue(retrieved.vertices.all { it.x in -1f..1f && it.y in -1f..1f })

        // Set a new polygon
        val newPolygon = Polygon.makeBox(2f, 2f)
        polyShape.setPolygon(newPolygon)
        val updated = polyShape.getPolygon()
        // Polygon is non-nullable; vertices are the real assertions.
        assertEquals(4, updated.vertices.size)
        // makeBox(2f,2f) has half-extents 2: all vertices in [-2,2]×[-2,2]
        assertTrue(updated.vertices.all { it.x in -2f..2f && it.y in -2f..2f })
    }

    @Test
    fun testGetCapsuleAndSetCapsule() {
        val capBody = world.createBody(BodyDef(type = BodyType.Dynamic))
        val capsule = Capsule(Vec2(-1f, 0f), Vec2(1f, 0f), 0.5f)
        val capShape = capBody.createCapsuleShape(ShapeDef(density = 1f), capsule)
        assertEquals(ShapeType.Capsule, capShape.type)
        val retrieved = capShape.getCapsule()
        assertEquals(0.5f, retrieved.radius, 0.001f)
        assertEquals(-1f, retrieved.center1.x, 0.001f)
        assertEquals(0f, retrieved.center1.y, 0.001f)
        assertEquals(1f, retrieved.center2.x, 0.001f)
        assertEquals(0f, retrieved.center2.y, 0.001f)

        // Set a new capsule
        val newCapsule = Capsule(Vec2(0f, -2f), Vec2(0f, 2f), 1f)
        capShape.setCapsule(newCapsule)
        val updated = capShape.getCapsule()
        assertEquals(1f, updated.radius, 0.001f)
        assertEquals(0f, updated.center1.x, 0.001f)
        assertEquals(-2f, updated.center1.y, 0.001f)
        assertEquals(0f, updated.center2.x, 0.001f)
        assertEquals(2f, updated.center2.y, 0.001f)
    }

    @Test
    fun testGetSegmentAndSetSegment() {
        val segBody = world.createBody(BodyDef(type = BodyType.Static))
        val segment = Segment(Vec2(0f, -1f), Vec2(0f, 1f))
        val segShape = segBody.createSegmentShape(ShapeDef(), segment)
        assertEquals(ShapeType.Segment, segShape.type)
        val retrieved = segShape.getSegment()
        assertEquals(-1f, retrieved.point1.y, 0.001f)
        assertEquals(1f, retrieved.point2.y, 0.001f)

        // Set a new segment
        val newSegment = Segment(Vec2(-5f, 0f), Vec2(5f, 0f))
        segShape.setSegment(newSegment)
        val updated = segShape.getSegment()
        assertEquals(-5f, updated.point1.x, 0.001f)
        assertEquals(5f, updated.point2.x, 0.001f)
    }

    @Test
    fun testRayCast() {
        // Cast a ray from left toward the circle at the origin
        val result: CastOutput = shape.rayCast(Vec2(-5f, 0f), Vec2(10f, 0f))
        assertTrue(result.hit)
        assertTrue(result.fraction in 0f..1f)
    }

    @Test
    fun testGetClosestPoint() {
        // The closest point on a unit circle at origin to (5,0) should be near (1,0)
        val closest = shape.getClosestPoint(Vec2(5f, 0f))
        assertEquals(1f, closest.x, 0.001f)
        assertEquals(0f, closest.y, 0.001f)
    }

    @Test
    fun testShapeContactCount() {
        assertEquals(0, shape.contactCount)
    }

    @Test
    fun testShapeGetContactData() {
        val contacts = shape.getContactData()
        assertTrue(contacts.isEmpty())
    }

    @Test
    fun testSensorCount() {
        assertEquals(0, shape.sensorCount)
    }

    @Test
    fun testGetSensorOverlaps() {
        val overlaps = shape.getSensorOverlaps()
        assertTrue(overlaps.isEmpty())
    }

    // Additional API tests

    @Test
    fun testWorld() {
        val shapeWorld = shape.world
        assertTrue(shapeWorld.isValid)
        assertEquals(99L, shapeWorld.userData)
    }

    @Test
    fun testUserDataGetSet() {
        assertEquals(0L, shape.userData)
        shape.userData = 555L
        assertEquals(555L, shape.userData)
        shape.userData = 0L
        assertEquals(0L, shape.userData)
    }

    @Test
    fun testUserDataAsMapKey() {
        val shapeMap = mutableMapOf<Long, String>()
        shape.userData = 777L
        shapeMap[shape.userData] = "GroundShape"
        assertEquals("GroundShape", shapeMap[777L])
    }

    @Test
    fun testMaterialGetSet() {
        assertEquals(0, shape.material)
        shape.material = 42
        assertEquals(42, shape.material)
        shape.material = 0
        assertEquals(0, shape.material)
    }

    @Test
    fun testSurfaceMaterialGetSet() {
        val initial = shape.surfaceMaterial
        // Default SurfaceMaterial: friction=0.6, rollingResistance=0, tangentSpeed=0
        assertEquals(0.6f, initial.friction, 0.001f)
        assertEquals(0f, initial.rollingResistance, 0.001f)
        assertEquals(0f, initial.tangentSpeed, 0.001f)

        val newMaterial = SurfaceMaterial(
            friction = 0.8f,
            restitution = 0.5f,
            rollingResistance = 0.1f,
            tangentSpeed = 2f
        )
        shape.surfaceMaterial = newMaterial

        val retrieved = shape.surfaceMaterial
        assertEquals(0.8f, retrieved.friction, 0.001f)
        assertEquals(0.5f, retrieved.restitution, 0.001f)
        assertEquals(0.1f, retrieved.rollingResistance, 0.001f)
        assertEquals(2f, retrieved.tangentSpeed, 0.001f)
    }

    @Test
    fun testGetChainSegment() {
        // Create a chain and get its segments
        // Non-loop chains need at least 4 points (count = n - 3)
        val chainBody = world.createBody(BodyDef(type = BodyType.Static))
        val chain = chainBody.createChain(
            ChainDef(
                points = listOf(Vec2(0f, 0f), Vec2(1f, 0f), Vec2(2f, 0f), Vec2(3f, 0f)),
                isLoop = false
            )
        )
        // 4 points non-loop → segment count = n - 3 = 1
        val segments = chain.getSegments()
        assertEquals(1, segments.size)

        // Each segment should be able to return its chain segment data
        val firstSegment = segments[0]
        val chainSegment = firstSegment.getChainSegment()
        // ChainSegment is non-nullable; verify the segment endpoints lie within the chain's point range.
        // Chain runs (0,0)→(1,0)→(2,0)→(3,0); the one segment should be within that range.
        assertTrue(chainSegment.segment.point1.x in 0f..3f, "Segment point1.x should be within chain range")
        assertTrue(chainSegment.segment.point2.x in 0f..3f, "Segment point2.x should be within chain range")
        assertEquals(0f, chainSegment.segment.point1.y, 0.001f)
        assertEquals(0f, chainSegment.segment.point2.y, 0.001f)
    }

    @Test
    fun testGetParentChain() {
        // Create a chain
        // Non-loop chains need at least 4 points (count = n - 3)
        val chainBody = world.createBody(BodyDef(type = BodyType.Static))
        val chain = chainBody.createChain(
            ChainDef(
                points = listOf(Vec2(0f, 0f), Vec2(1f, 0f), Vec2(2f, 0f), Vec2(3f, 0f)),
                isLoop = false
            )
        )
        // 4 points non-loop → segment count = n - 3 = 1
        val segments = chain.getSegments()
        assertEquals(1, segments.size)

        // Each segment should have a parent chain
        val parentChain = segments[0].getParentChain()
        assertNotNull(parentChain)
        assertTrue(parentChain.isValid)
        assertEquals(1, parentChain.segmentCount)
    }

    @Test
    fun testGetParentChainNullForNonChainShape() {
        // Regular shapes (not part of a chain) should return null
        val parentChain = shape.getParentChain()
        assertNull(parentChain)
    }

    @Test
    fun testGetMassData() {
        val massData = shape.getMassData()
        // Circle radius=1, density=1 → mass = π * r² * density = π
        assertEquals(PI.toFloat(), massData.mass, 0.1f)
        // Solid disk: I = 0.5 * m * r² = 0.5 * π ≈ 1.5708
        assertEquals(PI.toFloat() / 2f, massData.rotationalInertia, 0.1f)
    }

    @Test
    fun testGetMassDataDifferentDensities() {
        val lowDensityShape = body.createCircleShape(
            ShapeDef(density = 0.5f),
            Circle(Vec2(3f, 0f), 1f)
        )
        val highDensityShape = body.createCircleShape(
            ShapeDef(density = 5f),
            Circle(Vec2(6f, 0f), 1f)
        )

        val lowMass = lowDensityShape.getMassData()
        val highMass = highDensityShape.getMassData()

        assertTrue(highMass.mass > lowMass.mass)
    }
}
