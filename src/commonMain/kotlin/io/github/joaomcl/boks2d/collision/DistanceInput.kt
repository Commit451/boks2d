package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Transform

/**
 * Input for computing the distance between two shapes.
 *
 * @param proxyA The proxy for shape A
 * @param proxyB The proxy for shape B
 * @param transformA The world transform for shape A
 * @param transformB The world transform for shape B
 * @param useRadii Should the proxy radius be considered?
 */
data class DistanceInput(
    val proxyA: ShapeProxy,
    val proxyB: ShapeProxy,
    val transformA: Transform = Transform.Identity,
    val transformB: Transform = Transform.Identity,
    val useRadii: Boolean = true
)
