package io.github.joaomcl.boks2d.shapes

/**
 * Surface material properties for shapes. Controls friction, restitution,
 * and other surface interaction parameters.
 *
 * @param friction The Coulomb (dry) friction coefficient, usually in the range [0,1]
 * @param restitution The restitution (bounce) coefficient, usually in the range [0,1]
 * @param rollingResistance The rolling resistance coefficient, usually in the range [0,1]
 * @param tangentSpeed The tangent speed for conveyor belt behavior in m/s
 * @param userMaterialId User material identifier for custom collision processing
 * @param customColor Custom debug draw color (0 means use default)
 */
data class SurfaceMaterial(
    val friction: Float = 0.6f,
    val restitution: Float = 0f,
    val rollingResistance: Float = 0f,
    val tangentSpeed: Float = 0f,
    val userMaterialId: Int = 0,
    val customColor: UInt = 0u
)
