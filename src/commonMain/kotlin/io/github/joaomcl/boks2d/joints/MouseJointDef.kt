package io.github.joaomcl.boks2d.joints

import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Mouse joint definition.
 *
 * A mouse joint is used to make a point on a body track a specified
 * world point. This a soft constraint with a max force and uses a rotation
 * heuristic to prevent excessive rotation. This is typically used for
 * mouse interaction.
 *
 * @param bodyA The first attached body (usually a static/ground body)
 * @param bodyB The second attached body (the one being dragged)
 * @param target The initial world target point (where the mouse is)
 */
data class MouseJointDef(
    val bodyA: Body,
    val bodyB: Body,
    val target: Vec2,

    /** The maximum force in newtons */
    val maxForce: Float = 1f,

    /** The linear stiffness in Hertz */
    val hertz: Float = 4f,

    /** The linear damping ratio (non-dimensional) */
    val dampingRatio: Float = 1f,

    /** Set this flag to true if the attached bodies should collide */
    val collideConnected: Boolean = false
)
