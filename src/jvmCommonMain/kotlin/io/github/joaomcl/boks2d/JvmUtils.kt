package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.collision.ContactData
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.Shape

internal fun flattenPoints(points: List<Vec2>): FloatArray {
    val arr = FloatArray(points.size * 2)
    points.forEachIndexed { i, v ->
        arr[i * 2] = v.x
        arr[i * 2 + 1] = v.y
    }
    return arr
}

internal fun parseContactData(actualCount: Int, shapeHandles: LongArray, floatData: FloatArray): List<ContactData> {
    return (0 until actualCount).map { i ->
        val shapeA = Shape(shapeHandles[i * 2])
        val shapeB = Shape(shapeHandles[i * 2 + 1])
        val offset = i * 9
        val pointCount = floatData[offset + 8].toInt()
        val points = mutableListOf<Vec2>()
        val impulses = mutableListOf<Float>()
        if (pointCount >= 1) {
            points.add(Vec2(floatData[offset + 2], floatData[offset + 3]))
            impulses.add(floatData[offset + 4])
        }
        if (pointCount >= 2) {
            points.add(Vec2(floatData[offset + 5], floatData[offset + 6]))
            impulses.add(floatData[offset + 7])
        }
        ContactData(
            shapeA = shapeA,
            shapeB = shapeB,
            normal = Vec2(floatData[offset], floatData[offset + 1]),
            points = points,
            normalImpulses = impulses
        )
    }
}
