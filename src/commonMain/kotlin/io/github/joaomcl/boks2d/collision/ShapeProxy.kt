package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2

/**
 * A convex shape proxy used for distance and cast queries.
 *
 * @param points The point cloud (max 8 vertices)
 * @param radius The external radius of the point cloud (may be zero)
 */
data class ShapeProxy(
    val points: List<Vec2>,
    val radius: Float = 0f
)
