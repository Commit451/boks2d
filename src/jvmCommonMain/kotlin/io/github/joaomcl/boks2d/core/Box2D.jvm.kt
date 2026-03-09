package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.NativeLoader
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Vec2

actual object Box2D {

    init {
        NativeLoader.ensureLoaded()
    }

    actual fun getVersion(): Version {
        val result = IntArray(3) // [major, minor, revision]
        nativeGetVersion(result)
        return Version(result[0], result[1], result[2])
    }

    actual fun setLengthUnitsPerMeter(lengthUnits: Float) {
        nativeSetLengthUnitsPerMeter(lengthUnits)
    }

    actual fun getLengthUnitsPerMeter(): Float {
        return nativeGetLengthUnitsPerMeter()
    }

    actual fun computeRotationBetweenUnitVectors(v1: Vec2, v2: Vec2): Rot {
        val result = FloatArray(2) // [cos, sin]
        nativeComputeRotationBetweenUnitVectors(v1.x, v1.y, v2.x, v2.y, result)
        return Rot(result[0], result[1])
    }

    @JvmStatic
    private external fun nativeGetVersion(result: IntArray)

    @JvmStatic
    private external fun nativeSetLengthUnitsPerMeter(lengthUnits: Float)

    @JvmStatic
    private external fun nativeGetLengthUnitsPerMeter(): Float

    @JvmStatic
    private external fun nativeComputeRotationBetweenUnitVectors(v1x: Float, v1y: Float, v2x: Float, v2y: Float, result: FloatArray)
}
