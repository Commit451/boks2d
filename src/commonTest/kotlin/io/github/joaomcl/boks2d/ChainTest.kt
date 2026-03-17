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
        world.userData = 99L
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
        assertEquals(99L, chainWorld.userData)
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
        val shape = segments.first()
        assertTrue(shape.isValid)
        // Verify segment geometry matches the input points:
        // ghost1=[-5,0], point1=[-2,1], point2=[2,1], ghost2=[5,0]
        val segmentData = shape.getChainSegment()
        assertEquals(Vec2(-5f, 0f), segmentData.ghost1)
        assertEquals(Vec2(-2f, 1f), segmentData.segment.point1)
        assertEquals(Vec2(2f, 1f), segmentData.segment.point2)
        assertEquals(Vec2(5f, 0f), segmentData.ghost2)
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
    fun testChainSegmentsArePartOfChain() {
        val segments = chain.getSegments()
        segments.forEach { shape ->
            val parentChain = shape.getParentChain()
            assertNotNull(parentChain)
            assertTrue(parentChain.isValid)
            assertEquals(chain.getFriction(), parentChain.getFriction(), 0.001f)
        }
    }
}
