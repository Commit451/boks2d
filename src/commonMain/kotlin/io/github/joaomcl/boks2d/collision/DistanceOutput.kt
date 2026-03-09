package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2

/**
 * Output of computing the distance between two shapes.
 *
 * @param pointA Closest point on shape A
 * @param pointB Closest point on shape B
 * @param normal Normal vector that points from A to B (invalid if distance is zero)
 * @param distance The final distance (zero if overlapped)
 * @param iterations Number of GJK iterations used
 * @param simplexCount The number of simplex vertices in the result
 */
data class DistanceOutput(
    val pointA: Vec2,
    val pointB: Vec2,
    val normal: Vec2,
    val distance: Float,
    val iterations: Int,
    val simplexCount: Int
)
