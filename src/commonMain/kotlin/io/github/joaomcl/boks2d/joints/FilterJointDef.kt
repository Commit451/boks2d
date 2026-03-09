package io.github.joaomcl.boks2d.joints

import io.github.joaomcl.boks2d.core.Body

/**
 * Definition for a filter joint.
 * A filter joint is used to disable collision between two bodies.
 *
 * @param bodyA The first body
 * @param bodyB The second body
 */
data class FilterJointDef(
    val bodyA: Body,
    val bodyB: Body
)
