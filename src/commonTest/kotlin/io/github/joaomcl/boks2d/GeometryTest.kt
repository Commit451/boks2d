package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.collision.*
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.*
import kotlin.test.*

class GeometryTest {

    // Hull computation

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
        // 4 corner points + 1 interior point → hull should have exactly 4 points
        assertEquals(4, hull.points.size)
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

    // Polygon builders from hull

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
        assertEquals(4, polygon.vertices.size)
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
        assertEquals(4, polygon.vertices.size)
        // All vertices should be translated — with offset (5,5) and a small rotation, every
        // vertex of the unit square ends up with x > 4 and y > 4.
        assertTrue(polygon.vertices.all { it.x > 4f }, "All vertices should have x > 4 after offset (5,5)")
        assertTrue(polygon.vertices.all { it.y > 4f }, "All vertices should have y > 4 after offset (5,5)")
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
        assertEquals(0.2f, polygon.radius, 0.001f)
    }

    // Box builders

    @Test
    fun testMakeSquare() {
        val polygon = Geometry.makeSquare(1f)
        assertEquals(4, polygon.vertices.size)
        // makeSquare(1f) → half-extent=1, all vertices in [-1,1]×[-1,1]
        assertTrue(polygon.vertices.all { it.x in -1f..1f }, "All x in [-1,1]")
        assertTrue(polygon.vertices.all { it.y in -1f..1f }, "All y in [-1,1]")
        assertTrue(polygon.vertices.any { it.x == -1f || it.x == 1f }, "Vertices reach x extent")
        assertTrue(polygon.vertices.any { it.y == -1f || it.y == 1f }, "Vertices reach y extent")
    }

    @Test
    fun testMakeBox() {
        val polygon = Geometry.makeBox(2f, 1f)
        assertEquals(4, polygon.vertices.size)
        // makeBox(2f, 1f) → half-extents (2,1), all vertices in [-2,2]×[-1,1]
        assertTrue(polygon.vertices.all { it.x in -2f..2f }, "All x in [-2,2]")
        assertTrue(polygon.vertices.all { it.y in -1f..1f }, "All y in [-1,1]")
        assertTrue(polygon.vertices.any { it.x == -2f || it.x == 2f }, "Vertices reach x extent")
        assertTrue(polygon.vertices.any { it.y == -1f || it.y == 1f }, "Vertices reach y extent")
    }

    @Test
    fun testMakeRoundedBox() {
        val polygon = Geometry.makeRoundedBox(2f, 1f, 0.1f)
        assertEquals(0.1f, polygon.radius, 0.001f)
    }

    @Test
    fun testMakeOffsetBox() {
        val polygon = Geometry.makeOffsetBox(1f, 1f, Vec2(3f, 3f), Rot.fromAngle(0.5f))
        assertEquals(4, polygon.vertices.size)
        // Offset of (3,3): the centroid of the rotated box should be near (3,3)
        val cx = polygon.vertices.map { it.x }.average().toFloat()
        val cy = polygon.vertices.map { it.y }.average().toFloat()
        assertEquals(3f, cx, 0.01f, "Centroid x should be near 3 after offset")
        assertEquals(3f, cy, 0.01f, "Centroid y should be near 3 after offset")
    }

    @Test
    fun testMakeOffsetRoundedBox() {
        val polygon = Geometry.makeOffsetRoundedBox(1f, 1f, Vec2(3f, 3f), Rot.Identity, 0.15f)
        assertEquals(0.15f, polygon.radius, 0.001f)
    }

    @Test
    fun testTransformPolygon() {
        val original = Geometry.makeBox(1f, 1f)
        val transform = Transform(Vec2(10f, 10f), Rot.fromAngle(1.57f))
        val transformed = Geometry.transformPolygon(transform, original)
        assertEquals(original.vertices.size, transformed.vertices.size)
        // Centroid of the transformed vertices should be near the translation (10, 10)
        val cx = transformed.vertices.map { it.x }.average().toFloat()
        val cy = transformed.vertices.map { it.y }.average().toFloat()
        assertEquals(10f, cx, 0.01f, "Centroid x should be near 10 after translation")
        assertEquals(10f, cy, 0.01f, "Centroid y should be near 10 after translation")
    }

    // Point-in-shape tests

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

    // Local ray casts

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
        // One-sided: segment from (0,-1) to (0,1) has right-hand normal pointing +x.
        // Ray from (5,0) going left hits from the front (+x) side, so it DOES hit.
        assertTrue(output.hit, "One-sided ray cast from the front side should hit")
    }

    @Test
    fun testRayCastPolygon() {
        val polygon = Geometry.makeBox(1f, 1f)
        val input = RayCastInput(origin = Vec2(-5f, 0f), translation = Vec2(10f, 0f), maxFraction = 1f)
        val output = Geometry.rayCastPolygon(input, polygon)
        assertTrue(output.hit)
    }

    // Mass computation

    @Test
    fun testComputeCircleMass() {
        val circle = Circle(Vec2.Zero, 1f)
        val massData = Geometry.computeCircleMass(circle, density = 1f)
        // mass = π * r² * density = π * 1² * 1 ≈ 3.14159
        assertEquals(kotlin.math.PI.toFloat(), massData.mass, 0.01f)
        // Solid disk: I = 0.5 * m * r² = 0.5 * π ≈ 1.5708
        assertEquals(kotlin.math.PI.toFloat() / 2f, massData.rotationalInertia, 0.1f)
    }

    @Test
    fun testComputeCapsuleMass() {
        val capsule = Capsule(Vec2(-1f, 0f), Vec2(1f, 0f), 0.5f)
        val massData = Geometry.computeCapsuleMass(capsule, density = 1f)
        // mass = rectangle (2r × length) + circle (π × r²) = 2.0 + π/4 ≈ 2.785
        assertEquals(2f + kotlin.math.PI.toFloat() / 4f, massData.mass, 0.01f)
        // rotationalInertia from Box2D formula: circleI + boxI ≈ 2.050
        assertEquals(2.05f, massData.rotationalInertia, 0.1f)
    }

    @Test
    fun testComputePolygonMass() {
        val polygon = Geometry.makeBox(1f, 1f)
        val massData = Geometry.computePolygonMass(polygon, density = 1f)
        // makeBox(1,1) creates a 2×2 box (half-extents), area = 4, mass = area * density = 4
        assertEquals(4f, massData.mass, 0.01f)
        // Rectangular box: I = m/12 * (w² + h²) = 4/12 * (4+4) ≈ 2.667
        assertEquals(4f * 8f / 12f, massData.rotationalInertia, 0.1f)
    }

    // AABB computation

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
        // Capsule from (-1,0) to (1,0) with radius 0.5 at identity → AABB [-1.5,-0.5] to [1.5,0.5]
        val capsule = Capsule(Vec2(-1f, 0f), Vec2(1f, 0f), 0.5f)
        val transform = Transform(Vec2.Zero, Rot.Identity)
        val aabb = Geometry.computeCapsuleAABB(capsule, transform)
        assertEquals(-1.5f, aabb.lowerBound.x, 0.01f)
        assertEquals(-0.5f, aabb.lowerBound.y, 0.01f)
        assertEquals(1.5f, aabb.upperBound.x, 0.01f)
        assertEquals(0.5f, aabb.upperBound.y, 0.01f)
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
        // Segment from (-2,-1) to (2,1) at identity → AABB exactly encloses endpoint coordinates
        val segment = Segment(Vec2(-2f, -1f), Vec2(2f, 1f))
        val transform = Transform(Vec2.Zero, Rot.Identity)
        val aabb = Geometry.computeSegmentAABB(segment, transform)
        assertEquals(-2f, aabb.lowerBound.x, 0.01f)
        assertEquals(-1f, aabb.lowerBound.y, 0.01f)
        assertEquals(2f, aabb.upperBound.x, 0.01f)
        assertEquals(1f, aabb.upperBound.y, 0.01f)
    }

    // Local shape casts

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
