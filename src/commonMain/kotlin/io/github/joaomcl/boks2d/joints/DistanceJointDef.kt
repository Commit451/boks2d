package io.github.joaomcl.boks2d.joints

import io.github.joaomcl.boks2d.B2_HUGE
import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Distance joint definition.
 *
 * A distance joint constrains two points on two bodies to remain at
 * a fixed distance from each other. You can view this as a massless,
 * rigid rod.
 *
 * @param bodyA The first attached body
 * @param bodyB The second attached body
 * @param localAnchorA The local anchor point relative to bodyA's origin
 * @param localAnchorB The local anchor point relative to bodyB's origin
 * @param length The rest length of this joint (distance between anchors). Clamped to a stable minimum value.
 */
data class DistanceJointDef(
    val bodyA: Body,
    val bodyB: Body,
    val localAnchorA: Vec2 = Vec2.Zero,
    val localAnchorB: Vec2 = Vec2.Zero,
    val length: Float = 1f,

    /** Enable the distance constraint to behave like a spring.
     *  If false then the distance joint will be rigid, overriding the limit and motor. */
    val enableSpring: Boolean = false,

    /** The spring linear stiffness Hertz, cycles per second */
    val hertz: Float = 0f,

    /** The spring linear damping ratio, non-dimensional */
    val dampingRatio: Float = 0f,

    /** Enable the joint limit */
    val enableLimit: Boolean = false,

    /** Minimum length. Clamped to a stable minimum value. */
    val minLength: Float = 0f,

    /** Maximum length. Must be greater than or equal to the minimum length. */
    val maxLength: Float = B2_HUGE,

    /** Enable the joint motor */
    val enableMotor: Boolean = false,

    /** The maximum motor force, usually in newtons */
    val maxMotorForce: Float = 0f,

    /** The desired motor speed, usually in meters per second */
    val motorSpeed: Float = 0f,

    /** Set this flag to true if the attached bodies should collide */
    val collideConnected: Boolean = false
)
