package io.github.joaomcl.boks2d.math

/**
 * A 2D plane defined by a normal and offset.
 * separation = dot(normal, point) - offset
 *
 * @param normal The plane normal
 * @param offset The plane offset
 */
data class Plane(
    val normal: Vec2,
    val offset: Float
)
