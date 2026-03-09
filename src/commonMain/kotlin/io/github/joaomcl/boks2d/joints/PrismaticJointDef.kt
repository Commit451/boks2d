package io.github.joaomcl.boks2d.joints

import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Prismatic joint definition.
 *
 * A prismatic joint allows for relative translation of two bodies along
 * a specified axis. A prismatic joint prevents relative rotation.
 * Therefore, a prismatic joint has a single degree of freedom.
 *
 * @param bodyA The first attached body
 * @param bodyB The second attached body
 * @param localAnchorA The local anchor point relative to bodyA's origin
 * @param localAnchorB The local anchor point relative to bodyB's origin
 * @param localAxisA The local translation unit axis in bodyA
 */
data class PrismaticJointDef(
    val bodyA: Body,
    val bodyB: Body,
    val localAnchorA: Vec2 = Vec2.Zero,
    val localAnchorB: Vec2 = Vec2.Zero,
    val localAxisA: Vec2 = Vec2(1f, 0f),

    /** The constrained angle between the bodies: bodyB_angle - bodyA_angle */
    val referenceAngle: Float = 0f,

    /** Enable a linear spring along the prismatic joint axis */
    val enableSpring: Boolean = false,

    /** The spring stiffness Hertz, cycles per second */
    val hertz: Float = 0f,

    /** The spring damping ratio, non-dimensional */
    val dampingRatio: Float = 0f,

    /** Enable the joint limit */
    val enableLimit: Boolean = false,

    /** The lower translation limit */
    val lowerTranslation: Float = 0f,

    /** The upper translation limit */
    val upperTranslation: Float = 0f,

    /** Enable the joint motor */
    val enableMotor: Boolean = false,

    /** The maximum motor force, typically in newtons */
    val maxMotorForce: Float = 0f,

    /** The desired motor speed, typically in meters per second */
    val motorSpeed: Float = 0f,

    /** The target translation for the joint servo, typically in meters. */
    val targetTranslation: Float = 0f,

    /** Set this flag to true if the attached bodies should collide */
    val collideConnected: Boolean = false
)
