package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.toContactData
import io.github.joaomcl.boks2d.toNativeCapsule
import io.github.joaomcl.boks2d.toNativeCircle
import io.github.joaomcl.boks2d.toNativeSegment
import io.github.joaomcl.boks2d.collision.AABB
import io.github.joaomcl.boks2d.collision.ContactData
import io.github.joaomcl.boks2d.joints.Joint
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.native.*
import io.github.joaomcl.boks2d.shapes.*
import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
actual class Body internal constructor(internal val id: CValue<b2BodyId>) {

    actual var type: BodyType
        get() = when (b2Body_GetType(id).toInt()) {
            0 -> BodyType.Static
            1 -> BodyType.Kinematic
            2 -> BodyType.Dynamic
            else -> BodyType.Static
        }
        set(value) {
            val typeOrdinal = when (value) {
                BodyType.Static -> 0u
                BodyType.Kinematic -> 1u
                BodyType.Dynamic -> 2u
            }
            b2Body_SetType(id, typeOrdinal.toUInt())
        }

    actual val isValid: Boolean
        get() = b2Body_IsValid(id)

    actual val position: Vec2
        get() = b2Body_GetPosition(id).useContents { Vec2(x, y) }

    actual val rotation: Rot
        get() = b2Body_GetRotation(id).useContents { Rot(c, s) }

    actual var transform: Transform
        get() {
            val t = b2Body_GetTransform(id)
            return t.useContents {
                Transform(
                    Vec2(p.x, p.y),
                    Rot(q.c, q.s)
                )
            }
        }
        set(value) {
            b2Body_SetTransform(
                id,
                cValue<b2Vec2> { x = value.position.x; y = value.position.y },
                cValue<b2Rot> { c = value.rotation.cos; s = value.rotation.sin }
            )
        }

    actual val angle: Float
        get() = rotation.angle

    actual var linearVelocity: Vec2
        get() = b2Body_GetLinearVelocity(id).useContents { Vec2(x, y) }
        set(value) {
            b2Body_SetLinearVelocity(
                id,
                cValue<b2Vec2> { x = value.x; y = value.y }
            )
        }

    actual var angularVelocity: Float
        get() = b2Body_GetAngularVelocity(id)
        set(value) {
            b2Body_SetAngularVelocity(id, value)
        }

    actual fun applyForce(force: Vec2, point: Vec2, wake: Boolean) {
        b2Body_ApplyForce(
            id,
            cValue<b2Vec2> { x = force.x; y = force.y },
            cValue<b2Vec2> { x = point.x; y = point.y },
            wake
        )
    }

    actual fun applyForceToCenter(force: Vec2, wake: Boolean) {
        b2Body_ApplyForceToCenter(
            id,
            cValue<b2Vec2> { x = force.x; y = force.y },
            wake
        )
    }

    actual fun applyLinearImpulse(impulse: Vec2, point: Vec2, wake: Boolean) {
        b2Body_ApplyLinearImpulse(
            id,
            cValue<b2Vec2> { x = impulse.x; y = impulse.y },
            cValue<b2Vec2> { x = point.x; y = point.y },
            wake
        )
    }

    actual fun applyLinearImpulseToCenter(impulse: Vec2, wake: Boolean) {
        b2Body_ApplyLinearImpulseToCenter(
            id,
            cValue<b2Vec2> { x = impulse.x; y = impulse.y },
            wake
        )
    }

    actual fun applyTorque(torque: Float, wake: Boolean) {
        b2Body_ApplyTorque(id, torque, wake)
    }

    actual fun applyAngularImpulse(impulse: Float, wake: Boolean) {
        b2Body_ApplyAngularImpulse(id, impulse, wake)
    }

    actual val mass: Float
        get() = b2Body_GetMass(id)

    actual val inertia: Float
        get() = b2Body_GetRotationalInertia(id)

    actual val worldCenter: Vec2
        get() = b2Body_GetWorldCenterOfMass(id).useContents { Vec2(x, y) }

    actual val localCenterOfMass: Vec2
        get() = b2Body_GetLocalCenterOfMass(id).useContents { Vec2(x, y) }

    actual var isAwake: Boolean
        get() = b2Body_IsAwake(id)
        set(value) {
            b2Body_SetAwake(id, value)
        }

    actual var isEnabled: Boolean
        get() = b2Body_IsEnabled(id)
        set(value) {
            if (value) {
                b2Body_Enable(id)
            } else {
                b2Body_Disable(id)
            }
        }

    actual var gravityScale: Float
        get() = b2Body_GetGravityScale(id)
        set(value) {
            b2Body_SetGravityScale(id, value)
        }

    actual var linearDamping: Float
        get() = b2Body_GetLinearDamping(id)
        set(value) {
            b2Body_SetLinearDamping(id, value)
        }

    actual var angularDamping: Float
        get() = b2Body_GetAngularDamping(id)
        set(value) {
            b2Body_SetAngularDamping(id, value)
        }

    actual var isSleepEnabled: Boolean
        get() = b2Body_IsSleepEnabled(id)
        set(value) {
            b2Body_EnableSleep(id, value)
        }

    actual var sleepThreshold: Float
        get() = b2Body_GetSleepThreshold(id)
        set(value) {
            b2Body_SetSleepThreshold(id, value)
        }

    actual var isFixedRotation: Boolean
        get() = b2Body_IsFixedRotation(id)
        set(value) {
            b2Body_SetFixedRotation(id, value)
        }

    actual var isBullet: Boolean
        get() = b2Body_IsBullet(id)
        set(value) {
            b2Body_SetBullet(id, value)
        }

    // Coordinate transforms

    actual fun getLocalPoint(worldPoint: Vec2): Vec2 {
        val result = b2Body_GetLocalPoint(
            id,
            cValue<b2Vec2> { x = worldPoint.x; y = worldPoint.y }
        )
        return result.useContents { Vec2(x, y) }
    }

    actual fun getWorldPoint(localPoint: Vec2): Vec2 {
        val result = b2Body_GetWorldPoint(
            id,
            cValue<b2Vec2> { x = localPoint.x; y = localPoint.y }
        )
        return result.useContents { Vec2(x, y) }
    }

    actual fun getLocalVector(worldVector: Vec2): Vec2 {
        val result = b2Body_GetLocalVector(
            id,
            cValue<b2Vec2> { x = worldVector.x; y = worldVector.y }
        )
        return result.useContents { Vec2(x, y) }
    }

    actual fun getWorldVector(localVector: Vec2): Vec2 {
        val result = b2Body_GetWorldVector(
            id,
            cValue<b2Vec2> { x = localVector.x; y = localVector.y }
        )
        return result.useContents { Vec2(x, y) }
    }

    // Events

    actual fun enableContactEvents(enabled: Boolean) {
        b2Body_EnableContactEvents(id, enabled)
    }

    actual fun enableHitEvents(enabled: Boolean) {
        b2Body_EnableHitEvents(id, enabled)
    }

    // Target transform (for kinematic bodies)

    actual fun setTargetTransform(target: Transform, timeStep: Float) {
        b2Body_SetTargetTransform(
            id,
            cValue<b2Transform> {
                p.x = target.position.x
                p.y = target.position.y
                q.c = target.rotation.cos
                q.s = target.rotation.sin
            },
            timeStep
        )
    }

    // Velocity queries

    actual fun getLocalPointVelocity(localPoint: Vec2): Vec2 {
        val result = b2Body_GetLocalPointVelocity(
            id,
            cValue<b2Vec2> { x = localPoint.x; y = localPoint.y }
        )
        return result.useContents { Vec2(x, y) }
    }

    actual fun getWorldPointVelocity(worldPoint: Vec2): Vec2 {
        val result = b2Body_GetWorldPointVelocity(
            id,
            cValue<b2Vec2> { x = worldPoint.x; y = worldPoint.y }
        )
        return result.useContents { Vec2(x, y) }
    }

    // Mass data

    actual fun setMassData(massData: MassData) {
        b2Body_SetMassData(
            id,
            cValue<b2MassData> {
                mass = massData.mass
                center.x = massData.center.x
                center.y = massData.center.y
                rotationalInertia = massData.rotationalInertia
            }
        )
    }

    actual fun getMassData(): MassData {
        val data = b2Body_GetMassData(id)
        return data.useContents {
            MassData(
                mass = mass,
                center = Vec2(center.x, center.y),
                rotationalInertia = rotationalInertia
            )
        }
    }

    actual fun applyMassFromShapes() {
        b2Body_ApplyMassFromShapes(id)
    }

    // Shape/Joint/Contact queries

    actual val shapeCount: Int
        get() = b2Body_GetShapeCount(id)

    actual fun getShapes(): List<Shape> = memScoped {
        val count = shapeCount
        if (count == 0) return emptyList()
        val shapes = allocArray<b2ShapeId>(count)
        b2Body_GetShapes(id, shapes, count)
        (0 until count).map { i ->
            Shape(shapes[i].readValue())
        }
    }

    actual val jointCount: Int
        get() = b2Body_GetJointCount(id)

    actual fun getJoints(): List<Joint> = memScoped {
        val count = jointCount
        if (count == 0) return emptyList()
        val joints = allocArray<b2JointId>(count)
        b2Body_GetJoints(id, joints, count)
        (0 until count).map { i ->
            Joint(joints[i].readValue())
        }
    }

    actual val contactCount: Int
        get() = b2Body_GetContactCapacity(id)

    actual fun getContactData(): List<ContactData> = memScoped {
        val capacity = contactCount
        if (capacity == 0) return emptyList()
        val data = allocArray<b2ContactData>(capacity)
        val count = b2Body_GetContactData(id, data, capacity)
        (0 until count).map { i -> data[i].toContactData() }
    }

    // Shape creation methods

    private fun createShapeDefPtr(def: ShapeDef, scope: MemScope): CPointer<b2ShapeDef> {
        val shapeDefPtr = scope.alloc<b2ShapeDef>()
        b2DefaultShapeDef().place(shapeDefPtr.ptr)

        shapeDefPtr.density = def.density
        shapeDefPtr.material.friction = def.friction
        shapeDefPtr.material.restitution = def.restitution
        shapeDefPtr.material.rollingResistance = def.rollingResistance
        shapeDefPtr.material.tangentSpeed = def.tangentSpeed
        shapeDefPtr.filter.categoryBits = def.filter.categoryBits
        shapeDefPtr.filter.maskBits = def.filter.maskBits
        shapeDefPtr.filter.groupIndex = def.filter.groupIndex
        shapeDefPtr.isSensor = def.isSensor
        shapeDefPtr.enableSensorEvents = def.enableSensorEvents
        shapeDefPtr.enableContactEvents = def.enableContactEvents
        shapeDefPtr.enableHitEvents = def.enableHitEvents
        shapeDefPtr.enablePreSolveEvents = def.enablePreSolveEvents
        shapeDefPtr.invokeContactCreation = def.invokeContactCreation
        shapeDefPtr.updateBodyMass = def.updateBodyMass

        return shapeDefPtr.ptr
    }

    actual fun createCircleShape(def: ShapeDef, circle: Circle): Shape {
        val shapeId = memScoped {
            val shapeDefPtr = createShapeDefPtr(def, this)

            b2CreateCircleShape(id, shapeDefPtr, toNativeCircle(circle).ptr)
        }
        return Shape(shapeId)
    }

    actual fun createCapsuleShape(def: ShapeDef, capsule: Capsule): Shape {
        val shapeId = memScoped {
            val shapeDefPtr = createShapeDefPtr(def, this)

            b2CreateCapsuleShape(id, shapeDefPtr, toNativeCapsule(capsule).ptr)
        }
        return Shape(shapeId)
    }

    actual fun createPolygonShape(def: ShapeDef, polygon: Polygon): Shape {
        val shapeId = memScoped {
            val shapeDefPtr = createShapeDefPtr(def, this)

            // Build hull points array
            val points = allocArray<b2Vec2>(polygon.vertices.size)
            polygon.vertices.forEachIndexed { index, vertex ->
                points[index].x = vertex.x
                points[index].y = vertex.y
            }

            // Use b2ComputeHull + b2MakePolygon for correct normals/centroid
            val hull = b2ComputeHull(points, polygon.vertices.size)
            val b2Poly = b2MakePolygon(hull.ptr, polygon.radius)

            b2CreatePolygonShape(id, shapeDefPtr, b2Poly.ptr)
        }
        return Shape(shapeId)
    }

    actual fun createSegmentShape(def: ShapeDef, segment: Segment): Shape {
        val shapeId = memScoped {
            val shapeDefPtr = createShapeDefPtr(def, this)

            b2CreateSegmentShape(id, shapeDefPtr, toNativeSegment(segment).ptr)
        }
        return Shape(shapeId)
    }

    actual val aabb: AABB
        get() {
            val box = b2Body_ComputeAABB(id)
            return box.useContents {
                AABB(
                    lowerBound = Vec2(lowerBound.x, lowerBound.y),
                    upperBound = Vec2(upperBound.x, upperBound.y)
                )
            }
        }

    actual fun createChain(def: ChainDef): Chain {
        val chainId = memScoped {
            val chainDefPtr = alloc<b2ChainDef>()
            b2DefaultChainDef().place(chainDefPtr.ptr)

            val points = allocArray<b2Vec2>(def.points.size)
            def.points.forEachIndexed { index, vertex ->
                points[index].x = vertex.x
                points[index].y = vertex.y
            }
            chainDefPtr.points = points
            chainDefPtr.count = def.points.size
            chainDefPtr.isLoop = def.isLoop
            chainDefPtr.filter.categoryBits = def.filter.categoryBits
            chainDefPtr.filter.maskBits = def.filter.maskBits
            chainDefPtr.filter.groupIndex = def.filter.groupIndex
            chainDefPtr.enableSensorEvents = def.enableSensorEvents

            if (def.materials != null) {
                val mats = allocArray<b2SurfaceMaterial>(def.materials.size)
                def.materials.forEachIndexed { i, m ->
                    mats[i].friction = m.friction
                    mats[i].restitution = m.restitution
                    mats[i].rollingResistance = m.rollingResistance
                    mats[i].tangentSpeed = m.tangentSpeed
                    mats[i].userMaterialId = m.userMaterialId
                    mats[i].customColor = m.customColor
                }
                chainDefPtr.materials = mats
                chainDefPtr.materialCount = def.materials.size
            }

            b2CreateChain(id, chainDefPtr.ptr)
        }
        return Chain(chainId)
    }

    actual var name: String?
        get() {
            val str = b2Body_GetName(id)?.toKString()
            return if (str.isNullOrEmpty()) null else str
        }
        set(value) {
            b2Body_SetName(id, value)
        }

    actual var userData: Long
        get() {
            val ptr = b2Body_GetUserData(id) ?: return 0L
            return ptr.rawValue.toLong()
        }
        set(value) {
            b2Body_SetUserData(id, value.toCPointer<COpaque>())
        }

    actual val world: World
        get() = World.fromId(b2Body_GetWorld(id))
}
