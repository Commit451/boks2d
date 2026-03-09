package io.github.joaomcl.boks2d.joints

import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.core.World
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.native.*
import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
actual class Joint internal constructor(internal val id: CValue<b2JointId>) {

    actual val isValid: Boolean
        get() = b2Joint_IsValid(id)

    actual val type: JointType
        get() = when (b2Joint_GetType(id)) {
            b2JointType.b2_distanceJoint -> JointType.Distance
            b2JointType.b2_motorJoint -> JointType.Motor
            b2JointType.b2_mouseJoint -> JointType.Mouse
            b2JointType.b2_prismaticJoint -> JointType.Prismatic
            b2JointType.b2_revoluteJoint -> JointType.Revolute
            b2JointType.b2_weldJoint -> JointType.Weld
            b2JointType.b2_wheelJoint -> JointType.Wheel
            b2JointType.b2_filterJoint -> JointType.Filter
            else -> JointType.Distance
        }

    actual val bodyA: Body
        get() = Body(b2Joint_GetBodyA(id))

    actual val bodyB: Body
        get() = Body(b2Joint_GetBodyB(id))

    actual var localAnchorA: Vec2
        get() = b2Joint_GetLocalAnchorA(id).useContents { Vec2(x, y) }
        set(value) {
            b2Joint_SetLocalAnchorA(
                id,
                cValue<b2Vec2> { x = value.x; y = value.y }
            )
        }

    actual var localAnchorB: Vec2
        get() = b2Joint_GetLocalAnchorB(id).useContents { Vec2(x, y) }
        set(value) {
            b2Joint_SetLocalAnchorB(
                id,
                cValue<b2Vec2> { x = value.x; y = value.y }
            )
        }

    actual var referenceAngle: Float
        get() = b2Joint_GetReferenceAngle(id)
        set(value) {
            b2Joint_SetReferenceAngle(id, value)
        }

    actual var localAxisA: Vec2
        get() = b2Joint_GetLocalAxisA(id).useContents { Vec2(x, y) }
        set(value) {
            b2Joint_SetLocalAxisA(
                id,
                cValue<b2Vec2> { x = value.x; y = value.y }
            )
        }

    actual var collideConnected: Boolean
        get() = b2Joint_GetCollideConnected(id)
        set(value) {
            b2Joint_SetCollideConnected(id, value)
        }

    actual fun wakeBodies() {
        b2Joint_WakeBodies(id)
    }

    actual val constraintForce: Vec2
        get() = b2Joint_GetConstraintForce(id).useContents { Vec2(x, y) }

    actual val constraintTorque: Float
        get() = b2Joint_GetConstraintTorque(id)

    actual val linearSeparation: Float
        get() = b2Joint_GetLinearSeparation(id)

    actual val angularSeparation: Float
        get() = b2Joint_GetAngularSeparation(id)

    actual val world: World
        get() = World.fromId(b2Joint_GetWorld(id))

    actual var userData: Long
        get() {
            val ptr = b2Joint_GetUserData(id) ?: return 0L
            return ptr.rawValue.toLong()
        }
        set(value) {
            b2Joint_SetUserData(id, value.toCPointer<COpaque>())
        }

    actual fun getConstraintTuning(): Pair<Float, Float> = memScoped {
        val hertz = alloc<FloatVar>()
        val dampingRatio = alloc<FloatVar>()
        b2Joint_GetConstraintTuning(id, hertz.ptr, dampingRatio.ptr)
        Pair(hertz.value, dampingRatio.value)
    }

    actual fun setConstraintTuning(hertz: Float, dampingRatio: Float) {
        b2Joint_SetConstraintTuning(id, hertz, dampingRatio)
    }

    // ========================================================================
    // Distance Joint functions
    // ========================================================================

    actual fun distanceJointSetLength(length: Float) {
        b2DistanceJoint_SetLength(id, length)
    }

    actual fun distanceJointGetLength(): Float {
        return b2DistanceJoint_GetLength(id)
    }

    actual fun distanceJointEnableSpring(enabled: Boolean) {
        b2DistanceJoint_EnableSpring(id, enabled)
    }

    actual fun distanceJointIsSpringEnabled(): Boolean {
        return b2DistanceJoint_IsSpringEnabled(id)
    }

    actual fun distanceJointSetSpringHertz(hertz: Float) {
        b2DistanceJoint_SetSpringHertz(id, hertz)
    }

    actual fun distanceJointGetSpringHertz(): Float {
        return b2DistanceJoint_GetSpringHertz(id)
    }

    actual fun distanceJointSetSpringDampingRatio(dampingRatio: Float) {
        b2DistanceJoint_SetSpringDampingRatio(id, dampingRatio)
    }

    actual fun distanceJointGetSpringDampingRatio(): Float {
        return b2DistanceJoint_GetSpringDampingRatio(id)
    }

    actual fun distanceJointEnableLimit(enabled: Boolean) {
        b2DistanceJoint_EnableLimit(id, enabled)
    }

    actual fun distanceJointIsLimitEnabled(): Boolean {
        return b2DistanceJoint_IsLimitEnabled(id)
    }

    actual fun distanceJointSetLengthRange(minLength: Float, maxLength: Float) {
        b2DistanceJoint_SetLengthRange(id, minLength, maxLength)
    }

    actual fun distanceJointGetMinLength(): Float {
        return b2DistanceJoint_GetMinLength(id)
    }

    actual fun distanceJointGetMaxLength(): Float {
        return b2DistanceJoint_GetMaxLength(id)
    }

    actual fun distanceJointGetCurrentLength(): Float {
        return b2DistanceJoint_GetCurrentLength(id)
    }

    actual fun distanceJointEnableMotor(enabled: Boolean) {
        b2DistanceJoint_EnableMotor(id, enabled)
    }

    actual fun distanceJointIsMotorEnabled(): Boolean {
        return b2DistanceJoint_IsMotorEnabled(id)
    }

    actual fun distanceJointSetMotorSpeed(motorSpeed: Float) {
        b2DistanceJoint_SetMotorSpeed(id, motorSpeed)
    }

    actual fun distanceJointGetMotorSpeed(): Float {
        return b2DistanceJoint_GetMotorSpeed(id)
    }

    actual fun distanceJointSetMaxMotorForce(force: Float) {
        b2DistanceJoint_SetMaxMotorForce(id, force)
    }

    actual fun distanceJointGetMaxMotorForce(): Float {
        return b2DistanceJoint_GetMaxMotorForce(id)
    }

    actual fun distanceJointGetMotorForce(): Float {
        return b2DistanceJoint_GetMotorForce(id)
    }

    // ========================================================================
    // Revolute Joint functions
    // ========================================================================

    actual fun revoluteJointEnableSpring(enabled: Boolean) {
        b2RevoluteJoint_EnableSpring(id, enabled)
    }

    actual fun revoluteJointIsSpringEnabled(): Boolean {
        return b2RevoluteJoint_IsSpringEnabled(id)
    }

    actual fun revoluteJointSetSpringHertz(hertz: Float) {
        b2RevoluteJoint_SetSpringHertz(id, hertz)
    }

    actual fun revoluteJointGetSpringHertz(): Float {
        return b2RevoluteJoint_GetSpringHertz(id)
    }

    actual fun revoluteJointSetSpringDampingRatio(dampingRatio: Float) {
        b2RevoluteJoint_SetSpringDampingRatio(id, dampingRatio)
    }

    actual fun revoluteJointGetSpringDampingRatio(): Float {
        return b2RevoluteJoint_GetSpringDampingRatio(id)
    }

    actual fun revoluteJointSetTargetAngle(angle: Float) {
        b2RevoluteJoint_SetTargetAngle(id, angle)
    }

    actual fun revoluteJointGetTargetAngle(): Float {
        return b2RevoluteJoint_GetTargetAngle(id)
    }

    actual fun revoluteJointGetAngle(): Float {
        return b2RevoluteJoint_GetAngle(id)
    }

    actual fun revoluteJointEnableLimit(enabled: Boolean) {
        b2RevoluteJoint_EnableLimit(id, enabled)
    }

    actual fun revoluteJointIsLimitEnabled(): Boolean {
        return b2RevoluteJoint_IsLimitEnabled(id)
    }

    actual fun revoluteJointGetLowerLimit(): Float {
        return b2RevoluteJoint_GetLowerLimit(id)
    }

    actual fun revoluteJointGetUpperLimit(): Float {
        return b2RevoluteJoint_GetUpperLimit(id)
    }

    actual fun revoluteJointSetLimits(lower: Float, upper: Float) {
        b2RevoluteJoint_SetLimits(id, lower, upper)
    }

    actual fun revoluteJointEnableMotor(enabled: Boolean) {
        b2RevoluteJoint_EnableMotor(id, enabled)
    }

    actual fun revoluteJointIsMotorEnabled(): Boolean {
        return b2RevoluteJoint_IsMotorEnabled(id)
    }

    actual fun revoluteJointSetMotorSpeed(motorSpeed: Float) {
        b2RevoluteJoint_SetMotorSpeed(id, motorSpeed)
    }

    actual fun revoluteJointGetMotorSpeed(): Float {
        return b2RevoluteJoint_GetMotorSpeed(id)
    }

    actual fun revoluteJointGetMotorTorque(): Float {
        return b2RevoluteJoint_GetMotorTorque(id)
    }

    actual fun revoluteJointSetMaxMotorTorque(torque: Float) {
        b2RevoluteJoint_SetMaxMotorTorque(id, torque)
    }

    actual fun revoluteJointGetMaxMotorTorque(): Float {
        return b2RevoluteJoint_GetMaxMotorTorque(id)
    }

    // ========================================================================
    // Prismatic Joint functions
    // ========================================================================

    actual fun prismaticJointEnableSpring(enabled: Boolean) {
        b2PrismaticJoint_EnableSpring(id, enabled)
    }

    actual fun prismaticJointIsSpringEnabled(): Boolean {
        return b2PrismaticJoint_IsSpringEnabled(id)
    }

    actual fun prismaticJointSetSpringHertz(hertz: Float) {
        b2PrismaticJoint_SetSpringHertz(id, hertz)
    }

    actual fun prismaticJointGetSpringHertz(): Float {
        return b2PrismaticJoint_GetSpringHertz(id)
    }

    actual fun prismaticJointSetSpringDampingRatio(dampingRatio: Float) {
        b2PrismaticJoint_SetSpringDampingRatio(id, dampingRatio)
    }

    actual fun prismaticJointGetSpringDampingRatio(): Float {
        return b2PrismaticJoint_GetSpringDampingRatio(id)
    }

    actual fun prismaticJointSetTargetTranslation(translation: Float) {
        b2PrismaticJoint_SetTargetTranslation(id, translation)
    }

    actual fun prismaticJointGetTargetTranslation(): Float {
        return b2PrismaticJoint_GetTargetTranslation(id)
    }

    actual fun prismaticJointEnableLimit(enabled: Boolean) {
        b2PrismaticJoint_EnableLimit(id, enabled)
    }

    actual fun prismaticJointIsLimitEnabled(): Boolean {
        return b2PrismaticJoint_IsLimitEnabled(id)
    }

    actual fun prismaticJointGetLowerLimit(): Float {
        return b2PrismaticJoint_GetLowerLimit(id)
    }

    actual fun prismaticJointGetUpperLimit(): Float {
        return b2PrismaticJoint_GetUpperLimit(id)
    }

    actual fun prismaticJointSetLimits(lower: Float, upper: Float) {
        b2PrismaticJoint_SetLimits(id, lower, upper)
    }

    actual fun prismaticJointEnableMotor(enabled: Boolean) {
        b2PrismaticJoint_EnableMotor(id, enabled)
    }

    actual fun prismaticJointIsMotorEnabled(): Boolean {
        return b2PrismaticJoint_IsMotorEnabled(id)
    }

    actual fun prismaticJointSetMotorSpeed(motorSpeed: Float) {
        b2PrismaticJoint_SetMotorSpeed(id, motorSpeed)
    }

    actual fun prismaticJointGetMotorSpeed(): Float {
        return b2PrismaticJoint_GetMotorSpeed(id)
    }

    actual fun prismaticJointSetMaxMotorForce(force: Float) {
        b2PrismaticJoint_SetMaxMotorForce(id, force)
    }

    actual fun prismaticJointGetMaxMotorForce(): Float {
        return b2PrismaticJoint_GetMaxMotorForce(id)
    }

    actual fun prismaticJointGetMotorForce(): Float {
        return b2PrismaticJoint_GetMotorForce(id)
    }

    actual fun prismaticJointGetTranslation(): Float {
        return b2PrismaticJoint_GetTranslation(id)
    }

    actual fun prismaticJointGetSpeed(): Float {
        return b2PrismaticJoint_GetSpeed(id)
    }

    // ========================================================================
    // Weld Joint functions
    // ========================================================================

    actual fun weldJointSetLinearHertz(hertz: Float) {
        b2WeldJoint_SetLinearHertz(id, hertz)
    }

    actual fun weldJointGetLinearHertz(): Float {
        return b2WeldJoint_GetLinearHertz(id)
    }

    actual fun weldJointSetLinearDampingRatio(dampingRatio: Float) {
        b2WeldJoint_SetLinearDampingRatio(id, dampingRatio)
    }

    actual fun weldJointGetLinearDampingRatio(): Float {
        return b2WeldJoint_GetLinearDampingRatio(id)
    }

    actual fun weldJointSetAngularHertz(hertz: Float) {
        b2WeldJoint_SetAngularHertz(id, hertz)
    }

    actual fun weldJointGetAngularHertz(): Float {
        return b2WeldJoint_GetAngularHertz(id)
    }

    actual fun weldJointSetAngularDampingRatio(dampingRatio: Float) {
        b2WeldJoint_SetAngularDampingRatio(id, dampingRatio)
    }

    actual fun weldJointGetAngularDampingRatio(): Float {
        return b2WeldJoint_GetAngularDampingRatio(id)
    }

    // ========================================================================
    // Motor Joint functions
    // ========================================================================

    actual fun motorJointSetLinearOffset(offset: Vec2) {
        b2MotorJoint_SetLinearOffset(
            id,
            cValue<b2Vec2> { x = offset.x; y = offset.y }
        )
    }

    actual fun motorJointGetLinearOffset(): Vec2 =
        b2MotorJoint_GetLinearOffset(id).useContents { Vec2(x, y) }

    actual fun motorJointSetAngularOffset(angularOffset: Float) {
        b2MotorJoint_SetAngularOffset(id, angularOffset)
    }

    actual fun motorJointGetAngularOffset(): Float {
        return b2MotorJoint_GetAngularOffset(id)
    }

    actual fun motorJointSetMaxForce(maxForce: Float) {
        b2MotorJoint_SetMaxForce(id, maxForce)
    }

    actual fun motorJointGetMaxForce(): Float {
        return b2MotorJoint_GetMaxForce(id)
    }

    actual fun motorJointSetMaxTorque(maxTorque: Float) {
        b2MotorJoint_SetMaxTorque(id, maxTorque)
    }

    actual fun motorJointGetMaxTorque(): Float {
        return b2MotorJoint_GetMaxTorque(id)
    }

    actual fun motorJointSetCorrectionFactor(correctionFactor: Float) {
        b2MotorJoint_SetCorrectionFactor(id, correctionFactor)
    }

    actual fun motorJointGetCorrectionFactor(): Float {
        return b2MotorJoint_GetCorrectionFactor(id)
    }

    // ========================================================================
    // Mouse Joint functions
    // ========================================================================

    actual fun mouseJointSetTarget(target: Vec2) {
        b2MouseJoint_SetTarget(
            id,
            cValue<b2Vec2> { x = target.x; y = target.y }
        )
    }

    actual fun mouseJointGetTarget(): Vec2 =
        b2MouseJoint_GetTarget(id).useContents { Vec2(x, y) }

    actual fun mouseJointSetSpringHertz(hertz: Float) {
        b2MouseJoint_SetSpringHertz(id, hertz)
    }

    actual fun mouseJointGetSpringHertz(): Float {
        return b2MouseJoint_GetSpringHertz(id)
    }

    actual fun mouseJointSetSpringDampingRatio(dampingRatio: Float) {
        b2MouseJoint_SetSpringDampingRatio(id, dampingRatio)
    }

    actual fun mouseJointGetSpringDampingRatio(): Float {
        return b2MouseJoint_GetSpringDampingRatio(id)
    }

    actual fun mouseJointSetMaxForce(maxForce: Float) {
        b2MouseJoint_SetMaxForce(id, maxForce)
    }

    actual fun mouseJointGetMaxForce(): Float {
        return b2MouseJoint_GetMaxForce(id)
    }

    // ========================================================================
    // Wheel Joint functions
    // ========================================================================

    actual fun wheelJointEnableSpring(enabled: Boolean) {
        b2WheelJoint_EnableSpring(id, enabled)
    }

    actual fun wheelJointIsSpringEnabled(): Boolean {
        return b2WheelJoint_IsSpringEnabled(id)
    }

    actual fun wheelJointSetSpringHertz(hertz: Float) {
        b2WheelJoint_SetSpringHertz(id, hertz)
    }

    actual fun wheelJointGetSpringHertz(): Float {
        return b2WheelJoint_GetSpringHertz(id)
    }

    actual fun wheelJointSetSpringDampingRatio(dampingRatio: Float) {
        b2WheelJoint_SetSpringDampingRatio(id, dampingRatio)
    }

    actual fun wheelJointGetSpringDampingRatio(): Float {
        return b2WheelJoint_GetSpringDampingRatio(id)
    }

    actual fun wheelJointEnableLimit(enabled: Boolean) {
        b2WheelJoint_EnableLimit(id, enabled)
    }

    actual fun wheelJointIsLimitEnabled(): Boolean {
        return b2WheelJoint_IsLimitEnabled(id)
    }

    actual fun wheelJointGetLowerLimit(): Float {
        return b2WheelJoint_GetLowerLimit(id)
    }

    actual fun wheelJointGetUpperLimit(): Float {
        return b2WheelJoint_GetUpperLimit(id)
    }

    actual fun wheelJointSetLimits(lower: Float, upper: Float) {
        b2WheelJoint_SetLimits(id, lower, upper)
    }

    actual fun wheelJointEnableMotor(enabled: Boolean) {
        b2WheelJoint_EnableMotor(id, enabled)
    }

    actual fun wheelJointIsMotorEnabled(): Boolean {
        return b2WheelJoint_IsMotorEnabled(id)
    }

    actual fun wheelJointSetMotorSpeed(motorSpeed: Float) {
        b2WheelJoint_SetMotorSpeed(id, motorSpeed)
    }

    actual fun wheelJointGetMotorSpeed(): Float {
        return b2WheelJoint_GetMotorSpeed(id)
    }

    actual fun wheelJointSetMaxMotorTorque(torque: Float) {
        b2WheelJoint_SetMaxMotorTorque(id, torque)
    }

    actual fun wheelJointGetMaxMotorTorque(): Float {
        return b2WheelJoint_GetMaxMotorTorque(id)
    }

    actual fun wheelJointGetMotorTorque(): Float {
        return b2WheelJoint_GetMotorTorque(id)
    }
}
