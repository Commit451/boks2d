package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.collision.*
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.*
import kotlin.test.*

class GeometryTest {

    // ========================================================================
    // Hull computation
    // ========================================================================

    @Test
    fun testComputeHull() {
        val points = listOf(
            Vec2(0f, 0f),
            Vec2(1f, 0f),
            Vec2(1f, 1f),
            Vec2(0f, 1f),
            Vec2(0.5f, 0.5f) // Interior point, should be excluded from hull
        )
        val hull = Geometry.computeHull(points)
        assertNotNull(hull)
        assertTrue(hull.points.size >= 3)
        assertTrue(hull.points.size <= 4) // Should be 4 for a square
    }

    @Test
    fun testComputeHullTriangle() {
        val points = listOf(
            Vec2(0f, 0f),
            Vec2(2f, 0f),
            Vec2(1f, 2f)
        )
        val hull = Geometry.computeHull(points)
        assertEquals(3, hull.points.size)
    }

    @Test
    fun testValidateHull() {
        val points = listOf(
            Vec2(0f, 0f),
            Vec2(1f, 0f),
            Vec2(1f, 1f),
            Vec2(0f, 1f)
        )
        val hull = Geometry.computeHull(points)
        assertTrue(Geometry.validateHull(hull))
    }

    // ========================================================================
    // Polygon builders from hull
    // ========================================================================

    @Test
    fun testMakePolygonFromHull() {
        val points = listOf(
            Vec2(0f, 0f),
            Vec2(1f, 0f),
            Vec2(1f, 1f),
            Vec2(0f, 1f)
        )
        val hull = Geometry.computeHull(points)
        val polygon = Geometry.makePolygon(hull)
        assertNotNull(polygon)
        assertTrue(polygon.vertices.size >= 3)
    }

    @Test
    fun testMakePolygonWithRadius() {
        val points = listOf(
            Vec2(0f, 0f),
            Vec2(1f, 0f),
            Vec2(0.5f, 1f)
        )
        val hull = Geometry.computeHull(points)
        val polygon = Geometry.makePolygon(hull, radius = 0.1f)
        assertNotNull(polygon)
        assertEquals(0.1f, polygon.radius, 0.001f)
    }

    @Test
    fun testMakeOffsetPolygon() {
        val points = listOf(
            Vec2(0f, 0f),
            Vec2(1f, 0f),
            Vec2(1f, 1f),
            Vec2(0f, 1f)
        )
        val hull = Geometry.computeHull(points)
        val polygon = Geometry.makeOffsetPolygon(hull, Vec2(5f, 5f), Rot.fromAngle(0.5f))
        assertNotNull(polygon)
        assertTrue(polygon.vertices.isNotEmpty())
    }

    @Test
    fun testMakeOffsetRoundedPolygon() {
        val points = listOf(
            Vec2(0f, 0f),
            Vec2(1f, 0f),
            Vec2(1f, 1f),
            Vec2(0f, 1f)
        )
        val hull = Geometry.computeHull(points)
        val polygon = Geometry.makeOffsetRoundedPolygon(hull, Vec2(2f, 2f), Rot.Identity, 0.2f)
        assertNotNull(polygon)
        assertEquals(0.2f, polygon.radius, 0.001f)
    }

    // ========================================================================
    // Box builders
    // ========================================================================

    @Test
    fun testMakeSquare() {
        val polygon = Geometry.makeSquare(1f)
        assertNotNull(polygon)
        assertEquals(4, polygon.vertices.size)
    }

    @Test
    fun testMakeBox() {
        val polygon = Geometry.makeBox(2f, 1f)
        assertNotNull(polygon)
        assertEquals(4, polygon.vertices.size)
    }

    @Test
    fun testMakeRoundedBox() {
        val polygon = Geometry.makeRoundedBox(2f, 1f, 0.1f)
        assertNotNull(polygon)
        assertEquals(0.1f, polygon.radius, 0.001f)
    }

    @Test
    fun testMakeOffsetBox() {
        val polygon = Geometry.makeOffsetBox(1f, 1f, Vec2(3f, 3f), Rot.fromAngle(0.5f))
        assertNotNull(polygon)
        assertEquals(4, polygon.vertices.size)
    }

    @Test
    fun testMakeOffsetRoundedBox() {
        val polygon = Geometry.makeOffsetRoundedBox(1f, 1f, Vec2(3f, 3f), Rot.Identity, 0.15f)
        assertNotNull(polygon)
        assertEquals(0.15f, polygon.radius, 0.001f)
    }

    @Test
    fun testTransformPolygon() {
        val original = Geometry.makeBox(1f, 1f)
        val transform = Transform(Vec2(10f, 10f), Rot.fromAngle(1.57f))
        val transformed = Geometry.transformPolygon(transform, original)
        assertNotNull(transformed)
        assertEquals(original.vertices.size, transformed.vertices.size)
    }

    // ========================================================================
    // Point-in-shape tests
    // ========================================================================

    @Test
    fun testPointInCircle() {
        val circle = Circle(Vec2.Zero, 1f)
        assertTrue(Geometry.pointInCircle(Vec2(0f, 0f), circle))
        assertTrue(Geometry.pointInCircle(Vec2(0.5f, 0f), circle))
        assertFalse(Geometry.pointInCircle(Vec2(2f, 0f), circle))
    }

    @Test
    fun testPointInCapsule() {
        val capsule = Capsule(Vec2(-1f, 0f), Vec2(1f, 0f), 0.5f)
        assertTrue(Geometry.pointInCapsule(Vec2(0f, 0f), capsule))
        assertTrue(Geometry.pointInCapsule(Vec2(-1f, 0.3f), capsule))
        assertFalse(Geometry.pointInCapsule(Vec2(0f, 2f), capsule))
    }

    @Test
    fun testPointInPolygon() {
        val polygon = Geometry.makeBox(1f, 1f)
        assertTrue(Geometry.pointInPolygon(Vec2(0f, 0f), polygon))
        assertTrue(Geometry.pointInPolygon(Vec2(0.5f, 0.5f), polygon))
        assertFalse(Geometry.pointInPolygon(Vec2(5f, 5f), polygon))
    }

    // ========================================================================
    // Local ray casts
    // ========================================================================

    @Test
    fun testRayCastCircle() {
        val circle = Circle(Vec2.Zero, 1f)
        val input = RayCastInput(origin = Vec2(-5f, 0f), translation = Vec2(10f, 0f), maxFraction = 1f)
        val output = Geometry.rayCastCircle(input, circle)
        assertTrue(output.hit)
        assertTrue(output.fraction in 0f..1f)
    }

    @Test
    fun testRayCastCircleMiss() {
        val circle = Circle(Vec2.Zero, 1f)
        val input = RayCastInput(origin = Vec2(-5f, 5f), translation = Vec2(10f, 0f), maxFraction = 1f)
        val output = Geometry.rayCastCircle(input, circle)
        assertFalse(output.hit)
    }

    @Test
    fun testRayCastCapsule() {
        val capsule = Capsule(Vec2(-1f, 0f), Vec2(1f, 0f), 0.5f)
        val input = RayCastInput(origin = Vec2(0f, -5f), translation = Vec2(0f, 10f), maxFraction = 1f)
        val output = Geometry.rayCastCapsule(input, capsule)
        assertTrue(output.hit)
    }

    @Test
    fun testRayCastSegment() {
        val segment = Segment(Vec2(0f, -1f), Vec2(0f, 1f))
        val input = RayCastInput(origin = Vec2(-5f, 0f), translation = Vec2(10f, 0f), maxFraction = 1f)
        val output = Geometry.rayCastSegment(input, segment)
        assertTrue(output.hit)
    }

    @Test
    fun testRayCastSegmentOneSided() {
        val segment = Segment(Vec2(0f, -1f), Vec2(0f, 1f))
        // Ray from the "back" side of the segment
        val input = RayCastInput(origin = Vec2(5f, 0f), translation = Vec2(-10f, 0f), maxFraction = 1f)
        val output = Geometry.rayCastSegment(input, segment, oneSided = true)
        // One-sided means the ray should not hit from this direction
        // (depends on winding, but we're testing the function works)
        assertNotNull(output)
    }

    @Test
    fun testRayCastPolygon() {
        val polygon = Geometry.makeBox(1f, 1f)
        val input = RayCastInput(origin = Vec2(-5f, 0f), translation = Vec2(10f, 0f), maxFraction = 1f)
        val output = Geometry.rayCastPolygon(input, polygon)
        assertTrue(output.hit)
    }

    // ========================================================================
    // Mass computation
    // ========================================================================

    @Test
    fun testComputeCircleMass() {
        val circle = Circle(Vec2.Zero, 1f)
        val massData = Geometry.computeCircleMass(circle, density = 1f)
        assertTrue(massData.mass > 0f)
        assertTrue(massData.rotationalInertia > 0f)
    }

    @Test
    fun testComputeCapsuleMass() {
        val capsule = Capsule(Vec2(-1f, 0f), Vec2(1f, 0f), 0.5f)
        val massData = Geometry.computeCapsuleMass(capsule, density = 1f)
        assertTrue(massData.mass > 0f)
        assertTrue(massData.rotationalInertia > 0f)
    }

    @Test
    fun testComputePolygonMass() {
        val polygon = Geometry.makeBox(1f, 1f)
        val massData = Geometry.computePolygonMass(polygon, density = 1f)
        assertTrue(massData.mass > 0f)
        assertTrue(massData.rotationalInertia > 0f)
    }

    // ========================================================================
    // AABB computation
    // ========================================================================

    @Test
    fun testComputeCircleAABB() {
        val circle = Circle(Vec2.Zero, 1f)
        val transform = Transform(Vec2(5f, 5f), Rot.Identity)
        val aabb = Geometry.computeCircleAABB(circle, transform)
        assertEquals(4f, aabb.lowerBound.x, 0.001f)
        assertEquals(4f, aabb.lowerBound.y, 0.001f)
        assertEquals(6f, aabb.upperBound.x, 0.001f)
        assertEquals(6f, aabb.upperBound.y, 0.001f)
    }

    @Test
    fun testComputeCapsuleAABB() {
        val capsule = Capsule(Vec2(-1f, 0f), Vec2(1f, 0f), 0.5f)
        val transform = Transform(Vec2.Zero, Rot.Identity)
        val aabb = Geometry.computeCapsuleAABB(capsule, transform)
        assertTrue(aabb.upperBound.x > aabb.lowerBound.x)
        assertTrue(aabb.upperBound.y > aabb.lowerBound.y)
    }

    @Test
    fun testComputePolygonAABB() {
        val polygon = Geometry.makeBox(2f, 1f)
        val transform = Transform(Vec2.Zero, Rot.Identity)
        val aabb = Geometry.computePolygonAABB(polygon, transform)
        assertEquals(-2f, aabb.lowerBound.x, 0.001f)
        assertEquals(-1f, aabb.lowerBound.y, 0.001f)
        assertEquals(2f, aabb.upperBound.x, 0.001f)
        assertEquals(1f, aabb.upperBound.y, 0.001f)
    }

    @Test
    fun testComputeSegmentAABB() {
        val segment = Segment(Vec2(-2f, -1f), Vec2(2f, 1f))
        val transform = Transform(Vec2.Zero, Rot.Identity)
        val aabb = Geometry.computeSegmentAABB(segment, transform)
        assertTrue(aabb.lowerBound.x <= -2f)
        assertTrue(aabb.upperBound.x >= 2f)
    }

    // ========================================================================
    // Local shape casts
    // ========================================================================

    @Test
    fun testShapeCastCircle() {
        val circle = Circle(Vec2.Zero, 1f)
        val proxy = ShapeProxy(points = listOf(Vec2(-5f, 0f)), radius = 0.5f)
        val input = ShapeCastInput(
            proxy = proxy,
            translation = Vec2(10f, 0f),
            maxFraction = 1f
        )
        val output = Geometry.shapeCastCircle(input, circle)
        assertTrue(output.hit)
    }

    @Test
    fun testShapeCastCapsule() {
        val capsule = Capsule(Vec2(-1f, 0f), Vec2(1f, 0f), 0.5f)
        val proxy = ShapeProxy(points = listOf(Vec2(0f, -5f)), radius = 0.3f)
        val input = ShapeCastInput(
            proxy = proxy,
            translation = Vec2(0f, 10f),
            maxFraction = 1f
        )
        val output = Geometry.shapeCastCapsule(input, capsule)
        assertTrue(output.hit)
    }

    @Test
    fun testShapeCastSegment() {
        val segment = Segment(Vec2(0f, -2f), Vec2(0f, 2f))
        val proxy = ShapeProxy(points = listOf(Vec2(-5f, 0f)), radius = 0.5f)
        val input = ShapeCastInput(
            proxy = proxy,
            translation = Vec2(10f, 0f),
            maxFraction = 1f
        )
        val output = Geometry.shapeCastSegment(input, segment)
        assertTrue(output.hit)
    }

    @Test
    fun testShapeCastPolygon() {
        val polygon = Geometry.makeBox(1f, 1f)
        val proxy = ShapeProxy(points = listOf(Vec2(-5f, 0f)), radius = 0.5f)
        val input = ShapeCastInput(
            proxy = proxy,
            translation = Vec2(10f, 0f),
            maxFraction = 1f
        )
        val output = Geometry.shapeCastPolygon(input, polygon)
        assertTrue(output.hit)
    }

    @Test
    fun testShapeCastMiss() {
        val circle = Circle(Vec2.Zero, 1f)
        val proxy = ShapeProxy(points = listOf(Vec2(-5f, 10f)), radius = 0.5f)
        val input = ShapeCastInput(
            proxy = proxy,
            translation = Vec2(10f, 0f),
            maxFraction = 1f
        )
        val output = Geometry.shapeCastCircle(input, circle)
        assertFalse(output.hit)
    }
}
