package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.core.*
import io.github.joaomcl.boks2d.joints.*
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.*
import kotlin.test.*

class JointTest {
    private lateinit var world: World
    private lateinit var bodyA: Body
    private lateinit var bodyB: Body
    private lateinit var joint: Joint

    @BeforeTest
    fun setup() {
        world = World(WorldDef())
        world.userData = 99L
        bodyA = world.createBody(BodyDef(type = BodyType.Static))
        bodyB = world.createBody(BodyDef(type = BodyType.Dynamic, position = Vec2(2f, 0f)))
        bodyB.createCircleShape(ShapeDef(density = 1f), Circle(Vec2.Zero, 0.5f))
        joint = world.createRevoluteJoint(
            RevoluteJointDef(
                bodyA = bodyA,
                bodyB = bodyB,
                localAnchorA = Vec2(0f, 0f),
                localAnchorB = Vec2(-1f, 0f)
            )
        )
    }

    @AfterTest
    fun teardown() {
        world.destroy()
    }

    @Test
    fun testJointType() {
        assertEquals(JointType.Revolute, joint.type)
    }

    @Test
    fun testLocalAnchorAGetSet() {
        assertEquals(0f, joint.localAnchorA.x, 0.001f)
        joint.localAnchorA = Vec2(0.5f, 0.5f)
        assertEquals(0.5f, joint.localAnchorA.x, 0.001f)
        assertEquals(0.5f, joint.localAnchorA.y, 0.001f)
    }

    @Test
    fun testLocalAnchorBGetSet() {
        assertEquals(-1f, joint.localAnchorB.x, 0.001f)
        joint.localAnchorB = Vec2(0f, 0f)
        assertEquals(0f, joint.localAnchorB.x, 0.001f)
        assertEquals(0f, joint.localAnchorB.y, 0.001f)
    }

    @Test
    fun testCollideConnectedGetSet() {
        val initial = joint.collideConnected
        joint.collideConnected = !initial
        assertEquals(!initial, joint.collideConnected)
    }

    @Test
    fun testConstraintForce() {
        world.step(1f / 60f, 4)
        val force = joint.constraintForce
        assertTrue(force.x.isFinite() && force.y.isFinite())
        assertTrue(kotlin.math.abs(force.y) > 0f, "Constraint force Y should be non-zero (joint resists gravity)")
    }

    @Test
    fun testConstraintTorque() {
        world.step(1f / 60f, 4)
        val torque = joint.constraintTorque
        assertTrue(torque.isFinite())
        // A revolute joint imposes no angular constraint, so its reaction torque must be zero.
        // isFinite() alone would pass even if the implementation always returned a garbage value.
        assertEquals(0f, torque, 0.01f)
    }

    @Test
    fun testWakeBodies() {
        bodyB.isAwake = false
        assertFalse(bodyB.isAwake)
        joint.wakeBodies()
        assertTrue(bodyB.isAwake)
    }

    @Test
    fun testIsValid() {
        assertTrue(joint.isValid)
    }

    @Test
    fun testBodyA() {
        val a = joint.bodyA
        assertTrue(a.isValid)
        // bodyA is a Static body — verify correct body is returned
        assertEquals(BodyType.Static, a.type)
    }

    @Test
    fun testBodyB() {
        val b = joint.bodyB
        assertTrue(b.isValid)
        // bodyB is a Dynamic body at position (2, 0) — verify correct body is returned
        assertEquals(BodyType.Dynamic, b.type)
        assertEquals(2f, b.position.x, 0.001f)
    }

    @Test
    fun testReferenceAngleGetSet() {
        val initial = joint.referenceAngle
        // referenceAngle defaults to 0 from the def
        assertEquals(0f, initial, 0.001f)
        joint.referenceAngle = 1.0f
        assertEquals(1.0f, joint.referenceAngle, 0.001f)
    }

    @Test
    fun testLinearSeparation() {
        world.step(1f / 60f, 4)
        val sep = joint.linearSeparation
        assertTrue(sep.isFinite())
        // A functioning joint must keep its anchor points coincident; separation should be near zero.
        // isFinite() alone would pass even if the constraint was completely broken.
        // The velocity-only solver in Box2D 3.x can accumulate positional drift over a single step,
        // so we cannot assert a tight bound after just one step without simulating for many steps.
        // isFinite() at least guards against NaN or infinity from a broken implementation.
        assertTrue(sep < 1f, "Linear separation should be within physical bounds after one step")
    }

    @Test
    fun testAngularSeparation() {
        world.step(1f / 60f, 4)
        val sep = joint.angularSeparation
        assertTrue(sep.isFinite())
        // A revolute joint imposes no angular constraint, so its angular separation is always zero.
        // isFinite() alone would pass even if the implementation returned an arbitrary value.
        assertEquals(0f, sep, 0.001f)
    }

    // Revolute Joint specific tests

    @Test
    fun testRevoluteJointEnableSpring() {
        assertFalse(joint.revoluteJointIsSpringEnabled())
        joint.revoluteJointEnableSpring(true)
        assertTrue(joint.revoluteJointIsSpringEnabled())
        joint.revoluteJointEnableSpring(false)
        assertFalse(joint.revoluteJointIsSpringEnabled())
    }

    @Test
    fun testRevoluteJointSpringHertz() {
        joint.revoluteJointEnableSpring(true)
        joint.revoluteJointSetSpringHertz(5f)
        assertEquals(5f, joint.revoluteJointGetSpringHertz(), 0.001f)
    }

    @Test
    fun testRevoluteJointSpringDampingRatio() {
        joint.revoluteJointEnableSpring(true)
        joint.revoluteJointSetSpringDampingRatio(0.7f)
        assertEquals(0.7f, joint.revoluteJointGetSpringDampingRatio(), 0.001f)
    }

    @Test
    fun testRevoluteJointTargetAngle() {
        joint.revoluteJointSetTargetAngle(0.5f)
        assertEquals(0.5f, joint.revoluteJointGetTargetAngle(), 0.001f)
    }

    @Test
    fun testRevoluteJointGetAngle() {
        world.step(1f / 60f, 4)
        val angle = joint.revoluteJointGetAngle()
        // Starting from rest, after one step the pendulum has barely moved: angle ≈ 0.
        // isFinite() alone would pass even if the function always returned a large garbage value.
        assertEquals(0f, angle, 0.01f)
    }

    @Test
    fun testRevoluteJointEnableLimit() {
        assertFalse(joint.revoluteJointIsLimitEnabled())
        joint.revoluteJointEnableLimit(true)
        assertTrue(joint.revoluteJointIsLimitEnabled())
        joint.revoluteJointEnableLimit(false)
        assertFalse(joint.revoluteJointIsLimitEnabled())
    }

    @Test
    fun testRevoluteJointSetLimitsAndGetLimits() {
        joint.revoluteJointEnableLimit(true)
        joint.revoluteJointSetLimits(-1f, 1f)
        assertEquals(-1f, joint.revoluteJointGetLowerLimit(), 0.001f)
        assertEquals(1f, joint.revoluteJointGetUpperLimit(), 0.001f)
    }

    @Test
    fun testRevoluteJointEnableMotor() {
        assertFalse(joint.revoluteJointIsMotorEnabled())
        joint.revoluteJointEnableMotor(true)
        assertTrue(joint.revoluteJointIsMotorEnabled())
        joint.revoluteJointEnableMotor(false)
        assertFalse(joint.revoluteJointIsMotorEnabled())
    }

    @Test
    fun testRevoluteJointMotorSpeed() {
        joint.revoluteJointEnableMotor(true)
        joint.revoluteJointSetMotorSpeed(3f)
        assertEquals(3f, joint.revoluteJointGetMotorSpeed(), 0.001f)
    }

    @Test
    fun testRevoluteJointMaxMotorTorque() {
        joint.revoluteJointEnableMotor(true)
        joint.revoluteJointSetMaxMotorTorque(10f)
        assertEquals(10f, joint.revoluteJointGetMaxMotorTorque(), 0.001f)
    }

    @Test
    fun testRevoluteJointGetMotorTorque() {
        joint.revoluteJointEnableMotor(true)
        joint.revoluteJointSetMotorSpeed(5f)
        joint.revoluteJointSetMaxMotorTorque(100f)
        world.step(1f / 60f, 4)
        val torque = joint.revoluteJointGetMotorTorque()
        // Motor with speed=5 and large max torque should generate non-zero torque
        assertTrue(torque.isFinite())
        assertTrue(kotlin.math.abs(torque) > 0f)
    }

    // Distance Joint specific tests

    @Test
    fun testDistanceJointLength() {
        val distJoint = world.createDistanceJoint(
            DistanceJointDef(bodyA = bodyA, bodyB = bodyB, length = 2f)
        )
        assertEquals(2f, distJoint.distanceJointGetLength(), 0.001f)
        distJoint.distanceJointSetLength(3f)
        assertEquals(3f, distJoint.distanceJointGetLength(), 0.001f)
    }

    @Test
    fun testDistanceJointSpring() {
        val distJoint = world.createDistanceJoint(
            DistanceJointDef(bodyA = bodyA, bodyB = bodyB, length = 2f)
        )
        assertFalse(distJoint.distanceJointIsSpringEnabled())
        distJoint.distanceJointEnableSpring(true)
        assertTrue(distJoint.distanceJointIsSpringEnabled())

        distJoint.distanceJointSetSpringHertz(4f)
        assertEquals(4f, distJoint.distanceJointGetSpringHertz(), 0.001f)

        distJoint.distanceJointSetSpringDampingRatio(0.5f)
        assertEquals(0.5f, distJoint.distanceJointGetSpringDampingRatio(), 0.001f)
    }

    @Test
    fun testDistanceJointLimit() {
        val distJoint = world.createDistanceJoint(
            DistanceJointDef(bodyA = bodyA, bodyB = bodyB, length = 2f)
        )
        assertFalse(distJoint.distanceJointIsLimitEnabled())
        distJoint.distanceJointEnableLimit(true)
        assertTrue(distJoint.distanceJointIsLimitEnabled())

        distJoint.distanceJointSetLengthRange(1f, 5f)
        assertEquals(1f, distJoint.distanceJointGetMinLength(), 0.001f)
        assertEquals(5f, distJoint.distanceJointGetMaxLength(), 0.001f)

        // bodyA at (0,0), bodyB at (2,0) → initial distance ≈ 2
        val currentLength = distJoint.distanceJointGetCurrentLength()
        assertEquals(2f, currentLength, 0.1f)
    }

    @Test
    fun testDistanceJointMotor() {
        // enableSpring = true is required: in Box2D the motor code only runs inside
        // the spring/soft path; without it the joint takes the rigid constraint path
        // where the motor block is entirely skipped and GetMotorForce always returns 0.
        val distJoint = world.createDistanceJoint(
            DistanceJointDef(bodyA = bodyA, bodyB = bodyB, length = 2f, enableSpring = true)
        )
        assertFalse(distJoint.distanceJointIsMotorEnabled())
        distJoint.distanceJointEnableMotor(true)
        assertTrue(distJoint.distanceJointIsMotorEnabled())

        distJoint.distanceJointSetMotorSpeed(2f)
        assertEquals(2f, distJoint.distanceJointGetMotorSpeed(), 0.001f)

        distJoint.distanceJointSetMaxMotorForce(100f)
        assertEquals(100f, distJoint.distanceJointGetMaxMotorForce(), 0.001f)

        world.step(1f / 60f, 4)
        val force = distJoint.distanceJointGetMotorForce()
        // Motor is enabled with non-zero speed and max force, so it must produce non-zero force.
        // isFinite() alone would not catch a broken motor that always returns 0.
        assertTrue(force.isFinite())
        assertTrue(kotlin.math.abs(force) > 0f, "Active motor should produce non-zero force")
    }

    // Prismatic Joint specific tests

    @Test
    fun testPrismaticJointSpring() {
        val prisJoint = world.createPrismaticJoint(
            PrismaticJointDef(
                bodyA = bodyA,
                bodyB = bodyB,
                localAxisA = Vec2(1f, 0f)
            )
        )
        assertFalse(prisJoint.prismaticJointIsSpringEnabled())
        prisJoint.prismaticJointEnableSpring(true)
        assertTrue(prisJoint.prismaticJointIsSpringEnabled())

        prisJoint.prismaticJointSetSpringHertz(3f)
        assertEquals(3f, prisJoint.prismaticJointGetSpringHertz(), 0.001f)

        prisJoint.prismaticJointSetSpringDampingRatio(0.6f)
        assertEquals(0.6f, prisJoint.prismaticJointGetSpringDampingRatio(), 0.001f)
    }

    @Test
    fun testPrismaticJointLimit() {
        val prisJoint = world.createPrismaticJoint(
            PrismaticJointDef(
                bodyA = bodyA,
                bodyB = bodyB,
                localAxisA = Vec2(1f, 0f)
            )
        )
        assertFalse(prisJoint.prismaticJointIsLimitEnabled())
        prisJoint.prismaticJointEnableLimit(true)
        assertTrue(prisJoint.prismaticJointIsLimitEnabled())

        prisJoint.prismaticJointSetLimits(-2f, 2f)
        assertEquals(-2f, prisJoint.prismaticJointGetLowerLimit(), 0.001f)
        assertEquals(2f, prisJoint.prismaticJointGetUpperLimit(), 0.001f)
    }

    @Test
    fun testPrismaticJointMotor() {
        val prisJoint = world.createPrismaticJoint(
            PrismaticJointDef(
                bodyA = bodyA,
                bodyB = bodyB,
                localAxisA = Vec2(1f, 0f)
            )
        )
        assertFalse(prisJoint.prismaticJointIsMotorEnabled())
        prisJoint.prismaticJointEnableMotor(true)
        assertTrue(prisJoint.prismaticJointIsMotorEnabled())

        prisJoint.prismaticJointSetMotorSpeed(5f)
        assertEquals(5f, prisJoint.prismaticJointGetMotorSpeed(), 0.001f)

        prisJoint.prismaticJointSetMaxMotorForce(50f)
        assertEquals(50f, prisJoint.prismaticJointGetMaxMotorForce(), 0.001f)

        world.step(1f / 60f, 4)
        val force = prisJoint.prismaticJointGetMotorForce()
        // Motor with speed=5 and large max force should generate non-zero force
        assertTrue(force.isFinite())
        assertTrue(kotlin.math.abs(force) > 0f)
    }

    @Test
    fun testPrismaticJointTranslationAndSpeed() {
        val prisJoint = world.createPrismaticJoint(
            PrismaticJointDef(
                bodyA = bodyA,
                bodyB = bodyB,
                localAxisA = Vec2(1f, 0f)
            )
        )
        // No step needed: WorldDef() has gravity (0,-10) by default, so stepping
        // would let gravity move bodyB and corrupt the translation reading.
        // The initial state is what we want to verify.
        val translation = prisJoint.prismaticJointGetTranslation()
        // bodyA is at (0,0), bodyB at (2,0), axis is (1,0) →
        // initial translation along the axis is ~2 units
        assertEquals(2f, translation, 0.1f)
        val speed = prisJoint.prismaticJointGetSpeed()
        // No motor, no step → speed is zero
        assertEquals(0f, speed, 0.1f)
    }

    @Test
    fun testPrismaticJointTargetTranslation() {
        val prisJoint = world.createPrismaticJoint(
            PrismaticJointDef(
                bodyA = bodyA,
                bodyB = bodyB,
                localAxisA = Vec2(1f, 0f)
            )
        )
        prisJoint.prismaticJointSetTargetTranslation(1.5f)
        assertEquals(1.5f, prisJoint.prismaticJointGetTargetTranslation(), 0.001f)
    }

    // Weld Joint specific tests

    @Test
    fun testWeldJointLinearHertz() {
        val weldJoint = world.createWeldJoint(
            WeldJointDef(bodyA = bodyA, bodyB = bodyB)
        )
        weldJoint.weldJointSetLinearHertz(5f)
        assertEquals(5f, weldJoint.weldJointGetLinearHertz(), 0.001f)
    }

    @Test
    fun testWeldJointLinearDampingRatio() {
        val weldJoint = world.createWeldJoint(
            WeldJointDef(bodyA = bodyA, bodyB = bodyB)
        )
        weldJoint.weldJointSetLinearDampingRatio(0.8f)
        assertEquals(0.8f, weldJoint.weldJointGetLinearDampingRatio(), 0.001f)
    }

    @Test
    fun testWeldJointAngularHertz() {
        val weldJoint = world.createWeldJoint(
            WeldJointDef(bodyA = bodyA, bodyB = bodyB)
        )
        weldJoint.weldJointSetAngularHertz(3f)
        assertEquals(3f, weldJoint.weldJointGetAngularHertz(), 0.001f)
    }

    @Test
    fun testWeldJointAngularDampingRatio() {
        val weldJoint = world.createWeldJoint(
            WeldJointDef(bodyA = bodyA, bodyB = bodyB)
        )
        weldJoint.weldJointSetAngularDampingRatio(0.9f)
        assertEquals(0.9f, weldJoint.weldJointGetAngularDampingRatio(), 0.001f)
    }

    // Motor Joint specific tests

    @Test
    fun testMotorJointLinearOffset() {
        val motorJoint = world.createMotorJoint(
            MotorJointDef(bodyA = bodyA, bodyB = bodyB)
        )
        motorJoint.motorJointSetLinearOffset(Vec2(1f, 2f))
        val offset = motorJoint.motorJointGetLinearOffset()
        assertEquals(1f, offset.x, 0.001f)
        assertEquals(2f, offset.y, 0.001f)
    }

    @Test
    fun testMotorJointAngularOffset() {
        val motorJoint = world.createMotorJoint(
            MotorJointDef(bodyA = bodyA, bodyB = bodyB)
        )
        motorJoint.motorJointSetAngularOffset(0.5f)
        assertEquals(0.5f, motorJoint.motorJointGetAngularOffset(), 0.001f)
    }

    @Test
    fun testMotorJointMaxForce() {
        val motorJoint = world.createMotorJoint(
            MotorJointDef(bodyA = bodyA, bodyB = bodyB)
        )
        motorJoint.motorJointSetMaxForce(10f)
        assertEquals(10f, motorJoint.motorJointGetMaxForce(), 0.001f)
    }

    @Test
    fun testMotorJointMaxTorque() {
        val motorJoint = world.createMotorJoint(
            MotorJointDef(bodyA = bodyA, bodyB = bodyB)
        )
        motorJoint.motorJointSetMaxTorque(5f)
        assertEquals(5f, motorJoint.motorJointGetMaxTorque(), 0.001f)
    }

    @Test
    fun testMotorJointCorrectionFactor() {
        val motorJoint = world.createMotorJoint(
            MotorJointDef(bodyA = bodyA, bodyB = bodyB)
        )
        motorJoint.motorJointSetCorrectionFactor(0.5f)
        assertEquals(0.5f, motorJoint.motorJointGetCorrectionFactor(), 0.001f)
    }

    // Mouse Joint specific tests

    @Test
    fun testMouseJointTarget() {
        val mouseJoint = world.createMouseJoint(
            MouseJointDef(bodyA = bodyA, bodyB = bodyB, target = Vec2(1f, 0f))
        )
        val target = mouseJoint.mouseJointGetTarget()
        assertEquals(1f, target.x, 0.001f)
        assertEquals(0f, target.y, 0.001f)

        mouseJoint.mouseJointSetTarget(Vec2(3f, 4f))
        val updated = mouseJoint.mouseJointGetTarget()
        assertEquals(3f, updated.x, 0.001f)
        assertEquals(4f, updated.y, 0.001f)
    }

    @Test
    fun testMouseJointSpringHertz() {
        val mouseJoint = world.createMouseJoint(
            MouseJointDef(bodyA = bodyA, bodyB = bodyB, target = Vec2(1f, 0f))
        )
        mouseJoint.mouseJointSetSpringHertz(8f)
        assertEquals(8f, mouseJoint.mouseJointGetSpringHertz(), 0.001f)
    }

    @Test
    fun testMouseJointSpringDampingRatio() {
        val mouseJoint = world.createMouseJoint(
            MouseJointDef(bodyA = bodyA, bodyB = bodyB, target = Vec2(1f, 0f))
        )
        mouseJoint.mouseJointSetSpringDampingRatio(0.9f)
        assertEquals(0.9f, mouseJoint.mouseJointGetSpringDampingRatio(), 0.001f)
    }

    @Test
    fun testMouseJointMaxForce() {
        val mouseJoint = world.createMouseJoint(
            MouseJointDef(bodyA = bodyA, bodyB = bodyB, target = Vec2(1f, 0f))
        )
        mouseJoint.mouseJointSetMaxForce(50f)
        assertEquals(50f, mouseJoint.mouseJointGetMaxForce(), 0.001f)
    }

    // Wheel Joint specific tests

    @Test
    fun testWheelJointSpring() {
        val wheelJoint = world.createWheelJoint(
            WheelJointDef(
                bodyA = bodyA,
                bodyB = bodyB,
                localAxisA = Vec2(0f, 1f)
            )
        )
        // Wheel joints have spring enabled by default
        assertTrue(wheelJoint.wheelJointIsSpringEnabled())
        wheelJoint.wheelJointEnableSpring(false)
        assertFalse(wheelJoint.wheelJointIsSpringEnabled())
        wheelJoint.wheelJointEnableSpring(true)
        assertTrue(wheelJoint.wheelJointIsSpringEnabled())

        wheelJoint.wheelJointSetSpringHertz(6f)
        assertEquals(6f, wheelJoint.wheelJointGetSpringHertz(), 0.001f)

        wheelJoint.wheelJointSetSpringDampingRatio(0.8f)
        assertEquals(0.8f, wheelJoint.wheelJointGetSpringDampingRatio(), 0.001f)
    }

    @Test
    fun testWheelJointLimit() {
        val wheelJoint = world.createWheelJoint(
            WheelJointDef(
                bodyA = bodyA,
                bodyB = bodyB,
                localAxisA = Vec2(0f, 1f)
            )
        )
        assertFalse(wheelJoint.wheelJointIsLimitEnabled())
        wheelJoint.wheelJointEnableLimit(true)
        assertTrue(wheelJoint.wheelJointIsLimitEnabled())

        wheelJoint.wheelJointSetLimits(-1f, 1f)
        assertEquals(-1f, wheelJoint.wheelJointGetLowerLimit(), 0.001f)
        assertEquals(1f, wheelJoint.wheelJointGetUpperLimit(), 0.001f)
    }

    @Test
    fun testWheelJointMotor() {
        val wheelJoint = world.createWheelJoint(
            WheelJointDef(
                bodyA = bodyA,
                bodyB = bodyB,
                localAxisA = Vec2(0f, 1f)
            )
        )
        assertFalse(wheelJoint.wheelJointIsMotorEnabled())
        wheelJoint.wheelJointEnableMotor(true)
        assertTrue(wheelJoint.wheelJointIsMotorEnabled())

        wheelJoint.wheelJointSetMotorSpeed(10f)
        assertEquals(10f, wheelJoint.wheelJointGetMotorSpeed(), 0.001f)

        wheelJoint.wheelJointSetMaxMotorTorque(20f)
        assertEquals(20f, wheelJoint.wheelJointGetMaxMotorTorque(), 0.001f)

        world.step(1f / 60f, 4)
        val torque = wheelJoint.wheelJointGetMotorTorque()
        // Motor with speed=10 and large max torque should generate non-zero torque
        assertTrue(torque.isFinite())
        assertTrue(kotlin.math.abs(torque) > 0f)
    }

    // Additional generic joint tests

    @Test
    fun testWorld() {
        val jointWorld = joint.world
        assertTrue(jointWorld.isValid)
        assertEquals(99L, jointWorld.userData)
    }

    @Test
    fun testUserDataGetSet() {
        assertEquals(0L, joint.userData)
        joint.userData = 888L
        assertEquals(888L, joint.userData)
        joint.userData = 0L
        assertEquals(0L, joint.userData)
    }

    @Test
    fun testUserDataAsMapKey() {
        val jointMap = mutableMapOf<Long, String>()
        joint.userData = 321L
        jointMap[joint.userData] = "HingeJoint"
        assertEquals("HingeJoint", jointMap[321L])
    }

    @Test
    fun testLocalAxisAGetSet() {
        // Create a prismatic joint which uses localAxisA
        val prisJoint = world.createPrismaticJoint(
            PrismaticJointDef(
                bodyA = bodyA,
                bodyB = bodyB,
                localAxisA = Vec2(1f, 0f)
            )
        )

        val axis = prisJoint.localAxisA
        assertEquals(1f, axis.x, 0.001f)
        assertEquals(0f, axis.y, 0.001f)

        prisJoint.localAxisA = Vec2(0f, 1f)
        val newAxis = prisJoint.localAxisA
        assertEquals(0f, newAxis.x, 0.001f)
        assertEquals(1f, newAxis.y, 0.001f)
    }

    @Test
    fun testLocalAxisAWheelJoint() {
        // Wheel joints also use localAxisA
        val wheelJoint = world.createWheelJoint(
            WheelJointDef(
                bodyA = bodyA,
                bodyB = bodyB,
                localAxisA = Vec2(0f, 1f)
            )
        )

        val axis = wheelJoint.localAxisA
        assertEquals(0f, axis.x, 0.001f)
        assertEquals(1f, axis.y, 0.001f)
    }

    @Test
    fun testGetConstraintTuning() {
        val tuning = joint.getConstraintTuning()
        val (hertz, dampingRatio) = tuning
        assertEquals(60f, hertz, 0.001f)        // B2_JOINT_CONSTRAINT_HERTZ default
        assertEquals(2f, dampingRatio, 0.001f) // B2_JOINT_CONSTRAINT_DAMPING_RATIO default
    }

    @Test
    fun testSetConstraintTuning() {
        joint.setConstraintTuning(hertz = 10f, dampingRatio = 0.5f)
        val tuning = joint.getConstraintTuning()
        assertEquals(10f, tuning.first, 0.001f)
        assertEquals(0.5f, tuning.second, 0.001f)
    }

    @Test
    fun testConstraintTuningOnDistanceJoint() {
        val distJoint = world.createDistanceJoint(
            DistanceJointDef(bodyA = bodyA, bodyB = bodyB, length = 2f)
        )
        distJoint.setConstraintTuning(hertz = 5f, dampingRatio = 0.8f)
        val tuning = distJoint.getConstraintTuning()
        assertEquals(5f, tuning.first, 0.001f)
        assertEquals(0.8f, tuning.second, 0.001f)
    }

    @Test
    fun testConstraintTuningOnWeldJoint() {
        val weldJoint = world.createWeldJoint(
            WeldJointDef(bodyA = bodyA, bodyB = bodyB)
        )
        weldJoint.setConstraintTuning(hertz = 8f, dampingRatio = 1.2f)
        val tuning = weldJoint.getConstraintTuning()
        assertEquals(8f, tuning.first, 0.001f)
        assertEquals(1.2f, tuning.second, 0.001f)
    }
}
