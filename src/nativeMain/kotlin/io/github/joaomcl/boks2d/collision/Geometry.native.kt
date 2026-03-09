package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.toNativeCapsule
import io.github.joaomcl.boks2d.toNativeCircle
import io.github.joaomcl.boks2d.toNativeSegment
import io.github.joaomcl.boks2d.core.MassData
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.native.*
import io.github.joaomcl.boks2d.shapes.Capsule
import io.github.joaomcl.boks2d.shapes.Circle
import io.github.joaomcl.boks2d.shapes.Polygon
import io.github.joaomcl.boks2d.shapes.Segment
import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
actual object Geometry {

    // Helper: convert b2Hull to Kotlin Hull
    private fun b2HullToHull(h: b2Hull): Hull {
        val pts = (0 until h.count).map { i -> Vec2(h.points[i].x, h.points[i].y) }
        return Hull(pts)
    }

    // Helper: fill native b2Hull from Kotlin Hull
    private fun MemScope.toNativeHull(hull: Hull): b2Hull {
        val h = alloc<b2Hull>()
        h.count = hull.points.size
        hull.points.forEachIndexed { i, v ->
            h.points[i].x = v.x
            h.points[i].y = v.y
        }
        return h
    }

    // Helper: convert b2Polygon to Kotlin Polygon
    private fun b2PolygonToPolygon(p: b2Polygon): Polygon {
        val verts = (0 until p.count).map { i -> Vec2(p.vertices[i].x, p.vertices[i].y) }
        return Polygon(verts, p.radius)
    }

    // Helper: fill native b2Polygon from Kotlin Polygon (via hull computation)
    private fun MemScope.toNativePolygon(polygon: Polygon): CPointer<b2Polygon> {
        val points = allocArray<b2Vec2>(polygon.vertices.size)
        polygon.vertices.forEachIndexed { i, v ->
            points[i].x = v.x
            points[i].y = v.y
        }
        val hull = b2ComputeHull(points, polygon.vertices.size)
        val result = b2MakePolygon(hull.ptr, polygon.radius)
        return result.ptr
    }

    // Helper: convert b2CastOutput to Kotlin CastOutput
    private fun b2CastOutputToKotlin(o: b2CastOutput): CastOutput {
        return CastOutput(
            normal = Vec2(o.normal.x, o.normal.y),
            point = Vec2(o.point.x, o.point.y),
            fraction = o.fraction,
            iterations = o.iterations,
            hit = o.hit
        )
    }

    // Hull computation

    actual fun computeHull(points: List<Vec2>): Hull = memScoped {
        val nativePoints = allocArray<b2Vec2>(points.size)
        points.forEachIndexed { i, v ->
            nativePoints[i].x = v.x
            nativePoints[i].y = v.y
        }
        val hull = b2ComputeHull(nativePoints, points.size)
        hull.useContents { b2HullToHull(this) }
    }

    actual fun validateHull(hull: Hull): Boolean = memScoped {
        val h = toNativeHull(hull)
        b2ValidateHull(h.ptr)
    }

    // Polygon builders from hull

    actual fun makePolygon(hull: Hull, radius: Float): Polygon = memScoped {
        val h = toNativeHull(hull)
        val poly = b2MakePolygon(h.ptr, radius)
        poly.useContents { b2PolygonToPolygon(this) }
    }

    actual fun makeOffsetPolygon(hull: Hull, position: Vec2, rotation: Rot): Polygon = memScoped {
        val h = toNativeHull(hull)
        val poly = b2MakeOffsetPolygon(
            h.ptr,
            cValue<b2Vec2> { x = position.x; y = position.y },
            cValue<b2Rot> { c = rotation.cos; s = rotation.sin }
        )
        poly.useContents { b2PolygonToPolygon(this) }
    }

    actual fun makeOffsetRoundedPolygon(hull: Hull, position: Vec2, rotation: Rot, radius: Float): Polygon = memScoped {
        val h = toNativeHull(hull)
        val poly = b2MakeOffsetRoundedPolygon(
            h.ptr,
            cValue<b2Vec2> { x = position.x; y = position.y },
            cValue<b2Rot> { c = rotation.cos; s = rotation.sin },
            radius
        )
        poly.useContents { b2PolygonToPolygon(this) }
    }

    // Box builders

    actual fun makeSquare(halfWidth: Float): Polygon {
        val poly = b2MakeSquare(halfWidth)
        return poly.useContents { b2PolygonToPolygon(this) }
    }

    actual fun makeBox(halfWidth: Float, halfHeight: Float): Polygon {
        val poly = b2MakeBox(halfWidth, halfHeight)
        return poly.useContents { b2PolygonToPolygon(this) }
    }

    actual fun makeRoundedBox(halfWidth: Float, halfHeight: Float, radius: Float): Polygon {
        val poly = b2MakeRoundedBox(halfWidth, halfHeight, radius)
        return poly.useContents { b2PolygonToPolygon(this) }
    }

    actual fun makeOffsetBox(halfWidth: Float, halfHeight: Float, center: Vec2, rotation: Rot): Polygon {
        val poly = b2MakeOffsetBox(
            halfWidth, halfHeight,
            cValue<b2Vec2> { x = center.x; y = center.y },
            cValue<b2Rot> { c = rotation.cos; s = rotation.sin }
        )
        return poly.useContents { b2PolygonToPolygon(this) }
    }

    actual fun makeOffsetRoundedBox(halfWidth: Float, halfHeight: Float, center: Vec2, rotation: Rot, radius: Float): Polygon {
        val poly = b2MakeOffsetRoundedBox(
            halfWidth, halfHeight,
            cValue<b2Vec2> { x = center.x; y = center.y },
            cValue<b2Rot> { c = rotation.cos; s = rotation.sin },
            radius
        )
        return poly.useContents { b2PolygonToPolygon(this) }
    }

    actual fun transformPolygon(transform: Transform, polygon: Polygon): Polygon = memScoped {
        val nativePoly = toNativePolygon(polygon)
        val nativeTransform = cValue<b2Transform> {
            p.x = transform.position.x
            p.y = transform.position.y
            q.c = transform.rotation.cos
            q.s = transform.rotation.sin
        }
        val result = b2TransformPolygon(nativeTransform, nativePoly)
        result.useContents { b2PolygonToPolygon(this) }
    }

    // Point-in-shape tests

    actual fun pointInCircle(point: Vec2, circle: Circle): Boolean = memScoped {
        b2PointInCircle(
            cValue<b2Vec2> { x = point.x; y = point.y },
            toNativeCircle(circle).ptr
        )
    }

    actual fun pointInCapsule(point: Vec2, capsule: Capsule): Boolean = memScoped {
        b2PointInCapsule(
            cValue<b2Vec2> { x = point.x; y = point.y },
            toNativeCapsule(capsule).ptr
        )
    }

    actual fun pointInPolygon(point: Vec2, polygon: Polygon): Boolean = memScoped {
        val nativePoly = toNativePolygon(polygon)
        b2PointInPolygon(
            cValue<b2Vec2> { x = point.x; y = point.y },
            nativePoly
        )
    }

    // Local ray casts

    private fun MemScope.toNativeRayCastInput(input: RayCastInput): CPointer<b2RayCastInput> {
        val nativeInput = alloc<b2RayCastInput>()
        nativeInput.origin.x = input.origin.x
        nativeInput.origin.y = input.origin.y
        nativeInput.translation.x = input.translation.x
        nativeInput.translation.y = input.translation.y
        nativeInput.maxFraction = input.maxFraction
        return nativeInput.ptr
    }

    actual fun rayCastCircle(input: RayCastInput, circle: Circle): CastOutput = memScoped {
        val nativeInput = toNativeRayCastInput(input)
        val result = b2RayCastCircle(nativeInput, toNativeCircle(circle).ptr)
        result.useContents { b2CastOutputToKotlin(this) }
    }

    actual fun rayCastCapsule(input: RayCastInput, capsule: Capsule): CastOutput = memScoped {
        val nativeInput = toNativeRayCastInput(input)
        val result = b2RayCastCapsule(nativeInput, toNativeCapsule(capsule).ptr)
        result.useContents { b2CastOutputToKotlin(this) }
    }

    actual fun rayCastSegment(input: RayCastInput, segment: Segment, oneSided: Boolean): CastOutput = memScoped {
        val nativeInput = toNativeRayCastInput(input)
        val result = b2RayCastSegment(nativeInput, toNativeSegment(segment).ptr, oneSided)
        result.useContents { b2CastOutputToKotlin(this) }
    }

    actual fun rayCastPolygon(input: RayCastInput, polygon: Polygon): CastOutput = memScoped {
        val nativeInput = toNativeRayCastInput(input)
        val nativePoly = toNativePolygon(polygon)
        val result = b2RayCastPolygon(nativeInput, nativePoly)
        result.useContents { b2CastOutputToKotlin(this) }
    }

    // Mass computation

    private fun b2MassDataToKotlin(m: b2MassData): MassData {
        return MassData(
            mass = m.mass,
            center = Vec2(m.center.x, m.center.y),
            rotationalInertia = m.rotationalInertia
        )
    }

    actual fun computeCircleMass(circle: Circle, density: Float): MassData = memScoped {
        val result = b2ComputeCircleMass(toNativeCircle(circle).ptr, density)
        result.useContents { b2MassDataToKotlin(this) }
    }

    actual fun computeCapsuleMass(capsule: Capsule, density: Float): MassData = memScoped {
        val result = b2ComputeCapsuleMass(toNativeCapsule(capsule).ptr, density)
        result.useContents { b2MassDataToKotlin(this) }
    }

    actual fun computePolygonMass(polygon: Polygon, density: Float): MassData = memScoped {
        val nativePoly = toNativePolygon(polygon)
        val result = b2ComputePolygonMass(nativePoly, density)
        result.useContents { b2MassDataToKotlin(this) }
    }

    // AABB computation

    private fun b2AABBToKotlin(a: b2AABB): AABB {
        return AABB(
            lowerBound = Vec2(a.lowerBound.x, a.lowerBound.y),
            upperBound = Vec2(a.upperBound.x, a.upperBound.y)
        )
    }

    private fun MemScope.toNativeTransform(transform: Transform): CValue<b2Transform> {
        return cValue<b2Transform> {
            p.x = transform.position.x
            p.y = transform.position.y
            q.c = transform.rotation.cos
            q.s = transform.rotation.sin
        }
    }

    actual fun computeCircleAABB(circle: Circle, transform: Transform): AABB = memScoped {
        val result = b2ComputeCircleAABB(toNativeCircle(circle).ptr, toNativeTransform(transform))
        result.useContents { b2AABBToKotlin(this) }
    }

    actual fun computeCapsuleAABB(capsule: Capsule, transform: Transform): AABB = memScoped {
        val result = b2ComputeCapsuleAABB(toNativeCapsule(capsule).ptr, toNativeTransform(transform))
        result.useContents { b2AABBToKotlin(this) }
    }

    actual fun computePolygonAABB(polygon: Polygon, transform: Transform): AABB = memScoped {
        val nativePoly = toNativePolygon(polygon)
        val result = b2ComputePolygonAABB(nativePoly, toNativeTransform(transform))
        result.useContents { b2AABBToKotlin(this) }
    }

    actual fun computeSegmentAABB(segment: Segment, transform: Transform): AABB = memScoped {
        val result = b2ComputeSegmentAABB(toNativeSegment(segment).ptr, toNativeTransform(transform))
        result.useContents { b2AABBToKotlin(this) }
    }

    // Local shape casts

    private fun MemScope.toNativeShapeCastInput(input: ShapeCastInput): CPointer<b2ShapeCastInput> {
        val nativeInput = alloc<b2ShapeCastInput>()
        nativeInput.proxy.count = input.proxy.points.size
        nativeInput.proxy.radius = input.proxy.radius
        input.proxy.points.forEachIndexed { i, v ->
            nativeInput.proxy.points[i].x = v.x
            nativeInput.proxy.points[i].y = v.y
        }
        nativeInput.translation.x = input.translation.x
        nativeInput.translation.y = input.translation.y
        nativeInput.maxFraction = input.maxFraction
        return nativeInput.ptr
    }

    actual fun shapeCastCircle(input: ShapeCastInput, circle: Circle): CastOutput = memScoped {
        val nativeInput = toNativeShapeCastInput(input)
        val result = b2ShapeCastCircle(nativeInput, toNativeCircle(circle).ptr)
        result.useContents { b2CastOutputToKotlin(this) }
    }

    actual fun shapeCastCapsule(input: ShapeCastInput, capsule: Capsule): CastOutput = memScoped {
        val nativeInput = toNativeShapeCastInput(input)
        val result = b2ShapeCastCapsule(nativeInput, toNativeCapsule(capsule).ptr)
        result.useContents { b2CastOutputToKotlin(this) }
    }

    actual fun shapeCastSegment(input: ShapeCastInput, segment: Segment): CastOutput = memScoped {
        val nativeInput = toNativeShapeCastInput(input)
        val result = b2ShapeCastSegment(nativeInput, toNativeSegment(segment).ptr)
        result.useContents { b2CastOutputToKotlin(this) }
    }

    actual fun shapeCastPolygon(input: ShapeCastInput, polygon: Polygon): CastOutput = memScoped {
        val nativeInput = toNativeShapeCastInput(input)
        val nativePoly = toNativePolygon(polygon)
        val result = b2ShapeCastPolygon(nativeInput, nativePoly)
        result.useContents { b2CastOutputToKotlin(this) }
    }
}
