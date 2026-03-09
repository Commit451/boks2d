package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.B2_MAX_POLYGON_VERTICES
import io.github.joaomcl.boks2d.math.Vec2

/**
 * A solid convex polygon shape geometry.
 *
 * Use the companion object helper functions to create common polygons.
 *
 * @param vertices The polygon vertices (max 8 vertices)
 * @param radius Optional external radius for rounded polygons
 */
data class Polygon(
    val vertices: List<Vec2>,
    val radius: Float = 0f
) {
    init {
        require(vertices.size >= 3) { "Polygon must have at least 3 vertices" }
        require(vertices.size <= B2_MAX_POLYGON_VERTICES) { "Polygon must have at most $B2_MAX_POLYGON_VERTICES vertices (B2_MAX_POLYGON_VERTICES)" }
    }

    companion object {
        /**
         * Create a box (rectangle) polygon centered at the origin.
         *
         * @param halfWidth The half-width of the box (x-axis extent)
         * @param halfHeight The half-height of the box (y-axis extent)
         */
        fun makeBox(halfWidth: Float, halfHeight: Float): Polygon {
            return Polygon(
                vertices = listOf(
                    Vec2(-halfWidth, -halfHeight),
                    Vec2(halfWidth, -halfHeight),
                    Vec2(halfWidth, halfHeight),
                    Vec2(-halfWidth, halfHeight)
                )
            )
        }

        /**
         * Create a box (rectangle) polygon with an offset center.
         *
         * @param halfWidth The half-width of the box (x-axis extent)
         * @param halfHeight The half-height of the box (y-axis extent)
         * @param center The local center of the box
         * @param angle The rotation angle in radians
         */
        fun makeOffsetBox(
            halfWidth: Float,
            halfHeight: Float,
            center: Vec2,
            angle: Float = 0f
        ): Polygon {
            val cos = kotlin.math.cos(angle)
            val sin = kotlin.math.sin(angle)

            val vertices = listOf(
                Vec2(-halfWidth, -halfHeight),
                Vec2(halfWidth, -halfHeight),
                Vec2(halfWidth, halfHeight),
                Vec2(-halfWidth, halfHeight)
            ).map { v ->
                // Rotate and translate
                Vec2(
                    center.x + cos * v.x - sin * v.y,
                    center.y + sin * v.x + cos * v.y
                )
            }

            return Polygon(vertices)
        }

        /**
         * Create a rounded box polygon.
         *
         * @param halfWidth The half-width of the box (x-axis extent)
         * @param halfHeight The half-height of the box (y-axis extent)
         * @param radius The radius for rounding the corners
         */
        fun makeRoundedBox(halfWidth: Float, halfHeight: Float, radius: Float): Polygon {
            return Polygon(
                vertices = listOf(
                    Vec2(-halfWidth, -halfHeight),
                    Vec2(halfWidth, -halfHeight),
                    Vec2(halfWidth, halfHeight),
                    Vec2(-halfWidth, halfHeight)
                ),
                radius = radius
            )
        }
    }
}
