package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2

/**
 * Low-level ray cast input data for local geometry queries.
 *
 * @param origin Start point of the ray
 * @param translation Translation of the ray (direction and length)
 * @param maxFraction The maximum fraction of the translation to consider (typically 1.0)
 */
data class RayCastInput(
    val origin: Vec2,
    val translation: Vec2,
    val maxFraction: Float = 1f
)
