@file:OptIn(ExperimentalForeignApi::class)

package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.collision.ContactData
import io.github.joaomcl.boks2d.collision.ShapeProxy
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.native.*
import io.github.joaomcl.boks2d.shapes.Capsule
import io.github.joaomcl.boks2d.shapes.Circle
import io.github.joaomcl.boks2d.shapes.Segment
import io.github.joaomcl.boks2d.shapes.Shape
import kotlinx.cinterop.*

internal fun fillShapeProxy(nativeProxy: b2ShapeProxy, proxy: ShapeProxy) {
    nativeProxy.count = proxy.points.size
    nativeProxy.radius = proxy.radius
    proxy.points.forEachIndexed { i, v ->
        nativeProxy.points[i].x = v.x
        nativeProxy.points[i].y = v.y
    }
}

internal fun MemScope.toNativeCircle(circle: Circle): b2Circle {
    val c = alloc<b2Circle>()
    c.center.x = circle.center.x
    c.center.y = circle.center.y
    c.radius = circle.radius
    return c
}

internal fun MemScope.toNativeCapsule(capsule: Capsule): b2Capsule {
    val c = alloc<b2Capsule>()
    c.center1.x = capsule.center1.x
    c.center1.y = capsule.center1.y
    c.center2.x = capsule.center2.x
    c.center2.y = capsule.center2.y
    c.radius = capsule.radius
    return c
}

internal fun MemScope.toNativeSegment(segment: Segment): b2Segment {
    val s = alloc<b2Segment>()
    s.point1.x = segment.point1.x
    s.point1.y = segment.point1.y
    s.point2.x = segment.point2.x
    s.point2.y = segment.point2.y
    return s
}

internal fun b2ContactData.toContactData(): ContactData {
    val manifold = this.manifold
    val points = (0 until manifold.pointCount).map { j ->
        Vec2(manifold.points[j].point.x, manifold.points[j].point.y)
    }
    val impulses = (0 until manifold.pointCount).map { j ->
        manifold.points[j].normalImpulse
    }
    return ContactData(
        shapeA = Shape(shapeIdA.readValue()),
        shapeB = Shape(shapeIdB.readValue()),
        normal = Vec2(manifold.normal.x, manifold.normal.y),
        points = points,
        normalImpulses = impulses
    )
}
