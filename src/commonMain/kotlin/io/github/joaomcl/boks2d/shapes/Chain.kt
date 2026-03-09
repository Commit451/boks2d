package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.core.World

/**
 * A chain shape is a series of connected line segments.
 * Chains can be used for static geometry like terrain or for dynamic chains.
 */
expect class Chain {
    /** Check if this chain reference is valid. */
    val isValid: Boolean

    /** Get the world that owns this chain. */
    val world: World

    /** Get the number of segments in this chain. */
    val segmentCount: Int

    /** Get the segment shapes that make up this chain. */
    fun getSegments(): List<Shape>

    /** Get the friction for all segments of this chain. */
    fun getFriction(): Float

    /** Set the friction for all segments of this chain. */
    fun setFriction(friction: Float)

    /** Get the restitution for all segments of this chain. */
    fun getRestitution(): Float

    /** Set the restitution for all segments of this chain. */
    fun setRestitution(restitution: Float)

    /** Get the material for all segments of this chain. */
    fun getMaterial(): Int

    /** Set the material for all segments of this chain. */
    fun setMaterial(material: Int)

    /** Destroy this chain and all its segments. */
    fun destroy()
}
