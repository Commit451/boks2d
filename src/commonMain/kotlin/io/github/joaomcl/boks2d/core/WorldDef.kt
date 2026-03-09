package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.math.Vec2

/**
 * Definition for creating a physics world.
 * Default values match Box2D's b2DefaultWorldDef().
 */
data class WorldDef(
    /** Gravity vector. Box2D has no up-vector defined. */
    val gravity: Vec2 = Vec2(0f, -10f),

    /** Restitution speed threshold (m/s). Collisions above this speed have restitution applied (will bounce). */
    val restitutionThreshold: Float = 1f,

    /** Threshold speed for hit events (m/s). */
    val hitEventThreshold: Float = 1f,

    /** Contact stiffness (cycles per second). Higher values increase overlap recovery speed but may cause jitter. */
    val contactHertz: Float = 30f,

    /** Contact bounciness. Lower values speed up overlap recovery but make resolution more energetic. */
    val contactDampingRatio: Float = 10f,

    /** Maximum speed for contact push-out resolution (m/s). */
    val maxContactPushSpeed: Float = 3f,

    /** Maximum linear speed for bodies (m/s). Default is 400 (faster than speed of sound). */
    val maximumLinearSpeed: Float = 400f,

    /** Can bodies go to sleep to improve performance. */
    val enableSleep: Boolean = true,

    /** Enable continuous collision detection to prevent fast bodies from tunneling through thin objects. */
    val enableContinuous: Boolean = true
)
