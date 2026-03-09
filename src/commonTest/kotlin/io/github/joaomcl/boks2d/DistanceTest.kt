package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.collision.*
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2
import kotlin.math.sqrt
import kotlin.test.*

class DistanceTest {

    // ========================================================================
    // segmentDistance
    // ========================================================================

    @Test
    fun testSegmentDistanceParallelSegments() {
        // Two horizontal parallel segments separated by 2 units vertically
        val result = Distance.segmentDistance(
            p1 = Vec2(0f, 0f), q1 = Vec2(4f, 0f),
            p2 = Vec2(0f, 2f), q2 = Vec2(4f, 2f)
        )
        assertEquals(4f, result.distanceSquared, 0.01f) // distance = 2, squared = 4
        assertEquals(0f, result.closest1.y, 0.01f)
        assertEquals(2f, result.closest2.y, 0.01f)
    }

    @Test
    fun testSegmentDistancePerpendicularSegments() {
        // Vertical segment and horizontal segment that cross
        val result = Distance.segmentDistance(
            p1 = Vec2(0f, -1f), q1 = Vec2(0f, 1f),
            p2 = Vec2(-1f, 0f), q2 = Vec2(1f, 0f)
        )
        assertEquals(0f, result.distanceSquared, 0.01f) // Segments cross
    }

    @Test
    fun testSegmentDistanceSeparatedSegments() {
        // Two segments far apart
        val result = Distance.segmentDistance(
            p1 = Vec2(0f, 0f), q1 = Vec2(1f, 0f),
            p2 = Vec2(5f, 0f), q2 = Vec2(6f, 0f)
        )
        // Closest points: q1=(1,0) and p2=(5,0), distance=4, squared=16
        assertEquals(16f, result.distanceSquared, 0.01f)
        assertEquals(1f, result.closest1.x, 0.01f)
        assertEquals(5f, result.closest2.x, 0.01f)
    }

    @Test
    fun testSegmentDistanceFractions() {
        // Two segments where closest point is at the endpoints
        val result = Distance.segmentDistance(
            p1 = Vec2(0f, 0f), q1 = Vec2(1f, 0f),
            p2 = Vec2(5f, 0f), q2 = Vec2(6f, 0f)
        )
        // fraction1 should be 1.0 (at q1), fraction2 should be 0.0 (at p2)
        assertEquals(1f, result.fraction1, 0.01f)
        assertEquals(0f, result.fraction2, 0.01f)
    }

    @Test
    fun testSegmentDistanceSameSegment() {
        // Same segment - distance should be zero
        val result = Distance.segmentDistance(
            p1 = Vec2(0f, 0f), q1 = Vec2(1f, 0f),
            p2 = Vec2(0f, 0f), q2 = Vec2(1f, 0f)
        )
        assertEquals(0f, result.distanceSquared, 0.01f)
    }

    // ========================================================================
    // shapeDistance
    // ========================================================================

    @Test
    fun testShapeDistanceSeparatedCircles() {
        // Two circles separated along x-axis
        val proxyA = Distance.makeProxy(listOf(Vec2.Zero), radius = 1f)
        val proxyB = Distance.makeProxy(listOf(Vec2(5f, 0f)), radius = 1f)
        val input = DistanceInput(
            proxyA = proxyA,
            proxyB = proxyB,
            useRadii = true
        )
        val output = Distance.shapeDistance(input)
        // Distance between circles: center distance (5) minus radii (1+1) = 3
        assertEquals(3f, output.distance, 0.1f)
        assertTrue(output.iterations > 0)
    }

    @Test
    fun testShapeDistanceOverlappingShapes() {
        // Two overlapping circles
        val proxyA = Distance.makeProxy(listOf(Vec2.Zero), radius = 2f)
        val proxyB = Distance.makeProxy(listOf(Vec2(1f, 0f)), radius = 2f)
        val input = DistanceInput(
            proxyA = proxyA,
            proxyB = proxyB,
            useRadii = true
        )
        val output = Distance.shapeDistance(input)
        assertEquals(0f, output.distance, 0.01f) // Overlapping
    }

    @Test
    fun testShapeDistanceWithTransforms() {
        // Two point proxies with transforms
        val proxyA = Distance.makeProxy(listOf(Vec2.Zero), radius = 0f)
        val proxyB = Distance.makeProxy(listOf(Vec2.Zero), radius = 0f)
        val input = DistanceInput(
            proxyA = proxyA,
            proxyB = proxyB,
            transformA = Transform(Vec2(0f, 0f), Rot.Identity),
            transformB = Transform(Vec2(3f, 4f), Rot.Identity),
            useRadii = false
        )
        val output = Distance.shapeDistance(input)
        // Distance should be 5 (3-4-5 triangle)
        assertEquals(5f, output.distance, 0.1f)
    }

    @Test
    fun testShapeDistancePolygonProxies() {
        // Two box-shaped proxies
        val boxA = listOf(
            Vec2(-1f, -1f), Vec2(1f, -1f),
            Vec2(1f, 1f), Vec2(-1f, 1f)
        )
        val boxB = listOf(
            Vec2(4f, -1f), Vec2(6f, -1f),
            Vec2(6f, 1f), Vec2(4f, 1f)
        )
        val proxyA = Distance.makeProxy(boxA, radius = 0f)
        val proxyB = Distance.makeProxy(boxB, radius = 0f)
        val input = DistanceInput(proxyA = proxyA, proxyB = proxyB, useRadii = false)
        val output = Distance.shapeDistance(input)
        // Distance between boxes: 4-1 = 3
        assertEquals(3f, output.distance, 0.1f)
    }

    @Test
    fun testShapeDistanceOutputHasValidNormal() {
        val proxyA = Distance.makeProxy(listOf(Vec2.Zero), radius = 0f)
        val proxyB = Distance.makeProxy(listOf(Vec2(5f, 0f)), radius = 0f)
        val input = DistanceInput(proxyA = proxyA, proxyB = proxyB, useRadii = false)
        val output = Distance.shapeDistance(input)
        assertTrue(output.distance > 0f)
        // Normal should be roughly (1, 0) pointing from A to B
        val normalLen = sqrt(output.normal.x * output.normal.x + output.normal.y * output.normal.y)
        assertEquals(1f, normalLen, 0.1f)
    }

    // ========================================================================
    // shapeCast
    // ========================================================================

    @Test
    fun testShapeCastHit() {
        // Cast proxyB toward proxyA
        val proxyA = Distance.makeProxy(listOf(Vec2.Zero), radius = 1f)
        val proxyB = Distance.makeProxy(listOf(Vec2(10f, 0f)), radius = 1f)
        val input = ShapeCastPairInput(
            proxyA = proxyA,
            proxyB = proxyB,
            translationB = Vec2(-15f, 0f),
            maxFraction = 1f
        )
        val output = Distance.shapeCast(input)
        assertTrue(output.hit)
        assertTrue(output.fraction in 0f..1f)
    }

    @Test
    fun testShapeCastMiss() {
        // Cast proxyB away from proxyA
        val proxyA = Distance.makeProxy(listOf(Vec2.Zero), radius = 1f)
        val proxyB = Distance.makeProxy(listOf(Vec2(10f, 0f)), radius = 1f)
        val input = ShapeCastPairInput(
            proxyA = proxyA,
            proxyB = proxyB,
            translationB = Vec2(10f, 0f), // Moving away
            maxFraction = 1f
        )
        val output = Distance.shapeCast(input)
        assertFalse(output.hit)
    }

    @Test
    fun testShapeCastWithTransforms() {
        val proxyA = Distance.makeProxy(listOf(Vec2.Zero), radius = 1f)
        val proxyB = Distance.makeProxy(listOf(Vec2.Zero), radius = 1f)
        val input = ShapeCastPairInput(
            proxyA = proxyA,
            proxyB = proxyB,
            transformA = Transform(Vec2(0f, 0f), Rot.Identity),
            transformB = Transform(Vec2(10f, 0f), Rot.Identity),
            translationB = Vec2(-15f, 0f),
            maxFraction = 1f
        )
        val output = Distance.shapeCast(input)
        assertTrue(output.hit)
    }

    @Test
    fun testShapeCastFractionIsCorrect() {
        // ProxyA at origin radius 1, proxyB at (10,0) radius 1
        // Moving proxyB toward origin by (-15,0)
        // They should touch when proxyB has moved 8 units (10-1-1=8)
        // fraction = 8/15 ≈ 0.533
        val proxyA = Distance.makeProxy(listOf(Vec2.Zero), radius = 1f)
        val proxyB = Distance.makeProxy(listOf(Vec2(10f, 0f)), radius = 1f)
        val input = ShapeCastPairInput(
            proxyA = proxyA,
            proxyB = proxyB,
            translationB = Vec2(-15f, 0f),
            maxFraction = 1f
        )
        val output = Distance.shapeCast(input)
        assertTrue(output.hit)
        assertEquals(8f / 15f, output.fraction, 0.05f)
    }

    // ========================================================================
    // makeProxy
    // ========================================================================

    @Test
    fun testMakeProxySinglePoint() {
        val proxy = Distance.makeProxy(listOf(Vec2(1f, 2f)), radius = 0.5f)
        assertEquals(1, proxy.points.size)
        assertEquals(Vec2(1f, 2f), proxy.points[0])
        assertEquals(0.5f, proxy.radius)
    }

    @Test
    fun testMakeProxyMultiplePoints() {
        val points = listOf(
            Vec2(0f, 0f), Vec2(1f, 0f),
            Vec2(1f, 1f), Vec2(0f, 1f)
        )
        val proxy = Distance.makeProxy(points, radius = 0.1f)
        assertEquals(4, proxy.points.size)
        assertEquals(0.1f, proxy.radius)
    }

    @Test
    fun testMakeProxyZeroRadius() {
        val proxy = Distance.makeProxy(listOf(Vec2.Zero), radius = 0f)
        assertEquals(0f, proxy.radius)
    }

    // ========================================================================
    // makeOffsetProxy
    // ========================================================================

    @Test
    fun testMakeOffsetProxyWithTranslation() {
        val points = listOf(Vec2(0f, 0f), Vec2(1f, 0f))
        val proxy = Distance.makeOffsetProxy(
            points = points,
            radius = 0.5f,
            position = Vec2(10f, 10f),
            rotation = Rot.Identity
        )
        assertNotNull(proxy)
        assertEquals(2, proxy.points.size)
        assertEquals(0.5f, proxy.radius)
        // Points should be offset by (10, 10)
        assertEquals(10f, proxy.points[0].x, 0.01f)
        assertEquals(10f, proxy.points[0].y, 0.01f)
        assertEquals(11f, proxy.points[1].x, 0.01f)
        assertEquals(10f, proxy.points[1].y, 0.01f)
    }

    @Test
    fun testMakeOffsetProxyWithRotation() {
        val points = listOf(Vec2(1f, 0f))
        val proxy = Distance.makeOffsetProxy(
            points = points,
            radius = 0f,
            position = Vec2.Zero,
            rotation = Rot.fromAngle(kotlin.math.PI.toFloat() / 2f) // 90 degrees
        )
        // Point (1,0) rotated 90 degrees should be approximately (0,1)
        assertEquals(0f, proxy.points[0].x, 0.1f)
        assertEquals(1f, proxy.points[0].y, 0.1f)
    }

    @Test
    fun testMakeOffsetProxyWithTranslationAndRotation() {
        val points = listOf(Vec2(1f, 0f))
        val proxy = Distance.makeOffsetProxy(
            points = points,
            radius = 0.2f,
            position = Vec2(5f, 5f),
            rotation = Rot.fromAngle(kotlin.math.PI.toFloat()) // 180 degrees
        )
        // Point (1,0) rotated 180 degrees = (-1,0), then translated by (5,5) = (4,5)
        assertEquals(4f, proxy.points[0].x, 0.1f)
        assertEquals(5f, proxy.points[0].y, 0.1f)
        assertEquals(0.2f, proxy.radius)
    }
}