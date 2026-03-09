package io.github.joaomcl.boks2d.joints

import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.core.World
import io.github.joaomcl.boks2d.math.Vec2

actual class Joint internal constructor(internal val handle: Long) {

    actual val isValid: Boolean
        get() = nativeIsValid(handle)

    actual val type: JointType
        get() = JointType.entries[nativeGetType(handle)]

    actual val bodyA: Body
        get() = Body(nativeGetBodyA(handle))

    actual val bodyB: Body
        get() = Body(nativeGetBodyB(handle))

    actual var localAnchorA: Vec2
        get() {
            val result = FloatArray(2)
            nativeGetLocalAnchorA(handle, result)
            return Vec2(result[0], result[1])
        }
        set(value) {
            nativeSetLocalAnchorA(handle, value.x, value.y)
        }

    actual var localAnchorB: Vec2
        get() {
            val result = FloatArray(2)
            nativeGetLocalAnchorB(handle, result)
            return Vec2(result[0], result[1])
        }
        set(value) {
            nativeSetLocalAnchorB(handle, value.x, value.y)
        }

    actual var referenceAngle: Float
        get() = nativeGetReferenceAngle(handle)
        set(value) {
            nativeSetReferenceAngle(handle, value)
        }

    actual var localAxisA: Vec2
        get() {
            val result = FloatArray(2)
            nativeGetLocalAxisA(handle, result)
            return Vec2(result[0], result[1])
        }
        set(value) {
            nativeSetLocalAxisA(handle, value.x, value.y)
        }

    actual var collideConnected: Boolean
        get() = nativeGetCollideConnected(handle)
        set(value) {
            nativeSetCollideConnected(handle, value)
        }

    actual fun wakeBodies() {
        nativeWakeBodies(handle)
    }

    actual val constraintForce: Vec2
        get() {
            val result = FloatArray(2)
            nativeGetConstraintForce(handle, result)
            return Vec2(result[0], result[1])
        }

    actual val constraintTorque: Float
        get() = nativeGetConstraintTorque(handle)

    actual val linearSeparation: Float
        get() = nativeGetLinearSeparation(handle)

    actual val angularSeparation: Float
        get() = nativeGetAngularSeparation(handle)

    actual val world: World
        get() = World.fromHandle(nativeGetWorld(handle))

    actual var userData: Long
        get() = nativeGetUserData(handle)
        set(value) {
            nativeSetUserData(handle, value)
        }

    actual fun getConstraintTuning(): Pair<Float, Float> {
        val result = FloatArray(2)
        nativeGetConstraintTuning(handle, result)
        return Pair(result[0], result[1])
    }

    actual fun setConstraintTuning(hertz: Float, dampingRatio: Float) {
        nativeSetConstraintTuning(handle, hertz, dampingRatio)
    }

    // Distance Joint functions

    actual fun distanceJointSetLength(length: Float) {
        nativeDistanceJointSetLength(handle, length)
    }

    actual fun distanceJointGetLength(): Float {
        return nativeDistanceJointGetLength(handle)
    }

    actual fun distanceJointEnableSpring(enabled: Boolean) {
        nativeDistanceJointEnableSpring(handle, enabled)
    }

    actual fun distanceJointIsSpringEnabled(): Boolean {
        return nativeDistanceJointIsSpringEnabled(handle)
    }

    actual fun distanceJointSetSpringHertz(hertz: Float) {
        nativeDistanceJointSetSpringHertz(handle, hertz)
    }

    actual fun distanceJointGetSpringHertz(): Float {
        return nativeDistanceJointGetSpringHertz(handle)
    }

    actual fun distanceJointSetSpringDampingRatio(dampingRatio: Float) {
        nativeDistanceJointSetSpringDampingRatio(handle, dampingRatio)
    }

    actual fun distanceJointGetSpringDampingRatio(): Float {
        return nativeDistanceJointGetSpringDampingRatio(handle)
    }

    actual fun distanceJointEnableLimit(enabled: Boolean) {
        nativeDistanceJointEnableLimit(handle, enabled)
    }

    actual fun distanceJointIsLimitEnabled(): Boolean {
        return nativeDistanceJointIsLimitEnabled(handle)
    }

    actual fun distanceJointSetLengthRange(minLength: Float, maxLength: Float) {
        nativeDistanceJointSetLengthRange(handle, minLength, maxLength)
    }

    actual fun distanceJointGetMinLength(): Float {
        return nativeDistanceJointGetMinLength(handle)
    }

    actual fun distanceJointGetMaxLength(): Float {
        return nativeDistanceJointGetMaxLength(handle)
    }

    actual fun distanceJointGetCurrentLength(): Float {
        return nativeDistanceJointGetCurrentLength(handle)
    }

    actual fun distanceJointEnableMotor(enabled: Boolean) {
        nativeDistanceJointEnableMotor(handle, enabled)
    }

    actual fun distanceJointIsMotorEnabled(): Boolean {
        return nativeDistanceJointIsMotorEnabled(handle)
    }

    actual fun distanceJointSetMotorSpeed(motorSpeed: Float) {
        nativeDistanceJointSetMotorSpeed(handle, motorSpeed)
    }

    actual fun distanceJointGetMotorSpeed(): Float {
        return nativeDistanceJointGetMotorSpeed(handle)
    }

    actual fun distanceJointSetMaxMotorForce(force: Float) {
        nativeDistanceJointSetMaxMotorForce(handle, force)
    }

    actual fun distanceJointGetMaxMotorForce(): Float {
        return nativeDistanceJointGetMaxMotorForce(handle)
    }

    actual fun distanceJointGetMotorForce(): Float {
        return nativeDistanceJointGetMotorForce(handle)
    }

    // Revolute Joint functions

    actual fun revoluteJointEnableSpring(enabled: Boolean) {
        nativeRevoluteJointEnableSpring(handle, enabled)
    }

    actual fun revoluteJointIsSpringEnabled(): Boolean {
        return nativeRevoluteJointIsSpringEnabled(handle)
    }

    actual fun revoluteJointSetSpringHertz(hertz: Float) {
        nativeRevoluteJointSetSpringHertz(handle, hertz)
    }

    actual fun revoluteJointGetSpringHertz(): Float {
        return nativeRevoluteJointGetSpringHertz(handle)
    }

    actual fun revoluteJointSetSpringDampingRatio(dampingRatio: Float) {
        nativeRevoluteJointSetSpringDampingRatio(handle, dampingRatio)
    }

    actual fun revoluteJointGetSpringDampingRatio(): Float {
        return nativeRevoluteJointGetSpringDampingRatio(handle)
    }

    actual fun revoluteJointSetTargetAngle(angle: Float) {
        nativeRevoluteJointSetTargetAngle(handle, angle)
    }

    actual fun revoluteJointGetTargetAngle(): Float {
        return nativeRevoluteJointGetTargetAngle(handle)
    }

    actual fun revoluteJointGetAngle(): Float {
        return nativeRevoluteJointGetAngle(handle)
    }

    actual fun revoluteJointEnableLimit(enabled: Boolean) {
        nativeRevoluteJointEnableLimit(handle, enabled)
    }

    actual fun revoluteJointIsLimitEnabled(): Boolean {
        return nativeRevoluteJointIsLimitEnabled(handle)
    }

    actual fun revoluteJointGetLowerLimit(): Float {
        return nativeRevoluteJointGetLowerLimit(handle)
    }

    actual fun revoluteJointGetUpperLimit(): Float {
        return nativeRevoluteJointGetUpperLimit(handle)
    }

    actual fun revoluteJointSetLimits(lower: Float, upper: Float) {
        nativeRevoluteJointSetLimits(handle, lower, upper)
    }

    actual fun revoluteJointEnableMotor(enabled: Boolean) {
        nativeRevoluteJointEnableMotor(handle, enabled)
    }

    actual fun revoluteJointIsMotorEnabled(): Boolean {
        return nativeRevoluteJointIsMotorEnabled(handle)
    }

    actual fun revoluteJointSetMotorSpeed(motorSpeed: Float) {
        nativeRevoluteJointSetMotorSpeed(handle, motorSpeed)
    }

    actual fun revoluteJointGetMotorSpeed(): Float {
        return nativeRevoluteJointGetMotorSpeed(handle)
    }

    actual fun revoluteJointGetMotorTorque(): Float {
        return nativeRevoluteJointGetMotorTorque(handle)
    }

    actual fun revoluteJointSetMaxMotorTorque(torque: Float) {
        nativeRevoluteJointSetMaxMotorTorque(handle, torque)
    }

    actual fun revoluteJointGetMaxMotorTorque(): Float {
        return nativeRevoluteJointGetMaxMotorTorque(handle)
    }

    // Prismatic Joint functions

    actual fun prismaticJointEnableSpring(enabled: Boolean) {
        nativePrismaticJointEnableSpring(handle, enabled)
    }

    actual fun prismaticJointIsSpringEnabled(): Boolean {
        return nativePrismaticJointIsSpringEnabled(handle)
    }

    actual fun prismaticJointSetSpringHertz(hertz: Float) {
        nativePrismaticJointSetSpringHertz(handle, hertz)
    }

    actual fun prismaticJointGetSpringHertz(): Float {
        return nativePrismaticJointGetSpringHertz(handle)
    }

    actual fun prismaticJointSetSpringDampingRatio(dampingRatio: Float) {
        nativePrismaticJointSetSpringDampingRatio(handle, dampingRatio)
    }

    actual fun prismaticJointGetSpringDampingRatio(): Float {
        return nativePrismaticJointGetSpringDampingRatio(handle)
    }

    actual fun prismaticJointSetTargetTranslation(translation: Float) {
        nativePrismaticJointSetTargetTranslation(handle, translation)
    }

    actual fun prismaticJointGetTargetTranslation(): Float {
        return nativePrismaticJointGetTargetTranslation(handle)
    }

    actual fun prismaticJointEnableLimit(enabled: Boolean) {
        nativePrismaticJointEnableLimit(handle, enabled)
    }

    actual fun prismaticJointIsLimitEnabled(): Boolean {
        return nativePrismaticJointIsLimitEnabled(handle)
    }

    actual fun prismaticJointGetLowerLimit(): Float {
        return nativePrismaticJointGetLowerLimit(handle)
    }

    actual fun prismaticJointGetUpperLimit(): Float {
        return nativePrismaticJointGetUpperLimit(handle)
    }

    actual fun prismaticJointSetLimits(lower: Float, upper: Float) {
        nativePrismaticJointSetLimits(handle, lower, upper)
    }

    actual fun prismaticJointEnableMotor(enabled: Boolean) {
        nativePrismaticJointEnableMotor(handle, enabled)
    }

    actual fun prismaticJointIsMotorEnabled(): Boolean {
        return nativePrismaticJointIsMotorEnabled(handle)
    }

    actual fun prismaticJointSetMotorSpeed(motorSpeed: Float) {
        nativePrismaticJointSetMotorSpeed(handle, motorSpeed)
    }

    actual fun prismaticJointGetMotorSpeed(): Float {
        return nativePrismaticJointGetMotorSpeed(handle)
    }

    actual fun prismaticJointSetMaxMotorForce(force: Float) {
        nativePrismaticJointSetMaxMotorForce(handle, force)
    }

    actual fun prismaticJointGetMaxMotorForce(): Float {
        return nativePrismaticJointGetMaxMotorForce(handle)
    }

    actual fun prismaticJointGetMotorForce(): Float {
        return nativePrismaticJointGetMotorForce(handle)
    }

    actual fun prismaticJointGetTranslation(): Float {
        return nativePrismaticJointGetTranslation(handle)
    }

    actual fun prismaticJointGetSpeed(): Float {
        return nativePrismaticJointGetSpeed(handle)
    }

    // Weld Joint functions

    actual fun weldJointSetLinearHertz(hertz: Float) {
        nativeWeldJointSetLinearHertz(handle, hertz)
    }

    actual fun weldJointGetLinearHertz(): Float {
        return nativeWeldJointGetLinearHertz(handle)
    }

    actual fun weldJointSetLinearDampingRatio(dampingRatio: Float) {
        nativeWeldJointSetLinearDampingRatio(handle, dampingRatio)
    }

    actual fun weldJointGetLinearDampingRatio(): Float {
        return nativeWeldJointGetLinearDampingRatio(handle)
    }

    actual fun weldJointSetAngularHertz(hertz: Float) {
        nativeWeldJointSetAngularHertz(handle, hertz)
    }

    actual fun weldJointGetAngularHertz(): Float {
        return nativeWeldJointGetAngularHertz(handle)
    }

    actual fun weldJointSetAngularDampingRatio(dampingRatio: Float) {
        nativeWeldJointSetAngularDampingRatio(handle, dampingRatio)
    }

    actual fun weldJointGetAngularDampingRatio(): Float {
        return nativeWeldJointGetAngularDampingRatio(handle)
    }

    // Motor Joint functions

    actual fun motorJointSetLinearOffset(offset: Vec2) {
        nativeMotorJointSetLinearOffset(handle, offset.x, offset.y)
    }

    actual fun motorJointGetLinearOffset(): Vec2 {
        val result = FloatArray(2)
        nativeMotorJointGetLinearOffset(handle, result)
        return Vec2(result[0], result[1])
    }

    actual fun motorJointSetAngularOffset(angularOffset: Float) {
        nativeMotorJointSetAngularOffset(handle, angularOffset)
    }

    actual fun motorJointGetAngularOffset(): Float {
        return nativeMotorJointGetAngularOffset(handle)
    }

    actual fun motorJointSetMaxForce(maxForce: Float) {
        nativeMotorJointSetMaxForce(handle, maxForce)
    }

    actual fun motorJointGetMaxForce(): Float {
        return nativeMotorJointGetMaxForce(handle)
    }

    actual fun motorJointSetMaxTorque(maxTorque: Float) {
        nativeMotorJointSetMaxTorque(handle, maxTorque)
    }

    actual fun motorJointGetMaxTorque(): Float {
        return nativeMotorJointGetMaxTorque(handle)
    }

    actual fun motorJointSetCorrectionFactor(correctionFactor: Float) {
        nativeMotorJointSetCorrectionFactor(handle, correctionFactor)
    }

    actual fun motorJointGetCorrectionFactor(): Float {
        return nativeMotorJointGetCorrectionFactor(handle)
    }

    // Mouse Joint functions

    actual fun mouseJointSetTarget(target: Vec2) {
        nativeMouseJointSetTarget(handle, target.x, target.y)
    }

    actual fun mouseJointGetTarget(): Vec2 {
        val result = FloatArray(2)
        nativeMouseJointGetTarget(handle, result)
        return Vec2(result[0], result[1])
    }

    actual fun mouseJointSetSpringHertz(hertz: Float) {
        nativeMouseJointSetSpringHertz(handle, hertz)
    }

    actual fun mouseJointGetSpringHertz(): Float {
        return nativeMouseJointGetSpringHertz(handle)
    }

    actual fun mouseJointSetSpringDampingRatio(dampingRatio: Float) {
        nativeMouseJointSetSpringDampingRatio(handle, dampingRatio)
    }

    actual fun mouseJointGetSpringDampingRatio(): Float {
        return nativeMouseJointGetSpringDampingRatio(handle)
    }

    actual fun mouseJointSetMaxForce(maxForce: Float) {
        nativeMouseJointSetMaxForce(handle, maxForce)
    }

    actual fun mouseJointGetMaxForce(): Float {
        return nativeMouseJointGetMaxForce(handle)
    }

    // Wheel Joint functions

    actual fun wheelJointEnableSpring(enabled: Boolean) {
        nativeWheelJointEnableSpring(handle, enabled)
    }

    actual fun wheelJointIsSpringEnabled(): Boolean {
        return nativeWheelJointIsSpringEnabled(handle)
    }

    actual fun wheelJointSetSpringHertz(hertz: Float) {
        nativeWheelJointSetSpringHertz(handle, hertz)
    }

    actual fun wheelJointGetSpringHertz(): Float {
        return nativeWheelJointGetSpringHertz(handle)
    }

    actual fun wheelJointSetSpringDampingRatio(dampingRatio: Float) {
        nativeWheelJointSetSpringDampingRatio(handle, dampingRatio)
    }

    actual fun wheelJointGetSpringDampingRatio(): Float {
        return nativeWheelJointGetSpringDampingRatio(handle)
    }

    actual fun wheelJointEnableLimit(enabled: Boolean) {
        nativeWheelJointEnableLimit(handle, enabled)
    }

    actual fun wheelJointIsLimitEnabled(): Boolean {
        return nativeWheelJointIsLimitEnabled(handle)
    }

    actual fun wheelJointGetLowerLimit(): Float {
        return nativeWheelJointGetLowerLimit(handle)
    }

    actual fun wheelJointGetUpperLimit(): Float {
        return nativeWheelJointGetUpperLimit(handle)
    }

    actual fun wheelJointSetLimits(lower: Float, upper: Float) {
        nativeWheelJointSetLimits(handle, lower, upper)
    }

    actual fun wheelJointEnableMotor(enabled: Boolean) {
        nativeWheelJointEnableMotor(handle, enabled)
    }

    actual fun wheelJointIsMotorEnabled(): Boolean {
        return nativeWheelJointIsMotorEnabled(handle)
    }

    actual fun wheelJointSetMotorSpeed(motorSpeed: Float) {
        nativeWheelJointSetMotorSpeed(handle, motorSpeed)
    }

    actual fun wheelJointGetMotorSpeed(): Float {
        return nativeWheelJointGetMotorSpeed(handle)
    }

    actual fun wheelJointSetMaxMotorTorque(torque: Float) {
        nativeWheelJointSetMaxMotorTorque(handle, torque)
    }

    actual fun wheelJointGetMaxMotorTorque(): Float {
        return nativeWheelJointGetMaxMotorTorque(handle)
    }

    actual fun wheelJointGetMotorTorque(): Float {
        return nativeWheelJointGetMotorTorque(handle)
    }

    companion object {
        // Generic joint natives
        @JvmStatic
        private external fun nativeIsValid(handle: Long): Boolean

        @JvmStatic
        private external fun nativeGetType(handle: Long): Int

        @JvmStatic
        private external fun nativeGetBodyA(handle: Long): Long

        @JvmStatic
        private external fun nativeGetBodyB(handle: Long): Long

        @JvmStatic
        private external fun nativeGetLocalAnchorA(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeSetLocalAnchorA(handle: Long, x: Float, y: Float)

        @JvmStatic
        private external fun nativeGetLocalAnchorB(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeSetLocalAnchorB(handle: Long, x: Float, y: Float)

        @JvmStatic
        private external fun nativeGetReferenceAngle(handle: Long): Float

        @JvmStatic
        private external fun nativeSetReferenceAngle(handle: Long, angle: Float)

        @JvmStatic
        private external fun nativeGetLocalAxisA(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeSetLocalAxisA(handle: Long, x: Float, y: Float)

        @JvmStatic
        private external fun nativeGetCollideConnected(handle: Long): Boolean

        @JvmStatic
        private external fun nativeSetCollideConnected(handle: Long, collide: Boolean)

        @JvmStatic
        private external fun nativeWakeBodies(handle: Long)

        @JvmStatic
        private external fun nativeGetConstraintForce(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeGetConstraintTorque(handle: Long): Float

        @JvmStatic
        private external fun nativeGetLinearSeparation(handle: Long): Float

        @JvmStatic
        private external fun nativeGetAngularSeparation(handle: Long): Float

        // Distance Joint natives
        @JvmStatic
        private external fun nativeDistanceJointSetLength(handle: Long, length: Float)

        @JvmStatic
        private external fun nativeDistanceJointGetLength(handle: Long): Float

        @JvmStatic
        private external fun nativeDistanceJointEnableSpring(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeDistanceJointIsSpringEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeDistanceJointSetSpringHertz(handle: Long, hertz: Float)

        @JvmStatic
        private external fun nativeDistanceJointGetSpringHertz(handle: Long): Float

        @JvmStatic
        private external fun nativeDistanceJointSetSpringDampingRatio(handle: Long, dampingRatio: Float)

        @JvmStatic
        private external fun nativeDistanceJointGetSpringDampingRatio(handle: Long): Float

        @JvmStatic
        private external fun nativeDistanceJointEnableLimit(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeDistanceJointIsLimitEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeDistanceJointSetLengthRange(handle: Long, minLength: Float, maxLength: Float)

        @JvmStatic
        private external fun nativeDistanceJointGetMinLength(handle: Long): Float

        @JvmStatic
        private external fun nativeDistanceJointGetMaxLength(handle: Long): Float

        @JvmStatic
        private external fun nativeDistanceJointGetCurrentLength(handle: Long): Float

        @JvmStatic
        private external fun nativeDistanceJointEnableMotor(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeDistanceJointIsMotorEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeDistanceJointSetMotorSpeed(handle: Long, motorSpeed: Float)

        @JvmStatic
        private external fun nativeDistanceJointGetMotorSpeed(handle: Long): Float

        @JvmStatic
        private external fun nativeDistanceJointSetMaxMotorForce(handle: Long, force: Float)

        @JvmStatic
        private external fun nativeDistanceJointGetMaxMotorForce(handle: Long): Float

        @JvmStatic
        private external fun nativeDistanceJointGetMotorForce(handle: Long): Float

        // Revolute Joint natives
        @JvmStatic
        private external fun nativeRevoluteJointEnableSpring(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeRevoluteJointIsSpringEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeRevoluteJointSetSpringHertz(handle: Long, hertz: Float)

        @JvmStatic
        private external fun nativeRevoluteJointGetSpringHertz(handle: Long): Float

        @JvmStatic
        private external fun nativeRevoluteJointSetSpringDampingRatio(handle: Long, dampingRatio: Float)

        @JvmStatic
        private external fun nativeRevoluteJointGetSpringDampingRatio(handle: Long): Float

        @JvmStatic
        private external fun nativeRevoluteJointSetTargetAngle(handle: Long, angle: Float)

        @JvmStatic
        private external fun nativeRevoluteJointGetTargetAngle(handle: Long): Float

        @JvmStatic
        private external fun nativeRevoluteJointGetAngle(handle: Long): Float

        @JvmStatic
        private external fun nativeRevoluteJointEnableLimit(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeRevoluteJointIsLimitEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeRevoluteJointGetLowerLimit(handle: Long): Float

        @JvmStatic
        private external fun nativeRevoluteJointGetUpperLimit(handle: Long): Float

        @JvmStatic
        private external fun nativeRevoluteJointSetLimits(handle: Long, lower: Float, upper: Float)

        @JvmStatic
        private external fun nativeRevoluteJointEnableMotor(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeRevoluteJointIsMotorEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeRevoluteJointSetMotorSpeed(handle: Long, motorSpeed: Float)

        @JvmStatic
        private external fun nativeRevoluteJointGetMotorSpeed(handle: Long): Float

        @JvmStatic
        private external fun nativeRevoluteJointGetMotorTorque(handle: Long): Float

        @JvmStatic
        private external fun nativeRevoluteJointSetMaxMotorTorque(handle: Long, torque: Float)

        @JvmStatic
        private external fun nativeRevoluteJointGetMaxMotorTorque(handle: Long): Float

        // Prismatic Joint natives
        @JvmStatic
        private external fun nativePrismaticJointEnableSpring(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativePrismaticJointIsSpringEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativePrismaticJointSetSpringHertz(handle: Long, hertz: Float)

        @JvmStatic
        private external fun nativePrismaticJointGetSpringHertz(handle: Long): Float

        @JvmStatic
        private external fun nativePrismaticJointSetSpringDampingRatio(handle: Long, dampingRatio: Float)

        @JvmStatic
        private external fun nativePrismaticJointGetSpringDampingRatio(handle: Long): Float

        @JvmStatic
        private external fun nativePrismaticJointSetTargetTranslation(handle: Long, translation: Float)

        @JvmStatic
        private external fun nativePrismaticJointGetTargetTranslation(handle: Long): Float

        @JvmStatic
        private external fun nativePrismaticJointEnableLimit(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativePrismaticJointIsLimitEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativePrismaticJointGetLowerLimit(handle: Long): Float

        @JvmStatic
        private external fun nativePrismaticJointGetUpperLimit(handle: Long): Float

        @JvmStatic
        private external fun nativePrismaticJointSetLimits(handle: Long, lower: Float, upper: Float)

        @JvmStatic
        private external fun nativePrismaticJointEnableMotor(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativePrismaticJointIsMotorEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativePrismaticJointSetMotorSpeed(handle: Long, motorSpeed: Float)

        @JvmStatic
        private external fun nativePrismaticJointGetMotorSpeed(handle: Long): Float

        @JvmStatic
        private external fun nativePrismaticJointSetMaxMotorForce(handle: Long, force: Float)

        @JvmStatic
        private external fun nativePrismaticJointGetMaxMotorForce(handle: Long): Float

        @JvmStatic
        private external fun nativePrismaticJointGetMotorForce(handle: Long): Float

        @JvmStatic
        private external fun nativePrismaticJointGetTranslation(handle: Long): Float

        @JvmStatic
        private external fun nativePrismaticJointGetSpeed(handle: Long): Float

        // Weld Joint natives
        @JvmStatic
        private external fun nativeWeldJointSetLinearHertz(handle: Long, hertz: Float)

        @JvmStatic
        private external fun nativeWeldJointGetLinearHertz(handle: Long): Float

        @JvmStatic
        private external fun nativeWeldJointSetLinearDampingRatio(handle: Long, dampingRatio: Float)

        @JvmStatic
        private external fun nativeWeldJointGetLinearDampingRatio(handle: Long): Float

        @JvmStatic
        private external fun nativeWeldJointSetAngularHertz(handle: Long, hertz: Float)

        @JvmStatic
        private external fun nativeWeldJointGetAngularHertz(handle: Long): Float

        @JvmStatic
        private external fun nativeWeldJointSetAngularDampingRatio(handle: Long, dampingRatio: Float)

        @JvmStatic
        private external fun nativeWeldJointGetAngularDampingRatio(handle: Long): Float

        // Motor Joint natives
        @JvmStatic
        private external fun nativeMotorJointSetLinearOffset(handle: Long, x: Float, y: Float)

        @JvmStatic
        private external fun nativeMotorJointGetLinearOffset(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeMotorJointSetAngularOffset(handle: Long, angularOffset: Float)

        @JvmStatic
        private external fun nativeMotorJointGetAngularOffset(handle: Long): Float

        @JvmStatic
        private external fun nativeMotorJointSetMaxForce(handle: Long, maxForce: Float)

        @JvmStatic
        private external fun nativeMotorJointGetMaxForce(handle: Long): Float

        @JvmStatic
        private external fun nativeMotorJointSetMaxTorque(handle: Long, maxTorque: Float)

        @JvmStatic
        private external fun nativeMotorJointGetMaxTorque(handle: Long): Float

        @JvmStatic
        private external fun nativeMotorJointSetCorrectionFactor(handle: Long, correctionFactor: Float)

        @JvmStatic
        private external fun nativeMotorJointGetCorrectionFactor(handle: Long): Float

        // Mouse Joint natives
        @JvmStatic
        private external fun nativeMouseJointSetTarget(handle: Long, x: Float, y: Float)

        @JvmStatic
        private external fun nativeMouseJointGetTarget(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeMouseJointSetSpringHertz(handle: Long, hertz: Float)

        @JvmStatic
        private external fun nativeMouseJointGetSpringHertz(handle: Long): Float

        @JvmStatic
        private external fun nativeMouseJointSetSpringDampingRatio(handle: Long, dampingRatio: Float)

        @JvmStatic
        private external fun nativeMouseJointGetSpringDampingRatio(handle: Long): Float

        @JvmStatic
        private external fun nativeMouseJointSetMaxForce(handle: Long, maxForce: Float)

        @JvmStatic
        private external fun nativeMouseJointGetMaxForce(handle: Long): Float

        // Wheel Joint natives
        @JvmStatic
        private external fun nativeWheelJointEnableSpring(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeWheelJointIsSpringEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeWheelJointSetSpringHertz(handle: Long, hertz: Float)

        @JvmStatic
        private external fun nativeWheelJointGetSpringHertz(handle: Long): Float

        @JvmStatic
        private external fun nativeWheelJointSetSpringDampingRatio(handle: Long, dampingRatio: Float)

        @JvmStatic
        private external fun nativeWheelJointGetSpringDampingRatio(handle: Long): Float

        @JvmStatic
        private external fun nativeWheelJointEnableLimit(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeWheelJointIsLimitEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeWheelJointGetLowerLimit(handle: Long): Float

        @JvmStatic
        private external fun nativeWheelJointGetUpperLimit(handle: Long): Float

        @JvmStatic
        private external fun nativeWheelJointSetLimits(handle: Long, lower: Float, upper: Float)

        @JvmStatic
        private external fun nativeWheelJointEnableMotor(handle: Long, enabled: Boolean)

        @JvmStatic
        private external fun nativeWheelJointIsMotorEnabled(handle: Long): Boolean

        @JvmStatic
        private external fun nativeWheelJointSetMotorSpeed(handle: Long, motorSpeed: Float)

        @JvmStatic
        private external fun nativeWheelJointGetMotorSpeed(handle: Long): Float

        @JvmStatic
        private external fun nativeWheelJointSetMaxMotorTorque(handle: Long, torque: Float)

        @JvmStatic
        private external fun nativeWheelJointGetMaxMotorTorque(handle: Long): Float

        @JvmStatic
        private external fun nativeWheelJointGetMotorTorque(handle: Long): Float

        @JvmStatic
        private external fun nativeGetWorld(handle: Long): Int

        @JvmStatic
        private external fun nativeGetUserData(handle: Long): Long

        @JvmStatic
        private external fun nativeSetUserData(handle: Long, userData: Long)

        @JvmStatic
        private external fun nativeGetConstraintTuning(handle: Long, result: FloatArray)

        @JvmStatic
        private external fun nativeSetConstraintTuning(handle: Long, hertz: Float, dampingRatio: Float)
    }
}
