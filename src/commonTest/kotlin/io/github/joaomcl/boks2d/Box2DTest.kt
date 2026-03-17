package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.core.Box2D
import io.github.joaomcl.boks2d.math.Vec2
import kotlin.math.sqrt
import kotlin.test.*

class Box2DTest {

    @BeforeTest
    fun setUp() {
        Box2D.setLengthUnitsPerMeter(1f)
    }

    @Test
    fun testGetVersion() {
        val version = Box2D.getVersion()
        assertEquals(3, version.major)
        assertEquals(1, version.minor)
        assertEquals(1, version.revision)
    }

    @Test
    fun testSetLengthUnitsPerMeter() {
        Box2D.setLengthUnitsPerMeter(100f)
        assertEquals(100f, Box2D.getLengthUnitsPerMeter(), 0.001f)
    }

    @Test
    fun testGetLengthUnitsPerMeter() {
        val units = Box2D.getLengthUnitsPerMeter()
        // Default is 1.0
        assertEquals(1f, units, 0.001f)
    }

    @Test
    fun testComputeRotationBetweenUnitVectorsIdentity() {
        val v1 = Vec2(1f, 0f)
        val v2 = Vec2(1f, 0f)
        val rot = Box2D.computeRotationBetweenUnitVectors(v1, v2)
        // Rotation between identical vectors should be identity (cos=1, sin=0)
        assertEquals(1f, rot.cos, 0.001f)
        assertEquals(0f, rot.sin, 0.001f)
    }

    @Test
    fun testComputeRotationBetweenUnitVectors90Degrees() {
        val v1 = Vec2(1f, 0f)
        val v2 = Vec2(0f, 1f)
        val rot = Box2D.computeRotationBetweenUnitVectors(v1, v2)
        // 90 degree rotation: cos=0, sin=1
        assertEquals(0f, rot.cos, 0.01f)
        assertEquals(1f, rot.sin, 0.01f)
    }

    @Test
    fun testComputeRotationBetweenUnitVectors180Degrees() {
        val v1 = Vec2(1f, 0f)
        val v2 = Vec2(-1f, 0f)
        val rot = Box2D.computeRotationBetweenUnitVectors(v1, v2)
        // 180 degree rotation: cos=-1, sin=0
        assertEquals(-1f, rot.cos, 0.01f)
        assertEquals(0f, rot.sin, 0.01f)
    }

    @Test
    fun testComputeRotationBetweenUnitVectors45Degrees() {
        val v1 = Vec2(1f, 0f)
        val v2 = Vec2(sqrt(2f) / 2f, sqrt(2f) / 2f) // 45 degrees
        val rot = Box2D.computeRotationBetweenUnitVectors(v1, v2)
        // 45 degree rotation: cos=sqrt(2)/2, sin=sqrt(2)/2
        val expected = sqrt(2f) / 2f
        assertEquals(expected, rot.cos, 0.01f)
        assertEquals(expected, rot.sin, 0.01f)
    }

}
