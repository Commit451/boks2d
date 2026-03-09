package io.github.joaomcl.boks2d

/**
 * Box2D constants used across the library.
 * Values match Box2D's constants.h with b2_lengthUnitsPerMeter = 1.0.
 */

// Collision filtering

/** The default collision category bits. Normally you would just set one bit. */
val B2_DEFAULT_CATEGORY_BITS: ULong = 1uL

/** The default collision mask bits (all bits set, collides with everything). */
val B2_DEFAULT_MASK_BITS: ULong = ULong.MAX_VALUE

// Geometry

/** Maximum number of vertices for a convex polygon. */
const val B2_MAX_POLYGON_VERTICES = 8

// Physics limits

/**
 * A large value used as an upper bound for distances and lengths.
 * Positions greater than about 16km will have precision problems,
 * so 100km as a limit should be fine in all cases.
 */
const val B2_HUGE = 100_000f

/** Single-precision floating point epsilon, used as a minimum threshold for normalization. */
const val B2_FLT_EPSILON = 1.192092896e-7f