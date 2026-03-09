package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.NativeLoader
import io.github.joaomcl.boks2d.core.MassData
import io.github.joaomcl.boks2d.flattenPoints
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.Capsule
import io.github.joaomcl.boks2d.shapes.Circle
import io.github.joaomcl.boks2d.shapes.Polygon
import io.github.joaomcl.boks2d.shapes.Segment

actual object Geometry {

    init {
        NativeLoader.ensureLoaded()
    }

    // Helper: parse polygon result from float array
    // Format: [vertCount, radius, v0x, v0y, v1x, v1y, ...]
    private fun parsePolygonResult(result: FloatArray): Polygon {
        val count = result[0].toInt()
        val radius = result[1]
        val verts = (0 until count).map { i -> Vec2(result[2 + i * 2], result[3 + i * 2]) }
        return Polygon(verts, radius)
    }

    // Hull computation

    actual fun computeHull(points: List<Vec2>): Hull {
        val result = FloatArray(17) // [count, p0x, p0y, ..., p7x, p7y]
        nativeComputeHull(flattenPoints(points), points.size, result)
        val count = result[0].toInt()
        val pts = (0 until count).map { i -> Vec2(result[1 + i * 2], result[2 + i * 2]) }
        return Hull(pts)
    }

    actual fun validateHull(hull: Hull): Boolean {
        return nativeValidateHull(flattenPoints(hull.points), hull.points.size)
    }

    // Polygon builders from hull

    actual fun makePolygon(hull: Hull, radius: Float): Polygon {
        val result = FloatArray(18) // [count, radius, v0x, v0y, ...]
        nativeMakePolygon(flattenPoints(hull.points), hull.points.size, radius, result)
        return parsePolygonResult(result)
    }

    actual fun makeOffsetPolygon(hull: Hull, position: Vec2, rotation: Rot): Polygon {
        val result = FloatArray(18)
        nativeMakeOffsetPolygon(flattenPoints(hull.points), hull.points.size, position.x, position.y, rotation.cos, rotation.sin, result)
        return parsePolygonResult(result)
    }

    actual fun makeOffsetRoundedPolygon(hull: Hull, position: Vec2, rotation: Rot, radius: Float): Polygon {
        val result = FloatArray(18)
        nativeMakeOffsetRoundedPolygon(flattenPoints(hull.points), hull.points.size, position.x, position.y, rotation.cos, rotation.sin, radius, result)
        return parsePolygonResult(result)
    }

    // Box builders

    actual fun makeSquare(halfWidth: Float): Polygon {
        val result = FloatArray(18)
        nativeMakeSquare(halfWidth, result)
        return parsePolygonResult(result)
    }

    actual fun makeBox(halfWidth: Float, halfHeight: Float): Polygon {
        val result = FloatArray(18)
        nativeMakeBox(halfWidth, halfHeight, result)
        return parsePolygonResult(result)
    }

    actual fun makeRoundedBox(halfWidth: Float, halfHeight: Float, radius: Float): Polygon {
        val result = FloatArray(18)
        nativeMakeRoundedBox(halfWidth, halfHeight, radius, result)
        return parsePolygonResult(result)
    }

    actual fun makeOffsetBox(halfWidth: Float, halfHeight: Float, center: Vec2, rotation: Rot): Polygon {
        val result = FloatArray(18)
        nativeMakeOffsetBox(halfWidth, halfHeight, center.x, center.y, rotation.cos, rotation.sin, result)
        return parsePolygonResult(result)
    }

    actual fun makeOffsetRoundedBox(halfWidth: Float, halfHeight: Float, center: Vec2, rotation: Rot, radius: Float): Polygon {
        val result = FloatArray(18)
        nativeMakeOffsetRoundedBox(halfWidth, halfHeight, center.x, center.y, rotation.cos, rotation.sin, radius, result)
        return parsePolygonResult(result)
    }

    actual fun transformPolygon(transform: Transform, polygon: Polygon): Polygon {
        val result = FloatArray(18)
        nativeTransformPolygon(
            transform.position.x, transform.position.y,
            transform.rotation.cos, transform.rotation.sin,
            flattenPoints(polygon.vertices), polygon.vertices.size, polygon.radius,
            result
        )
        return parsePolygonResult(result)
    }

    // Point-in-shape tests

    actual fun pointInCircle(point: Vec2, circle: Circle): Boolean {
        return nativePointInCircle(point.x, point.y, circle.center.x, circle.center.y, circle.radius)
    }

    actual fun pointInCapsule(point: Vec2, capsule: Capsule): Boolean {
        return nativePointInCapsule(point.x, point.y, capsule.center1.x, capsule.center1.y, capsule.center2.x, capsule.center2.y, capsule.radius)
    }

    actual fun pointInPolygon(point: Vec2, polygon: Polygon): Boolean {
        return nativePointInPolygon(point.x, point.y, flattenPoints(polygon.vertices), polygon.vertices.size, polygon.radius)
    }

    // Local ray casts - result format: [normalX, normalY, pointX, pointY, fraction, iterations, hit(0/1)]

    private fun parseCastOutput(result: FloatArray): CastOutput {
        return CastOutput(
            normal = Vec2(result[0], result[1]),
            point = Vec2(result[2], result[3]),
            fraction = result[4],
            iterations = result[5].toInt(),
            hit = result[6] != 0f
        )
    }

    actual fun rayCastCircle(input: RayCastInput, circle: Circle): CastOutput {
        val result = FloatArray(7)
        nativeRayCastCircle(
            input.origin.x, input.origin.y, input.translation.x, input.translation.y, input.maxFraction,
            circle.center.x, circle.center.y, circle.radius,
            result
        )
        return parseCastOutput(result)
    }

    actual fun rayCastCapsule(input: RayCastInput, capsule: Capsule): CastOutput {
        val result = FloatArray(7)
        nativeRayCastCapsule(
            input.origin.x, input.origin.y, input.translation.x, input.translation.y, input.maxFraction,
            capsule.center1.x, capsule.center1.y, capsule.center2.x, capsule.center2.y, capsule.radius,
            result
        )
        return parseCastOutput(result)
    }

    actual fun rayCastSegment(input: RayCastInput, segment: Segment, oneSided: Boolean): CastOutput {
        val result = FloatArray(7)
        nativeRayCastSegment(
            input.origin.x, input.origin.y, input.translation.x, input.translation.y, input.maxFraction,
            segment.point1.x, segment.point1.y, segment.point2.x, segment.point2.y, oneSided,
            result
        )
        return parseCastOutput(result)
    }

    actual fun rayCastPolygon(input: RayCastInput, polygon: Polygon): CastOutput {
        val result = FloatArray(7)
        nativeRayCastPolygon(
            input.origin.x, input.origin.y, input.translation.x, input.translation.y, input.maxFraction,
            flattenPoints(polygon.vertices), polygon.vertices.size, polygon.radius,
            result
        )
        return parseCastOutput(result)
    }

    // Mass computation - result format: [mass, centerX, centerY, rotationalInertia]

    private fun parseMassData(result: FloatArray): MassData {
        return MassData(
            mass = result[0],
            center = Vec2(result[1], result[2]),
            rotationalInertia = result[3]
        )
    }

    actual fun computeCircleMass(circle: Circle, density: Float): MassData {
        val result = FloatArray(4)
        nativeComputeCircleMass(circle.center.x, circle.center.y, circle.radius, density, result)
        return parseMassData(result)
    }

    actual fun computeCapsuleMass(capsule: Capsule, density: Float): MassData {
        val result = FloatArray(4)
        nativeComputeCapsuleMass(
            capsule.center1.x, capsule.center1.y, capsule.center2.x, capsule.center2.y,
            capsule.radius, density, result
        )
        return parseMassData(result)
    }

    actual fun computePolygonMass(polygon: Polygon, density: Float): MassData {
        val result = FloatArray(4)
        nativeComputePolygonMass(flattenPoints(polygon.vertices), polygon.vertices.size, polygon.radius, density, result)
        return parseMassData(result)
    }

    // AABB computation - result format: [lbX, lbY, ubX, ubY]

    private fun parseAABB(result: FloatArray): AABB {
        return AABB(
            lowerBound = Vec2(result[0], result[1]),
            upperBound = Vec2(result[2], result[3])
        )
    }

    actual fun computeCircleAABB(circle: Circle, transform: Transform): AABB {
        val result = FloatArray(4)
        nativeComputeCircleAABB(
            circle.center.x, circle.center.y, circle.radius,
            transform.position.x, transform.position.y, transform.rotation.cos, transform.rotation.sin,
            result
        )
        return parseAABB(result)
    }

    actual fun computeCapsuleAABB(capsule: Capsule, transform: Transform): AABB {
        val result = FloatArray(4)
        nativeComputeCapsuleAABB(
            capsule.center1.x, capsule.center1.y, capsule.center2.x, capsule.center2.y, capsule.radius,
            transform.position.x, transform.position.y, transform.rotation.cos, transform.rotation.sin,
            result
        )
        return parseAABB(result)
    }

    actual fun computePolygonAABB(polygon: Polygon, transform: Transform): AABB {
        val result = FloatArray(4)
        nativeComputePolygonAABB(
            flattenPoints(polygon.vertices), polygon.vertices.size, polygon.radius,
            transform.position.x, transform.position.y, transform.rotation.cos, transform.rotation.sin,
            result
        )
        return parseAABB(result)
    }

    actual fun computeSegmentAABB(segment: Segment, transform: Transform): AABB {
        val result = FloatArray(4)
        nativeComputeSegmentAABB(
            segment.point1.x, segment.point1.y, segment.point2.x, segment.point2.y,
            transform.position.x, transform.position.y, transform.rotation.cos, transform.rotation.sin,
            result
        )
        return parseAABB(result)
    }

    // Local shape casts

    actual fun shapeCastCircle(input: ShapeCastInput, circle: Circle): CastOutput {
        val result = FloatArray(7)
        nativeShapeCastCircle(
            flattenPoints(input.proxy.points), input.proxy.points.size, input.proxy.radius,
            input.translation.x, input.translation.y, input.maxFraction,
            circle.center.x, circle.center.y, circle.radius,
            result
        )
        return parseCastOutput(result)
    }

    actual fun shapeCastCapsule(input: ShapeCastInput, capsule: Capsule): CastOutput {
        val result = FloatArray(7)
        nativeShapeCastCapsule(
            flattenPoints(input.proxy.points), input.proxy.points.size, input.proxy.radius,
            input.translation.x, input.translation.y, input.maxFraction,
            capsule.center1.x, capsule.center1.y, capsule.center2.x, capsule.center2.y, capsule.radius,
            result
        )
        return parseCastOutput(result)
    }

    actual fun shapeCastSegment(input: ShapeCastInput, segment: Segment): CastOutput {
        val result = FloatArray(7)
        nativeShapeCastSegment(
            flattenPoints(input.proxy.points), input.proxy.points.size, input.proxy.radius,
            input.translation.x, input.translation.y, input.maxFraction,
            segment.point1.x, segment.point1.y, segment.point2.x, segment.point2.y,
            result
        )
        return parseCastOutput(result)
    }

    actual fun shapeCastPolygon(input: ShapeCastInput, polygon: Polygon): CastOutput {
        val result = FloatArray(7)
        nativeShapeCastPolygon(
            flattenPoints(input.proxy.points), input.proxy.points.size, input.proxy.radius,
            input.translation.x, input.translation.y, input.maxFraction,
            flattenPoints(polygon.vertices), polygon.vertices.size, polygon.radius,
            result
        )
        return parseCastOutput(result)
    }

    // JNI declarations

    @JvmStatic
    private external fun nativeComputeHull(points: FloatArray, count: Int, result: FloatArray)

    @JvmStatic
    private external fun nativeValidateHull(points: FloatArray, count: Int): Boolean

    @JvmStatic
    private external fun nativeMakePolygon(hullPoints: FloatArray, hullCount: Int, radius: Float, result: FloatArray)

    @JvmStatic
    private external fun nativeMakeOffsetPolygon(
        hullPoints: FloatArray, hullCount: Int,
        posX: Float, posY: Float, rotCos: Float, rotSin: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeMakeOffsetRoundedPolygon(
        hullPoints: FloatArray, hullCount: Int,
        posX: Float, posY: Float, rotCos: Float, rotSin: Float,
        radius: Float, result: FloatArray
    )

    @JvmStatic
    private external fun nativeMakeSquare(halfWidth: Float, result: FloatArray)

    @JvmStatic
    private external fun nativeMakeBox(halfWidth: Float, halfHeight: Float, result: FloatArray)

    @JvmStatic
    private external fun nativeMakeRoundedBox(halfWidth: Float, halfHeight: Float, radius: Float, result: FloatArray)

    @JvmStatic
    private external fun nativeMakeOffsetBox(
        halfWidth: Float, halfHeight: Float,
        cx: Float, cy: Float, rotCos: Float, rotSin: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeMakeOffsetRoundedBox(
        halfWidth: Float, halfHeight: Float,
        cx: Float, cy: Float, rotCos: Float, rotSin: Float,
        radius: Float, result: FloatArray
    )

    @JvmStatic
    private external fun nativeTransformPolygon(
        px: Float, py: Float, rotCos: Float, rotSin: Float,
        verts: FloatArray, vertCount: Int, radius: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativePointInCircle(px: Float, py: Float, cx: Float, cy: Float, radius: Float): Boolean

    @JvmStatic
    private external fun nativePointInCapsule(
        px: Float, py: Float,
        c1x: Float, c1y: Float, c2x: Float, c2y: Float,
        radius: Float
    ): Boolean

    @JvmStatic
    private external fun nativePointInPolygon(px: Float, py: Float, verts: FloatArray, vertCount: Int, radius: Float): Boolean

    @JvmStatic
    private external fun nativeRayCastCircle(
        ox: Float, oy: Float, tx: Float, ty: Float, maxFraction: Float,
        cx: Float, cy: Float, radius: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeRayCastCapsule(
        ox: Float, oy: Float, tx: Float, ty: Float, maxFraction: Float,
        c1x: Float, c1y: Float, c2x: Float, c2y: Float, radius: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeRayCastSegment(
        ox: Float, oy: Float, tx: Float, ty: Float, maxFraction: Float,
        p1x: Float, p1y: Float, p2x: Float, p2y: Float, oneSided: Boolean,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeRayCastPolygon(
        ox: Float, oy: Float, tx: Float, ty: Float, maxFraction: Float,
        verts: FloatArray, vertCount: Int, radius: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeComputeCircleMass(cx: Float, cy: Float, radius: Float, density: Float, result: FloatArray)

    @JvmStatic
    private external fun nativeComputeCapsuleMass(
        c1x: Float, c1y: Float, c2x: Float, c2y: Float,
        radius: Float, density: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeComputePolygonMass(verts: FloatArray, vertCount: Int, radius: Float, density: Float, result: FloatArray)

    @JvmStatic
    private external fun nativeComputeCircleAABB(
        cx: Float, cy: Float, radius: Float,
        px: Float, py: Float, rotCos: Float, rotSin: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeComputeCapsuleAABB(
        c1x: Float, c1y: Float, c2x: Float, c2y: Float, radius: Float,
        px: Float, py: Float, rotCos: Float, rotSin: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeComputePolygonAABB(
        verts: FloatArray, vertCount: Int, radius: Float,
        px: Float, py: Float, rotCos: Float, rotSin: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeComputeSegmentAABB(
        p1x: Float, p1y: Float, p2x: Float, p2y: Float,
        px: Float, py: Float, rotCos: Float, rotSin: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeShapeCastCircle(
        proxyPoints: FloatArray, proxyCount: Int, proxyRadius: Float,
        tx: Float, ty: Float, maxFraction: Float,
        cx: Float, cy: Float, radius: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeShapeCastCapsule(
        proxyPoints: FloatArray, proxyCount: Int, proxyRadius: Float,
        tx: Float, ty: Float, maxFraction: Float,
        c1x: Float, c1y: Float, c2x: Float, c2y: Float, radius: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeShapeCastSegment(
        proxyPoints: FloatArray, proxyCount: Int, proxyRadius: Float,
        tx: Float, ty: Float, maxFraction: Float,
        p1x: Float, p1y: Float, p2x: Float, p2y: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeShapeCastPolygon(
        proxyPoints: FloatArray, proxyCount: Int, proxyRadius: Float,
        tx: Float, ty: Float, maxFraction: Float,
        verts: FloatArray, vertCount: Int, radius: Float,
        result: FloatArray
    )
}
