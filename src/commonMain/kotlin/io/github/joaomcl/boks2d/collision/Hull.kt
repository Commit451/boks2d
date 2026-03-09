package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2

/**
 * A convex hull computed from a set of points.
 * Used to create convex polygons via Geometry.makePolygon().
 *
 * @param points The hull vertices (max 8)
 */
data class Hull(
    val points: List<Vec2>
)
