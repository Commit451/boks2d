package io.github.joaomcl.boks2d.core

/**
 * Body events from a simulation step.
 *
 * @param moveEvents List of body move events
 */
data class BodyEvents(
    val moveEvents: List<BodyMoveEvent>
)
