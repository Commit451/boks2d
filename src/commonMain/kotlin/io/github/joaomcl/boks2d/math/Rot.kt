package io.github.joaomcl.boks2d.math

import kotlin.math.cos
import kotlin.math.sin

/**
 * 2D rotation represented as cosine and sine of the angle.
 * This is more efficient than storing the angle directly.
 */
data class Rot(val cos: Float, val sin: Float) {
    companion object {
        val Identity = Rot(1f, 0f)

        fun fromAngle(angle: Float): Rot = Rot(cos(angle), sin(angle))
    }

    val angle: Float get() = kotlin.math.atan2(sin, cos)

    operator fun times(other: Rot) = Rot(
        cos * other.cos - sin * other.sin,
        sin * other.cos + cos * other.sin
    )

    fun inverse() = Rot(cos, -sin)

    fun rotateVector(v: Vec2) = Vec2(
        cos * v.x - sin * v.y,
        sin * v.x + cos * v.y
    )

    fun inverseRotateVector(v: Vec2) = Vec2(
        cos * v.x + sin * v.y,
        -sin * v.x + cos * v.y
    )
}
