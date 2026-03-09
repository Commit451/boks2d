package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Plane
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Result from a character mover collision query.
 *
 * @param plane The collision plane between the mover and a convex shape
 * @param point The collision point on the shape
 * @param hit Did the collision register a hit?
 */
data class PlaneResult(
    val plane: Plane,
    val point: Vec2,
    val hit: Boolean
)
