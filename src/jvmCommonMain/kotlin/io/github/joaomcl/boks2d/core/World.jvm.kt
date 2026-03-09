package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.NativeLoader
import io.github.joaomcl.boks2d.collision.*
import io.github.joaomcl.boks2d.flattenPoints
import io.github.joaomcl.boks2d.joints.*
import io.github.joaomcl.boks2d.math.Plane
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.Capsule
import io.github.joaomcl.boks2d.shapes.Shape

actual class World actual constructor(def: WorldDef) {

    init {
        NativeLoader.ensureLoaded()
    }

    // When _presetHandle is set via companion, we use it instead of creating a new world.
    internal val handle: Int = _presetHandle.let { preset ->
        if (preset != null) {
            _presetHandle = null
            preset
        } else {
            nativeCreate(
                def.gravity.x, def.gravity.y,
                def.restitutionThreshold,
                def.hitEventThreshold,
                def.contactHertz,
                def.contactDampingRatio,
                def.maxContactPushSpeed,
                def.maximumLinearSpeed,
                def.enableSleep,
                def.enableContinuous
            )
        }
    }

    actual fun step(timeStep: Float, subStepCount: Int) {
        nativeStep(handle, timeStep, subStepCount)
    }

    actual fun createBody(def: BodyDef): Body {
        val bodyHandle = nativeCreateBody(
            handle,
            def.type.ordinal,
            def.position.x, def.position.y,
            def.rotation.cos, def.rotation.sin,
            def.linearVelocity.x, def.linearVelocity.y,
            def.angularVelocity,
            def.linearDamping,
            def.angularDamping,
            def.gravityScale,
            def.sleepThreshold,
            def.allowSleep,
            def.isAwake,
            def.fixedRotation,
            def.isBullet,
            def.isEnabled,
            def.allowFastRotation
        )
        return Body(bodyHandle)
    }

    actual fun destroyBody(body: Body) {
        nativeDestroyBody(body.handle)
    }

    actual var gravity: Vec2
        get() {
            val result = FloatArray(2)
            nativeGetGravity(handle, result)
            return Vec2(result[0], result[1])
        }
        set(value) {
            nativeSetGravity(handle, value.x, value.y)
        }

    actual fun destroy() {
        nativeDestroy(handle)
    }

    actual fun createRevoluteJoint(def: RevoluteJointDef): Joint {
        val jointHandle = nativeCreateRevoluteJoint(
            handle,
            def.bodyA.handle, def.bodyB.handle,
            def.localAnchorA.x, def.localAnchorA.y,
            def.localAnchorB.x, def.localAnchorB.y,
            def.referenceAngle,
            def.enableSpring,
            def.hertz, def.dampingRatio,
            def.enableLimit,
            def.lowerAngle, def.upperAngle,
            def.enableMotor,
            def.maxMotorTorque, def.motorSpeed,
            def.targetAngle,
            def.collideConnected
        )
        return Joint(jointHandle)
    }

    actual fun createDistanceJoint(def: DistanceJointDef): Joint {
        val jointHandle = nativeCreateDistanceJoint(
            handle,
            def.bodyA.handle, def.bodyB.handle,
            def.localAnchorA.x, def.localAnchorA.y,
            def.localAnchorB.x, def.localAnchorB.y,
            def.length,
            def.enableSpring,
            def.hertz, def.dampingRatio,
            def.enableLimit,
            def.minLength, def.maxLength,
            def.enableMotor,
            def.maxMotorForce, def.motorSpeed,
            def.collideConnected
        )
        return Joint(jointHandle)
    }

    actual fun createWeldJoint(def: WeldJointDef): Joint {
        val jointHandle = nativeCreateWeldJoint(
            handle,
            def.bodyA.handle, def.bodyB.handle,
            def.localAnchorA.x, def.localAnchorA.y,
            def.localAnchorB.x, def.localAnchorB.y,
            def.referenceAngle,
            def.linearHertz, def.angularHertz,
            def.linearDampingRatio, def.angularDampingRatio,
            def.collideConnected
        )
        return Joint(jointHandle)
    }

    actual fun createMotorJoint(def: MotorJointDef): Joint {
        val jointHandle = nativeCreateMotorJoint(
            handle,
            def.bodyA.handle, def.bodyB.handle,
            def.linearOffset.x, def.linearOffset.y,
            def.angularOffset,
            def.maxForce, def.maxTorque,
            def.correctionFactor,
            def.collideConnected
        )
        return Joint(jointHandle)
    }

    actual fun createMouseJoint(def: MouseJointDef): Joint {
        val jointHandle = nativeCreateMouseJoint(
            handle,
            def.bodyA.handle, def.bodyB.handle,
            def.target.x, def.target.y,
            def.maxForce,
            def.hertz, def.dampingRatio,
            def.collideConnected
        )
        return Joint(jointHandle)
    }

    actual fun createPrismaticJoint(def: PrismaticJointDef): Joint {
        val jointHandle = nativeCreatePrismaticJoint(
            handle,
            def.bodyA.handle, def.bodyB.handle,
            def.localAnchorA.x, def.localAnchorA.y,
            def.localAnchorB.x, def.localAnchorB.y,
            def.localAxisA.x, def.localAxisA.y,
            def.referenceAngle,
            def.enableSpring,
            def.hertz, def.dampingRatio,
            def.enableLimit,
            def.lowerTranslation, def.upperTranslation,
            def.enableMotor,
            def.maxMotorForce, def.motorSpeed,
            def.targetTranslation,
            def.collideConnected
        )
        return Joint(jointHandle)
    }

    actual fun createWheelJoint(def: WheelJointDef): Joint {
        val jointHandle = nativeCreateWheelJoint(
            handle,
            def.bodyA.handle, def.bodyB.handle,
            def.localAnchorA.x, def.localAnchorA.y,
            def.localAnchorB.x, def.localAnchorB.y,
            def.localAxisA.x, def.localAxisA.y,
            def.enableSpring,
            def.hertz, def.dampingRatio,
            def.enableLimit,
            def.lowerTranslation, def.upperTranslation,
            def.enableMotor,
            def.maxMotorTorque, def.motorSpeed,
            def.collideConnected
        )
        return Joint(jointHandle)
    }

    actual fun destroyJoint(joint: Joint) {
        nativeDestroyJoint(joint.handle)
    }

    // World properties

    actual val isValid: Boolean
        get() = nativeIsValid(handle)

    actual var isSleepingEnabled: Boolean
        get() = nativeIsSleepingEnabled(handle)
        set(value) {
            nativeEnableSleeping(handle, value)
        }

    actual var isContinuousEnabled: Boolean
        get() = nativeIsContinuousEnabled(handle)
        set(value) {
            nativeEnableContinuous(handle, value)
        }

    actual var restitutionThreshold: Float
        get() = nativeGetRestitutionThreshold(handle)
        set(value) {
            nativeSetRestitutionThreshold(handle, value)
        }

    actual var hitEventThreshold: Float
        get() = nativeGetHitEventThreshold(handle)
        set(value) {
            nativeSetHitEventThreshold(handle, value)
        }

    actual var maximumLinearSpeed: Float
        get() = nativeGetMaximumLinearSpeed(handle)
        set(value) {
            nativeSetMaximumLinearSpeed(handle, value)
        }

    actual fun setContactTuning(hertz: Float, dampingRatio: Float, pushSpeed: Float) {
        nativeSetContactTuning(handle, hertz, dampingRatio, pushSpeed)
    }

    actual fun explode(explosionDef: ExplosionDef) {
        nativeExplode(
            handle,
            explosionDef.position.x, explosionDef.position.y,
            explosionDef.radius,
            explosionDef.falloff,
            explosionDef.impulsePerLength,
            explosionDef.maskBits.toLong()
        )
    }

    actual val awakeBodyCount: Int
        get() = nativeGetAwakeBodyCount(handle)

    actual fun getBodyEvents(): BodyEvents {
        val count = nativeGetBodyMoveEventCount(handle)
        if (count == 0) return BodyEvents(emptyList())
        // Each event: [posX, posY, rotCos, rotSin, fellAsleep(0/1)] = 5 floats
        val floatData = FloatArray(count * 5)
        val bodyHandles = LongArray(count)
        nativeGetBodyMoveEvents(handle, floatData, bodyHandles)
        val events = (0 until count).map { i ->
            val offset = i * 5
            BodyMoveEvent(
                transform = Transform(
                    Vec2(floatData[offset], floatData[offset + 1]),
                    Rot(floatData[offset + 2], floatData[offset + 3])
                ),
                body = Body(bodyHandles[i]),
                fellAsleep = floatData[offset + 4] != 0f
            )
        }
        return BodyEvents(events)
    }

    actual fun getCounters(): Counters {
        // [bodyCount, shapeCount, contactCount, jointCount, islandCount,
        //  stackUsed, staticTreeHeight, treeHeight, byteCount, taskCount]
        val result = IntArray(10)
        nativeGetCounters(handle, result)
        return Counters(
            bodyCount = result[0],
            shapeCount = result[1],
            contactCount = result[2],
            jointCount = result[3],
            islandCount = result[4],
            stackUsed = result[5],
            staticTreeHeight = result[6],
            treeHeight = result[7],
            byteCount = result[8],
            taskCount = result[9]
        )
    }

    actual fun createFilterJoint(def: FilterJointDef): Joint {
        val jointHandle = nativeCreateFilterJoint(handle, def.bodyA.handle, def.bodyB.handle)
        return Joint(jointHandle)
    }

    actual fun castRayClosest(origin: Vec2, translation: Vec2, filter: QueryFilter): RayResult {
        val floatResult = FloatArray(5) // pointX, pointY, normalX, normalY, fraction
        val longResult = LongArray(2)   // hit, shapeHandle
        nativeCastRayClosest(
            handle,
            origin.x, origin.y,
            translation.x, translation.y,
            filter.categoryBits.toLong(), filter.maskBits.toLong(),
            floatResult, longResult
        )
        val hit = longResult[0] != 0L
        return RayResult(
            hit = hit,
            shape = if (hit) Shape(longResult[1]) else null,
            point = Vec2(floatResult[0], floatResult[1]),
            normal = Vec2(floatResult[2], floatResult[3]),
            fraction = floatResult[4]
        )
    }

    actual fun getContactEvents(): ContactEvents {
        val counts = IntArray(3) // [beginCount, endCount, hitCount]
        nativeGetContactEventCounts(handle, counts)
        val beginCount = counts[0]
        val endCount = counts[1]
        val hitCount = counts[2]
        if (beginCount == 0 && endCount == 0 && hitCount == 0) return ContactEvents.Empty

        val beginShapes = LongArray(beginCount * 2)
        val endShapes = LongArray(endCount * 2)
        val hitShapes = LongArray(hitCount * 2)
        val hitFloats = FloatArray(hitCount * 5)
        nativeGetContactEventData(handle, beginShapes, endShapes, hitShapes, hitFloats)

        val beginEvents = (0 until beginCount).map { i ->
            ContactBeginTouchEvent(
                shapeA = Shape(beginShapes[i * 2]),
                shapeB = Shape(beginShapes[i * 2 + 1])
            )
        }
        val endEvents = (0 until endCount).map { i ->
            ContactEndTouchEvent(
                shapeA = Shape(endShapes[i * 2]),
                shapeB = Shape(endShapes[i * 2 + 1])
            )
        }
        val hitEvents = (0 until hitCount).map { i ->
            val offset = i * 5
            ContactHitEvent(
                shapeA = Shape(hitShapes[i * 2]),
                shapeB = Shape(hitShapes[i * 2 + 1]),
                point = Vec2(hitFloats[offset], hitFloats[offset + 1]),
                normal = Vec2(hitFloats[offset + 2], hitFloats[offset + 3]),
                approachSpeed = hitFloats[offset + 4]
            )
        }
        return ContactEvents(beginEvents, endEvents, hitEvents)
    }

    actual fun getSensorEvents(): SensorEvents {
        val counts = IntArray(2) // [beginCount, endCount]
        nativeGetSensorEventCounts(handle, counts)
        val beginCount = counts[0]
        val endCount = counts[1]
        if (beginCount == 0 && endCount == 0) return SensorEvents.Empty

        val beginShapes = LongArray(beginCount * 2)
        val endShapes = LongArray(endCount * 2)
        nativeGetSensorEventData(handle, beginShapes, endShapes)

        val beginEvents = (0 until beginCount).map { i ->
            SensorBeginTouchEvent(
                sensorShape = Shape(beginShapes[i * 2]),
                visitorShape = Shape(beginShapes[i * 2 + 1])
            )
        }
        val endEvents = (0 until endCount).map { i ->
            SensorEndTouchEvent(
                sensorShape = Shape(endShapes[i * 2]),
                visitorShape = Shape(endShapes[i * 2 + 1])
            )
        }
        return SensorEvents(beginEvents, endEvents)
    }

    actual var userData: Long
        get() = nativeGetUserData(handle)
        set(value) {
            nativeSetUserData(handle, value)
        }

    // Query methods with callbacks

    actual fun overlapAABB(aabb: AABB, filter: QueryFilter, callback: (Shape) -> Boolean): TreeStats {
        val result = IntArray(2) // [nodeVisits, leafVisits]
        nativeOverlapAABB(
            handle,
            aabb.lowerBound.x, aabb.lowerBound.y,
            aabb.upperBound.x, aabb.upperBound.y,
            filter.categoryBits.toLong(), filter.maskBits.toLong(),
            callback, result
        )
        return TreeStats(result[0], result[1])
    }

    actual fun overlapShape(proxy: ShapeProxy, filter: QueryFilter, callback: (Shape) -> Boolean): TreeStats {
        val pointsArr = flattenPoints(proxy.points)
        val result = IntArray(2) // [nodeVisits, leafVisits]
        nativeOverlapShape(
            handle,
            pointsArr, proxy.points.size, proxy.radius,
            filter.categoryBits.toLong(), filter.maskBits.toLong(),
            callback, result
        )
        return TreeStats(result[0], result[1])
    }

    actual fun castRay(origin: Vec2, translation: Vec2, filter: QueryFilter, callback: (Shape, Vec2, Vec2, Float) -> Float): TreeStats {
        val result = IntArray(2) // [nodeVisits, leafVisits]
        nativeCastRay(
            handle,
            origin.x, origin.y,
            translation.x, translation.y,
            filter.categoryBits.toLong(), filter.maskBits.toLong(),
            callback, result
        )
        return TreeStats(result[0], result[1])
    }

    actual fun castShape(proxy: ShapeProxy, translation: Vec2, filter: QueryFilter, callback: (Shape, Vec2, Vec2, Float) -> Float): TreeStats {
        val pointsArr = flattenPoints(proxy.points)
        val result = IntArray(2) // [nodeVisits, leafVisits]
        nativeCastShape(
            handle,
            pointsArr, proxy.points.size, proxy.radius,
            translation.x, translation.y,
            filter.categoryBits.toLong(), filter.maskBits.toLong(),
            callback, result
        )
        return TreeStats(result[0], result[1])
    }

    actual fun castMover(mover: Capsule, translation: Vec2, filter: QueryFilter): Float {
        return nativeCastMover(
            handle,
            mover.center1.x, mover.center1.y,
            mover.center2.x, mover.center2.y,
            mover.radius,
            translation.x, translation.y,
            filter.categoryBits.toLong(), filter.maskBits.toLong()
        )
    }

    actual fun collideMover(mover: Capsule, filter: QueryFilter, callback: (Shape, PlaneResult) -> Boolean) {
        nativeCollideMover(
            handle,
            mover.center1.x, mover.center1.y,
            mover.center2.x, mover.center2.y,
            mover.radius,
            filter.categoryBits.toLong(), filter.maskBits.toLong(),
            callback
        )
    }

    actual fun setCustomFilterCallback(callback: ((Shape, Shape) -> Boolean)?) {
        nativeSetCustomFilterCallback(handle, callback)
    }

    actual fun setPreSolveCallback(callback: ((Shape, Shape) -> Boolean)?) {
        nativeSetPreSolveCallback(handle, callback)
    }

    actual fun setFrictionCallback(callback: ((Float, Int, Float, Int) -> Float)?) {
        nativeSetFrictionCallback(handle, callback)
    }

    actual fun setRestitutionCallback(callback: ((Float, Int, Float, Int) -> Float)?) {
        nativeSetRestitutionCallback(handle, callback)
    }

    companion object {
        // Thread-local preset handle for internal fromHandle() construction
        @JvmStatic
        private var _presetHandle: Int? = null

        internal fun fromHandle(handle: Int): World {
            _presetHandle = handle
            return World(WorldDef())
        }

        @JvmStatic
        private external fun nativeCreate(
            gravityX: Float, gravityY: Float,
            restitutionThreshold: Float,
            hitEventThreshold: Float,
            contactHertz: Float,
            contactDampingRatio: Float,
            maxContactPushSpeed: Float,
            maximumLinearSpeed: Float,
            enableSleep: Boolean,
            enableContinuous: Boolean
        ): Int

        @JvmStatic
        private external fun nativeDestroy(handle: Int)

        @JvmStatic
        private external fun nativeStep(handle: Int, timeStep: Float, subStepCount: Int)

        @JvmStatic
        private external fun nativeGetGravity(handle: Int, result: FloatArray)

        @JvmStatic
        private external fun nativeSetGravity(handle: Int, x: Float, y: Float)

        @JvmStatic
        private external fun nativeCreateBody(
            worldHandle: Int,
            bodyType: Int,
            posX: Float, posY: Float,
            rotCos: Float, rotSin: Float,
            velX: Float, velY: Float,
            angularVelocity: Float,
            linearDamping: Float,
            angularDamping: Float,
            gravityScale: Float,
            sleepThreshold: Float,
            allowSleep: Boolean,
            isAwake: Boolean,
            fixedRotation: Boolean,
            isBullet: Boolean,
            isEnabled: Boolean,
            allowFastRotation: Boolean
        ): Long

        @JvmStatic
        private external fun nativeDestroyBody(bodyHandle: Long)

        @JvmStatic
        private external fun nativeCreateRevoluteJoint(
            worldHandle: Int,
            bodyAHandle: Long, bodyBHandle: Long,
            localAnchorAX: Float, localAnchorAY: Float,
            localAnchorBX: Float, localAnchorBY: Float,
            referenceAngle: Float,
            enableSpring: Boolean,
            hertz: Float, dampingRatio: Float,
            enableLimit: Boolean,
            lowerAngle: Float, upperAngle: Float,
            enableMotor: Boolean,
            maxMotorTorque: Float, motorSpeed: Float,
            targetAngle: Float,
            collideConnected: Boolean
        ): Long

        @JvmStatic
        private external fun nativeCreateDistanceJoint(
            worldHandle: Int,
            bodyAHandle: Long, bodyBHandle: Long,
            localAnchorAX: Float, localAnchorAY: Float,
            localAnchorBX: Float, localAnchorBY: Float,
            length: Float,
            enableSpring: Boolean,
            hertz: Float, dampingRatio: Float,
            enableLimit: Boolean,
            minLength: Float, maxLength: Float,
            enableMotor: Boolean,
            maxMotorForce: Float, motorSpeed: Float,
            collideConnected: Boolean
        ): Long

        @JvmStatic
        private external fun nativeCreateWeldJoint(
            worldHandle: Int,
            bodyAHandle: Long, bodyBHandle: Long,
            localAnchorAX: Float, localAnchorAY: Float,
            localAnchorBX: Float, localAnchorBY: Float,
            referenceAngle: Float,
            linearHertz: Float, angularHertz: Float,
            linearDampingRatio: Float, angularDampingRatio: Float,
            collideConnected: Boolean
        ): Long

        @JvmStatic
        private external fun nativeCreateMotorJoint(
            worldHandle: Int,
            bodyAHandle: Long, bodyBHandle: Long,
            linearOffsetX: Float, linearOffsetY: Float,
            angularOffset: Float,
            maxForce: Float, maxTorque: Float,
            correctionFactor: Float,
            collideConnected: Boolean
        ): Long

        @JvmStatic
        private external fun nativeCreateMouseJoint(
            worldHandle: Int,
            bodyAHandle: Long, bodyBHandle: Long,
            targetX: Float, targetY: Float,
            maxForce: Float,
            hertz: Float, dampingRatio: Float,
            collideConnected: Boolean
        ): Long

        @JvmStatic
        private external fun nativeCreatePrismaticJoint(
            worldHandle: Int,
            bodyAHandle: Long, bodyBHandle: Long,
            localAnchorAX: Float, localAnchorAY: Float,
            localAnchorBX: Float, localAnchorBY: Float,
            localAxisAX: Float, localAxisAY: Float,
            referenceAngle: Float,
            enableSpring: Boolean,
            hertz: Float, dampingRatio: Float,
            enableLimit: Boolean,
            lowerTranslation: Float, upperTranslation: Float,
            enableMotor: Boolean,
            maxMotorForce: Float, motorSpeed: Float,
            targetTranslation: Float,
            collideConnected: Boolean
        ): Long

        @JvmStatic
        private external fun nativeCreateWheelJoint(
            worldHandle: Int,
            bodyAHandle: Long, bodyBHandle: Long,
            localAnchorAX: Float, localAnchorAY: Float,
            localAnchorBX: Float, localAnchorBY: Float,
            localAxisAX: Float, localAxisAY: Float,
            enableSpring: Boolean,
            hertz: Float, dampingRatio: Float,
            enableLimit: Boolean,
            lowerTranslation: Float, upperTranslation: Float,
            enableMotor: Boolean,
            maxMotorTorque: Float, motorSpeed: Float,
            collideConnected: Boolean
        ): Long

        @JvmStatic
        private external fun nativeDestroyJoint(jointHandle: Long)

        @JvmStatic
        private external fun nativeCastRayClosest(
            worldHandle: Int,
            originX: Float, originY: Float,
            translationX: Float, translationY: Float,
            categoryBits: Long, maskBits: Long,
            floatResult: FloatArray, longResult: LongArray
        )

        @JvmStatic
        private external fun nativeGetContactEventCounts(worldHandle: Int, result: IntArray)

        @JvmStatic
        private external fun nativeGetContactEventData(
            worldHandle: Int,
            beginShapes: LongArray,
            endShapes: LongArray,
            hitShapes: LongArray,
            hitFloats: FloatArray
        )

        @JvmStatic
        private external fun nativeGetSensorEventCounts(worldHandle: Int, result: IntArray)

        @JvmStatic
        private external fun nativeGetSensorEventData(
            worldHandle: Int,
            beginShapes: LongArray,
            endShapes: LongArray
        )

        @JvmStatic
        private external fun nativeIsValid(handle: Int): Boolean

        @JvmStatic
        private external fun nativeIsSleepingEnabled(handle: Int): Boolean

        @JvmStatic
        private external fun nativeEnableSleeping(handle: Int, enabled: Boolean)

        @JvmStatic
        private external fun nativeIsContinuousEnabled(handle: Int): Boolean

        @JvmStatic
        private external fun nativeEnableContinuous(handle: Int, enabled: Boolean)

        @JvmStatic
        private external fun nativeGetRestitutionThreshold(handle: Int): Float

        @JvmStatic
        private external fun nativeSetRestitutionThreshold(handle: Int, threshold: Float)

        @JvmStatic
        private external fun nativeGetHitEventThreshold(handle: Int): Float

        @JvmStatic
        private external fun nativeSetHitEventThreshold(handle: Int, threshold: Float)

        @JvmStatic
        private external fun nativeGetMaximumLinearSpeed(handle: Int): Float

        @JvmStatic
        private external fun nativeSetMaximumLinearSpeed(handle: Int, speed: Float)

        @JvmStatic
        private external fun nativeSetContactTuning(handle: Int, hertz: Float, dampingRatio: Float, pushSpeed: Float)

        @JvmStatic
        private external fun nativeExplode(
            handle: Int, posX: Float, posY: Float,
            radius: Float, falloff: Float,
            impulsePerLength: Float, maskBits: Long
        )

        @JvmStatic
        private external fun nativeGetAwakeBodyCount(handle: Int): Int

        @JvmStatic
        private external fun nativeGetBodyMoveEventCount(handle: Int): Int

        @JvmStatic
        private external fun nativeGetBodyMoveEvents(handle: Int, floatData: FloatArray, bodyHandles: LongArray)

        @JvmStatic
        private external fun nativeGetCounters(handle: Int, result: IntArray)

        @JvmStatic
        private external fun nativeCreateFilterJoint(worldHandle: Int, bodyAHandle: Long, bodyBHandle: Long): Long

        @JvmStatic
        private external fun nativeGetUserData(handle: Int): Long

        @JvmStatic
        private external fun nativeSetUserData(handle: Int, userData: Long)

        // Query callbacks
        @JvmStatic
        private external fun nativeOverlapAABB(
            handle: Int,
            lbX: Float, lbY: Float, ubX: Float, ubY: Float,
            categoryBits: Long, maskBits: Long,
            callback: Any, result: IntArray
        )

        @JvmStatic
        private external fun nativeOverlapShape(
            handle: Int,
            points: FloatArray, pointCount: Int, radius: Float,
            categoryBits: Long, maskBits: Long,
            callback: Any, result: IntArray
        )

        @JvmStatic
        private external fun nativeCastRay(
            handle: Int,
            originX: Float, originY: Float,
            translationX: Float, translationY: Float,
            categoryBits: Long, maskBits: Long,
            callback: Any, result: IntArray
        )

        @JvmStatic
        private external fun nativeCastShape(
            handle: Int,
            points: FloatArray, pointCount: Int, radius: Float,
            translationX: Float, translationY: Float,
            categoryBits: Long, maskBits: Long,
            callback: Any, result: IntArray
        )

        @JvmStatic
        private external fun nativeCastMover(
            handle: Int,
            c1x: Float, c1y: Float, c2x: Float, c2y: Float, radius: Float,
            translationX: Float, translationY: Float,
            categoryBits: Long, maskBits: Long
        ): Float

        @JvmStatic
        private external fun nativeCollideMover(
            handle: Int,
            c1x: Float, c1y: Float, c2x: Float, c2y: Float, radius: Float,
            categoryBits: Long, maskBits: Long,
            callback: Any
        )

        @JvmStatic
        private external fun nativeSetCustomFilterCallback(handle: Int, callback: Any?)

        @JvmStatic
        private external fun nativeSetPreSolveCallback(handle: Int, callback: Any?)

        @JvmStatic
        private external fun nativeSetFrictionCallback(handle: Int, callback: Any?)

        @JvmStatic
        private external fun nativeSetRestitutionCallback(handle: Int, callback: Any?)
    }
}
