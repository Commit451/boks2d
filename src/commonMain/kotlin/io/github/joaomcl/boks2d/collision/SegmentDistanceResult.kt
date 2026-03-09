package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2

/**
 * Result of a segment-to-segment distance query.
 *
 * @param closest1 The closest point on the first segment
 * @param closest2 The closest point on the second segment
 * @param fraction1 The barycentric coordinate on the first segment
 * @param fraction2 The barycentric coordinate on the second segment
 * @param distanceSquared The squared distance between the closest points
 */
data class SegmentDistanceResult(
    val closest1: Vec2,
    val closest2: Vec2,
    val fraction1: Float,
    val fraction2: Float,
    val distanceSquared: Float
)
