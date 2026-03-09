package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.B2_DEFAULT_MASK_BITS
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Definition for a radial explosion.
 *
 * @param position The center of the explosion in world coordinates
 * @param radius The maximum radius of the explosion
 * @param falloff The falloff radius. Beyond this distance the impulse decreases linearly to zero at radius.
 * @param impulsePerLength The impulse magnitude per unit length, usually in kg*m/s
 * @param maskBits Collision mask bits to filter which shapes are affected
 */
data class ExplosionDef(
    val position: Vec2 = Vec2.Zero,
    val radius: Float = 1f,
    val falloff: Float = 1f,
    val impulsePerLength: Float = 1f,
    val maskBits: ULong = B2_DEFAULT_MASK_BITS
)
