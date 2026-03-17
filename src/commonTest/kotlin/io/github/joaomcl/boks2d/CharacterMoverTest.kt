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
        // With no planes, the result should be close to the target delta
        assertEquals(targetDelta.x, result.translation.x, 0.001f)
        assertEquals(targetDelta.y, result.translation.y, 0.001f)
        // No planes means no solver iterations
        assertEquals(0, result.iterationCount)
    }

    @Test
    fun testSolvePlanesWithPlane() {
        val targetDelta = Vec2(1f, -1f) // Trying to move right and down
        val planes = listOf(
            CollisionPlane(
                plane = Plane(normal = Vec2(0f, 1f), offset = 0f), // Ground plane
                clipVelocity = true
                // push is not passed: b2SolvePlanes resets all push values to 0 internally
            )
        )
        val result = CharacterMover.solvePlanes(targetDelta, planes)
        // x is not affected by ground plane (normal=Y)
        assertEquals(targetDelta.x, result.translation.x, 0.001f)
        // y is blocked: b2SolvePlanes converges to ≈ offset - LINEAR_SLOP = -0.005f
        assertEquals(0f, result.translation.y, 0.01f, "Ground plane should stop y near 0 within LINEAR_SLOP")
        assertEquals(1, result.iterationCount)
    }

    @Test
    fun testSolvePlanesMultiplePlanes() {
        val targetDelta = Vec2(1f, -1f)
        val planes = listOf(
            CollisionPlane(plane = Plane(normal = Vec2(0f, 1f), offset = 0f), clipVelocity = true), // ground
            CollisionPlane(plane = Plane(normal = Vec2(-1f, 0f), offset = 0f), clipVelocity = true) // right wall
        )
        val result = CharacterMover.solvePlanes(targetDelta, planes)
        // Ground blocks y: converges to ≈ -0.005f
        assertEquals(0f, result.translation.y, 0.01f, "Ground plane stops y near 0 within LINEAR_SLOP")
        // Wall (normal=-x) blocks x: converges to ≈ +0.005f
        assertEquals(0f, result.translation.x, 0.01f, "Wall plane stops x near 0 within LINEAR_SLOP")
        assertEquals(1, result.iterationCount)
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
        // x component is unaffected by a ground plane (normal = Y)
        assertEquals(vector.x, clipped.x, 0.001f)
        // The downward component should be clipped to approximately 0 (ground offset)
        assertEquals(0f, clipped.y, 0.001f)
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
