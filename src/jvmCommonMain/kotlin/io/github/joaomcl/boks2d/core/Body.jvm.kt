package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.collision.AABB
import io.github.joaomcl.boks2d.collision.ContactData
import io.github.joaomcl.boks2d.flattenPoints
import io.github.joaomcl.boks2d.joints.Joint
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.parseContactData
import io.github.joaomcl.boks2d.shapes.*

actual class Body internal constructor(internal val handle: Long) {

    actual var type: BodyType
        get() = BodyType.entries[nativeGetType(handle)]
        set(value) {
            nativeSetType(handle, value.ordinal)
        }

    actual val isValid: Boolean
        get() = nativeIsValid(handle)

    actual val position: Vec2
        get() {
            val result = FloatArray(2)
            nativeGetPosition(handle, result)
            return Vec2(result[0], result[1])
        }

    actual val rotation: Rot
        get() {
            val result = FloatArray(2)
            nativeGetRotation(handle, result)
            return Rot(result[0], result[1])
        }

    actual var transform: Transform
        get() = Transform(position, rotation)
        set(value) {
            nativeSetTransform(handle, value.position.x, value.position.y, value.rotation.cos, value.rotation.sin)
        }

    actual val angle: Float
        get() = nativeGetAngle(handle)

    actual var linearVelocity: Vec2
        get() {
            val result = FloatArray(2)
            nativeGetLinearVelocity(handle, result)
            return Vec2(result[0], result[1])
        }
        set(value) {
            nativeSetLinearVelocity(handle, value.x, value.y)
        }

    actual var angularVelocity: Float
        get() = nativeGetAngularVelocity(handle)
        set(value) {
            nativeSetAngularVelocity(handle, value)
        }

    actual fun applyForce(force: Vec2, point: Vec2, wake: Boolean) {
        nativeApplyForce(handle, force.x, force.y, point.x, point.y, wake)
    }

    actual fun applyForceToCenter(force: Vec2, wake: Boolean) {
        nativeApplyForceToCenter(handle, force.x, force.y, wake)
    }

    actual fun applyLinearImpulse(impulse: Vec2, point: Vec2, wake: Boolean) {
        nativeApplyLinearImpulse(handle, impulse.x, impulse.y, point.x, point.y, wake)
    }

    actual fun applyLinearImpulseToCenter(impulse: Vec2, wake: Boolean) {
        nativeApplyLinearImpulseToCenter(handle, impulse.x, impulse.y, wake)
    }

    actual fun applyTorque(torque: Float, wake: Boolean) {
        nativeApplyTorque(handle, torque, wake)
    }

    actual fun applyAngularImpulse(impulse: Float, wake: Boolean) {
        nativeApplyAngularImpulse(handle, impulse, wake)
    }

    actual val mass: Float
        get() = nativeGetMass(handle)

    actual val inertia: Float
        get() = nativeGetInertia(handle)

    actual val worldCenter: Vec2
        get() {
            val result = FloatArray(2)
            nativeGetWorldCenter(handle, result)
            return Vec2(result[0], result[1])
        }

    actual val localCenterOfMass: Vec2
        get() {
            val result = FloatArray(2)
            nativeGetLocalCenterOfMass(handle, result)
            return Vec2(result[0], result[1])
        }

    actual var isAwake: Boolean
        get() = nativeIsAwake(handle)
        set(value) {
            nativeSetAwake(handle, value)
        }

    actual var isEnabled: Boolean
        get() = nativeIsEnabled(handle)
        set(value) {
            nativeSetEnabled(handle, value)
        }

    actual var gravityScale: Float
        get() = nativeGetGravityScale(handle)
        set(value) {
            nativeSetGravityScale(handle, value)
        }

    actual var linearDamping: Float
        get() = nativeGetLinearDamping(handle)
        set(value) {
            nativeSetLinearDamping(handle, value)
        }

    actual var angularDamping: Float
        get() = nativeGetAngularDamping(handle)
        set(value) {
            nativeSetAngularDamping(handle, value)
        }

    actual var isSleepEnabled: Boolean
        get() = nativeIsSleepEnabled(handle)
        set(value) {
            nativeEnableSleep(handle, value)
        }

    actual var sleepThreshold: Float
        get() = nativeGetSleepThreshold(handle)
        set(value) {
            nativeSetSleepThreshold(handle, value)
        }

    actual var isFixedRotation: Boolean
        get() = nativeIsFixedRotation(handle)
        set(value) {
            nativeSetFixedRotation(handle, value)
        }

    actual var isBullet: Boolean
        get() = nativeIsBullet(handle)
        set(value) {
            nativeSetBullet(handle, value)
        }

    actual fun getLocalPoint(worldPoint: Vec2): Vec2 {
        val result = FloatArray(2)
        nativeGetLocalPoint(handle, worldPoint.x, worldPoint.y, result)
        return Vec2(result[0], result[1])
    }

    actual fun getWorldPoint(localPoint: Vec2): Vec2 {
        val result = FloatArray(2)
        nativeGetWorldPoint(handle, localPoint.x, localPoint.y, result)
        return Vec2(result[0], result[1])
    }

    actual fun getLocalVector(worldVector: Vec2): Vec2 {
        val result = FloatArray(2)
        nativeGetLocalVector(handle, worldVector.x, worldVector.y, result)
        return Vec2(result[0], result[1])
    }

    actual fun getWorldVector(localVector: Vec2): Vec2 {
        val result = FloatArray(2)
        nativeGetWorldVector(handle, localVector.x, localVector.y, result)
        return Vec2(result[0], result[1])
    }

    actual fun enableContactEvents(enabled: Boolean) {
        nativeEnableContactEvents(handle, enabled)
    }

    actual fun enableHitEvents(enabled: Boolean) {
        nativeEnableHitEvents(handle, enabled)
    }

    actual fun setTargetTransform(target: Transform, timeStep: Float) {
        nativeSetTargetTransform(
            handle,
            target.position.x, target.position.y,
            target.rotation.cos, target.rotation.sin,
            timeStep
        )
    }

    actual fun getLocalPointVelocity(localPoint: Vec2): Vec2 {
        val result = FloatArray(2)
        nativeGetLocalPointVelocity(handle, localPoint.x, localPoint.y, result)
        return Vec2(result[0], result[1])
    }

    actual fun getWorldPointVelocity(worldPoint: Vec2): Vec2 {
        val result = FloatArray(2)
        nativeGetWorldPointVelocity(handle, worldPoint.x, worldPoint.y, result)
        return Vec2(result[0], result[1])
    }

    actual fun setMassData(massData: MassData) {
        nativeSetMassData(handle, massData.mass, massData.center.x, massData.center.y, massData.rotationalInertia)
    }

    actual fun getMassData(): MassData {
        val result = FloatArray(4) // [mass, centerX, centerY, rotationalInertia]
        nativeGetMassData(handle, result)
        return MassData(
            mass = result[0],
            center = Vec2(result[1], result[2]),
            rotationalInertia = result[3]
        )
    }

    actual fun applyMassFromShapes() {
        nativeApplyMassFromShapes(handle)
    }

    actual val shapeCount: Int
        get() = nativeGetShapeCount(handle)

    actual fun getShapes(): List<Shape> {
        val count = shapeCount
        if (count == 0) return emptyList()
        val handles = LongArray(count)
        nativeGetShapes(handle, handles)
        return handles.map { Shape(it) }
    }

    actual val jointCount: Int
        get() = nativeGetJointCount(handle)

    actual fun getJoints(): List<Joint> {
        val count = jointCount
        if (count == 0) return emptyList()
        val handles = LongArray(count)
        nativeGetJoints(handle, handles)
        return handles.map { Joint(it) }
    }

    actual val contactCount: Int
        get() = nativeGetContactCapacity(handle)

    actual fun getContactData(): List<ContactData> {
        val capacity = contactCount
        if (capacity == 0) return emptyList()
        val shapeHandles = LongArray(capacity * 2)
        val floatData = FloatArray(capacity * 9)
        val actualCount = nativeGetContactData(handle, capacity, shapeHandles, floatData)
        if (actualCount == 0) return emptyList()
        return parseContactData(actualCount, shapeHandles, floatData)
    }

    actual fun createCircleShape(def: ShapeDef, circle: Circle): Shape {
        val shapeHandle = nativeCreateCircleShape(
            handle,
            circle.center.x, circle.center.y,
            circle.radius,
            def.density,
            def.friction,
            def.restitution,
            def.rollingResistance,
            def.tangentSpeed,
            def.isSensor,
            def.filter.categoryBits.toLong(),
            def.filter.maskBits.toLong(),
            def.filter.groupIndex,
            def.enableSensorEvents,
            def.enableContactEvents,
            def.enableHitEvents,
            def.enablePreSolveEvents,
            def.invokeContactCreation,
            def.updateBodyMass
        )
        return Shape(shapeHandle)
    }

    actual fun createCapsuleShape(def: ShapeDef, capsule: Capsule): Shape {
        val shapeHandle = nativeCreateCapsuleShape(
            handle,
            capsule.center1.x, capsule.center1.y,
            capsule.center2.x, capsule.center2.y,
            capsule.radius,
            def.density,
            def.friction,
            def.restitution,
            def.rollingResistance,
            def.tangentSpeed,
            def.isSensor,
            def.filter.categoryBits.toLong(),
            def.filter.maskBits.toLong(),
            def.filter.groupIndex,
            def.enableSensorEvents,
            def.enableContactEvents,
            def.enableHitEvents,
            def.enablePreSolveEvents,
            def.invokeContactCreation,
            def.updateBodyMass
        )
        return Shape(shapeHandle)
    }

    actual fun createPolygonShape(def: ShapeDef, polygon: Polygon): Shape {
        val vertices = flattenPoints(polygon.vertices)

        val shapeHandle = nativeCreatePolygonShape(
            handle,
            vertices,
            polygon.vertices.size,
            polygon.radius,
            def.density,
            def.friction,
            def.restitution,
            def.rollingResistance,
            def.tangentSpeed,
            def.isSensor,
            def.filter.categoryBits.toLong(),
            def.filter.maskBits.toLong(),
            def.filter.groupIndex,
            def.enableSensorEvents,
            def.enableContactEvents,
            def.enableHitEvents,
            def.enablePreSolveEvents,
            def.invokeContactCreation,
            def.updateBodyMass
        )
        return Shape(shapeHandle)
    }

    actual fun createSegmentShape(def: ShapeDef, segment: Segment): Shape {
        val shapeHandle = nativeCreateSegmentShape(
            handle,
            segment.point1.x, segment.point1.y,
            segment.point2.x, segment.point2.y,
            def.density,
            def.friction,
            def.restitution,
            def.rollingResistance,
            def.tangentSpeed,
            def.isSensor,
            def.filter.categoryBits.toLong(),
            def.filter.maskBits.toLong(),
            def.filter.groupIndex,
            def.enableSensorEvents,
            def.enableContactEvents,
            def.enableHitEvents,
            def.enablePreSolveEvents,
            def.invokeContactCreation,
            def.updateBodyMass
        )
        return Shape(shapeHandle)
    }

    actual val aabb: AABB
        get() {
            val result = FloatArray(4) // [lbX, lbY, ubX, ubY]
            nativeGetAABB(handle, result)
            return AABB(
                lowerBound = Vec2(result[0], result[1]),
                upperBound = Vec2(result[2], result[3])
            )
        }

    actual var name: String?
        get() = nativeGetName(handle)
        set(value) {
            nativeSetName(handle, value)
        }

    actual var userData: Long
        get() = nativeGetUserData(handle)
        set(value) {
            nativeSetUserData(handle, value)
        }

    actual val world: World
        get() = World.fromHandle(nativeGetWorld(handle))

    actual fun createChain(def: ChainDef): Chain {
        val points = flattenPoints(def.points)

        val materials: FloatArray? = def.materials?.let { mats ->
            // Each material: friction, restitution, rollingResistance, tangentSpeed, userMaterialId, customColor = 6 floats
            val arr = FloatArray(mats.size * 6)
            mats.forEachIndexed { i, m ->
                arr[i * 6] = m.friction
                arr[i * 6 + 1] = m.restitution
                arr[i * 6 + 2] = m.rollingResistance
                arr[i * 6 + 3] = m.tangentSpeed
                arr[i * 6 + 4] = Float.fromBits(m.userMaterialId)
                arr[i * 6 + 5] = Float.fromBits(m.customColor.toInt())
            }
            arr
        }

        val chainHandle = nativeCreateChain(
            handle,
            points, def.points.size,
            def.isLoop,
            materials, def.materials?.size ?: 0,
            def.filter.categoryBits.toLong(),
            def.filter.maskBits.toLong(),
            def.filter.groupIndex,
            def.enableSensorEvents
        )
        return Chain(chainHandle)
    }

    companion object {
        @JvmStatic
        private external fun nativeGetType(handle: Long): Int

        @JvmStatic
        private external fun nativeSetType(handle: Long, type: Int)

        @JvmStatic
        private external fun nativeIsValid(handle: Long): Boolean

        @JvmStatic
        private external fun nativeGetPosition(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeGetRotation(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeGetAngle(handle: Long): Float

        @JvmStatic
        private external fun nativeGetLinearVelocity(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeGetAngularVelocity(handle: Long): Float

        @JvmStatic
        private external fun nativeSetLinearVelocity(handle: Long, x: Float, y: Float)

        @JvmStatic
        private external fun nativeSetAngularVelocity(handle: Long, velocity: Float)

        @JvmStatic
        private external fun nativeSetTransform(
            handle: Long,
            posX: Float, posY: Float,
            rotCos: Float, rotSin: Float
        )

        @JvmStatic
        private external fun nativeApplyForce(
            handle: Long,
            forceX: Float, forceY: Float,
            pointX: Float, pointY: Float,
            wake: Boolean
        )

        @JvmStatic
        private external fun nativeApplyForceToCenter(
            handle: Long,
            forceX: Float, forceY: Float,
            wake: Boolean
        )

        @JvmStatic
        private external fun nativeApplyTorque(handle: Long, torque: Float, wake: Boolean)

        @JvmStatic
        private external fun nativeApplyLinearImpulse(
            handle: Long,
            impulseX: Float, impulseY: Float,
            pointX: Float, pointY: Float,
            wake: Boolean
        )

        @JvmStatic
        private external fun nativeApplyLinearImpulseToCenter(
            handle: Long,
            impulseX: Float, impulseY: Float,
            wake: Boolean
        )

        @JvmStatic
        private external fun nativeApplyAngularImpulse(
            handle: Long,
            impulse: Float,
            wake: Boolean
        )

        @JvmStatic
        private external fun nativeGetMass(handle: Long): Float

        @JvmStatic
        private external fun nativeGetInertia(handle: Long): Float

        @JvmStatic
        private external fun nativeGetWorldCenter(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeGetLocalCenterOfMass(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeIsAwake(handle: Long): Boolean

        @JvmStatic
        private external fun nativeSetAwake(handle: Long, awake: Boolean)

        @JvmStatic
        private external fun nativeIsEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeSetEnabled(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeGetGravityScale(handle: Long): Float

        @JvmStatic
        private external fun nativeSetGravityScale(handle: Long, scale: Float)

        @JvmStatic
        private external fun nativeGetLinearDamping(handle: Long): Float

        @JvmStatic
        private external fun nativeSetLinearDamping(handle: Long, damping: Float)

        @JvmStatic
        private external fun nativeGetAngularDamping(handle: Long): Float

        @JvmStatic
        private external fun nativeSetAngularDamping(handle: Long, damping: Float)

        @JvmStatic
        private external fun nativeIsSleepEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeEnableSleep(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeGetSleepThreshold(handle: Long): Float

        @JvmStatic
        private external fun nativeSetSleepThreshold(handle: Long, threshold: Float)

        @JvmStatic
        private external fun nativeIsFixedRotation(handle: Long): Boolean

        @JvmStatic
        private external fun nativeSetFixedRotation(handle: Long, fixed: Boolean)

        @JvmStatic
        private external fun nativeIsBullet(handle: Long): Boolean

        @JvmStatic
        private external fun nativeSetBullet(handle: Long, bullet: Boolean)

        @JvmStatic
        private external fun nativeGetLocalPoint(handle: Long, x: Float, y: Float, result: FloatArray)

        @JvmStatic
        private external fun nativeGetWorldPoint(handle: Long, x: Float, y: Float, result: FloatArray)

        @JvmStatic
        private external fun nativeGetLocalVector(handle: Long, x: Float, y: Float, result: FloatArray)

        @JvmStatic
        private external fun nativeGetWorldVector(handle: Long, x: Float, y: Float, result: FloatArray)

        @JvmStatic
        private external fun nativeEnableContactEvents(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeEnableHitEvents(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeSetTargetTransform(
            handle: Long,
            posX: Float, posY: Float,
            rotCos: Float, rotSin: Float,
            timeStep: Float
        )

        @JvmStatic
        private external fun nativeGetLocalPointVelocity(handle: Long, x: Float, y: Float, result: FloatArray)

        @JvmStatic
        private external fun nativeGetWorldPointVelocity(handle: Long, x: Float, y: Float, result: FloatArray)

        @JvmStatic
        private external fun nativeSetMassData(
            handle: Long,
            mass: Float,
            centerX: Float, centerY: Float,
            rotationalInertia: Float
        )

        @JvmStatic
        private external fun nativeGetMassData(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeApplyMassFromShapes(handle: Long)

        @JvmStatic
        private external fun nativeGetShapeCount(handle: Long): Int

        @JvmStatic
        private external fun nativeGetShapes(handle: Long, result: LongArray)

        @JvmStatic
        private external fun nativeGetJointCount(handle: Long): Int

        @JvmStatic
        private external fun nativeGetJoints(handle: Long, result: LongArray)

        @JvmStatic
        private external fun nativeGetContactCapacity(handle: Long): Int

        @JvmStatic
        private external fun nativeGetContactData(
            handle: Long,
            capacity: Int,
            shapeHandles: LongArray,
            floatData: FloatArray
        ): Int

        @JvmStatic
        private external fun nativeCreateCircleShape(
            bodyHandle: Long,
            centerX: Float, centerY: Float,
            radius: Float,
            density: Float,
            friction: Float,
            restitution: Float,
            rollingResistance: Float,
            tangentSpeed: Float,
            isSensor: Boolean,
            categoryBits: Long,
            maskBits: Long,
            groupIndex: Int,
            enableSensorEvents: Boolean,
            enableContactEvents: Boolean,
            enableHitEvents: Boolean,
            enablePreSolveEvents: Boolean,
            invokeContactCreation: Boolean,
            updateBodyMass: Boolean
        ): Long

        @JvmStatic
        private external fun nativeCreatePolygonShape(
            bodyHandle: Long,
            vertices: FloatArray,
            vertexCount: Int,
            radius: Float,
            density: Float,
            friction: Float,
            restitution: Float,
            rollingResistance: Float,
            tangentSpeed: Float,
            isSensor: Boolean,
            categoryBits: Long,
            maskBits: Long,
            groupIndex: Int,
            enableSensorEvents: Boolean,
            enableContactEvents: Boolean,
            enableHitEvents: Boolean,
            enablePreSolveEvents: Boolean,
            invokeContactCreation: Boolean,
            updateBodyMass: Boolean
        ): Long

        @JvmStatic
        private external fun nativeCreateCapsuleShape(
            bodyHandle: Long,
            center1X: Float, center1Y: Float,
            center2X: Float, center2Y: Float,
            radius: Float,
            density: Float,
            friction: Float,
            restitution: Float,
            rollingResistance: Float,
            tangentSpeed: Float,
            isSensor: Boolean,
            categoryBits: Long,
            maskBits: Long,
            groupIndex: Int,
            enableSensorEvents: Boolean,
            enableContactEvents: Boolean,
            enableHitEvents: Boolean,
            enablePreSolveEvents: Boolean,
            invokeContactCreation: Boolean,
            updateBodyMass: Boolean
        ): Long

        @JvmStatic
        private external fun nativeCreateSegmentShape(
            bodyHandle: Long,
            point1X: Float, point1Y: Float,
            point2X: Float, point2Y: Float,
            density: Float,
            friction: Float,
            restitution: Float,
            rollingResistance: Float,
            tangentSpeed: Float,
            isSensor: Boolean,
            categoryBits: Long,
            maskBits: Long,
            groupIndex: Int,
            enableSensorEvents: Boolean,
            enableContactEvents: Boolean,
            enableHitEvents: Boolean,
            enablePreSolveEvents: Boolean,
            invokeContactCreation: Boolean,
            updateBodyMass: Boolean
        ): Long

        @JvmStatic
        private external fun nativeGetAABB(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeGetName(handle: Long): String?

        @JvmStatic
        private external fun nativeSetName(handle: Long, name: String?)

        @JvmStatic
        private external fun nativeGetUserData(handle: Long): Long

        @JvmStatic
        private external fun nativeSetUserData(handle: Long, userData: Long)

        @JvmStatic
        private external fun nativeGetWorld(handle: Long): Int

        @JvmStatic
        private external fun nativeCreateChain(
            bodyHandle: Long,
            points: FloatArray, pointCount: Int,
            isLoop: Boolean,
            materials: FloatArray?, materialCount: Int,
            categoryBits: Long, maskBits: Long, groupIndex: Int,
            enableSensorEvents: Boolean
        ): Long
    }
}
