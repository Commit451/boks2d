package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.math.Vec2

/**
 * Definition for creating a chain shape.
 *
 * @param points The vertices of the chain
 * @param isLoop Whether the chain should form a closed loop
 * @param materials Optional per-segment surface materials
 * @param filter The collision filter
 * @param enableSensorEvents Enable sensor events for segments
 */
data class ChainDef(
    val points: List<Vec2>,
    val isLoop: Boolean = false,
    val materials: List<SurfaceMaterial>? = null,
    val filter: Filter = Filter.Default,
    val enableSensorEvents: Boolean = false
)
