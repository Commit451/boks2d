package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Global Box2D functions.
 */
expect object Box2D {
    /**
     * Get the current Box2D version.
     */
    fun getVersion(): Version

    /**
     * Set the length units per meter. Box2D uses meters internally.
     * Adjust this if your game uses a different unit system (e.g. pixels).
     *
     * @param lengthUnits The number of your length units per meter
     */
    fun setLengthUnitsPerMeter(lengthUnits: Float)

    /**
     * Get the current length units per meter setting.
     */
    fun getLengthUnitsPerMeter(): Float

    /**
     * Compute the rotation between two unit vectors.
     *
     * @param v1 The first unit vector
     * @param v2 The second unit vector
     * @return The rotation that maps v1 to v2
     */
    fun computeRotationBetweenUnitVectors(v1: Vec2, v2: Vec2): Rot
}
