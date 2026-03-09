package io.github.joaomcl.boks2d.shapes

/**
 * Definition for creating a shape.
 * Default values match Box2D's b2DefaultShapeDef().
 */
data class ShapeDef(
    /** The density, usually in kg/m^2. */
    val density: Float = 1f,

    /** The Coulomb (dry) friction coefficient, usually in the range [0,1]. */
    val friction: Float = 0.6f,

    /** The coefficient of restitution (bounce) usually in the range [0,1]. */
    val restitution: Float = 0f,

    /** The rolling resistance, usually in the range [0,1]. */
    val rollingResistance: Float = 0f,

    /** The tangent speed for conveyor belt behavior in meters per second. */
    val tangentSpeed: Float = 0f,

    /** Collision filtering data. */
    val filter: Filter = Filter.Default,

    /** A sensor shape generates overlap events but never generates a collision response.
     *  Sensors do not have continuous collision. Sensors still contribute to the body mass
     *  if they have non-zero density. */
    val isSensor: Boolean = false,

    /** Enable sensor events for this shape. False by default, even for sensors. */
    val enableSensorEvents: Boolean = false,

    /** Enable contact events for this shape. Only applies to kinematic and dynamic bodies. Ignored for sensors. */
    val enableContactEvents: Boolean = false,

    /** Enable hit events for this shape. Only applies to kinematic and dynamic bodies. Ignored for sensors. */
    val enableHitEvents: Boolean = false,

    /** Enable pre-solve contact events for this shape. Only applies to dynamic bodies.
     *  These are expensive and must be carefully handled due to threading. Ignored for sensors. */
    val enablePreSolveEvents: Boolean = false,

    /** When true, the shape will trigger a contact creation callback even if the
     *  collision filter would normally prevent it. This is useful for custom filtering. */
    val invokeContactCreation: Boolean = true,

    /** When true, adding/removing this shape will automatically update the body mass properties.
     *  Set to false if you want to manually call applyMassFromShapes(). */
    val updateBodyMass: Boolean = true
)
