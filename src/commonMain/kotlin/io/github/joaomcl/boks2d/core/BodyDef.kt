package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Definition for creating a rigid body.
 * Use the builder pattern or default values to configure.
 */
data class BodyDef(
    /** The body type: static, kinematic, or dynamic. */
    val type: BodyType = BodyType.Static,

    /** The initial world position of the body. Avoid creating bodies at the origin then moving them. */
    val position: Vec2 = Vec2.Zero,

    /** The initial world rotation of the body. */
    val rotation: Rot = Rot.Identity,

    /** The initial linear velocity of the body's origin in world coordinates. */
    val linearVelocity: Vec2 = Vec2.Zero,

    /** The initial angular velocity of the body in radians per second. */
    val angularVelocity: Float = 0f,

    /** Linear damping is used to reduce the linear velocity.
     *  Damping is different from friction because friction only occurs with contact.
     *  Damping is not a replacement for friction and the two effects should be used together.
     *  Damping parameters should be between 0 and infinity, with 0 meaning no damping
     *  and infinity meaning full damping. Normally you will use a damping value between 0 and 0.1. */
    val linearDamping: Float = 0f,

    /** Angular damping is used to reduce the angular velocity.
     *  Damping is different from friction because friction only occurs with contact.
     *  Damping parameters should be between 0 and infinity, with 0 meaning no damping
     *  and infinity meaning full damping. Normally you will use a damping value between 0 and 0.1. */
    val angularDamping: Float = 0f,

    /** Scale the gravity applied to this body. Non-dimensional. */
    val gravityScale: Float = 1f,

    /** Sleep speed threshold, default 0.05 meters per second. */
    val sleepThreshold: Float = 0.05f,

    /** Set this flag to false if this body should never fall asleep. */
    val allowSleep: Boolean = true,

    /** Is this body initially awake or sleeping? */
    val isAwake: Boolean = true,

    /** Should this body be prevented from rotating? Useful for characters. */
    val fixedRotation: Boolean = false,

    /** Treat this body as high speed object that performs continuous collision detection
     *  against dynamic and kinematic bodies, but not other bullet bodies.
     *  Warning: Bullets should be used sparingly. They are not a solution for general dynamic-versus-dynamic
     *  continuous collision. They may interfere with joint constraints. */
    val isBullet: Boolean = false,

    /** Used to disable a body. A disabled body does not move or collide. */
    val isEnabled: Boolean = true,

    /** Allow this body to have faster rotation than normal.
     *  This increases the upper bound on the body angular velocity.
     *  Use this if a body has a small extent and high angular velocity.
     *  Warning: Increasing this can lead to instabilities. */
    val allowFastRotation: Boolean = false
)
