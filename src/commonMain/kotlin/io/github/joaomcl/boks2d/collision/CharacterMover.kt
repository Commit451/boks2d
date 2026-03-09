package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2

/**
 * Character movement solver utilities.
 *
 * Use with [io.github.joaomcl.boks2d.core.World.collideMover] to implement kinematic character movement.
 */
expect object CharacterMover {

    /**
     * Solve the position of a mover that satisfies the given collision planes.
     *
     * @param targetDelta The desired movement from the position used to generate the collision planes
     * @param planes The collision planes (the solver may update the push field)
     * @return The solver result with translation and iteration count
     */
    fun solvePlanes(targetDelta: Vec2, planes: List<CollisionPlane>): PlaneSolverResult

    /**
     * Clip a velocity vector against collision planes.
     * Planes with zero push or clipVelocity set to false are skipped.
     *
     * @param vector The velocity vector to clip
     * @param planes The collision planes
     * @return The clipped velocity vector
     */
    fun clipVector(vector: Vec2, planes: List<CollisionPlane>): Vec2
}
