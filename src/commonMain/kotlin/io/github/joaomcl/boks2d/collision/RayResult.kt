package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.Shape

/**
 * Result of a raycast query.
 *
 * @param hit Whether the ray hit anything
 * @param shape The shape that was hit (null if no hit)
 * @param point The point of intersection in world coordinates
 * @param normal The surface normal at the intersection point
 * @param fraction The fraction along the ray (0 to 1) where the hit occurred.
 *   If there is initial overlap, the fraction and normal will be zero while the point
 *   is an arbitrary point in the overlap region.
 */
data class RayResult(
    val hit: Boolean,
    val shape: Shape?,
    val point: Vec2,
    val normal: Vec2,
    val fraction: Float
) {
    companion object {
        /** A result indicating no hit */
        val NoHit = RayResult(
            hit = false,
            shape = null,
            point = Vec2.Zero,
            normal = Vec2.Zero,
            fraction = 1f
        )
    }
}
