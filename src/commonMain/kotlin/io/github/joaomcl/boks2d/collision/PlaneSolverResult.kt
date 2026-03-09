package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2

/**
 * Result from the plane solver.
 *
 * @param translation The translation of the mover
 * @param iterationCount The number of iterations used by the solver
 */
data class PlaneSolverResult(
    val translation: Vec2,
    val iterationCount: Int
)
