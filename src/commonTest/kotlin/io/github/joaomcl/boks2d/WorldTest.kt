package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.collision.*
import io.github.joaomcl.boks2d.core.*
import io.github.joaomcl.boks2d.joints.*
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.*
import kotlin.test.*

class WorldTest {
    private lateinit var world: World

    @BeforeTest
    fun setup() {
        world = World(WorldDef(gravity = Vec2(0f, -10f)))
    }

    @AfterTest
    fun teardown() {
        world.destroy()
    }

    @Test
    fun testWorldCreation() {
        val w = World(WorldDef())
        assertTrue(w.isValid)
        w.destroy()
    }

    @Test
    fun testStep() {
        val body = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(0f, 10f)))
        body.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 0.5f))
        val initialY = body.position.y
        repeat(60) { world.step(1f / 60f, 4) }
        assertTrue(body.position.y < initialY, "Dynamic body should fall under gravity after simulation steps")
    }

    @Test
    fun testCreateBody() {
        val body = world.createBody(BodyDef(type = BodyType.Dynamic))
        assertEquals(BodyType.Dynamic, body.type)
    }

    @Test
    fun testDestroyBody() {
        val body = world.createBody(BodyDef())
        world.destroyBody(body)
        // Body handle must be invalid immediately after destroy, before the next step
        assertFalse(body.isValid, "Body should be invalid immediately after destroyBody")
        world.step(1f / 60f, 1)
    }

    @Test
    fun testGravityGetSet() {
        assertEquals(-10f, world.gravity.y, 0.001f)
        world.gravity = Vec2(1f, 2f)
        assertEquals(1f, world.gravity.x, 0.001f)
        assertEquals(2f, world.gravity.y, 0.001f)
    }

    @Test
    fun testCreateRevoluteJoint() {
        val bodyA = world.createBody(BodyDef(type = BodyType.Static))
        val bodyB = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(2f, 0f)))
        bodyB.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 0.5f))
        val joint = world.createRevoluteJoint(RevoluteJointDef(bodyA = bodyA, bodyB = bodyB))
        assertEquals(JointType.Revolute, joint.type)
    }

    @Test
    fun testCreateDistanceJoint() {
        val bodyA = world.createBody(BodyDef(type = BodyType.Static))
        val bodyB = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(2f, 0f)))
        bodyB.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 0.5f))
        val joint = world.createDistanceJoint(DistanceJointDef(bodyA = bodyA, bodyB = bodyB, length = 2f))
        assertEquals(JointType.Distance, joint.type)
    }

    @Test
    fun testCreateWeldJoint() {
        val bodyA = world.createBody(BodyDef(type = BodyType.Static))
        val bodyB = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(2f, 0f)))
        bodyB.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 0.5f))
        val joint = world.createWeldJoint(WeldJointDef(bodyA = bodyA, bodyB = bodyB))
        assertEquals(JointType.Weld, joint.type)
    }

    @Test
    fun testCreateMotorJoint() {
        val bodyA = world.createBody(BodyDef(type = BodyType.Static))
        val bodyB = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(2f, 0f)))
        bodyB.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 0.5f))
        val joint = world.createMotorJoint(MotorJointDef(bodyA = bodyA, bodyB = bodyB))
        assertEquals(JointType.Motor, joint.type)
    }

    @Test
    fun testCreateMouseJoint() {
        val bodyA = world.createBody(BodyDef(type = BodyType.Static))
        val bodyB = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(2f, 0f)))
        bodyB.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 0.5f))
        val joint = world.createMouseJoint(MouseJointDef(bodyA = bodyA, bodyB = bodyB, target = Vec2(1f, 0f)))
        assertEquals(JointType.Mouse, joint.type)
    }

    @Test
    fun testCreatePrismaticJoint() {
        val bodyA = world.createBody(BodyDef(type = BodyType.Static))
        val bodyB = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(2f, 0f)))
        bodyB.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 0.5f))
        val joint = world.createPrismaticJoint(PrismaticJointDef(bodyA = bodyA, bodyB = bodyB, localAxisA = Vec2(1f, 0f)))
        assertEquals(JointType.Prismatic, joint.type)
    }

    @Test
    fun testCreateWheelJoint() {
        val bodyA = world.createBody(BodyDef(type = BodyType.Static))
        val bodyB = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(2f, 0f)))
        bodyB.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 0.5f))
        val joint = world.createWheelJoint(WheelJointDef(bodyA = bodyA, bodyB = bodyB, localAxisA = Vec2(0f, 1f)))
        assertEquals(JointType.Wheel, joint.type)
    }

    @Test
    fun testDestroyJoint() {
        val bodyA = world.createBody(BodyDef(type = BodyType.Static))
        val bodyB = world.createBody(BodyDef(type = BodyType.Dynamic))
        bodyB.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 0.5f))
        val joint = world.createRevoluteJoint(RevoluteJointDef(bodyA = bodyA, bodyB = bodyB))
        world.destroyJoint(joint)
        assertFalse(joint.isValid, "Joint should be invalid after destroy")
        world.step(1f / 60f, 1)
    }

    @Test
    fun testCastRayClosest() {
        val body = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(5f, 0f)))
        body.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 1f))
        val result = world.castRayClosest(Vec2(0f, 0f), Vec2(10f, 0f))
        assertTrue(result.hit)
        // Circle at x=5, radius=1: hit point should be near x=4 (near surface)
        assertEquals(4f, result.point.x, 0.1f)
        assertTrue(result.fraction in 0f..1f)
    }

    @Test
    fun testGetContactEvents() {
        val ground = world.createBody(BodyDef(type = BodyType.Static))
        ground.createPolygonShape(ShapeDef(enableContactEvents = true), Polygon.makeBox(10f, 1f))
        val box = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(0f, 2f)))
        box.createPolygonShape(ShapeDef(enableContactEvents = true, density = 1f), Polygon.makeBox(1f, 1f))
        var hasBeginEvent = false
        repeat(120) {
            world.step(1f / 60f, 4)
            if (world.getContactEvents().beginEvents.isNotEmpty()) hasBeginEvent = true
        }
        // assertNotNull is redundant: getContactEvents() always returns a non-null object.
        // The meaningful assertion is that a begin event was actually generated.
        assertTrue(hasBeginEvent, "Should have received contact begin events after collision")
    }

    @Test
    fun testGetSensorEvents() {
        val sensor = world.createBody(BodyDef(type = BodyType.Static))
        sensor.createCircleShape(ShapeDef(isSensor = true, enableSensorEvents = true), Circle(Vec2.Zero, 2f))
        val box = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(0f, 5f)))
        box.createCircleShape(ShapeDef(enableSensorEvents = true, density = 1f), Circle(Vec2.Zero, 0.5f))
        var hasBeginEvent = false
        repeat(120) {
            world.step(1f / 60f, 4)
            if (world.getSensorEvents().beginEvents.isNotEmpty()) hasBeginEvent = true
        }
        assertTrue(hasBeginEvent)
    }

    @Test
    fun testIsValid() {
        assertTrue(world.isValid)
    }

    @Test
    fun testIsValidAfterDestroy() {
        val localWorld = World(WorldDef())
        assertTrue(localWorld.isValid)
        localWorld.destroy()
        assertFalse(localWorld.isValid)
    }

    @Test
    fun testIsSleepingEnabledGetSet() {
        val initial = world.isSleepingEnabled
        assertTrue(initial)
        world.isSleepingEnabled = false
        assertFalse(world.isSleepingEnabled)
        world.isSleepingEnabled = true
        assertTrue(world.isSleepingEnabled)
    }

    @Test
    fun testIsContinuousEnabledGetSet() {
        val initial = world.isContinuousEnabled
        assertTrue(initial)
        world.isContinuousEnabled = false
        assertFalse(world.isContinuousEnabled)
        world.isContinuousEnabled = true
        assertTrue(world.isContinuousEnabled)
    }

    @Test
    fun testRestitutionThresholdGetSet() {
        val initial = world.restitutionThreshold
        assertTrue(initial >= 0f)
        world.restitutionThreshold = 2f
        assertEquals(2f, world.restitutionThreshold, 0.001f)
    }

    @Test
    fun testHitEventThresholdGetSet() {
        val initial = world.hitEventThreshold
        assertTrue(initial >= 0f)
        world.hitEventThreshold = 5f
        assertEquals(5f, world.hitEventThreshold, 0.001f)
    }

    @Test
    fun testMaximumLinearSpeedGetSet() {
        val initial = world.maximumLinearSpeed
        assertTrue(initial > 0f)
        world.maximumLinearSpeed = 100f
        assertEquals(100f, world.maximumLinearSpeed, 0.001f)
    }

    @Test
    fun testSetContactTuning() {
        world.setContactTuning(hertz = 30f, dampingRatio = 1f, pushSpeed = 3f)
        // Smoke test: setContactTuning has no observable getter, so we only verify it doesn't
        // crash or corrupt the world handle. Behavioral effects would require a contact scenario.
        assertTrue(world.isValid)
    }

    @Test
    fun testExplode() {
        // Create a dynamic body near the explosion center
        val body = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(2f, 0f)))
        body.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 0.5f))
        val posBefore = body.position

        // Need to step so the body is fully integrated
        world.step(1f / 60f, 4)

        // Explode from origin with large impulse
        world.explode(ExplosionDef(position = Vec2(0f, 0f), radius = 10f, impulsePerLength = 100f))
        world.step(1f / 60f, 4)

        // The body should have moved away from the explosion
        val posAfter = body.position
        val dx = posAfter.x - posBefore.x
        // The explosion should push the body in the +x direction (body is at x=2, explosion at x=0)
        assertTrue(dx > 0f, "Body should have moved in +x direction after explosion from origin")
    }

    @Test
    fun testAwakeBodyCount() {
        assertEquals(0, world.awakeBodyCount) // Empty world should have zero awake bodies
        // Create a dynamic body, it should be awake
        val body = world.createBody(BodyDef(type = BodyType.Dynamic))
        body.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 0.5f))
        world.step(1f / 60f, 4)
        assertTrue(world.awakeBodyCount >= 1)
    }

    @Test
    fun testGetBodyEvents() {
        val body = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(0f, 10f)))
        body.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 0.5f))
        body.userData = 77L
        world.step(1f / 60f, 4)
        val events = world.getBodyEvents()
        // A falling dynamic body should generate a move event for itself
        assertTrue(events.moveEvents.isNotEmpty())
        assertTrue(
            events.moveEvents.any { it.body.userData == 77L },
            "Move events should include the falling body (identified by userData)"
        )
    }

    @Test
    fun testGetCounters() {
        val body = world.createBody(BodyDef(type = BodyType.Dynamic))
        body.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 0.5f))
        world.step(1f / 60f, 4)
        val counters = world.getCounters()
        // Counters is non-nullable; bodyCount/shapeCount are the real assertions.
        // At least one body (the dynamic one we created; there could also be others)
        assertTrue(counters.bodyCount >= 1)
        assertTrue(counters.shapeCount >= 1)
    }

    @Test
    fun testCreateFilterJoint() {
        val bodyA = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(0f, 0f)))
        bodyA.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 0.5f))
        val bodyB = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(1f, 0f)))
        bodyB.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 0.5f))

        val filterJoint = world.createFilterJoint(FilterJointDef(bodyA = bodyA, bodyB = bodyB))
        // Joint is non-nullable; isValid is the real assertion.
        assertTrue(filterJoint.isValid)

        // Verify it can be destroyed without issues
        world.destroyJoint(filterJoint)
        world.step(1f / 60f, 1)
    }

    // Query methods with callbacks

    @Test
    fun testOverlapAABB() {
        val body = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(5f, 5f)))
        val expectedShape = body.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 1f))

        val aabb = AABB(lowerBound = Vec2(4f, 4f), upperBound = Vec2(6f, 6f))
        var foundShapes = 0
        var foundShape: Shape? = null
        world.overlapAABB(aabb) { shape ->
            foundShapes++
            foundShape = shape
            true // Continue query
        }
        // Stats return type is non-nullable; foundShapes/foundShape are the real assertions.
        assertEquals(1, foundShapes)
        // Verify the found shape's body is at position (5, 5)
        val shape = assertNotNull(foundShape)
        assertEquals(5f, shape.body.position.x, 0.01f)
        assertEquals(5f, shape.body.position.y, 0.01f)
    }

    @Test
    fun testOverlapAABBNoHit() {
        val body = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(100f, 100f)))
        body.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 1f))

        val aabb = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(1f, 1f))
        var foundShapes = 0
        world.overlapAABB(aabb) { _ ->
            foundShapes++
            true
        }
        assertEquals(0, foundShapes)
    }

    @Test
    fun testOverlapAABBStopEarly() {
        // Create multiple shapes
        repeat(5) { i ->
            val body = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(i.toFloat(), 0f)))
            body.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 0.3f))
        }

        val aabb = AABB(lowerBound = Vec2(-1f, -1f), upperBound = Vec2(10f, 1f))
        var foundShapes = 0
        world.overlapAABB(aabb) { _ ->
            foundShapes++
            foundShapes < 2 // Stop after 2 shapes
        }
        assertEquals(2, foundShapes)
    }

    @Test
    fun testOverlapShape() {
        val body = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(5f, 0f)))
        body.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 1f))

        // ShapeProxy uses points in world space
        val proxy = ShapeProxy(
            points = listOf(Vec2(5f, 0f)),
            radius = 2f
        )
        var foundShapes = 0
        var foundShape: Shape? = null
        world.overlapShape(proxy) { shape ->
            foundShapes++
            foundShape = shape
            true
        }
        // Stats return type is non-nullable; foundShapes/foundShape are the real assertions.
        assertEquals(1, foundShapes)
        // Verify the found shape's body is at position (5, 0)
        val shape = assertNotNull(foundShape)
        assertEquals(5f, shape.body.position.x, 0.01f)
    }

    @Test
    fun testCastRayWithCallback() {
        val body = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(5f, 0f)))
        body.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 1f))

        var hitCount = 0
        world.castRay(
            origin = Vec2(0f, 0f),
            translation = Vec2(10f, 0f)
        ) { shape, point, normal, fraction ->
            hitCount++
            assertTrue(shape.isValid)
            // Circle at (5,0) radius 1: ray from (0,0) hits near the near surface at x≈4
            assertEquals(4f, point.x, 0.2f)
            assertEquals(0f, point.y, 0.1f)
            assertTrue(normal.x < 0f, "Normal should point back toward ray origin")
            assertTrue(fraction in 0f..1f)
            1f // Don't clip, continue
        }
        // Stats return type is non-nullable; hitCount is the real assertion.
        assertTrue(hitCount >= 1)
    }

    @Test
    fun testCastRayClipping() {
        // Create two shapes in a line
        val body1 = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(3f, 0f)))
        body1.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 0.5f))
        val body2 = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(7f, 0f)))
        body2.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 0.5f))

        var hitCount = 0
        world.castRay(
            origin = Vec2(0f, 0f),
            translation = Vec2(10f, 0f)
        ) { _, _, _, fraction ->
            hitCount++
            fraction // Clip at this hit
        }
        // Returning `fraction` from the callback clips the ray to that fraction, so the second
        // circle (further away) must NOT be reached. hitCount must be exactly 1.
        // ">= 1" would pass even if clipping was broken and both shapes were hit.
        assertEquals(1, hitCount, "Returning fraction should clip the ray and stop at the first hit")
    }

    @Test
    fun testCastShape() {
        val body = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(5f, 0f)))
        body.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 1f))

        // ShapeProxy uses points in world space - start at -5,0 and cast toward 10,0
        val proxy = ShapeProxy(
            points = listOf(Vec2(-5f, 0f)),
            radius = 0.5f
        )
        var hitCount = 0
        world.castShape(
            proxy = proxy,
            translation = Vec2(15f, 0f)
        ) { shape, point, normal, fraction ->
            hitCount++
            assertTrue(shape.isValid)
            1f
        }
        // Stats return type is non-nullable; hitCount is the real assertion.
        assertTrue(hitCount >= 1)
    }

    @Test
    fun testCastMover() {
        // Create a ground
        val ground = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(0f, -5f)))
        ground.createPolygonShape(ShapeDef(), Polygon.makeBox(10f, 1f))

        val mover = Capsule(Vec2(0f, 0f), Vec2(0f, 1f), 0.5f)
        val fraction = world.castMover(mover, Vec2(0f, -10f))
        // Should hit the ground before reaching full translation
        assertTrue(fraction < 1f)
    }

    @Test
    fun testCastMoverNoHit() {
        val mover = Capsule(Vec2(0f, 0f), Vec2(0f, 1f), 0.5f)
        val fraction = world.castMover(mover, Vec2(1f, 0f))
        // No obstacles, should return 1.0
        assertEquals(1f, fraction, 0.001f)
    }

    @Test
    fun testCollideMover() {
        // Ground: box at y=0, halfHeight=1 → top surface at y=1
        val ground = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(0f, 0f)))
        ground.createPolygonShape(ShapeDef(), Polygon.makeBox(50f, 1f))

        // Mover: center1=(0, 1.1) is ABOVE the surface (y=1), radius=0.3
        // → distance(center1, surface) = 0.1 < radius(0.3) → 0.2m penetration
        // → GJK normal is well-defined: (0, 1)
        val mover = Capsule(Vec2(0f, 1.1f), Vec2(0f, 1.8f), 0.3f)
        var planeCount = 0
        world.collideMover(mover) { shape, planeResult ->
            planeCount++
            assertTrue(shape.isValid)
            // planeResult cannot be null — its .hit field is accessed on the same line,
            // so assertNotNull would be a tautology and is removed.
            assertTrue(planeResult.hit)
            true
        }
        assertTrue(planeCount >= 1, "Mover straddling ground surface should produce at least one collision plane")
    }

    // Callbacks

    @Test
    fun testSetCustomFilterCallback() {
        var callbackInvoked = false
        world.setCustomFilterCallback { shapeA, shapeB ->
            callbackInvoked = true
            assertTrue(shapeA.isValid)
            assertTrue(shapeB.isValid)
            true // Allow contact
        }

        // Create two bodies that will collide
        val body1 = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(0f, 2f)))
        body1.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 0.5f))
        val body2 = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(0f, 0f)))
        body2.createPolygonShape(ShapeDef(), Polygon.makeBox(5f, 0.5f))

        repeat(60) { world.step(1f / 60f, 4) }
        assertTrue(callbackInvoked)

        // Clear callback
        world.setCustomFilterCallback(null)
    }

    @Test
    fun testSetCustomFilterCallbackDisablesContact() {
        world.setCustomFilterCallback { _, _ -> false } // Disable all contacts

        val body1 = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(0f, 5f)))
        body1.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 0.5f))
        val body2 = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(0f, 0f)))
        body2.createPolygonShape(ShapeDef(), Polygon.makeBox(5f, 0.5f))

        repeat(120) { world.step(1f / 60f, 4) }
        val endY = body1.position.y

        // Body should have fallen through the ground (no collision)
        assertTrue(endY < -1f, "Body should fall through ground when contacts disabled")

        world.setCustomFilterCallback(null)
    }

    @Test
    fun testSetPreSolveCallback() {
        var callbackInvoked = false
        world.setPreSolveCallback { shapeA, shapeB ->
            callbackInvoked = true
            assertTrue(shapeA.isValid)
            assertTrue(shapeB.isValid)
            true // Allow solve
        }

        val body1 = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(0f, 2f)))
        body1.createCircleShape(ShapeDef(density = 1f, enablePreSolveEvents = true), Circle(Vec2.Zero, 0.5f))
        val body2 = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(0f, 0f)))
        body2.createPolygonShape(ShapeDef(enablePreSolveEvents = true), Polygon.makeBox(5f, 0.5f))

        repeat(60) { world.step(1f / 60f, 4) }
        assertTrue(callbackInvoked)

        world.setPreSolveCallback(null)
    }

    @Test
    fun testSetFrictionCallback() {
        var callbackInvoked = false
        world.setFrictionCallback { frictionA, materialA, frictionB, materialB ->
            callbackInvoked = true
            // Return custom friction
            0.5f
        }

        val body1 = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(0f, 2f)))
        body1.createCircleShape(ShapeDef(density = 1f, friction = 0.3f), Circle(Vec2.Zero, 0.5f))
        val body2 = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(0f, 0f)))
        body2.createPolygonShape(ShapeDef(friction = 0.8f), Polygon.makeBox(5f, 0.5f))

        repeat(60) { world.step(1f / 60f, 4) }
        assertTrue(callbackInvoked)

        world.setFrictionCallback(null)
    }

    @Test
    fun testSetRestitutionCallback() {
        var callbackInvoked = false
        world.setRestitutionCallback { restitutionA, materialA, restitutionB, materialB ->
            callbackInvoked = true
            // Return custom restitution
            0.9f
        }

        val body1 = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(0f, 5f)))
        body1.createCircleShape(ShapeDef(density = 1f, restitution = 0.1f), Circle(Vec2.Zero, 0.5f))
        val body2 = world.createBody(BodyDef(type = BodyType.Static, position = Vec2(0f, 0f)))
        body2.createPolygonShape(ShapeDef(restitution = 0.2f), Polygon.makeBox(5f, 0.5f))

        repeat(60) { world.step(1f / 60f, 4) }
        assertTrue(callbackInvoked)

        world.setRestitutionCallback(null)
    }

    // User data

    @Test
    fun testUserDataGetSet() {
        assertEquals(0L, world.userData)
        world.userData = 12345L
        assertEquals(12345L, world.userData)
        world.userData = 0L
        assertEquals(0L, world.userData)
    }

    @Test
    fun testUserDataAsMapKey() {
        val worldMap = mutableMapOf<Long, String>()
        world.userData = 42L
        worldMap[world.userData] = "MyWorld"
        assertEquals("MyWorld", worldMap[42L])
    }
}
