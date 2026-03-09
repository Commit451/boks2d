package io.github.joaomcl.boks2d.joints

import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Weld joint definition.
 *
 * A weld joint connects two bodies together rigidly, constraining both
 * relative translation and rotation. This constraint provides springs to
 * mimic soft-body simulation. May be useful for breakable structures where
 * you want to break a connection once the force is too great.
 *
 * @param bodyA The first attached body
 * @param bodyB The second attached body
 * @param localAnchorA The local anchor point relative to bodyA's origin
 * @param localAnchorB The local anchor point relative to bodyB's origin
 */
data class WeldJointDef(
    val bodyA: Body,
    val bodyB: Body,
    val localAnchorA: Vec2 = Vec2.Zero,
    val localAnchorB: Vec2 = Vec2.Zero,

    /** The bodyB angle minus bodyA angle in the reference state (radians) */
    val referenceAngle: Float = 0f,

    /** Linear stiffness expressed as Hertz (cycles per second). Use zero for maximum stiffness. */
    val linearHertz: Float = 0f,

    /** Angular stiffness expressed as Hertz (cycles per second). Use zero for maximum stiffness. */
    val angularHertz: Float = 0f,

    /** Linear damping ratio, non-dimensional. Use 1 for critical damping. */
    val linearDampingRatio: Float = 0f,

    /** Angular damping ratio, non-dimensional. Use 1 for critical damping. */
    val angularDampingRatio: Float = 0f,

    /** Set this flag to true if the attached bodies should collide */
    val collideConnected: Boolean = false
)
