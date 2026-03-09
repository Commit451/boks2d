package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.math.Vec2

/**
 * Mass data for a body. Computed from shape geometry and density.
 *
 * @param mass The mass of the body, usually in kilograms
 * @param center The position of the center of mass in local coordinates
 * @param rotationalInertia The rotational inertia of the body about the local origin, usually in kg*m^2
 */
data class MassData(
    val mass: Float,
    val center: Vec2,
    val rotationalInertia: Float
)
