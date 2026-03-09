package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.Shape

/**
 * Contact data for a shape or body.
 *
 * @param shapeA The first shape in the contact
 * @param shapeB The second shape in the contact
 * @param normal The contact normal in world coordinates, pointing from shapeA to shapeB
 * @param points The contact points (up to 2 for a manifold)
 * @param normalImpulses The normal impulses applied at each contact point
 */
data class ContactData(
    val shapeA: Shape,
    val shapeB: Shape,
    val normal: Vec2,
    val points: List<Vec2>,
    val normalImpulses: List<Float>
)
