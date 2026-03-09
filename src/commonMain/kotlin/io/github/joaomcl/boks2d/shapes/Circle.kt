package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.math.Vec2

/**
 * A solid circle shape geometry.
 *
 * @param center The local center of the circle (relative to body position)
 * @param radius The radius of the circle
 */
data class Circle(
    val center: Vec2 = Vec2.Zero,
    val radius: Float
)
