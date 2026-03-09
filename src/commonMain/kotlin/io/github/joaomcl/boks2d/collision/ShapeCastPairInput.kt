package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Input for a shape-to-shape cast.
 *
 * @param proxyA The proxy for shape A
 * @param proxyB The proxy for shape B
 * @param transformA The world transform for shape A
 * @param transformB The world transform for shape B
 * @param translationB The translation of shape B
 * @param maxFraction The fraction of the translation to consider, typically 1
 * @param canEncroach Allows shapes with a radius to move slightly closer if already touching
 */
data class ShapeCastPairInput(
    val proxyA: ShapeProxy,
    val proxyB: ShapeProxy,
    val transformA: Transform = Transform.Identity,
    val transformB: Transform = Transform.Identity,
    val translationB: Vec2,
    val maxFraction: Float = 1f,
    val canEncroach: Boolean = false
)
