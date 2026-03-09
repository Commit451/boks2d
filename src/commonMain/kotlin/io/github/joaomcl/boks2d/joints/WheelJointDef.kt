package io.github.joaomcl.boks2d.joints

import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Wheel joint definition.
 *
 * A wheel joint allows for relative rotation between two bodies about
 * a specified anchor point with a spring/damper suspension. It also
 * allows for a linear constraint along a specified axis.
 *
 * This is designed for vehicle suspensions.
 *
 * @param bodyA The first attached body (usually the car chassis)
 * @param bodyB The second attached body (usually the wheel)
 * @param localAnchorA The local anchor point relative to bodyA's origin
 * @param localAnchorB The local anchor point relative to bodyB's origin
 * @param localAxisA The local translation unit axis in bodyA (suspension direction)
 */
data class WheelJointDef(
    val bodyA: Body,
    val bodyB: Body,
    val localAnchorA: Vec2 = Vec2.Zero,
    val localAnchorB: Vec2 = Vec2.Zero,
    val localAxisA: Vec2 = Vec2(0f, 1f),

    /** Enable a linear spring along the local axis */
    val enableSpring: Boolean = true,

    /** Spring stiffness in Hertz */
    val hertz: Float = 1f,

    /** Spring damping ratio, non-dimensional */
    val dampingRatio: Float = 0.7f,

    /** Enable the joint linear limit */
    val enableLimit: Boolean = false,

    /** The lower translation limit */
    val lowerTranslation: Float = 0f,

    /** The upper translation limit */
    val upperTranslation: Float = 0f,

    /** Enable the joint rotational motor */
    val enableMotor: Boolean = false,

    /** The maximum motor torque, typically in newton-meters */
    val maxMotorTorque: Float = 0f,

    /** The desired motor speed in radians per second */
    val motorSpeed: Float = 0f,

    /** Set this flag to true if the attached bodies should collide */
    val collideConnected: Boolean = false
)
