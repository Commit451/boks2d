package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.toContactData
import io.github.joaomcl.boks2d.toNativeCapsule
import io.github.joaomcl.boks2d.toNativeCircle
import io.github.joaomcl.boks2d.toNativeSegment
import io.github.joaomcl.boks2d.collision.AABB
import io.github.joaomcl.boks2d.collision.CastOutput
import io.github.joaomcl.boks2d.collision.ContactData
import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.core.MassData
import io.github.joaomcl.boks2d.core.World
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.native.*
import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
actual class Shape internal constructor(internal val id: CValue<b2ShapeId>) {

    actual val isValid: Boolean
        get() = b2Shape_IsValid(id)

    actual val type: ShapeType
        get() = when (b2Shape_GetType(id)) {
            b2ShapeType.b2_circleShape -> ShapeType.Circle
            b2ShapeType.b2_capsuleShape -> ShapeType.Capsule
            b2ShapeType.b2_segmentShape -> ShapeType.Segment
            b2ShapeType.b2_polygonShape -> ShapeType.Polygon
            else -> ShapeType.Polygon
        }

    actual val body: Body
        get() {
            val bodyId = b2Shape_GetBody(id)
            return Body(bodyId)
        }

    actual val isSensor: Boolean
        get() = b2Shape_IsSensor(id)

    actual var density: Float
        get() = b2Shape_GetDensity(id)
        set(value) {
            setDensity(value)
        }

    actual fun setDensity(density: Float, updateBodyMass: Boolean) {
        b2Shape_SetDensity(id, density, updateBodyMass)
    }

    actual var friction: Float
        get() = b2Shape_GetFriction(id)
        set(value) {
            b2Shape_SetFriction(id, value)
        }

    actual var restitution: Float
        get() = b2Shape_GetRestitution(id)
        set(value) {
            b2Shape_SetRestitution(id, value)
        }

    actual var filter: Filter
        get() {
            val f = b2Shape_GetFilter(id)
            return f.useContents {
                Filter(
                    categoryBits = categoryBits,
                    maskBits = maskBits,
                    groupIndex = groupIndex
                )
            }
        }
        set(value) {
            b2Shape_SetFilter(
                id,
                cValue<b2Filter> {
                    categoryBits = value.categoryBits
                    maskBits = value.maskBits
                    groupIndex = value.groupIndex
                }
            )
        }

    actual fun testPoint(point: Vec2): Boolean {
        return b2Shape_TestPoint(
            id,
            cValue<b2Vec2> { x = point.x; y = point.y }
        )
    }

    actual val aabb: AABB
        get() {
            val box = b2Shape_GetAABB(id)
            return box.useContents {
                AABB(
                    lowerBound = Vec2(lowerBound.x, lowerBound.y),
                    upperBound = Vec2(upperBound.x, upperBound.y)
                )
            }
        }

    actual fun destroy(updateBodyMass: Boolean) {
        b2DestroyShape(id, updateBodyMass)
    }

    actual fun enableSensorEvents(enabled: Boolean) {
        b2Shape_EnableSensorEvents(id, enabled)
    }

    actual val areSensorEventsEnabled: Boolean
        get() = b2Shape_AreSensorEventsEnabled(id)

    actual fun enableContactEvents(enabled: Boolean) {
        b2Shape_EnableContactEvents(id, enabled)
    }

    actual val areContactEventsEnabled: Boolean
        get() = b2Shape_AreContactEventsEnabled(id)

    actual fun enableHitEvents(enabled: Boolean) {
        b2Shape_EnableHitEvents(id, enabled)
    }

    actual val areHitEventsEnabled: Boolean
        get() = b2Shape_AreHitEventsEnabled(id)

    actual fun enablePreSolveEvents(enabled: Boolean) {
        b2Shape_EnablePreSolveEvents(id, enabled)
    }

    actual val arePreSolveEventsEnabled: Boolean
        get() = b2Shape_ArePreSolveEventsEnabled(id)

    actual fun getCircle(): Circle {
        val c = b2Shape_GetCircle(id)
        return c.useContents {
            Circle(
                center = Vec2(center.x, center.y),
                radius = radius
            )
        }
    }

    actual fun getCapsule(): Capsule {
        val c = b2Shape_GetCapsule(id)
        return c.useContents {
            Capsule(
                center1 = Vec2(center1.x, center1.y),
                center2 = Vec2(center2.x, center2.y),
                radius = radius
            )
        }
    }

    actual fun getPolygon(): Polygon {
        val p = b2Shape_GetPolygon(id)
        return p.useContents {
            val verts = (0 until count).map { i ->
                Vec2(vertices[i].x, vertices[i].y)
            }
            Polygon(
                vertices = verts,
                radius = radius
            )
        }
    }

    actual fun getSegment(): Segment {
        val s = b2Shape_GetSegment(id)
        return s.useContents {
            Segment(
                point1 = Vec2(point1.x, point1.y),
                point2 = Vec2(point2.x, point2.y)
            )
        }
    }

    actual fun setCircle(circle: Circle) = memScoped {
        b2Shape_SetCircle(id, toNativeCircle(circle).ptr)
    }

    actual fun setCapsule(capsule: Capsule) = memScoped {
        b2Shape_SetCapsule(id, toNativeCapsule(capsule).ptr)
    }

    actual fun setPolygon(polygon: Polygon) = memScoped {
        val points = allocArray<b2Vec2>(polygon.vertices.size)
        polygon.vertices.forEachIndexed { index, vertex ->
            points[index].x = vertex.x
            points[index].y = vertex.y
        }
        val hull = b2ComputeHull(points, polygon.vertices.size)
        val b2Poly = b2MakePolygon(hull.ptr, polygon.radius)
        b2Shape_SetPolygon(id, b2Poly.ptr)
    }

    actual fun setSegment(segment: Segment) = memScoped {
        b2Shape_SetSegment(id, toNativeSegment(segment).ptr)
    }

    actual fun rayCast(origin: Vec2, translation: Vec2): CastOutput {
        val result = b2Shape_RayCast(
            id,
            cValue<b2RayCastInput> {
                this.origin.x = origin.x
                this.origin.y = origin.y
                this.translation.x = translation.x
                this.translation.y = translation.y
                this.maxFraction = 1.0f
            }
        )
        return result.useContents {
            CastOutput(
                normal = Vec2(normal.x, normal.y),
                point = Vec2(point.x, point.y),
                fraction = fraction,
                iterations = iterations,
                hit = hit
            )
        }
    }

    actual fun getClosestPoint(target: Vec2): Vec2 {
        val result = b2Shape_GetClosestPoint(
            id,
            cValue<b2Vec2> { x = target.x; y = target.y }
        )
        return result.useContents { Vec2(x, y) }
    }

    actual val contactCount: Int
        get() = b2Shape_GetContactCapacity(id)

    actual fun getContactData(): List<ContactData> = memScoped {
        val capacity = contactCount
        if (capacity == 0) return emptyList()
        val data = allocArray<b2ContactData>(capacity)
        val count = b2Shape_GetContactData(id, data, capacity)
        (0 until count).map { i -> data[i].toContactData() }
    }

    actual val sensorCount: Int
        get() = b2Shape_GetSensorCapacity(id)

    actual fun getSensorOverlaps(): List<Shape> = memScoped {
        val capacity = sensorCount
        if (capacity == 0) return emptyList()
        val overlaps = allocArray<b2ShapeId>(capacity)
        val count = b2Shape_GetSensorOverlaps(id, overlaps, capacity)
        (0 until count).map { i ->
            Shape(overlaps[i].readValue())
        }
    }

    actual val world: World
        get() = World.fromId(b2Shape_GetWorld(id))

    actual var userData: Long
        get() {
            val ptr = b2Shape_GetUserData(id) ?: return 0L
            return ptr.rawValue.toLong()
        }
        set(value) {
            b2Shape_SetUserData(id, value.toCPointer<COpaque>())
        }

    actual var material: Int
        get() = b2Shape_GetMaterial(id)
        set(value) {
            b2Shape_SetMaterial(id, value)
        }

    actual var surfaceMaterial: SurfaceMaterial
        get() {
            val m = b2Shape_GetSurfaceMaterial(id)
            return m.useContents {
                SurfaceMaterial(
                    friction = friction,
                    restitution = restitution,
                    rollingResistance = rollingResistance,
                    tangentSpeed = tangentSpeed,
                    userMaterialId = userMaterialId,
                    customColor = customColor
                )
            }
        }
        set(value) {
            b2Shape_SetSurfaceMaterial(
                id,
                cValue<b2SurfaceMaterial> {
                    friction = value.friction
                    restitution = value.restitution
                    rollingResistance = value.rollingResistance
                    tangentSpeed = value.tangentSpeed
                    userMaterialId = value.userMaterialId
                    customColor = value.customColor
                }
            )
        }

    actual fun getChainSegment(): ChainSegment {
        val cs = b2Shape_GetChainSegment(id)
        return cs.useContents {
            ChainSegment(
                ghost1 = Vec2(ghost1.x, ghost1.y),
                segment = Segment(
                    point1 = Vec2(segment.point1.x, segment.point1.y),
                    point2 = Vec2(segment.point2.x, segment.point2.y)
                ),
                ghost2 = Vec2(ghost2.x, ghost2.y),
                chainId = chainId
            )
        }
    }

    actual fun getParentChain(): Chain? {
        val chainId = b2Shape_GetParentChain(id)
        return chainId.useContents {
            if (b2Chain_IsValid(this.readValue())) {
                Chain(this.readValue())
            } else {
                null
            }
        }
    }

    actual fun getMassData(): MassData {
        val data = b2Shape_GetMassData(id)
        return data.useContents {
            MassData(
                mass = mass,
                center = Vec2(center.x, center.y),
                rotationalInertia = rotationalInertia
            )
        }
    }
}
