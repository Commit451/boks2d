package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.math.Vec2

/**
 * A line segment shape geometry.
 *
 * @param point1 The first point of the segment
 * @param point2 The second point of the segment
 */
data class Segment(
    val point1: Vec2,
    val point2: Vec2
)
