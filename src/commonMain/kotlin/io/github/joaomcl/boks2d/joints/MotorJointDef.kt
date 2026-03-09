package io.github.joaomcl.boks2d.joints

import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Motor joint definition.
 *
 * A motor joint lets you control the motion of a body by specifying
 * target position and rotation offsets. You can set the maximum motor
 * force and torque that will be applied to reach the target.
 * If the body is blocked, it will stop and the contact forces will
 * be proportional to the maximum motor force and torque.
 *
 * @param bodyA The first attached body
 * @param bodyB The second attached body
 */
data class MotorJointDef(
    val bodyA: Body,
    val bodyB: Body,

    /** Position of bodyB minus the position of bodyA, in bodyA's frame */
    val linearOffset: Vec2 = Vec2.Zero,

    /** The bodyB angle minus bodyA angle in radians */
    val angularOffset: Float = 0f,

    /** The maximum motor force in newtons */
    val maxForce: Float = 1f,

    /** The maximum motor torque in newton-meters */
    val maxTorque: Float = 1f,

    /** Position correction factor in the range [0,1] */
    val correctionFactor: Float = 0.3f,

    /** Set this flag to true if the attached bodies should collide */
    val collideConnected: Boolean = false
)
