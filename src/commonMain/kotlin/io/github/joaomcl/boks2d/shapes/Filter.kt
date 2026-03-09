package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.B2_DEFAULT_CATEGORY_BITS
import io.github.joaomcl.boks2d.B2_DEFAULT_MASK_BITS

/**
 * Collision filtering data.
 *
 * Collision filtering allows you to prevent collision between shapes.
 * Box2D supports collision filtering using category and mask bits.
 */
data class Filter(
    /**
     * The collision category bits. Normally you would just set one bit.
     * Default is 1 (a single category). Use maskBits to control what this shape collides with.
     */
    val categoryBits: ULong = B2_DEFAULT_CATEGORY_BITS,

    /**
     * The collision mask bits. This states the categories that this
     * shape would accept for collision.
     * Default is all bits set (collides with everything).
     */
    val maskBits: ULong = B2_DEFAULT_MASK_BITS,

    /**
     * Collision groups allow a certain group of objects to never collide (negative)
     * or always collide (positive). A group index of zero has no effect.
     * Non-zero group filtering always wins against the mask bits.
     */
    val groupIndex: Int = 0
) {
    companion object {
        /** Default filter that collides with everything. */
        val Default = Filter()
    }
}
