package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.core.*
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.*
import kotlin.test.*

class ChainTest {
    private lateinit var world: World
    private lateinit var body: Body
    private lateinit var chain: Chain

    @BeforeTest
    fun setup() {
        world = World(WorldDef())
        body = world.createBody(BodyDef(type = BodyType.Static))
        // Create a simple chain with 4 points forming a path
        chain = body.createChain(
            ChainDef(
                points = listOf(
                    Vec2(-5f, 0f),
                    Vec2(-2f, 1f),
                    Vec2(2f, 1f),
                    Vec2(5f, 0f)
                ),
                isLoop = false
            )
        )
        // Set friction and restitution after creation
        chain.setFriction(0.5f)
        chain.setRestitution(0.2f)
    }

    @AfterTest
    fun teardown() {
        world.destroy()
    }

    @Test
    fun testIsValid() {
        assertTrue(chain.isValid)
    }

    @Test
    fun testIsValidAfterDestroy() {
        val localWorld = World(WorldDef())
        val localBody = localWorld.createBody(BodyDef(type = BodyType.Static))
        val localChain = localBody.createChain(
            ChainDef(
                points = listOf(Vec2(0f, 0f), Vec2(1f, 0f), Vec2(2f, 0f)),
                isLoop = false
            )
        )
        assertTrue(localChain.isValid)
        localChain.destroy()
        assertFalse(localChain.isValid)
        localWorld.destroy()
    }

    @Test
    fun testWorld() {
        val chainWorld = chain.world
        assertTrue(chainWorld.isValid)
    }

    @Test
    fun testSegmentCount() {
        // A non-loop chain with 4 points has 1 segment
        // Box2D formula for non-loop: count = n - 3 (first and last points are ghost points)
        // So with 4 points: count = 4 - 3 = 1
        assertEquals(1, chain.segmentCount)
    }

    @Test
    fun testSegmentCountLoop() {
        val loopChain = body.createChain(
            ChainDef(
                points = listOf(
                    Vec2(0f, 0f),
                    Vec2(1f, 0f),
                    Vec2(1f, 1f),
                    Vec2(0f, 1f)
                ),
                isLoop = true
            )
        )
        // A loop with 4 points has 4 segments (closes back to start)
        assertEquals(4, loopChain.segmentCount)
    }

    @Test
    fun testGetSegments() {
        val segments = chain.getSegments()
        // Non-loop chain with 4 points has 1 segment (count = n - 3)
        assertEquals(1, segments.size)
        segments.forEach { shape ->
            assertTrue(shape.isValid)
        }
    }

    @Test
    fun testGetFriction() {
        assertEquals(0.5f, chain.getFriction(), 0.001f)
    }

    @Test
    fun testSetFriction() {
        chain.setFriction(0.8f)
        assertEquals(0.8f, chain.getFriction(), 0.001f)
    }

    @Test
    fun testGetRestitution() {
        assertEquals(0.2f, chain.getRestitution(), 0.001f)
    }

    @Test
    fun testSetRestitution() {
        chain.setRestitution(0.6f)
        assertEquals(0.6f, chain.getRestitution(), 0.001f)
    }

    @Test
    fun testGetMaterial() {
        // Default material is 0
        assertEquals(0, chain.getMaterial())
    }

    @Test
    fun testSetMaterial() {
        chain.setMaterial(42)
        assertEquals(42, chain.getMaterial())
    }

    @Test
    fun testDestroy() {
        val localWorld = World(WorldDef())
        val localBody = localWorld.createBody(BodyDef(type = BodyType.Static))
        val localChain = localBody.createChain(
            ChainDef(
                points = listOf(Vec2(0f, 0f), Vec2(1f, 0f), Vec2(2f, 0f)),
                isLoop = false
            )
        )
        assertTrue(localChain.isValid)
        localChain.destroy()
        assertFalse(localChain.isValid)
        // World should still be valid and can be destroyed
        localWorld.destroy()
    }

    @Test
    fun testChainSegmentsArePartOfChain() {
        val segments = chain.getSegments()
        segments.forEach { shape ->
            val parentChain = shape.getParentChain()
            assertNotNull(parentChain)
            assertTrue(parentChain.isValid)
        }
    }
}
