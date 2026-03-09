package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.NativeLoader
import io.github.joaomcl.boks2d.math.Vec2

actual object CharacterMover {

    init {
        NativeLoader.ensureLoaded()
    }

    // Each CollisionPlane is serialized as 6 floats:
    // [normalX, normalY, offset, pushLimit, push, clipVelocity(0/1)]
    private fun serializePlanes(planes: List<CollisionPlane>): FloatArray {
        val arr = FloatArray(planes.size * 6)
        planes.forEachIndexed { i, p ->
            val off = i * 6
            arr[off] = p.plane.normal.x
            arr[off + 1] = p.plane.normal.y
            arr[off + 2] = p.plane.offset
            arr[off + 3] = p.pushLimit
            arr[off + 4] = p.push
            arr[off + 5] = if (p.clipVelocity) 1f else 0f
        }
        return arr
    }

    actual fun solvePlanes(targetDelta: Vec2, planes: List<CollisionPlane>): PlaneSolverResult {
        val result = FloatArray(3) // [translationX, translationY, iterationCount]
        nativeSolvePlanes(targetDelta.x, targetDelta.y, serializePlanes(planes), planes.size, result)
        return PlaneSolverResult(
            translation = Vec2(result[0], result[1]),
            iterationCount = result[2].toInt()
        )
    }

    actual fun clipVector(vector: Vec2, planes: List<CollisionPlane>): Vec2 {
        val result = FloatArray(2) // [x, y]
        nativeClipVector(vector.x, vector.y, serializePlanes(planes), planes.size, result)
        return Vec2(result[0], result[1])
    }

    @JvmStatic
    private external fun nativeSolvePlanes(dx: Float, dy: Float, planes: FloatArray, planeCount: Int, result: FloatArray)

    @JvmStatic
    private external fun nativeClipVector(vx: Float, vy: Float, planes: FloatArray, planeCount: Int, result: FloatArray)
}
