package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2

/**
 * Low-level ray cast or shape cast output data.
 *
 * @param normal The surface normal at the hit point
 * @param point The surface hit point
 * @param fraction The fraction of the input translation at collision
 * @param iterations The number of iterations used
 * @param hit Did the cast hit?
 */
data class CastOutput(
    val normal: Vec2,
    val point: Vec2,
    val fraction: Float,
    val iterations: Int,
    val hit: Boolean
)
