package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.core.*
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.*
import kotlin.test.*

class BodyTest {
    private lateinit var world: World
    private lateinit var body: Body

    @BeforeTest
    fun setup() {
        world = World(WorldDef(gravity = Vec2(0f, -10f)))
        body = world.createBody(
            BodyDef(
                type = BodyType.Dynamic,
                position = Vec2(1f, 2f),
                rotation = Rot.fromAngle(0.5f),
                linearVelocity = Vec2(3f, 4f),
                angularVelocity = 1.5f
            )
        )
        body.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 1f))
    }

    @AfterTest
    fun teardown() {
        world.destroy()
    }

    // Tipos de body
    @Test
    fun testBodyType() {
        assertEquals(BodyType.Dynamic, body.type)
        val staticBody = world.createBody(BodyDef(type = BodyType.Static))
        assertEquals(BodyType.Static, staticBody.type)
        val kinematicBody = world.createBody(BodyDef(type = BodyType.Kinematic))
        assertEquals(BodyType.Kinematic, kinematicBody.type)
    }

    // Posição e rotação
    @Test
    fun testPosition() {
        assertEquals(1f, body.position.x, 0.001f)
        assertEquals(2f, body.position.y, 0.001f)
    }

    @Test
    fun testRotation() {
        val rot = body.rotation
        assertNotNull(rot)
    }

    @Test
    fun testTransformGetSet() {
        val t = body.transform
        assertNotNull(t)
        body.transform = Transform(Vec2(5f, 6f), Rot.fromAngle(1f))
        assertEquals(5f, body.position.x, 0.001f)
    }

    @Test
    fun testAngle() {
        val angle = body.angle
        assertEquals(0.5f, angle, 0.01f)
    }

    // Velocidades
    @Test
    fun testLinearVelocityGetSet() {
        assertEquals(3f, body.linearVelocity.x, 0.001f)
        body.linearVelocity = Vec2(10f, 20f)
        assertEquals(10f, body.linearVelocity.x, 0.001f)
    }

    @Test
    fun testAngularVelocityGetSet() {
        assertEquals(1.5f, body.angularVelocity, 0.001f)
        body.angularVelocity = 3f
        assertEquals(3f, body.angularVelocity, 0.001f)
    }

    // Propriedades de massa
    @Test
    fun testMass() {
        assertTrue(body.mass > 0f)
    }

    @Test
    fun testInertia() {
        assertTrue(body.inertia > 0f)
    }

    @Test
    fun testWorldCenter() {
        val center = body.worldCenter
        assertNotNull(center)
    }

    // Estado
    @Test
    fun testIsAwakeGetSet() {
        assertTrue(body.isAwake)
        body.isAwake = false
        assertFalse(body.isAwake)
        body.isAwake = true
        assertTrue(body.isAwake)
    }

    @Test
    fun testIsEnabledGetSet() {
        assertTrue(body.isEnabled)
        body.isEnabled = false
        assertFalse(body.isEnabled)
        body.isEnabled = true
        assertTrue(body.isEnabled)
    }

    @Test
    fun testGravityScaleGetSet() {
        assertEquals(1f, body.gravityScale, 0.001f)
        body.gravityScale = 0.5f
        assertEquals(0.5f, body.gravityScale, 0.001f)
    }

    // AABB
    @Test
    fun testBodyAABB() {
        val aabb = body.aabb
        assertTrue(aabb.upperBound.x > aabb.lowerBound.x)
    }

    // Forças e impulsos
    @Test
    fun testApplyForce() {
        body.applyForce(Vec2(100f, 0f), body.position)
        world.step(1f / 60f, 4)
    }

    @Test
    fun testApplyForceToCenter() {
        body.applyForceToCenter(Vec2(100f, 0f))
        world.step(1f / 60f, 4)
    }

    @Test
    fun testApplyLinearImpulse() {
        val velBefore = body.linearVelocity.x
        body.applyLinearImpulse(Vec2(10f, 0f), body.position)
        assertTrue(body.linearVelocity.x > velBefore)
    }

    @Test
    fun testApplyLinearImpulseToCenter() {
        val velBefore = body.linearVelocity.x
        body.applyLinearImpulseToCenter(Vec2(10f, 0f))
        assertTrue(body.linearVelocity.x > velBefore)
    }

    @Test
    fun testApplyTorque() {
        body.applyTorque(50f)
        world.step(1f / 60f, 4)
    }

    @Test
    fun testApplyAngularImpulse() {
        val velBefore = body.angularVelocity
        body.applyAngularImpulse(5f)
        assertTrue(body.angularVelocity > velBefore)
    }

    // Criação de shapes (4 tipos)
    @Test
    fun testCreateCircleShape() {
        val newBody = world.createBody(BodyDef(type = BodyType.Dynamic))
        val shape = newBody.createCircleShape(ShapeDef(), Circle(Vec2.Zero, 1f))
        assertNotNull(shape)
    }

    @Test
    fun testCreateCapsuleShape() {
        val newBody = world.createBody(BodyDef(type = BodyType.Dynamic))
        val shape = newBody.createCapsuleShape(ShapeDef(), Capsule(Vec2(-1f, 0f), Vec2(1f, 0f), 0.5f))
        assertNotNull(shape)
    }

    @Test
    fun testCreatePolygonShape() {
        val newBody = world.createBody(BodyDef(type = BodyType.Dynamic))
        val shape = newBody.createPolygonShape(ShapeDef(), Polygon.makeBox(1f, 1f))
        assertNotNull(shape)
    }

    @Test
    fun testCreateSegmentShape() {
        val newBody = world.createBody(BodyDef(type = BodyType.Dynamic))
        val shape = newBody.createSegmentShape(ShapeDef(), Segment(Vec2(0f, -1f), Vec2(0f, 1f)))
        assertNotNull(shape)
    }

    // ========================================================================
    // New API tests
    // ========================================================================

    @Test
    fun testIsValid() {
        assertTrue(body.isValid)
    }

    @Test
    fun testIsValidAfterDestroy() {
        val localWorld = World(WorldDef())
        val localBody = localWorld.createBody(BodyDef(type = BodyType.Dynamic))
        localBody.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 1f))
        assertTrue(localBody.isValid)
        localWorld.destroyBody(localBody)
        assertFalse(localBody.isValid)
        localWorld.destroy()
    }

    @Test
    fun testTypeSetter() {
        assertEquals(BodyType.Dynamic, body.type)
        body.type = BodyType.Kinematic
        assertEquals(BodyType.Kinematic, body.type)
    }

    @Test
    fun testLocalCenterOfMass() {
        val localCenter = body.localCenterOfMass
        assertNotNull(localCenter)
    }

    @Test
    fun testLinearDampingGetSet() {
        val initial = body.linearDamping
        assertEquals(0f, initial, 0.001f)
        body.linearDamping = 0.5f
        assertEquals(0.5f, body.linearDamping, 0.001f)
    }

    @Test
    fun testAngularDampingGetSet() {
        val initial = body.angularDamping
        assertEquals(0f, initial, 0.001f)
        body.angularDamping = 0.8f
        assertEquals(0.8f, body.angularDamping, 0.001f)
    }

    @Test
    fun testIsSleepEnabledGetSet() {
        val initial = body.isSleepEnabled
        assertTrue(initial)
        body.isSleepEnabled = false
        assertFalse(body.isSleepEnabled)
        body.isSleepEnabled = true
        assertTrue(body.isSleepEnabled)
    }

    @Test
    fun testSleepThresholdGetSet() {
        val initial = body.sleepThreshold
        assertTrue(initial >= 0f)
        body.sleepThreshold = 0.1f
        assertEquals(0.1f, body.sleepThreshold, 0.001f)
    }

    @Test
    fun testIsFixedRotationGetSet() {
        assertFalse(body.isFixedRotation)
        body.isFixedRotation = true
        assertTrue(body.isFixedRotation)
        body.isFixedRotation = false
        assertFalse(body.isFixedRotation)
    }

    @Test
    fun testIsBulletGetSet() {
        assertFalse(body.isBullet)
        body.isBullet = true
        assertTrue(body.isBullet)
        body.isBullet = false
        assertFalse(body.isBullet)
    }

    @Test
    fun testGetLocalPointAndGetWorldPointRoundtrip() {
        val worldPoint = Vec2(3f, 5f)
        val localPoint = body.getLocalPoint(worldPoint)
        val backToWorld = body.getWorldPoint(localPoint)
        assertEquals(worldPoint.x, backToWorld.x, 0.01f)
        assertEquals(worldPoint.y, backToWorld.y, 0.01f)
    }

    @Test
    fun testGetLocalVectorAndGetWorldVectorRoundtrip() {
        val worldVector = Vec2(1f, 0f)
        val localVector = body.getLocalVector(worldVector)
        val backToWorld = body.getWorldVector(localVector)
        assertEquals(worldVector.x, backToWorld.x, 0.01f)
        assertEquals(worldVector.y, backToWorld.y, 0.01f)
    }

    @Test
    fun testEnableContactEvents() {
        // Just verify it does not crash
        body.enableContactEvents(true)
        body.enableContactEvents(false)
    }

    @Test
    fun testEnableHitEvents() {
        // Just verify it does not crash
        body.enableHitEvents(true)
        body.enableHitEvents(false)
    }

    @Test
    fun testGetLocalPointVelocity() {
        val vel = body.getLocalPointVelocity(Vec2.Zero)
        assertNotNull(vel)
    }

    @Test
    fun testGetWorldPointVelocity() {
        val vel = body.getWorldPointVelocity(body.position)
        assertNotNull(vel)
    }

    @Test
    fun testSetMassDataAndGetMassData() {
        val newMassData = MassData(mass = 5f, center = Vec2(0f, 0f), rotationalInertia = 2f)
        body.setMassData(newMassData)
        val retrieved = body.getMassData()
        assertEquals(5f, retrieved.mass, 0.001f)
        assertEquals(2f, retrieved.rotationalInertia, 0.001f)
        assertEquals(0f, retrieved.center.x, 0.001f)
        assertEquals(0f, retrieved.center.y, 0.001f)
    }

    @Test
    fun testApplyMassFromShapes() {
        // Set custom mass data first, then revert from shapes
        body.setMassData(MassData(mass = 99f, center = Vec2.Zero, rotationalInertia = 99f))
        assertEquals(99f, body.getMassData().mass, 0.001f)
        body.applyMassFromShapes()
        // Mass should now be recalculated from the circle shape, not 99
        assertTrue(body.getMassData().mass < 99f)
    }

    @Test
    fun testShapeCount() {
        assertEquals(1, body.shapeCount)
    }

    @Test
    fun testGetShapes() {
        val shapes = body.getShapes()
        assertEquals(1, shapes.size)
        assertTrue(shapes[0].isValid)
    }

    @Test
    fun testJointCount() {
        assertEquals(0, body.jointCount)
    }

    @Test
    fun testGetJoints() {
        val joints = body.getJoints()
        assertTrue(joints.isEmpty())
    }

    @Test
    fun testContactCount() {
        assertTrue(body.contactCount >= 0)
    }

    @Test
    fun testGetContactData() {
        val contacts = body.getContactData()
        assertNotNull(contacts)
    }

    // ========================================================================
    // Additional API tests
    // ========================================================================

    @Test
    fun testNameGetSet() {
        assertNull(body.name)
        body.name = "TestBody"
        assertEquals("TestBody", body.name)
        body.name = null
        assertNull(body.name)
    }

    @Test
    fun testUserDataGetSet() {
        assertEquals(0L, body.userData)
        body.userData = 999L
        assertEquals(999L, body.userData)
        body.userData = 0L
        assertEquals(0L, body.userData)
    }

    @Test
    fun testUserDataAsMapKey() {
        val bodyMap = mutableMapOf<Long, String>()
        body.userData = 123L
        bodyMap[body.userData] = "Player"
        assertEquals("Player", bodyMap[123L])
    }

    @Test
    fun testSetTargetTransform() {
        val kinematicBody = world.createBody(BodyDef(type = BodyType.Kinematic, position = Vec2(0f, 0f)))
        kinematicBody.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 0.5f))

        val target = Transform(Vec2(5f, 5f), Rot.fromAngle(1f))
        kinematicBody.setTargetTransform(target, 1f / 60f)

        world.step(1f / 60f, 4)
        // Body should move toward target
        assertTrue(kinematicBody.position.x > 0f || kinematicBody.position.y > 0f)
    }

    @Test
    fun testCreateChain() {
        val staticBody = world.createBody(BodyDef(type = BodyType.Static))
        // Non-loop chain requires at least 4 points (first/last are ghost points)
        // With 5 points and isLoop=false: count = 5 - 3 = 2 segments
        val chain = staticBody.createChain(
            ChainDef(
                points = listOf(
                    Vec2(-5f, 0f),
                    Vec2(-2f, 0f),
                    Vec2(0f, 1f),
                    Vec2(2f, 0f),
                    Vec2(5f, 0f)
                ),
                isLoop = false
            )
        )
        assertNotNull(chain)
        assertTrue(chain.isValid)
        assertEquals(2, chain.segmentCount)
    }

    @Test
    fun testCreateChainLoop() {
        val staticBody = world.createBody(BodyDef(type = BodyType.Static))
        val chain = staticBody.createChain(
            ChainDef(
                points = listOf(
                    Vec2(0f, 0f),
                    Vec2(1f, 0f),
                    Vec2(1f, 1f),
                    Vec2(0f, 1f)
                ),
                isLoop = true
            )
        )
        assertNotNull(chain)
        assertTrue(chain.isValid)
        assertEquals(4, chain.segmentCount) // Loop closes back
    }

    @Test
    fun testWorld() {
        val bodyWorld = body.world
        assertNotNull(bodyWorld)
        assertTrue(bodyWorld.isValid)
    }
}
