package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2

/**
 * Low-level shape cast input data for local geometry queries.
 *
 * @param proxy The shape proxy defining the cast shape
 * @param translation Translation of the shape cast (direction and length)
 * @param maxFraction The maximum fraction of the translation to consider (typically 1.0)
 */
data class ShapeCastInput(
    val proxy: ShapeProxy,
    val translation: Vec2,
    val maxFraction: Float = 1f
)
