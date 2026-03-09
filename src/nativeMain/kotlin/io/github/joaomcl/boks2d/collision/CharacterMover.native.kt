package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.native.*
import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
actual object CharacterMover {

    private fun MemScope.toNativePlanes(planes: List<CollisionPlane>): CArrayPointer<b2CollisionPlane> {
        val native = allocArray<b2CollisionPlane>(planes.size)
        planes.forEachIndexed { i, p ->
            native[i].plane.normal.x = p.plane.normal.x
            native[i].plane.normal.y = p.plane.normal.y
            native[i].plane.offset = p.plane.offset
            native[i].pushLimit = p.pushLimit
            native[i].push = p.push
            native[i].clipVelocity = p.clipVelocity
        }
        return native
    }

    actual fun solvePlanes(targetDelta: Vec2, planes: List<CollisionPlane>): PlaneSolverResult = memScoped {
        val nativePlanes = toNativePlanes(planes)
        val result = b2SolvePlanes(
            cValue<b2Vec2> { x = targetDelta.x; y = targetDelta.y },
            nativePlanes, planes.size
        )
        result.useContents {
            PlaneSolverResult(
                translation = Vec2(translation.x, translation.y),
                iterationCount = iterationCount
            )
        }
    }

    actual fun clipVector(vector: Vec2, planes: List<CollisionPlane>): Vec2 = memScoped {
        val nativePlanes = toNativePlanes(planes)
        val result = b2ClipVector(
            cValue<b2Vec2> { x = vector.x; y = vector.y },
            nativePlanes, planes.size
        )
        result.useContents { Vec2(x, y) }
    }
}
