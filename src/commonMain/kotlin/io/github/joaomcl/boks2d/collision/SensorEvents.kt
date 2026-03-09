package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.shapes.Shape

/**
 * Event generated when a shape begins overlapping a sensor.
 *
 * Sensors are shapes with `isSensor = true` that detect overlaps
 * without generating collision responses.
 *
 * @param sensorShape The sensor shape that was triggered
 * @param visitorShape The shape that entered the sensor area
 */
data class SensorBeginTouchEvent(
    val sensorShape: Shape,
    val visitorShape: Shape
)

/**
 * Event generated when a shape stops overlapping a sensor.
 *
 * Note: The shapes may have been destroyed. Use [Shape.isValid] to confirm
 * validity before accessing shape data.
 *
 * @param sensorShape The sensor shape (may be destroyed)
 * @param visitorShape The shape that left the sensor area (may be destroyed)
 */
data class SensorEndTouchEvent(
    val sensorShape: Shape,
    val visitorShape: Shape
)

/**
 * Container for all sensor events from a simulation step.
 *
 * Sensor events are collected after each call to World.step().
 * Call World.getSensorEvents() to retrieve them.
 *
 * @param beginEvents List of shapes that entered sensors this step
 * @param endEvents List of shapes that left sensors this step
 */
data class SensorEvents(
    val beginEvents: List<SensorBeginTouchEvent>,
    val endEvents: List<SensorEndTouchEvent>
) {
    /** True if there are any events */
    val hasEvents: Boolean
        get() = beginEvents.isNotEmpty() || endEvents.isNotEmpty()

    companion object {
        val Empty = SensorEvents(emptyList(), emptyList())
    }
}
