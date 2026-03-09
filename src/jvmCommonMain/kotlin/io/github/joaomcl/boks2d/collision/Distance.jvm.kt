package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.NativeLoader
import io.github.joaomcl.boks2d.flattenPoints
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Vec2

actual object Distance {

    init {
        NativeLoader.ensureLoaded()
    }

    actual fun segmentDistance(p1: Vec2, q1: Vec2, p2: Vec2, q2: Vec2): SegmentDistanceResult {
        val result = FloatArray(7) // [closest1X, closest1Y, closest2X, closest2Y, fraction1, fraction2, distanceSquared]
        nativeSegmentDistance(
            p1.x, p1.y, q1.x, q1.y,
            p2.x, p2.y, q2.x, q2.y,
            result
        )
        return SegmentDistanceResult(
            closest1 = Vec2(result[0], result[1]),
            closest2 = Vec2(result[2], result[3]),
            fraction1 = result[4],
            fraction2 = result[5],
            distanceSquared = result[6]
        )
    }

    actual fun shapeDistance(input: DistanceInput): DistanceOutput {
        val proxyAPoints = flattenPoints(input.proxyA.points)
        val proxyBPoints = flattenPoints(input.proxyB.points)
        val result = FloatArray(8) // [pointAX, pointAY, pointBX, pointBY, normalX, normalY, distance, iterations]
        nativeShapeDistance(
            proxyAPoints, input.proxyA.points.size, input.proxyA.radius,
            proxyBPoints, input.proxyB.points.size, input.proxyB.radius,
            input.transformA.position.x, input.transformA.position.y,
            input.transformA.rotation.cos, input.transformA.rotation.sin,
            input.transformB.position.x, input.transformB.position.y,
            input.transformB.rotation.cos, input.transformB.rotation.sin,
            input.useRadii,
            result
        )
        return DistanceOutput(
            pointA = Vec2(result[0], result[1]),
            pointB = Vec2(result[2], result[3]),
            normal = Vec2(result[4], result[5]),
            distance = result[6],
            iterations = result[7].toInt(),
            simplexCount = 0 // Not passed back for simplicity
        )
    }

    actual fun shapeCast(input: ShapeCastPairInput): CastOutput {
        val proxyAPoints = flattenPoints(input.proxyA.points)
        val proxyBPoints = flattenPoints(input.proxyB.points)
        val result = FloatArray(6) // [normalX, normalY, pointX, pointY, fraction, hit]
        nativeShapeCast(
            proxyAPoints, input.proxyA.points.size, input.proxyA.radius,
            proxyBPoints, input.proxyB.points.size, input.proxyB.radius,
            input.transformA.position.x, input.transformA.position.y,
            input.transformA.rotation.cos, input.transformA.rotation.sin,
            input.transformB.position.x, input.transformB.position.y,
            input.transformB.rotation.cos, input.transformB.rotation.sin,
            input.translationB.x, input.translationB.y,
            input.maxFraction,
            input.canEncroach,
            result
        )
        return CastOutput(
            normal = Vec2(result[0], result[1]),
            point = Vec2(result[2], result[3]),
            fraction = result[4],
            iterations = 0, // Not passed back for simplicity
            hit = result[5] != 0f
        )
    }

    actual fun makeProxy(points: List<Vec2>, radius: Float): ShapeProxy {
        val pointsArr = flattenPoints(points)
        val resultPoints = FloatArray(16) // max 8 vertices * 2 coords
        val resultInfo = FloatArray(2) // [count, radius]
        nativeMakeProxy(pointsArr, points.size, radius, resultPoints, resultInfo)
        val count = resultInfo[0].toInt()
        val verts = (0 until count).map { i -> Vec2(resultPoints[i * 2], resultPoints[i * 2 + 1]) }
        return ShapeProxy(verts, resultInfo[1])
    }

    actual fun makeOffsetProxy(points: List<Vec2>, radius: Float, position: Vec2, rotation: Rot): ShapeProxy {
        val pointsArr = flattenPoints(points)
        val resultPoints = FloatArray(16) // max 8 vertices * 2 coords
        val resultInfo = FloatArray(2) // [count, radius]
        nativeMakeOffsetProxy(
            pointsArr, points.size, radius,
            position.x, position.y,
            rotation.cos, rotation.sin,
            resultPoints, resultInfo
        )
        val count = resultInfo[0].toInt()
        val verts = (0 until count).map { i -> Vec2(resultPoints[i * 2], resultPoints[i * 2 + 1]) }
        return ShapeProxy(verts, resultInfo[1])
    }

    @JvmStatic
    private external fun nativeSegmentDistance(
        p1x: Float, p1y: Float, q1x: Float, q1y: Float,
        p2x: Float, p2y: Float, q2x: Float, q2y: Float,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeShapeDistance(
        proxyAPoints: FloatArray, proxyACount: Int, proxyARadius: Float,
        proxyBPoints: FloatArray, proxyBCount: Int, proxyBRadius: Float,
        transformAX: Float, transformAY: Float, transformACos: Float, transformASin: Float,
        transformBX: Float, transformBY: Float, transformBCos: Float, transformBSin: Float,
        useRadii: Boolean,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeShapeCast(
        proxyAPoints: FloatArray, proxyACount: Int, proxyARadius: Float,
        proxyBPoints: FloatArray, proxyBCount: Int, proxyBRadius: Float,
        transformAX: Float, transformAY: Float, transformACos: Float, transformASin: Float,
        transformBX: Float, transformBY: Float, transformBCos: Float, transformBSin: Float,
        translationBX: Float, translationBY: Float,
        maxFraction: Float,
        canEncroach: Boolean,
        result: FloatArray
    )

    @JvmStatic
    private external fun nativeMakeProxy(
        points: FloatArray, count: Int, radius: Float,
        resultPoints: FloatArray, resultInfo: FloatArray
    )

    @JvmStatic
    private external fun nativeMakeOffsetProxy(
        points: FloatArray, count: Int, radius: Float,
        posX: Float, posY: Float,
        rotCos: Float, rotSin: Float,
        resultPoints: FloatArray, resultInfo: FloatArray
    )
}
