package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.core.World
import io.github.joaomcl.boks2d.native.*
import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
actual class Chain internal constructor(internal val id: CValue<b2ChainId>) {

    actual val isValid: Boolean
        get() = b2Chain_IsValid(id)

    actual val world: World
        get() = World.fromId(b2Chain_GetWorld(id))

    actual val segmentCount: Int
        get() = b2Chain_GetSegmentCount(id)

    actual fun getSegments(): List<Shape> = memScoped {
        val count = segmentCount
        if (count == 0) return emptyList()
        val segments = allocArray<b2ShapeId>(count)
        b2Chain_GetSegments(id, segments, count)
        (0 until count).map { i ->
            Shape(segments[i].readValue())
        }
    }

    actual fun getFriction(): Float = b2Chain_GetFriction(id)

    actual fun setFriction(friction: Float) {
        b2Chain_SetFriction(id, friction)
    }

    actual fun getRestitution(): Float = b2Chain_GetRestitution(id)

    actual fun setRestitution(restitution: Float) {
        b2Chain_SetRestitution(id, restitution)
    }

    actual fun getMaterial(): Int = b2Chain_GetMaterial(id)

    actual fun setMaterial(material: Int) {
        b2Chain_SetMaterial(id, material)
    }

    actual fun destroy() {
        b2DestroyChain(id)
    }
}
