package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.collision.AABB
import io.github.joaomcl.boks2d.collision.CastOutput
import io.github.joaomcl.boks2d.collision.ContactData
import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.core.MassData
import io.github.joaomcl.boks2d.core.World
import io.github.joaomcl.boks2d.flattenPoints
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.parseContactData

actual class Shape internal constructor(internal val handle: Long) {

    actual val isValid: Boolean
        get() = nativeIsValid(handle)

    actual val type: ShapeType
        get() {
            val ordinal = nativeGetType(handle)
            return when (ordinal) {
                0 -> ShapeType.Circle
                1 -> ShapeType.Capsule
                2 -> ShapeType.Segment
                3 -> ShapeType.Polygon
                else -> throw IllegalStateException("Unknown shape type: $ordinal")
            }
        }

    actual val body: Body
        get() = Body(nativeGetBody(handle))

    actual val isSensor: Boolean
        get() = nativeIsSensor(handle)

    actual var density: Float
        get() = nativeGetDensity(handle)
        set(value) {
            setDensity(value)
        }

    actual fun setDensity(density: Float, updateBodyMass: Boolean) {
        nativeSetDensity(handle, density, updateBodyMass)
    }

    actual var friction: Float
        get() = nativeGetFriction(handle)
        set(value) {
            nativeSetFriction(handle, value)
        }

    actual var restitution: Float
        get() = nativeGetRestitution(handle)
        set(value) {
            nativeSetRestitution(handle, value)
        }

    actual var filter: Filter
        get() {
            val result = LongArray(3) // [categoryBits, maskBits, groupIndex]
            nativeGetFilter(handle, result)
            return Filter(
                categoryBits = result[0].toULong(),
                maskBits = result[1].toULong(),
                groupIndex = result[2].toInt()
            )
        }
        set(value) {
            nativeSetFilter(
                handle,
                value.categoryBits.toLong(),
                value.maskBits.toLong(),
                value.groupIndex
            )
        }

    actual fun testPoint(point: Vec2): Boolean {
        return nativeTestPoint(handle, point.x, point.y)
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

    actual fun destroy(updateBodyMass: Boolean) {
        nativeDestroyShape(handle, updateBodyMass)
    }

    actual fun enableSensorEvents(enabled: Boolean) {
        nativeEnableSensorEvents(handle, enabled)
    }

    actual val areSensorEventsEnabled: Boolean
        get() = nativeAreSensorEventsEnabled(handle)

    actual fun enableContactEvents(enabled: Boolean) {
        nativeEnableContactEvents(handle, enabled)
    }

    actual val areContactEventsEnabled: Boolean
        get() = nativeAreContactEventsEnabled(handle)

    actual fun enableHitEvents(enabled: Boolean) {
        nativeEnableHitEvents(handle, enabled)
    }

    actual val areHitEventsEnabled: Boolean
        get() = nativeAreHitEventsEnabled(handle)

    actual fun enablePreSolveEvents(enabled: Boolean) {
        nativeEnablePreSolveEvents(handle, enabled)
    }

    actual val arePreSolveEventsEnabled: Boolean
        get() = nativeArePreSolveEventsEnabled(handle)

    actual fun getCircle(): Circle {
        val result = FloatArray(3) // [centerX, centerY, radius]
        nativeGetCircle(handle, result)
        return Circle(
            center = Vec2(result[0], result[1]),
            radius = result[2]
        )
    }

    actual fun getCapsule(): Capsule {
        val result = FloatArray(5) // [center1X, center1Y, center2X, center2Y, radius]
        nativeGetCapsule(handle, result)
        return Capsule(
            center1 = Vec2(result[0], result[1]),
            center2 = Vec2(result[2], result[3]),
            radius = result[4]
        )
    }

    actual fun getPolygon(): Polygon {
        val resultPoints = FloatArray(16) // [v0x, v0y, v1x, v1y, ...]
        val resultInfo = FloatArray(2) // [radius, count]
        nativeGetPolygon(handle, resultPoints, resultInfo)
        val count = resultInfo[1].toInt()
        val radius = resultInfo[0]
        val vertices = (0 until count).map { i ->
            Vec2(resultPoints[i * 2], resultPoints[i * 2 + 1])
        }
        return Polygon(vertices, radius)
    }

    actual fun getSegment(): Segment {
        val result = FloatArray(4) // [point1X, point1Y, point2X, point2Y]
        nativeGetSegment(handle, result)
        return Segment(
            point1 = Vec2(result[0], result[1]),
            point2 = Vec2(result[2], result[3])
        )
    }

    actual fun setCircle(circle: Circle) {
        nativeSetCircle(handle, circle.center.x, circle.center.y, circle.radius)
    }

    actual fun setCapsule(capsule: Capsule) {
        nativeSetCapsule(
            handle,
            capsule.center1.x, capsule.center1.y,
            capsule.center2.x, capsule.center2.y,
            capsule.radius
        )
    }

    actual fun setPolygon(polygon: Polygon) {
        val vertices = flattenPoints(polygon.vertices)
        nativeSetPolygon(handle, vertices, polygon.vertices.size, polygon.radius)
    }

    actual fun setSegment(segment: Segment) {
        nativeSetSegment(
            handle,
            segment.point1.x, segment.point1.y,
            segment.point2.x, segment.point2.y
        )
    }

    actual fun rayCast(origin: Vec2, translation: Vec2): CastOutput {
        val floatResult = FloatArray(5) // [normalX, normalY, pointX, pointY, fraction]
        val intResult = IntArray(2) // [iterations, hit]
        nativeRayCast(
            handle,
            origin.x, origin.y,
            translation.x, translation.y,
            floatResult, intResult
        )
        return CastOutput(
            normal = Vec2(floatResult[0], floatResult[1]),
            point = Vec2(floatResult[2], floatResult[3]),
            fraction = floatResult[4],
            iterations = intResult[0],
            hit = intResult[1] != 0
        )
    }

    actual fun getClosestPoint(target: Vec2): Vec2 {
        val result = FloatArray(2)
        nativeGetClosestPoint(handle, target.x, target.y, result)
        return Vec2(result[0], result[1])
    }

    actual val contactCount: Int
        get() = nativeGetContactCapacity(handle)

    actual fun getContactData(): List<ContactData> {
        val capacity = contactCount
        if (capacity == 0) return emptyList()
        val shapeHandles = LongArray(capacity * 2)
        val floatData = FloatArray(capacity * 9)
        val actualCount = nativeGetShapeContactData(handle, capacity, shapeHandles, floatData)
        if (actualCount == 0) return emptyList()
        return parseContactData(actualCount, shapeHandles, floatData)
    }

    actual val sensorCount: Int
        get() = nativeGetSensorCapacity(handle)

    actual fun getSensorOverlaps(): List<Shape> {
        val capacity = sensorCount
        if (capacity == 0) return emptyList()
        val result = LongArray(capacity)
        val actualCount = nativeGetSensorOverlaps(handle, capacity, result)
        if (actualCount == 0) return emptyList()
        return (0 until actualCount).map { Shape(result[it]) }
    }

    actual val world: World
        get() = World.fromHandle(nativeGetWorld(handle))

    actual var userData: Long
        get() = nativeGetUserData(handle)
        set(value) {
            nativeSetUserData(handle, value)
        }

    actual var material: Int
        get() = nativeGetMaterial(handle)
        set(value) {
            nativeSetMaterial(handle, value)
        }

    actual var surfaceMaterial: SurfaceMaterial
        get() {
            val result = FloatArray(6) // [friction, restitution, rollingResistance, tangentSpeed, userMaterialId, customColor]
            nativeGetSurfaceMaterial(handle, result)
            return SurfaceMaterial(
                friction = result[0],
                restitution = result[1],
                rollingResistance = result[2],
                tangentSpeed = result[3],
                userMaterialId = result[4].toInt(),
                customColor = result[5].toRawBits().toUInt()
            )
        }
        set(value) {
            nativeSetSurfaceMaterial(
                handle,
                value.friction,
                value.restitution,
                value.rollingResistance,
                value.tangentSpeed,
                value.userMaterialId,
                Float.fromBits(value.customColor.toInt())
            )
        }

    actual fun getChainSegment(): ChainSegment {
        val result = FloatArray(9) // [ghost1X, ghost1Y, p1X, p1Y, p2X, p2Y, ghost2X, ghost2Y, chainId]
        nativeGetChainSegment(handle, result)
        return ChainSegment(
            ghost1 = Vec2(result[0], result[1]),
            segment = Segment(point1 = Vec2(result[2], result[3]), point2 = Vec2(result[4], result[5])),
            ghost2 = Vec2(result[6], result[7]),
            chainId = result[8].toInt()
        )
    }

    actual fun getParentChain(): Chain? {
        val chainHandle = nativeGetParentChain(handle)
        return if (chainHandle == 0L) null else Chain(chainHandle)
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

    companion object {
        @JvmStatic
        private external fun nativeIsValid(handle: Long): Boolean

        @JvmStatic
        private external fun nativeGetType(handle: Long): Int

        @JvmStatic
        private external fun nativeGetBody(handle: Long): Long

        @JvmStatic
        private external fun nativeIsSensor(handle: Long): Boolean

        @JvmStatic
        private external fun nativeGetDensity(handle: Long): Float

        @JvmStatic
        private external fun nativeSetDensity(handle: Long, density: Float, updateBodyMass: Boolean)

        @JvmStatic
        private external fun nativeGetFriction(handle: Long): Float

        @JvmStatic
        private external fun nativeSetFriction(handle: Long, friction: Float)

        @JvmStatic
        private external fun nativeGetRestitution(handle: Long): Float

        @JvmStatic
        private external fun nativeSetRestitution(handle: Long, restitution: Float)

        @JvmStatic
        private external fun nativeTestPoint(handle: Long, x: Float, y: Float): Boolean

        @JvmStatic
        private external fun nativeGetFilter(handle: Long, result: LongArray)

        @JvmStatic
        private external fun nativeSetFilter(handle: Long, categoryBits: Long, maskBits: Long, groupIndex: Int)

        @JvmStatic
        private external fun nativeGetAABB(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeDestroyShape(handle: Long, updateBodyMass: Boolean)

        @JvmStatic
        private external fun nativeEnableSensorEvents(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeAreSensorEventsEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeEnableContactEvents(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeAreContactEventsEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeEnableHitEvents(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeAreHitEventsEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeEnablePreSolveEvents(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeArePreSolveEventsEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeGetCircle(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeGetCapsule(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeGetPolygon(handle: Long, vertexData: FloatArray, info: FloatArray)

        @JvmStatic
        private external fun nativeGetSegment(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeSetCircle(handle: Long, centerX: Float, centerY: Float, radius: Float)

        @JvmStatic
        private external fun nativeSetCapsule(
            handle: Long,
            center1X: Float, center1Y: Float,
            center2X: Float, center2Y: Float,
            radius: Float
        )

        @JvmStatic
        private external fun nativeSetPolygon(
            handle: Long,
            vertices: FloatArray,
            count: Int,
            radius: Float
        )

        @JvmStatic
        private external fun nativeSetSegment(
            handle: Long,
            point1X: Float, point1Y: Float,
            point2X: Float, point2Y: Float
        )

        @JvmStatic
        private external fun nativeRayCast(
            handle: Long,
            originX: Float, originY: Float,
            translationX: Float, translationY: Float,
            floatResult: FloatArray,
            intResult: IntArray
        )

        @JvmStatic
        private external fun nativeGetClosestPoint(
            handle: Long,
            targetX: Float, targetY: Float,
            result: FloatArray
        )

        @JvmStatic
        private external fun nativeGetContactCapacity(handle: Long): Int

        @JvmStatic
        private external fun nativeGetShapeContactData(
            handle: Long,
            capacity: Int,
            shapeHandles: LongArray,
            floatData: FloatArray
        ): Int

        @JvmStatic
        private external fun nativeGetSensorCapacity(handle: Long): Int

        @JvmStatic
        private external fun nativeGetSensorOverlaps(
            handle: Long,
            capacity: Int,
            result: LongArray
        ): Int

        @JvmStatic
        private external fun nativeGetWorld(handle: Long): Int

        @JvmStatic
        private external fun nativeGetUserData(handle: Long): Long

        @JvmStatic
        private external fun nativeSetUserData(handle: Long, userData: Long)

        @JvmStatic
        private external fun nativeGetMaterial(handle: Long): Int

        @JvmStatic
        private external fun nativeSetMaterial(handle: Long, material: Int)

        @JvmStatic
        private external fun nativeGetSurfaceMaterial(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeSetSurfaceMaterial(
            handle: Long,
            friction: Float, restitution: Float,
            rollingResistance: Float, tangentSpeed: Float,
            userMaterialId: Int, customColor: Float
        )

        @JvmStatic
        private external fun nativeGetChainSegment(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeGetParentChain(handle: Long): Long

        @JvmStatic
        private external fun nativeGetMassData(handle: Long, result: FloatArray)
    }
}
