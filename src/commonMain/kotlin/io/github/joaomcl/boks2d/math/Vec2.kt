package io.github.joaomcl.boks2d.math

/**
 * 2D vector for physics calculations.
 */
data class Vec2(val x: Float, val y: Float) {
    companion object {
        val Zero = Vec2(0f, 0f)
    }

    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)
    operator fun times(scalar: Float) = Vec2(x * scalar, y * scalar)
    operator fun div(scalar: Float) = Vec2(x / scalar, y / scalar)
    operator fun unaryMinus() = Vec2(-x, -y)

    fun length() = kotlin.math.sqrt(x * x + y * y)
    fun lengthSquared() = x * x + y * y

    fun normalized(): Vec2 {
        val len = length()
        return if (len > io.github.joaomcl.boks2d.B2_FLT_EPSILON) this / len else Zero
    }

    fun dot(other: Vec2) = x * other.x + y * other.y
    fun cross(other: Vec2) = x * other.y - y * other.x
}
