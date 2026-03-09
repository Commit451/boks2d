package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Functions for computing distances and casts between shapes.
 */
expect object Distance {
    /**
     * Compute the distance between two line segments, clamping at the end points if needed.
     *
     * @param p1 Start of segment 1
     * @param q1 End of segment 1
     * @param p2 Start of segment 2
     * @param q2 End of segment 2
     * @return The segment distance result
     */
    fun segmentDistance(p1: Vec2, q1: Vec2, p2: Vec2, q2: Vec2): SegmentDistanceResult

    /**
     * Compute the closest points between two shapes represented by proxies.
     *
     * @param input The distance input parameters
     * @return The distance output
     */
    fun shapeDistance(input: DistanceInput): DistanceOutput

    /**
     * Perform a linear shape cast between two shapes.
     *
     * @param input The shape cast input parameters
     * @return The cast output
     */
    fun shapeCast(input: ShapeCastPairInput): CastOutput

    /**
     * Make a shape proxy from a point cloud and radius.
     *
     * @param points The point cloud
     * @param radius The external radius
     * @return The shape proxy
     */
    fun makeProxy(points: List<Vec2>, radius: Float): ShapeProxy

    /**
     * Make a shape proxy from a point cloud with a position and rotation offset.
     *
     * @param points The point cloud
     * @param radius The external radius
     * @param position The position offset
     * @param rotation The rotation offset
     * @return The shape proxy
     */
    fun makeOffsetProxy(points: List<Vec2>, radius: Float, position: Vec2, rotation: Rot): ShapeProxy
}
