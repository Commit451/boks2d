package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Plane

/**
 * A collision plane used by the character mover solver.
 *
 * @param plane The collision plane between the mover and some shape
 * @param pushLimit Setting this to Float.MAX_VALUE makes the plane rigid. Lower values make soft collision. Usually in meters.
 * @param push The push on the mover determined by the solver. Usually in meters.
 * @param clipVelocity Should the velocity be clipped against this plane? Should be false for soft collision.
 */
data class CollisionPlane(
    val plane: Plane,
    val pushLimit: Float = Float.MAX_VALUE,
    val push: Float = 0f,
    val clipVelocity: Boolean = true
)
