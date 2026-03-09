package io.github.joaomcl.boks2d.joints

import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Revolute joint definition.
 *
 * A revolute joint forces two bodies to share a common anchor point (hinge).
 * The relative rotation about the shared point is the joint angle.
 * You can limit the relative rotation with a joint limit that specifies
 * a lower and upper angle. You can use a motor to drive the relative
 * rotation about the shared point.
 *
 * @param bodyA The first attached body
 * @param bodyB The second attached body
 * @param localAnchorA The local anchor point relative to bodyA's origin
 * @param localAnchorB The local anchor point relative to bodyB's origin
 */
data class RevoluteJointDef(
    val bodyA: Body,
    val bodyB: Body,
    val localAnchorA: Vec2 = Vec2.Zero,
    val localAnchorB: Vec2 = Vec2.Zero,

    /** The bodyB angle minus bodyA angle in the reference state (radians).
     *  This defines the zero angle for the joint limits and servo target. */
    val referenceAngle: Float = 0f,

    /** Enable a rotational spring on the revolute hinge axis */
    val enableSpring: Boolean = false,

    /** The spring stiffness Hertz, cycles per second */
    val hertz: Float = 0f,

    /** The spring damping ratio, non-dimensional */
    val dampingRatio: Float = 0f,

    /** Enable joint limits */
    val enableLimit: Boolean = false,

    /** The lower angle for the joint limit in radians. Minimum of -0.99*pi radians. */
    val lowerAngle: Float = 0f,

    /** The upper angle for the joint limit in radians. Maximum of 0.99*pi radians. */
    val upperAngle: Float = 0f,

    /** Enable the joint motor */
    val enableMotor: Boolean = false,

    /** The maximum motor torque, typically in newton-meters */
    val maxMotorTorque: Float = 0f,

    /** The desired motor speed in radians per second */
    val motorSpeed: Float = 0f,

    /** The target angle for the joint servo in radians.
     *  The joint will try to reach this angle when the motor is enabled.
     *  This defines the zero angle for the joint limit. */
    val targetAngle: Float = 0f,

    /** Set this flag to true if the attached bodies should collide */
    val collideConnected: Boolean = false
)
