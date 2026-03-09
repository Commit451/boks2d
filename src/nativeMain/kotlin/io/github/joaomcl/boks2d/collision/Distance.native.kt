package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.fillShapeProxy
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.native.*
import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
actual object Distance {

    actual fun segmentDistance(p1: Vec2, q1: Vec2, p2: Vec2, q2: Vec2): SegmentDistanceResult {
        val result = b2SegmentDistance(
            cValue<b2Vec2> { x = p1.x; y = p1.y },
            cValue<b2Vec2> { x = q1.x; y = q1.y },
            cValue<b2Vec2> { x = p2.x; y = p2.y },
            cValue<b2Vec2> { x = q2.x; y = q2.y }
        )
        return result.useContents {
            SegmentDistanceResult(
                closest1 = Vec2(closest1.x, closest1.y),
                closest2 = Vec2(closest2.x, closest2.y),
                fraction1 = fraction1,
                fraction2 = fraction2,
                distanceSquared = distanceSquared
            )
        }
    }

    actual fun shapeDistance(input: DistanceInput): DistanceOutput = memScoped {
        val nativeInput = alloc<b2DistanceInput>()
        fillShapeProxy(nativeInput.proxyA, input.proxyA)
        fillShapeProxy(nativeInput.proxyB, input.proxyB)
        nativeInput.transformA.p.x = input.transformA.position.x
        nativeInput.transformA.p.y = input.transformA.position.y
        nativeInput.transformA.q.c = input.transformA.rotation.cos
        nativeInput.transformA.q.s = input.transformA.rotation.sin
        nativeInput.transformB.p.x = input.transformB.position.x
        nativeInput.transformB.p.y = input.transformB.position.y
        nativeInput.transformB.q.c = input.transformB.rotation.cos
        nativeInput.transformB.q.s = input.transformB.rotation.sin
        nativeInput.useRadii = input.useRadii

        val cache = alloc<b2SimplexCache>()
        cache.count = 0u

        val result = b2ShapeDistance(nativeInput.ptr, cache.ptr, null, 0)
        result.useContents {
            DistanceOutput(
                pointA = Vec2(pointA.x, pointA.y),
                pointB = Vec2(pointB.x, pointB.y),
                normal = Vec2(normal.x, normal.y),
                distance = distance,
                iterations = iterations,
                simplexCount = simplexCount
            )
        }
    }

    actual fun shapeCast(input: ShapeCastPairInput): CastOutput = memScoped {
        val nativeInput = alloc<b2ShapeCastPairInput>()
        fillShapeProxy(nativeInput.proxyA, input.proxyA)
        fillShapeProxy(nativeInput.proxyB, input.proxyB)
        nativeInput.transformA.p.x = input.transformA.position.x
        nativeInput.transformA.p.y = input.transformA.position.y
        nativeInput.transformA.q.c = input.transformA.rotation.cos
        nativeInput.transformA.q.s = input.transformA.rotation.sin
        nativeInput.transformB.p.x = input.transformB.position.x
        nativeInput.transformB.p.y = input.transformB.position.y
        nativeInput.transformB.q.c = input.transformB.rotation.cos
        nativeInput.transformB.q.s = input.transformB.rotation.sin
        nativeInput.translationB.x = input.translationB.x
        nativeInput.translationB.y = input.translationB.y
        nativeInput.maxFraction = input.maxFraction
        nativeInput.canEncroach = input.canEncroach

        val result = b2ShapeCast(nativeInput.ptr)
        result.useContents {
            CastOutput(
                normal = Vec2(normal.x, normal.y),
                point = Vec2(point.x, point.y),
                fraction = fraction,
                iterations = iterations,
                hit = hit
            )
        }
    }

    actual fun makeProxy(points: List<Vec2>, radius: Float): ShapeProxy = memScoped {
        val pts = allocArray<b2Vec2>(points.size)
        points.forEachIndexed { i, v ->
            pts[i].x = v.x
            pts[i].y = v.y
        }
        val proxy = b2MakeProxy(pts, points.size, radius)
        proxy.useContents {
            val verts = (0 until count).map { i -> Vec2(this.points[i].x, this.points[i].y) }
            ShapeProxy(verts, this.radius)
        }
    }

    actual fun makeOffsetProxy(points: List<Vec2>, radius: Float, position: Vec2, rotation: Rot): ShapeProxy = memScoped {
        val pts = allocArray<b2Vec2>(points.size)
        points.forEachIndexed { i, v ->
            pts[i].x = v.x
            pts[i].y = v.y
        }
        val proxy = b2MakeOffsetProxy(
            pts, points.size, radius,
            cValue<b2Vec2> { x = position.x; y = position.y },
            cValue<b2Rot> { c = rotation.cos; s = rotation.sin }
        )
        proxy.useContents {
            val verts = (0 until count).map { i -> Vec2(this.points[i].x, this.points[i].y) }
            ShapeProxy(verts, this.radius)
        }
    }
}
