package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.collision.*
import io.github.joaomcl.boks2d.math.Plane
import io.github.joaomcl.boks2d.math.Vec2
import kotlin.test.*

class CharacterMoverTest {

    @Test
    fun testSolvePlanesNoPlanes() {
        val targetDelta = Vec2(1f, 0f)
        val planes = emptyList<CollisionPlane>()
        val result = CharacterMover.solvePlanes(targetDelta, planes)
        assertNotNull(result)
        // With no planes, the result should be close to the target delta
        assertEquals(targetDelta.x, result.translation.x, 0.001f)
        assertEquals(targetDelta.y, result.translation.y, 0.001f)
    }

    @Test
    fun testSolvePlanesWithPlane() {
        val targetDelta = Vec2(1f, -1f) // Trying to move right and down
        val planes = listOf(
            CollisionPlane(
                plane = Plane(normal = Vec2(0f, 1f), offset = 0f), // Ground plane
                clipVelocity = true,
                push = 0f
            )
        )
        val result = CharacterMover.solvePlanes(targetDelta, planes)
        assertNotNull(result)
        // The solver should allow horizontal movement but block downward
    }

    @Test
    fun testSolvePlanesMultiplePlanes() {
        val targetDelta = Vec2(1f, -1f)
        val planes = listOf(
            CollisionPlane(
                plane = Plane(normal = Vec2(0f, 1f), offset = 0f), // Ground
                clipVelocity = true,
                push = 0f
            ),
            CollisionPlane(
                plane = Plane(normal = Vec2(-1f, 0f), offset = 0f), // Wall on the right
                clipVelocity = true,
                push = 0f
            )
        )
        val result = CharacterMover.solvePlanes(targetDelta, planes)
        assertNotNull(result)
    }

    @Test
    fun testSolvePlanesIterationCount() {
        val targetDelta = Vec2(1f, 0f)
        val planes = emptyList<CollisionPlane>()
        val result = CharacterMover.solvePlanes(targetDelta, planes)
        assertTrue(result.iterationCount >= 0)
    }

    @Test
    fun testClipVectorNoPlanes() {
        val vector = Vec2(5f, -3f)
        val planes = emptyList<CollisionPlane>()
        val clipped = CharacterMover.clipVector(vector, planes)
        assertEquals(vector.x, clipped.x, 0.001f)
        assertEquals(vector.y, clipped.y, 0.001f)
    }

    @Test
    fun testClipVectorWithGroundPlane() {
        val vector = Vec2(5f, -3f) // Moving right and down
        val planes = listOf(
            CollisionPlane(
                plane = Plane(normal = Vec2(0f, 1f), offset = 0f), // Ground normal pointing up
                clipVelocity = true,
                push = 1f // Non-zero push to enable clipping
            )
        )
        val clipped = CharacterMover.clipVector(vector, planes)
        assertNotNull(clipped)
        // The downward component should be clipped
        assertTrue(clipped.y >= -0.001f) // Should not go below ground
    }

    @Test
    fun testClipVectorSkipsZeroPush() {
        val vector = Vec2(5f, -3f)
        val planes = listOf(
            CollisionPlane(
                plane = Plane(normal = Vec2(0f, 1f), offset = 0f),
                clipVelocity = true,
                push = 0f // Zero push should be skipped
            )
        )
        val clipped = CharacterMover.clipVector(vector, planes)
        // With zero push, the plane should be skipped
        assertEquals(vector.x, clipped.x, 0.001f)
        assertEquals(vector.y, clipped.y, 0.001f)
    }

    @Test
    fun testClipVectorSkipsDisabledClipVelocity() {
        val vector = Vec2(5f, -3f)
        val planes = listOf(
            CollisionPlane(
                plane = Plane(normal = Vec2(0f, 1f), offset = 0f),
                clipVelocity = false, // Clipping disabled
                push = 1f
            )
        )
        val clipped = CharacterMover.clipVector(vector, planes)
        // With clipVelocity=false, the vector should pass through unchanged
        assertEquals(vector.x, clipped.x, 0.001f)
        assertEquals(vector.y, clipped.y, 0.001f)
    }
}
