package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2

/**
 * Axis-Aligned Bounding Box.
 *
 * An AABB is a rectangle aligned to the coordinate axes that fully contains
 * a shape or set of shapes. It's used for broad-phase collision detection
 * and spatial queries.
 *
 * @param lowerBound The lower vertex (minimum x, minimum y)
 * @param upperBound The upper vertex (maximum x, maximum y)
 */
data class AABB(
    val lowerBound: Vec2,
    val upperBound: Vec2
) {
    /** The center point of this AABB */
    val center: Vec2
        get() = Vec2(
            (lowerBound.x + upperBound.x) * 0.5f,
            (lowerBound.y + upperBound.y) * 0.5f
        )

    /** The half-widths (extents) of this AABB */
    val extents: Vec2
        get() = Vec2(
            (upperBound.x - lowerBound.x) * 0.5f,
            (upperBound.y - lowerBound.y) * 0.5f
        )

    /** The width of this AABB */
    val width: Float
        get() = upperBound.x - lowerBound.x

    /** The height of this AABB */
    val height: Float
        get() = upperBound.y - lowerBound.y

    /** Check if this AABB contains another AABB */
    fun contains(other: AABB): Boolean =
        lowerBound.x <= other.lowerBound.x &&
        lowerBound.y <= other.lowerBound.y &&
        upperBound.x >= other.upperBound.x &&
        upperBound.y >= other.upperBound.y

    /** Check if this AABB contains a point */
    fun contains(point: Vec2): Boolean =
        point.x >= lowerBound.x &&
        point.y >= lowerBound.y &&
        point.x <= upperBound.x &&
        point.y <= upperBound.y

    /** Check if this AABB overlaps with another AABB */
    fun overlaps(other: AABB): Boolean =
        lowerBound.x <= other.upperBound.x &&
        upperBound.x >= other.lowerBound.x &&
        lowerBound.y <= other.upperBound.y &&
        upperBound.y >= other.lowerBound.y

    companion object {
        /** Create an AABB from center and extents (half-widths) */
        fun fromCenterExtents(center: Vec2, extents: Vec2): AABB = AABB(
            lowerBound = Vec2(center.x - extents.x, center.y - extents.y),
            upperBound = Vec2(center.x + extents.x, center.y + extents.y)
        )
    }
}
