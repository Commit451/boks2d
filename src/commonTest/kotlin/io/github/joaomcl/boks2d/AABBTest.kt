package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.collision.AABB
import io.github.joaomcl.boks2d.math.Vec2
import kotlin.test.*

class AABBTest {

    // ========================================================================
    // Computed properties
    // ========================================================================

    @Test
    fun testCenter() {
        val aabb = AABB(lowerBound = Vec2(2f, 4f), upperBound = Vec2(6f, 8f))
        assertEquals(4f, aabb.center.x, 0.001f)
        assertEquals(6f, aabb.center.y, 0.001f)
    }

    @Test
    fun testCenterAtOrigin() {
        val aabb = AABB(lowerBound = Vec2(-1f, -1f), upperBound = Vec2(1f, 1f))
        assertEquals(0f, aabb.center.x, 0.001f)
        assertEquals(0f, aabb.center.y, 0.001f)
    }

    @Test
    fun testExtents() {
        val aabb = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(4f, 6f))
        assertEquals(2f, aabb.extents.x, 0.001f)
        assertEquals(3f, aabb.extents.y, 0.001f)
    }

    @Test
    fun testWidth() {
        val aabb = AABB(lowerBound = Vec2(1f, 0f), upperBound = Vec2(5f, 3f))
        assertEquals(4f, aabb.width, 0.001f)
    }

    @Test
    fun testHeight() {
        val aabb = AABB(lowerBound = Vec2(0f, 2f), upperBound = Vec2(3f, 7f))
        assertEquals(5f, aabb.height, 0.001f)
    }

    // ========================================================================
    // contains(AABB)
    // ========================================================================

    @Test
    fun testContainsAABBInside() {
        val outer = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(10f, 10f))
        val inner = AABB(lowerBound = Vec2(2f, 2f), upperBound = Vec2(8f, 8f))
        assertTrue(outer.contains(inner))
    }

    @Test
    fun testContainsAABBOutside() {
        val outer = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(10f, 10f))
        val outside = AABB(lowerBound = Vec2(11f, 11f), upperBound = Vec2(15f, 15f))
        assertFalse(outer.contains(outside))
    }

    @Test
    fun testContainsAABBPartialOverlap() {
        val outer = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(10f, 10f))
        val partial = AABB(lowerBound = Vec2(5f, 5f), upperBound = Vec2(15f, 15f))
        assertFalse(outer.contains(partial))
    }

    @Test
    fun testContainsAABBSame() {
        val aabb = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(10f, 10f))
        assertTrue(aabb.contains(aabb))
    }

    @Test
    fun testContainsAABBExactBoundary() {
        val outer = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(10f, 10f))
        val inner = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(10f, 10f))
        assertTrue(outer.contains(inner))
    }

    // ========================================================================
    // contains(Vec2)
    // ========================================================================

    @Test
    fun testContainsPointInside() {
        val aabb = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(10f, 10f))
        assertTrue(aabb.contains(Vec2(5f, 5f)))
    }

    @Test
    fun testContainsPointOutside() {
        val aabb = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(10f, 10f))
        assertFalse(aabb.contains(Vec2(15f, 5f)))
    }

    @Test
    fun testContainsPointOnBoundary() {
        val aabb = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(10f, 10f))
        assertTrue(aabb.contains(Vec2(0f, 0f)))   // lower corner
        assertTrue(aabb.contains(Vec2(10f, 10f)))  // upper corner
        assertTrue(aabb.contains(Vec2(5f, 0f)))    // lower edge
        assertTrue(aabb.contains(Vec2(0f, 5f)))    // left edge
    }

    @Test
    fun testContainsPointJustOutside() {
        val aabb = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(10f, 10f))
        assertFalse(aabb.contains(Vec2(-0.01f, 5f)))
        assertFalse(aabb.contains(Vec2(5f, -0.01f)))
        assertFalse(aabb.contains(Vec2(10.01f, 5f)))
        assertFalse(aabb.contains(Vec2(5f, 10.01f)))
    }

    // ========================================================================
    // overlaps
    // ========================================================================

    @Test
    fun testOverlapsTrue() {
        val a = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(5f, 5f))
        val b = AABB(lowerBound = Vec2(3f, 3f), upperBound = Vec2(8f, 8f))
        assertTrue(a.overlaps(b))
        assertTrue(b.overlaps(a)) // Symmetric
    }

    @Test
    fun testOverlapsFalse() {
        val a = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(2f, 2f))
        val b = AABB(lowerBound = Vec2(5f, 5f), upperBound = Vec2(8f, 8f))
        assertFalse(a.overlaps(b))
        assertFalse(b.overlaps(a))
    }

    @Test
    fun testOverlapsEdgeTouching() {
        val a = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(5f, 5f))
        val b = AABB(lowerBound = Vec2(5f, 0f), upperBound = Vec2(10f, 5f))
        assertTrue(a.overlaps(b)) // Touching edges count as overlap
    }

    @Test
    fun testOverlapsContained() {
        val outer = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(10f, 10f))
        val inner = AABB(lowerBound = Vec2(2f, 2f), upperBound = Vec2(5f, 5f))
        assertTrue(outer.overlaps(inner))
        assertTrue(inner.overlaps(outer))
    }

    @Test
    fun testOverlapsSelf() {
        val aabb = AABB(lowerBound = Vec2(1f, 1f), upperBound = Vec2(3f, 3f))
        assertTrue(aabb.overlaps(aabb))
    }

    @Test
    fun testOverlapsSeparatedOnXAxis() {
        val a = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(2f, 5f))
        val b = AABB(lowerBound = Vec2(3f, 0f), upperBound = Vec2(5f, 5f))
        assertFalse(a.overlaps(b))
    }

    @Test
    fun testOverlapsSeparatedOnYAxis() {
        val a = AABB(lowerBound = Vec2(0f, 0f), upperBound = Vec2(5f, 2f))
        val b = AABB(lowerBound = Vec2(0f, 3f), upperBound = Vec2(5f, 5f))
        assertFalse(a.overlaps(b))
    }

    // ========================================================================
    // fromCenterExtents
    // ========================================================================

    @Test
    fun testFromCenterExtents() {
        val aabb = AABB.fromCenterExtents(center = Vec2(5f, 5f), extents = Vec2(2f, 3f))
        assertEquals(3f, aabb.lowerBound.x, 0.001f)
        assertEquals(2f, aabb.lowerBound.y, 0.001f)
        assertEquals(7f, aabb.upperBound.x, 0.001f)
        assertEquals(8f, aabb.upperBound.y, 0.001f)
    }

    @Test
    fun testFromCenterExtentsAtOrigin() {
        val aabb = AABB.fromCenterExtents(center = Vec2.Zero, extents = Vec2(1f, 1f))
        assertEquals(-1f, aabb.lowerBound.x, 0.001f)
        assertEquals(-1f, aabb.lowerBound.y, 0.001f)
        assertEquals(1f, aabb.upperBound.x, 0.001f)
        assertEquals(1f, aabb.upperBound.y, 0.001f)
    }

    @Test
    fun testFromCenterExtentsRoundTrip() {
        val center = Vec2(3f, 7f)
        val extents = Vec2(2f, 4f)
        val aabb = AABB.fromCenterExtents(center, extents)
        assertEquals(center.x, aabb.center.x, 0.001f)
        assertEquals(center.y, aabb.center.y, 0.001f)
        assertEquals(extents.x, aabb.extents.x, 0.001f)
        assertEquals(extents.y, aabb.extents.y, 0.001f)
    }

    @Test
    fun testFromCenterExtentsWidthHeight() {
        val aabb = AABB.fromCenterExtents(center = Vec2(0f, 0f), extents = Vec2(3f, 5f))
        assertEquals(6f, aabb.width, 0.001f)
        assertEquals(10f, aabb.height, 0.001f)
    }
}