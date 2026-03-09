package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.native.*
import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
actual object Box2D {

    actual fun getVersion(): Version {
        val v = b2GetVersion()
        return v.useContents {
            Version(major, minor, revision)
        }
    }

    actual fun setLengthUnitsPerMeter(lengthUnits: Float) {
        b2SetLengthUnitsPerMeter(lengthUnits)
    }

    actual fun getLengthUnitsPerMeter(): Float {
        return b2GetLengthUnitsPerMeter()
    }

    actual fun computeRotationBetweenUnitVectors(v1: Vec2, v2: Vec2): Rot {
        val result = b2ComputeRotationBetweenUnitVectors(
            cValue<b2Vec2> { x = v1.x; y = v1.y },
            cValue<b2Vec2> { x = v2.x; y = v2.y }
        )
        return result.useContents { Rot(c, s) }
    }
}
