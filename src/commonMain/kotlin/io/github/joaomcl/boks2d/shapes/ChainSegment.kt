package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.math.Vec2

/**
 * A chain segment with ghost vertices for smooth collision.
 *
 * @param ghost1 The ghost vertex before point1
 * @param segment The actual segment
 * @param ghost2 The ghost vertex after point2
 * @param chainId The owning chain shape index (internal)
 */
data class ChainSegment(
    val ghost1: Vec2,
    val segment: Segment,
    val ghost2: Vec2,
    val chainId: Int
)
