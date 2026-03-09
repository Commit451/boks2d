package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.math.Transform

/**
 * An event for a body that moved during a simulation step.
 *
 * @param transform The new transform of the body
 * @param body The body that moved
 * @param fellAsleep Whether the body fell asleep during this step
 */
data class BodyMoveEvent(
    val transform: Transform,
    val body: Body,
    val fellAsleep: Boolean
)
