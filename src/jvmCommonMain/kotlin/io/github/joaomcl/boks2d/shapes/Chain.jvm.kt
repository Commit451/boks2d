package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.core.World

actual class Chain internal constructor(internal val handle: Long) {

    actual val isValid: Boolean
        get() = nativeIsValid(handle)

    actual val world: World
        get() = World.fromHandle(nativeGetWorld(handle))

    actual val segmentCount: Int
        get() = nativeGetSegmentCount(handle)

    actual fun getSegments(): List<Shape> {
        val count = segmentCount
        if (count == 0) return emptyList()
        val handles = LongArray(count)
        nativeGetSegments(handle, handles)
        return handles.map { Shape(it) }
    }

    actual fun getFriction(): Float {
        return nativeGetFriction(handle)
    }

    actual fun setFriction(friction: Float) {
        nativeSetFriction(handle, friction)
    }

    actual fun getRestitution(): Float {
        return nativeGetRestitution(handle)
    }

    actual fun setRestitution(restitution: Float) {
        nativeSetRestitution(handle, restitution)
    }

    actual fun getMaterial(): Int {
        return nativeGetMaterial(handle)
    }

    actual fun setMaterial(material: Int) {
        nativeSetMaterial(handle, material)
    }

    actual fun destroy() {
        nativeDestroy(handle)
    }

    companion object {
        @JvmStatic
        private external fun nativeIsValid(handle: Long): Boolean

        @JvmStatic
        private external fun nativeGetWorld(handle: Long): Int

        @JvmStatic
        private external fun nativeGetSegmentCount(handle: Long): Int

        @JvmStatic
        private external fun nativeGetSegments(handle: Long, result: LongArray)

        @JvmStatic
        private external fun nativeGetFriction(handle: Long): Float

        @JvmStatic
        private external fun nativeSetFriction(handle: Long, friction: Float)

        @JvmStatic
        private external fun nativeGetRestitution(handle: Long): Float

        @JvmStatic
        private external fun nativeSetRestitution(handle: Long, restitution: Float)

        @JvmStatic
        private external fun nativeGetMaterial(handle: Long): Int

        @JvmStatic
        private external fun nativeSetMaterial(handle: Long, material: Int)

        @JvmStatic
        private external fun nativeDestroy(handle: Long)
    }
}
