package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.math.Vec2

/**
 * A solid capsule shape geometry.
 * A capsule is two semicircles connected by a rectangle.
 *
 * @param center1 Local center of the first semicircle
 * @param center2 Local center of the second semicircle
 * @param radius The radius of the semicircles
 */
data class Capsule(
    val center1: Vec2,
    val center2: Vec2,
    val radius: Float
)
