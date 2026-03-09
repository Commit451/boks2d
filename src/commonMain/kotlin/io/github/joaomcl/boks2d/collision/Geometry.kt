package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.core.MassData
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.Capsule
import io.github.joaomcl.boks2d.shapes.Circle
import io.github.joaomcl.boks2d.shapes.Polygon
import io.github.joaomcl.boks2d.shapes.Segment

/**
 * Geometry utilities for computing hulls, testing point overlap, building polygons,
 * and performing local ray casts against shape primitives.
 */
expect object Geometry {

    // Hull computation

    /** Compute the convex hull of a set of points. Returns a hull with 0 points on failure. */
    fun computeHull(points: List<Vec2>): Hull

    /** Validate a previously computed hull. This is expensive and should not be called at runtime. */
    fun validateHull(hull: Hull): Boolean

    // Polygon builders from hull

    /** Make a convex polygon from a convex hull. */
    fun makePolygon(hull: Hull, radius: Float = 0f): Polygon

    /** Make an offset convex polygon from a convex hull. */
    fun makeOffsetPolygon(hull: Hull, position: Vec2, rotation: Rot): Polygon

    /** Make an offset rounded convex polygon from a convex hull. */
    fun makeOffsetRoundedPolygon(hull: Hull, position: Vec2, rotation: Rot, radius: Float): Polygon

    // Box builders

    /** Make a square polygon (box with equal half-widths). */
    fun makeSquare(halfWidth: Float): Polygon

    /** Make a box polygon centered at the origin. */
    fun makeBox(halfWidth: Float, halfHeight: Float): Polygon

    /** Make a rounded box polygon centered at the origin. */
    fun makeRoundedBox(halfWidth: Float, halfHeight: Float, radius: Float): Polygon

    /** Make an offset box polygon. */
    fun makeOffsetBox(halfWidth: Float, halfHeight: Float, center: Vec2, rotation: Rot): Polygon

    /** Make an offset rounded box polygon. */
    fun makeOffsetRoundedBox(halfWidth: Float, halfHeight: Float, center: Vec2, rotation: Rot, radius: Float): Polygon

    /** Transform a polygon. Useful for transferring a shape from one body to another. */
    fun transformPolygon(transform: Transform, polygon: Polygon): Polygon

    // Point-in-shape tests

    /** Test a point for overlap with a circle in local space. */
    fun pointInCircle(point: Vec2, circle: Circle): Boolean

    /** Test a point for overlap with a capsule in local space. */
    fun pointInCapsule(point: Vec2, capsule: Capsule): Boolean

    /** Test a point for overlap with a convex polygon in local space. */
    fun pointInPolygon(point: Vec2, polygon: Polygon): Boolean

    // Local ray casts

    /** Ray cast versus circle shape in local space. Initial overlap is treated as a miss. */
    fun rayCastCircle(input: RayCastInput, circle: Circle): CastOutput

    /** Ray cast versus capsule shape in local space. Initial overlap is treated as a miss. */
    fun rayCastCapsule(input: RayCastInput, capsule: Capsule): CastOutput

    /** Ray cast versus segment shape in local space. Initial overlap is treated as a miss. */
    fun rayCastSegment(input: RayCastInput, segment: Segment, oneSided: Boolean = false): CastOutput

    /** Ray cast versus polygon shape in local space. Initial overlap is treated as a miss. */
    fun rayCastPolygon(input: RayCastInput, polygon: Polygon): CastOutput

    // Mass computation

    /** Compute mass properties of a circle. */
    fun computeCircleMass(circle: Circle, density: Float): MassData

    /** Compute mass properties of a capsule. */
    fun computeCapsuleMass(capsule: Capsule, density: Float): MassData

    /** Compute mass properties of a convex polygon. */
    fun computePolygonMass(polygon: Polygon, density: Float): MassData

    // AABB computation

    /** Compute the AABB of a transformed circle. */
    fun computeCircleAABB(circle: Circle, transform: Transform): AABB

    /** Compute the AABB of a transformed capsule. */
    fun computeCapsuleAABB(capsule: Capsule, transform: Transform): AABB

    /** Compute the AABB of a transformed polygon. */
    fun computePolygonAABB(polygon: Polygon, transform: Transform): AABB

    /** Compute the AABB of a transformed line segment. */
    fun computeSegmentAABB(segment: Segment, transform: Transform): AABB

    // Local shape casts

    /** Shape cast versus a circle. Initial overlap is treated as a miss. */
    fun shapeCastCircle(input: ShapeCastInput, circle: Circle): CastOutput

    /** Shape cast versus a capsule. Initial overlap is treated as a miss. */
    fun shapeCastCapsule(input: ShapeCastInput, capsule: Capsule): CastOutput

    /** Shape cast versus a segment. Initial overlap is treated as a miss. */
    fun shapeCastSegment(input: ShapeCastInput, segment: Segment): CastOutput

    /** Shape cast versus a polygon. Initial overlap is treated as a miss. */
    fun shapeCastPolygon(input: ShapeCastInput, polygon: Polygon): CastOutput
}
