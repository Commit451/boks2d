package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.Shape

/**
 * Event generated when two shapes begin touching.
 *
 * @param shapeA The first shape involved in the contact
 * @param shapeB The second shape involved in the contact
 */
data class ContactBeginTouchEvent(
    val shapeA: Shape,
    val shapeB: Shape
)

/**
 * Event generated when two shapes stop touching.
 *
 * Note: The shapes may have been destroyed. Use [Shape.isValid] to confirm
 * validity before accessing shape data.
 *
 * @param shapeA The first shape involved in the contact
 * @param shapeB The second shape involved in the contact
 */
data class ContactEndTouchEvent(
    val shapeA: Shape,
    val shapeB: Shape
)

/**
 * Event generated when two shapes collide with significant impact.
 *
 * Hit events are only generated when the approach speed exceeds the
 * world's hit event threshold (configurable in WorldDef).
 *
 * @param shapeA The first shape involved in the collision
 * @param shapeB The second shape involved in the collision
 * @param point The point of impact in world coordinates
 * @param normal Normal vector pointing from shapeA to shapeB
 * @param approachSpeed The speed at which the shapes were approaching (always positive), typically in meters per second
 */
data class ContactHitEvent(
    val shapeA: Shape,
    val shapeB: Shape,
    val point: Vec2,
    val normal: Vec2,
    val approachSpeed: Float
)

/**
 * Container for all contact events from a simulation step.
 *
 * Contact events are collected after each call to World.step().
 * Call World.getContactEvents() to retrieve them.
 *
 * @param beginEvents List of new contacts that started this step
 * @param endEvents List of contacts that ended this step
 * @param hitEvents List of high-speed impacts this step
 */
data class ContactEvents(
    val beginEvents: List<ContactBeginTouchEvent>,
    val endEvents: List<ContactEndTouchEvent>,
    val hitEvents: List<ContactHitEvent>
) {
    /** True if there are any events */
    val hasEvents: Boolean
        get() = beginEvents.isNotEmpty() || endEvents.isNotEmpty() || hitEvents.isNotEmpty()

    companion object {
        val Empty = ContactEvents(emptyList(), emptyList(), emptyList())
    }
}
