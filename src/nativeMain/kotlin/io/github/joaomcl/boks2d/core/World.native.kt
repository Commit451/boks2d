package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.fillShapeProxy
import io.github.joaomcl.boks2d.toNativeCapsule
import io.github.joaomcl.boks2d.collision.*
import io.github.joaomcl.boks2d.joints.*
import io.github.joaomcl.boks2d.math.Plane
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.native.*
import io.github.joaomcl.boks2d.shapes.Capsule
import io.github.joaomcl.boks2d.shapes.Shape
import kotlinx.cinterop.*

// NOTE: All b2DefaultXxxDef() functions set an internal validation token (B2_SECRET_COOKIE).
// Every alloc<b2XxxDef>() must be followed by b2DefaultXxxDef().place(ptr) before overriding fields.
@OptIn(ExperimentalForeignApi::class)
actual class World actual constructor(def: WorldDef) {

    companion object {
        private var _presetId: CValue<b2WorldId>? = null

        internal fun fromId(worldId: CValue<b2WorldId>): World {
            _presetId = worldId
            return World(WorldDef())
        }
    }

    internal val id: CValue<b2WorldId> = _presetId.let { preset ->
        if (preset != null) {
            _presetId = null
            preset
        } else {
            memScoped {
                val defPtr = alloc<b2WorldDef>()
                b2DefaultWorldDef().place(defPtr.ptr)

                defPtr.gravity.x = def.gravity.x
                defPtr.gravity.y = def.gravity.y
                defPtr.restitutionThreshold = def.restitutionThreshold
                defPtr.hitEventThreshold = def.hitEventThreshold
                defPtr.contactHertz = def.contactHertz
                defPtr.contactDampingRatio = def.contactDampingRatio
                defPtr.maxContactPushSpeed = def.maxContactPushSpeed
                defPtr.maximumLinearSpeed = def.maximumLinearSpeed
                defPtr.enableSleep = def.enableSleep
                defPtr.enableContinuous = def.enableContinuous

                b2CreateWorld(defPtr.ptr)
            }
        }
    }

    actual fun step(timeStep: Float, subStepCount: Int) {
        b2World_Step(id, timeStep, subStepCount)
    }

    actual fun createBody(def: BodyDef): Body {
        val bodyId = memScoped {
            val bodyDefPtr = alloc<b2BodyDef>()
            b2DefaultBodyDef().place(bodyDefPtr.ptr)

            bodyDefPtr.type = when (def.type) {
                BodyType.Static -> 0u // b2_staticBody
                BodyType.Kinematic -> 1u // b2_kinematicBody
                BodyType.Dynamic -> 2u // b2_dynamicBody
            }
            bodyDefPtr.position.x = def.position.x
            bodyDefPtr.position.y = def.position.y
            bodyDefPtr.rotation.c = def.rotation.cos
            bodyDefPtr.rotation.s = def.rotation.sin
            bodyDefPtr.linearVelocity.x = def.linearVelocity.x
            bodyDefPtr.linearVelocity.y = def.linearVelocity.y
            bodyDefPtr.angularVelocity = def.angularVelocity
            bodyDefPtr.linearDamping = def.linearDamping
            bodyDefPtr.angularDamping = def.angularDamping
            bodyDefPtr.gravityScale = def.gravityScale
            bodyDefPtr.sleepThreshold = def.sleepThreshold
            bodyDefPtr.enableSleep = def.allowSleep
            bodyDefPtr.isAwake = def.isAwake
            bodyDefPtr.fixedRotation = def.fixedRotation
            bodyDefPtr.isBullet = def.isBullet
            bodyDefPtr.isEnabled = def.isEnabled
            bodyDefPtr.allowFastRotation = def.allowFastRotation

            b2CreateBody(id, bodyDefPtr.ptr)
        }
        return Body(bodyId)
    }

    actual fun destroyBody(body: Body) {
        b2DestroyBody(body.id)
    }

    actual var gravity: Vec2
        get() = b2World_GetGravity(id).useContents { Vec2(x, y) }
        set(value) {
            b2World_SetGravity(
                id,
                cValue<b2Vec2> { x = value.x; y = value.y }
            )
        }

    actual fun destroy() {
        customFilterRef?.dispose()
        customFilterRef = null
        preSolveRef?.dispose()
        preSolveRef = null
        b2DestroyWorld(id)
    }

    // Joint creation methods

    actual fun createRevoluteJoint(def: RevoluteJointDef): Joint {
        val jointId = memScoped {
            val jointDefPtr = alloc<b2RevoluteJointDef>()
            b2DefaultRevoluteJointDef().place(jointDefPtr.ptr)

            def.bodyA.id.place(jointDefPtr.bodyIdA.ptr)
            def.bodyB.id.place(jointDefPtr.bodyIdB.ptr)
            jointDefPtr.localAnchorA.x = def.localAnchorA.x
            jointDefPtr.localAnchorA.y = def.localAnchorA.y
            jointDefPtr.localAnchorB.x = def.localAnchorB.x
            jointDefPtr.localAnchorB.y = def.localAnchorB.y
            jointDefPtr.referenceAngle = def.referenceAngle
            jointDefPtr.enableSpring = def.enableSpring
            jointDefPtr.hertz = def.hertz
            jointDefPtr.dampingRatio = def.dampingRatio
            jointDefPtr.enableLimit = def.enableLimit
            jointDefPtr.lowerAngle = def.lowerAngle
            jointDefPtr.upperAngle = def.upperAngle
            jointDefPtr.enableMotor = def.enableMotor
            jointDefPtr.maxMotorTorque = def.maxMotorTorque
            jointDefPtr.motorSpeed = def.motorSpeed
            jointDefPtr.targetAngle = def.targetAngle
            jointDefPtr.collideConnected = def.collideConnected

            b2CreateRevoluteJoint(id, jointDefPtr.ptr)
        }
        return Joint(jointId)
    }

    actual fun createDistanceJoint(def: DistanceJointDef): Joint {
        val jointId = memScoped {
            val jointDefPtr = alloc<b2DistanceJointDef>()
            b2DefaultDistanceJointDef().place(jointDefPtr.ptr)

            def.bodyA.id.place(jointDefPtr.bodyIdA.ptr)
            def.bodyB.id.place(jointDefPtr.bodyIdB.ptr)
            jointDefPtr.localAnchorA.x = def.localAnchorA.x
            jointDefPtr.localAnchorA.y = def.localAnchorA.y
            jointDefPtr.localAnchorB.x = def.localAnchorB.x
            jointDefPtr.localAnchorB.y = def.localAnchorB.y
            jointDefPtr.length = def.length
            jointDefPtr.enableSpring = def.enableSpring
            jointDefPtr.hertz = def.hertz
            jointDefPtr.dampingRatio = def.dampingRatio
            jointDefPtr.enableLimit = def.enableLimit
            jointDefPtr.minLength = def.minLength
            jointDefPtr.maxLength = def.maxLength
            jointDefPtr.enableMotor = def.enableMotor
            jointDefPtr.maxMotorForce = def.maxMotorForce
            jointDefPtr.motorSpeed = def.motorSpeed
            jointDefPtr.collideConnected = def.collideConnected

            b2CreateDistanceJoint(id, jointDefPtr.ptr)
        }
        return Joint(jointId)
    }

    actual fun createWeldJoint(def: WeldJointDef): Joint {
        val jointId = memScoped {
            val jointDefPtr = alloc<b2WeldJointDef>()
            b2DefaultWeldJointDef().place(jointDefPtr.ptr)

            def.bodyA.id.place(jointDefPtr.bodyIdA.ptr)
            def.bodyB.id.place(jointDefPtr.bodyIdB.ptr)
            jointDefPtr.localAnchorA.x = def.localAnchorA.x
            jointDefPtr.localAnchorA.y = def.localAnchorA.y
            jointDefPtr.localAnchorB.x = def.localAnchorB.x
            jointDefPtr.localAnchorB.y = def.localAnchorB.y
            jointDefPtr.referenceAngle = def.referenceAngle
            jointDefPtr.linearHertz = def.linearHertz
            jointDefPtr.angularHertz = def.angularHertz
            jointDefPtr.linearDampingRatio = def.linearDampingRatio
            jointDefPtr.angularDampingRatio = def.angularDampingRatio
            jointDefPtr.collideConnected = def.collideConnected

            b2CreateWeldJoint(id, jointDefPtr.ptr)
        }
        return Joint(jointId)
    }

    actual fun createMotorJoint(def: MotorJointDef): Joint {
        val jointId = memScoped {
            val jointDefPtr = alloc<b2MotorJointDef>()
            b2DefaultMotorJointDef().place(jointDefPtr.ptr)

            def.bodyA.id.place(jointDefPtr.bodyIdA.ptr)
            def.bodyB.id.place(jointDefPtr.bodyIdB.ptr)
            jointDefPtr.linearOffset.x = def.linearOffset.x
            jointDefPtr.linearOffset.y = def.linearOffset.y
            jointDefPtr.angularOffset = def.angularOffset
            jointDefPtr.maxForce = def.maxForce
            jointDefPtr.maxTorque = def.maxTorque
            jointDefPtr.correctionFactor = def.correctionFactor
            jointDefPtr.collideConnected = def.collideConnected

            b2CreateMotorJoint(id, jointDefPtr.ptr)
        }
        return Joint(jointId)
    }

    actual fun createMouseJoint(def: MouseJointDef): Joint {
        val jointId = memScoped {
            val jointDefPtr = alloc<b2MouseJointDef>()
            b2DefaultMouseJointDef().place(jointDefPtr.ptr)

            def.bodyA.id.place(jointDefPtr.bodyIdA.ptr)
            def.bodyB.id.place(jointDefPtr.bodyIdB.ptr)
            jointDefPtr.target.x = def.target.x
            jointDefPtr.target.y = def.target.y
            jointDefPtr.maxForce = def.maxForce
            jointDefPtr.hertz = def.hertz
            jointDefPtr.dampingRatio = def.dampingRatio
            jointDefPtr.collideConnected = def.collideConnected

            b2CreateMouseJoint(id, jointDefPtr.ptr)
        }
        return Joint(jointId)
    }

    actual fun createPrismaticJoint(def: PrismaticJointDef): Joint {
        val jointId = memScoped {
            val jointDefPtr = alloc<b2PrismaticJointDef>()
            b2DefaultPrismaticJointDef().place(jointDefPtr.ptr)

            def.bodyA.id.place(jointDefPtr.bodyIdA.ptr)
            def.bodyB.id.place(jointDefPtr.bodyIdB.ptr)
            jointDefPtr.localAnchorA.x = def.localAnchorA.x
            jointDefPtr.localAnchorA.y = def.localAnchorA.y
            jointDefPtr.localAnchorB.x = def.localAnchorB.x
            jointDefPtr.localAnchorB.y = def.localAnchorB.y
            jointDefPtr.localAxisA.x = def.localAxisA.x
            jointDefPtr.localAxisA.y = def.localAxisA.y
            jointDefPtr.referenceAngle = def.referenceAngle
            jointDefPtr.enableSpring = def.enableSpring
            jointDefPtr.hertz = def.hertz
            jointDefPtr.dampingRatio = def.dampingRatio
            jointDefPtr.enableLimit = def.enableLimit
            jointDefPtr.lowerTranslation = def.lowerTranslation
            jointDefPtr.upperTranslation = def.upperTranslation
            jointDefPtr.enableMotor = def.enableMotor
            jointDefPtr.maxMotorForce = def.maxMotorForce
            jointDefPtr.motorSpeed = def.motorSpeed
            jointDefPtr.targetTranslation = def.targetTranslation
            jointDefPtr.collideConnected = def.collideConnected

            b2CreatePrismaticJoint(id, jointDefPtr.ptr)
        }
        return Joint(jointId)
    }

    actual fun createWheelJoint(def: WheelJointDef): Joint {
        val jointId = memScoped {
            val jointDefPtr = alloc<b2WheelJointDef>()
            b2DefaultWheelJointDef().place(jointDefPtr.ptr)

            def.bodyA.id.place(jointDefPtr.bodyIdA.ptr)
            def.bodyB.id.place(jointDefPtr.bodyIdB.ptr)
            jointDefPtr.localAnchorA.x = def.localAnchorA.x
            jointDefPtr.localAnchorA.y = def.localAnchorA.y
            jointDefPtr.localAnchorB.x = def.localAnchorB.x
            jointDefPtr.localAnchorB.y = def.localAnchorB.y
            jointDefPtr.localAxisA.x = def.localAxisA.x
            jointDefPtr.localAxisA.y = def.localAxisA.y
            jointDefPtr.enableSpring = def.enableSpring
            jointDefPtr.hertz = def.hertz
            jointDefPtr.dampingRatio = def.dampingRatio
            jointDefPtr.enableLimit = def.enableLimit
            jointDefPtr.lowerTranslation = def.lowerTranslation
            jointDefPtr.upperTranslation = def.upperTranslation
            jointDefPtr.enableMotor = def.enableMotor
            jointDefPtr.maxMotorTorque = def.maxMotorTorque
            jointDefPtr.motorSpeed = def.motorSpeed
            jointDefPtr.collideConnected = def.collideConnected

            b2CreateWheelJoint(id, jointDefPtr.ptr)
        }
        return Joint(jointId)
    }

    actual fun destroyJoint(joint: Joint) {
        b2DestroyJoint(joint.id)
    }

    // World properties

    actual val isValid: Boolean
        get() = b2World_IsValid(id)

    actual var isSleepingEnabled: Boolean
        get() = b2World_IsSleepingEnabled(id)
        set(value) {
            b2World_EnableSleeping(id, value)
        }

    actual var isContinuousEnabled: Boolean
        get() = b2World_IsContinuousEnabled(id)
        set(value) {
            b2World_EnableContinuous(id, value)
        }

    actual var restitutionThreshold: Float
        get() = b2World_GetRestitutionThreshold(id)
        set(value) {
            b2World_SetRestitutionThreshold(id, value)
        }

    actual var hitEventThreshold: Float
        get() = b2World_GetHitEventThreshold(id)
        set(value) {
            b2World_SetHitEventThreshold(id, value)
        }

    actual var maximumLinearSpeed: Float
        get() = b2World_GetMaximumLinearSpeed(id)
        set(value) {
            b2World_SetMaximumLinearSpeed(id, value)
        }

    actual fun setContactTuning(hertz: Float, dampingRatio: Float, pushSpeed: Float) {
        b2World_SetContactTuning(id, hertz, dampingRatio, pushSpeed)
    }

    actual fun explode(explosionDef: ExplosionDef) {
        memScoped {
            val defPtr = alloc<b2ExplosionDef>()
            b2DefaultExplosionDef().place(defPtr.ptr)
            defPtr.position.x = explosionDef.position.x
            defPtr.position.y = explosionDef.position.y
            defPtr.radius = explosionDef.radius
            defPtr.falloff = explosionDef.falloff
            defPtr.impulsePerLength = explosionDef.impulsePerLength
            defPtr.maskBits = explosionDef.maskBits
            b2World_Explode(id, defPtr.ptr)
        }
    }

    actual val awakeBodyCount: Int
        get() = b2World_GetAwakeBodyCount(id)

    actual fun getBodyEvents(): BodyEvents {
        val events = b2World_GetBodyEvents(id)
        return events.useContents {
            val list = if (moveCount > 0) {
                (0 until moveCount).map { i ->
                    val event = moveEvents!![i]
                    BodyMoveEvent(
                        transform = io.github.joaomcl.boks2d.math.Transform(
                            Vec2(event.transform.p.x, event.transform.p.y),
                            io.github.joaomcl.boks2d.math.Rot(event.transform.q.c, event.transform.q.s)
                        ),
                        body = Body(event.bodyId.readValue()),
                        fellAsleep = event.fellAsleep
                    )
                }
            } else emptyList()
            BodyEvents(list)
        }
    }

    actual fun getCounters(): Counters {
        val c = b2World_GetCounters(id)
        return c.useContents {
            Counters(
                bodyCount = bodyCount,
                shapeCount = shapeCount,
                contactCount = contactCount,
                jointCount = jointCount,
                islandCount = islandCount,
                stackUsed = stackUsed,
                staticTreeHeight = staticTreeHeight,
                treeHeight = treeHeight,
                byteCount = byteCount,
                taskCount = taskCount
            )
        }
    }

    actual fun createFilterJoint(def: FilterJointDef): Joint {
        val jointId = memScoped {
            val jointDefPtr = alloc<b2FilterJointDef>()
            b2DefaultFilterJointDef().place(jointDefPtr.ptr)
            def.bodyA.id.place(jointDefPtr.bodyIdA.ptr)
            def.bodyB.id.place(jointDefPtr.bodyIdB.ptr)
            b2CreateFilterJoint(id, jointDefPtr.ptr)
        }
        return Joint(jointId)
    }

    // Query methods

    actual fun castRayClosest(
        origin: Vec2,
        translation: Vec2,
        filter: QueryFilter
    ): RayResult {
        val originVec = cValue<b2Vec2> { x = origin.x; y = origin.y }
        val translationVec = cValue<b2Vec2> { x = translation.x; y = translation.y }
        val queryFilter = cValue<b2QueryFilter> {
            categoryBits = filter.categoryBits
            maskBits = filter.maskBits
        }

        val result = b2World_CastRayClosest(id, originVec, translationVec, queryFilter)

        return result.useContents {
            if (hit) {
                RayResult(
                    hit = true,
                    shape = Shape(shapeId.readValue()),
                    point = Vec2(point.x, point.y),
                    normal = Vec2(normal.x, normal.y),
                    fraction = fraction
                )
            } else {
                RayResult.NoHit
            }
        }
    }

    // Contact events

    actual fun getContactEvents(): ContactEvents {
        val events = b2World_GetContactEvents(id)

        return events.useContents {
            val beginList = if (beginCount > 0) {
                (0 until beginCount).map { i ->
                    val event = beginEvents!![i]
                    ContactBeginTouchEvent(
                        shapeA = Shape(event.shapeIdA.readValue()),
                        shapeB = Shape(event.shapeIdB.readValue())
                    )
                }
            } else emptyList()

            val endList = if (endCount > 0) {
                (0 until endCount).map { i ->
                    val event = endEvents!![i]
                    ContactEndTouchEvent(
                        shapeA = Shape(event.shapeIdA.readValue()),
                        shapeB = Shape(event.shapeIdB.readValue())
                    )
                }
            } else emptyList()

            val hitList = if (hitCount > 0) {
                (0 until hitCount).map { i ->
                    val event = hitEvents!![i]
                    ContactHitEvent(
                        shapeA = Shape(event.shapeIdA.readValue()),
                        shapeB = Shape(event.shapeIdB.readValue()),
                        point = Vec2(event.point.x, event.point.y),
                        normal = Vec2(event.normal.x, event.normal.y),
                        approachSpeed = event.approachSpeed
                    )
                }
            } else emptyList()

            ContactEvents(beginList, endList, hitList)
        }
    }

    // Sensor events

    actual fun getSensorEvents(): SensorEvents {
        val events = b2World_GetSensorEvents(id)

        return events.useContents {
            val beginList = if (beginCount > 0) {
                (0 until beginCount).map { i ->
                    val event = beginEvents!![i]
                    SensorBeginTouchEvent(
                        sensorShape = Shape(event.sensorShapeId.readValue()),
                        visitorShape = Shape(event.visitorShapeId.readValue())
                    )
                }
            } else emptyList()

            val endList = if (endCount > 0) {
                (0 until endCount).map { i ->
                    val event = endEvents!![i]
                    SensorEndTouchEvent(
                        sensorShape = Shape(event.sensorShapeId.readValue()),
                        visitorShape = Shape(event.visitorShapeId.readValue())
                    )
                }
            } else emptyList()

            SensorEvents(beginList, endList)
        }
    }

    actual var userData: Long
        get() {
            val ptr = b2World_GetUserData(id) ?: return 0L
            return ptr.rawValue.toLong()
        }
        set(value) {
            b2World_SetUserData(id, value.toCPointer<COpaque>())
        }

    // Query methods with callbacks

    actual fun overlapAABB(aabb: AABB, filter: QueryFilter, callback: (Shape) -> Boolean): TreeStats {
        val stableRef = StableRef.create(callback)
        try {
            val stats = b2World_OverlapAABB(
                id,
                cValue<b2AABB> {
                    lowerBound.x = aabb.lowerBound.x; lowerBound.y = aabb.lowerBound.y
                    upperBound.x = aabb.upperBound.x; upperBound.y = aabb.upperBound.y
                },
                cValue<b2QueryFilter> {
                    categoryBits = filter.categoryBits
                    maskBits = filter.maskBits
                },
                staticCFunction { shapeId, ctx ->
                    val cb = ctx!!.asStableRef<(Shape) -> Boolean>().get()
                    cb(Shape(shapeId))
                },
                stableRef.asCPointer()
            )
            return stats.useContents { TreeStats(nodeVisits, leafVisits) }
        } finally {
            stableRef.dispose()
        }
    }

    actual fun overlapShape(proxy: ShapeProxy, filter: QueryFilter, callback: (Shape) -> Boolean): TreeStats = memScoped {
        val nativeProxy = alloc<b2ShapeProxy>()
        fillShapeProxy(nativeProxy, proxy)
        val stableRef = StableRef.create(callback)
        try {
            val stats = b2World_OverlapShape(
                id,
                nativeProxy.ptr,
                cValue<b2QueryFilter> {
                    categoryBits = filter.categoryBits
                    maskBits = filter.maskBits
                },
                staticCFunction { shapeId, ctx ->
                    val cb = ctx!!.asStableRef<(Shape) -> Boolean>().get()
                    cb(Shape(shapeId))
                },
                stableRef.asCPointer()
            )
            return stats.useContents { TreeStats(nodeVisits, leafVisits) }
        } finally {
            stableRef.dispose()
        }
    }

    actual fun castRay(origin: Vec2, translation: Vec2, filter: QueryFilter, callback: (Shape, Vec2, Vec2, Float) -> Float): TreeStats {
        val stableRef = StableRef.create(callback)
        try {
            val stats = b2World_CastRay(
                id,
                cValue<b2Vec2> { x = origin.x; y = origin.y },
                cValue<b2Vec2> { x = translation.x; y = translation.y },
                cValue<b2QueryFilter> {
                    categoryBits = filter.categoryBits
                    maskBits = filter.maskBits
                },
                staticCFunction { shapeId, point, normal, fraction, ctx ->
                    val cb = ctx!!.asStableRef<(Shape, Vec2, Vec2, Float) -> Float>().get()
                    val p = point.useContents { Vec2(x, y) }
                    val n = normal.useContents { Vec2(x, y) }
                    cb(Shape(shapeId), p, n, fraction)
                },
                stableRef.asCPointer()
            )
            return stats.useContents { TreeStats(nodeVisits, leafVisits) }
        } finally {
            stableRef.dispose()
        }
    }

    actual fun castShape(proxy: ShapeProxy, translation: Vec2, filter: QueryFilter, callback: (Shape, Vec2, Vec2, Float) -> Float): TreeStats = memScoped {
        val nativeProxy = alloc<b2ShapeProxy>()
        fillShapeProxy(nativeProxy, proxy)
        val stableRef = StableRef.create(callback)
        try {
            val stats = b2World_CastShape(
                id,
                nativeProxy.ptr,
                cValue<b2Vec2> { x = translation.x; y = translation.y },
                cValue<b2QueryFilter> {
                    categoryBits = filter.categoryBits
                    maskBits = filter.maskBits
                },
                staticCFunction { shapeId, point, normal, fraction, ctx ->
                    val cb = ctx!!.asStableRef<(Shape, Vec2, Vec2, Float) -> Float>().get()
                    val p = point.useContents { Vec2(x, y) }
                    val n = normal.useContents { Vec2(x, y) }
                    cb(Shape(shapeId), p, n, fraction)
                },
                stableRef.asCPointer()
            )
            return stats.useContents { TreeStats(nodeVisits, leafVisits) }
        } finally {
            stableRef.dispose()
        }
    }

    actual fun castMover(mover: Capsule, translation: Vec2, filter: QueryFilter): Float = memScoped {
        b2World_CastMover(
            id, toNativeCapsule(mover).ptr,
            cValue<b2Vec2> { x = translation.x; y = translation.y },
            cValue<b2QueryFilter> {
                categoryBits = filter.categoryBits
                maskBits = filter.maskBits
            }
        )
    }

    actual fun collideMover(mover: Capsule, filter: QueryFilter, callback: (Shape, PlaneResult) -> Boolean) = memScoped {
        val stableRef = StableRef.create(callback)
        try {
            b2World_CollideMover(
                id, toNativeCapsule(mover).ptr,
                cValue<b2QueryFilter> {
                    categoryBits = filter.categoryBits
                    maskBits = filter.maskBits
                },
                staticCFunction { shapeId, planePtr, ctx ->
                    val cb = ctx!!.asStableRef<(Shape, PlaneResult) -> Boolean>().get()
                    val pr = planePtr!!.pointed
                    val planeResult = PlaneResult(
                        plane = Plane(Vec2(pr.plane.normal.x, pr.plane.normal.y), pr.plane.offset),
                        point = Vec2(pr.point.x, pr.point.y),
                        hit = pr.hit
                    )
                    cb(Shape(shapeId), planeResult)
                },
                stableRef.asCPointer()
            )
        } finally {
            stableRef.dispose()
        }
    }

    // Persistent callbacks — stored as StableRefs so they survive across calls

    private var customFilterRef: StableRef<(Shape, Shape) -> Boolean>? = null

    actual fun setCustomFilterCallback(callback: ((Shape, Shape) -> Boolean)?) {
        customFilterRef?.dispose()
        customFilterRef = null
        if (callback != null) {
            val ref = StableRef.create(callback)
            customFilterRef = ref
            b2World_SetCustomFilterCallback(
                id,
                staticCFunction { shapeIdA, shapeIdB, ctx ->
                    val cb = ctx!!.asStableRef<(Shape, Shape) -> Boolean>().get()
                    cb(Shape(shapeIdA), Shape(shapeIdB))
                },
                ref.asCPointer()
            )
        } else {
            b2World_SetCustomFilterCallback(id, null, null)
        }
    }

    private var preSolveRef: StableRef<(Shape, Shape) -> Boolean>? = null

    actual fun setPreSolveCallback(callback: ((Shape, Shape) -> Boolean)?) {
        preSolveRef?.dispose()
        preSolveRef = null
        if (callback != null) {
            val ref = StableRef.create(callback)
            preSolveRef = ref
            b2World_SetPreSolveCallback(
                id,
                staticCFunction { shapeIdA, shapeIdB, _, ctx ->
                    val cb = ctx!!.asStableRef<(Shape, Shape) -> Boolean>().get()
                    cb(Shape(shapeIdA), Shape(shapeIdB))
                },
                ref.asCPointer()
            )
        } else {
            b2World_SetPreSolveCallback(id, null, null)
        }
    }

    actual fun setFrictionCallback(callback: ((Float, Int, Float, Int) -> Float)?) {
        if (callback != null) {
            frictionCallback = callback
            b2World_SetFrictionCallback(
                id,
                staticCFunction { frictionA, materialIdA, frictionB, materialIdB ->
                    frictionCallback!!(frictionA, materialIdA, frictionB, materialIdB)
                }
            )
        } else {
            frictionCallback = null
            b2World_SetFrictionCallback(id, null)
        }
    }

    actual fun setRestitutionCallback(callback: ((Float, Int, Float, Int) -> Float)?) {
        if (callback != null) {
            restitutionCallback = callback
            b2World_SetRestitutionCallback(
                id,
                staticCFunction { restitutionA, materialIdA, restitutionB, materialIdB ->
                    restitutionCallback!!(restitutionA, materialIdA, restitutionB, materialIdB)
                }
            )
        } else {
            restitutionCallback = null
            b2World_SetRestitutionCallback(id, null)
        }
    }
}

// Friction/Restitution callbacks don't have a context pointer, so we use globals.
// This is safe because Box2D worlds are single-threaded.
@OptIn(ExperimentalForeignApi::class)
private var frictionCallback: ((Float, Int, Float, Int) -> Float)? = null
@OptIn(ExperimentalForeignApi::class)
private var restitutionCallback: ((Float, Int, Float, Int) -> Float)? = null
