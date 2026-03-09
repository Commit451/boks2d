package io.github.joaomcl.boks2d.math

/**
 * A 2D transform containing position and rotation.
 */
data class Transform(val position: Vec2, val rotation: Rot) {
    companion object {
        val Identity = Transform(Vec2.Zero, Rot.Identity)
    }

    fun transformPoint(point: Vec2): Vec2 {
        return position + rotation.rotateVector(point)
    }

    fun inverseTransformPoint(point: Vec2): Vec2 {
        return rotation.inverseRotateVector(point - position)
    }

    operator fun times(other: Transform) = Transform(
        position + rotation.rotateVector(other.position),
        rotation * other.rotation
    )
}
