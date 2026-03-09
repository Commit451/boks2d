#include <jni.h>
#include <box2d/box2d.h>
#include <cstdint>

extern "C" {

// ============================================================================
// Joint functions
// ============================================================================

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetType(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2JointType type = b2Joint_GetType(jointId);

    // Map Box2D joint types to our JointType enum order:
    // Distance=0, Motor=1, Mouse=2, Prismatic=3, Revolute=4, Weld=5, Wheel=6
    switch (type) {
        case b2_distanceJoint: return 0;
        case b2_motorJoint: return 1;
        case b2_mouseJoint: return 2;
        case b2_prismaticJoint: return 3;
        case b2_revoluteJoint: return 4;
        case b2_weldJoint: return 5;
        case b2_wheelJoint: return 6;
        default: return -1;
    }
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetLocalAnchorA(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Vec2 anchor = b2Joint_GetLocalAnchorA(jointId);

    jfloat buf[2] = { anchor.x, anchor.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetLocalAnchorB(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Vec2 anchor = b2Joint_GetLocalAnchorB(jointId);

    jfloat buf[2] = { anchor.x, anchor.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeSetLocalAnchorA(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat x, jfloat y
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Joint_SetLocalAnchorA(jointId, {x, y});
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeSetLocalAnchorB(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat x, jfloat y
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Joint_SetLocalAnchorB(jointId, {x, y});
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetCollideConnected(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2Joint_GetCollideConnected(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeSetCollideConnected(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean collide
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Joint_SetCollideConnected(jointId, collide);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWakeBodies(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Joint_WakeBodies(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetConstraintForce(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Vec2 force = b2Joint_GetConstraintForce(jointId);

    jfloat buf[2] = { force.x, force.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetConstraintTorque(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2Joint_GetConstraintTorque(jointId);
}

// ============================================================================
// Additional Joint functions (generic)
// ============================================================================

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeIsValid(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2Joint_IsValid(jointId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetBodyA(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2BodyId bodyId = b2Joint_GetBodyA(jointId);
    return (jlong)b2StoreBodyId(bodyId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetBodyB(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2BodyId bodyId = b2Joint_GetBodyB(jointId);
    return (jlong)b2StoreBodyId(bodyId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetReferenceAngle(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2Joint_GetReferenceAngle(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeSetReferenceAngle(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat angle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Joint_SetReferenceAngle(jointId, angle);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetLocalAxisA(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Vec2 axis = b2Joint_GetLocalAxisA(jointId);
    jfloat buf[2] = { axis.x, axis.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeSetLocalAxisA(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat x, jfloat y
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Joint_SetLocalAxisA(jointId, {x, y});
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetLinearSeparation(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2Joint_GetLinearSeparation(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetAngularSeparation(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2Joint_GetAngularSeparation(jointId);
}

// ============================================================================
// Distance Joint functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointSetLength(
    JNIEnv* env, jclass clazz, jlong handle, jfloat length
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2DistanceJoint_SetLength(jointId, length);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointGetLength(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_GetLength(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointEnableSpring(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2DistanceJoint_EnableSpring(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointIsSpringEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_IsSpringEnabled(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointSetSpringHertz(
    JNIEnv* env, jclass clazz, jlong handle, jfloat hertz
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2DistanceJoint_SetSpringHertz(jointId, hertz);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointGetSpringHertz(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_GetSpringHertz(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointSetSpringDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle, jfloat dampingRatio
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2DistanceJoint_SetSpringDampingRatio(jointId, dampingRatio);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointGetSpringDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_GetSpringDampingRatio(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointEnableLimit(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2DistanceJoint_EnableLimit(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointIsLimitEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_IsLimitEnabled(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointSetLengthRange(
    JNIEnv* env, jclass clazz, jlong handle, jfloat minLength, jfloat maxLength
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2DistanceJoint_SetLengthRange(jointId, minLength, maxLength);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointGetMinLength(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_GetMinLength(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointGetMaxLength(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_GetMaxLength(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointGetCurrentLength(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_GetCurrentLength(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointEnableMotor(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2DistanceJoint_EnableMotor(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointIsMotorEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_IsMotorEnabled(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointSetMotorSpeed(
    JNIEnv* env, jclass clazz, jlong handle, jfloat motorSpeed
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2DistanceJoint_SetMotorSpeed(jointId, motorSpeed);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointGetMotorSpeed(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_GetMotorSpeed(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointSetMaxMotorForce(
    JNIEnv* env, jclass clazz, jlong handle, jfloat force
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2DistanceJoint_SetMaxMotorForce(jointId, force);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointGetMaxMotorForce(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_GetMaxMotorForce(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeDistanceJointGetMotorForce(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2DistanceJoint_GetMotorForce(jointId);
}

// ============================================================================
// Revolute Joint functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointEnableSpring(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2RevoluteJoint_EnableSpring(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointIsSpringEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_IsSpringEnabled(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointSetSpringHertz(
    JNIEnv* env, jclass clazz, jlong handle, jfloat hertz
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2RevoluteJoint_SetSpringHertz(jointId, hertz);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointGetSpringHertz(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_GetSpringHertz(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointSetSpringDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle, jfloat dampingRatio
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2RevoluteJoint_SetSpringDampingRatio(jointId, dampingRatio);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointGetSpringDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_GetSpringDampingRatio(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointSetTargetAngle(
    JNIEnv* env, jclass clazz, jlong handle, jfloat angle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2RevoluteJoint_SetTargetAngle(jointId, angle);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointGetTargetAngle(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_GetTargetAngle(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointGetAngle(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_GetAngle(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointEnableLimit(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2RevoluteJoint_EnableLimit(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointIsLimitEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_IsLimitEnabled(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointGetLowerLimit(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_GetLowerLimit(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointGetUpperLimit(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_GetUpperLimit(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointSetLimits(
    JNIEnv* env, jclass clazz, jlong handle, jfloat lower, jfloat upper
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2RevoluteJoint_SetLimits(jointId, lower, upper);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointEnableMotor(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2RevoluteJoint_EnableMotor(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointIsMotorEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_IsMotorEnabled(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointSetMotorSpeed(
    JNIEnv* env, jclass clazz, jlong handle, jfloat motorSpeed
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2RevoluteJoint_SetMotorSpeed(jointId, motorSpeed);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointGetMotorSpeed(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_GetMotorSpeed(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointGetMotorTorque(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_GetMotorTorque(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointSetMaxMotorTorque(
    JNIEnv* env, jclass clazz, jlong handle, jfloat torque
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2RevoluteJoint_SetMaxMotorTorque(jointId, torque);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeRevoluteJointGetMaxMotorTorque(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2RevoluteJoint_GetMaxMotorTorque(jointId);
}

// ============================================================================
// Prismatic Joint functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointEnableSpring(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2PrismaticJoint_EnableSpring(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointIsSpringEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_IsSpringEnabled(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointSetSpringHertz(
    JNIEnv* env, jclass clazz, jlong handle, jfloat hertz
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2PrismaticJoint_SetSpringHertz(jointId, hertz);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointGetSpringHertz(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_GetSpringHertz(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointSetSpringDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle, jfloat dampingRatio
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2PrismaticJoint_SetSpringDampingRatio(jointId, dampingRatio);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointGetSpringDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_GetSpringDampingRatio(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointSetTargetTranslation(
    JNIEnv* env, jclass clazz, jlong handle, jfloat translation
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2PrismaticJoint_SetTargetTranslation(jointId, translation);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointGetTargetTranslation(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_GetTargetTranslation(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointEnableLimit(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2PrismaticJoint_EnableLimit(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointIsLimitEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_IsLimitEnabled(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointGetLowerLimit(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_GetLowerLimit(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointGetUpperLimit(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_GetUpperLimit(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointSetLimits(
    JNIEnv* env, jclass clazz, jlong handle, jfloat lower, jfloat upper
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2PrismaticJoint_SetLimits(jointId, lower, upper);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointEnableMotor(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2PrismaticJoint_EnableMotor(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointIsMotorEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_IsMotorEnabled(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointSetMotorSpeed(
    JNIEnv* env, jclass clazz, jlong handle, jfloat motorSpeed
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2PrismaticJoint_SetMotorSpeed(jointId, motorSpeed);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointGetMotorSpeed(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_GetMotorSpeed(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointSetMaxMotorForce(
    JNIEnv* env, jclass clazz, jlong handle, jfloat force
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2PrismaticJoint_SetMaxMotorForce(jointId, force);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointGetMaxMotorForce(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_GetMaxMotorForce(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointGetMotorForce(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_GetMotorForce(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointGetTranslation(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_GetTranslation(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativePrismaticJointGetSpeed(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2PrismaticJoint_GetSpeed(jointId);
}

// ============================================================================
// Weld Joint functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWeldJointSetLinearHertz(
    JNIEnv* env, jclass clazz, jlong handle, jfloat hertz
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WeldJoint_SetLinearHertz(jointId, hertz);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWeldJointGetLinearHertz(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WeldJoint_GetLinearHertz(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWeldJointSetLinearDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle, jfloat dampingRatio
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WeldJoint_SetLinearDampingRatio(jointId, dampingRatio);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWeldJointGetLinearDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WeldJoint_GetLinearDampingRatio(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWeldJointSetAngularHertz(
    JNIEnv* env, jclass clazz, jlong handle, jfloat hertz
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WeldJoint_SetAngularHertz(jointId, hertz);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWeldJointGetAngularHertz(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WeldJoint_GetAngularHertz(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWeldJointSetAngularDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle, jfloat dampingRatio
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WeldJoint_SetAngularDampingRatio(jointId, dampingRatio);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWeldJointGetAngularDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WeldJoint_GetAngularDampingRatio(jointId);
}

// ============================================================================
// Motor Joint functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMotorJointSetLinearOffset(
    JNIEnv* env, jclass clazz, jlong handle, jfloat x, jfloat y
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2MotorJoint_SetLinearOffset(jointId, {x, y});
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMotorJointGetLinearOffset(
    JNIEnv* env, jclass clazz, jlong handle, jfloatArray result
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Vec2 offset = b2MotorJoint_GetLinearOffset(jointId);
    jfloat buf[2] = { offset.x, offset.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMotorJointSetAngularOffset(
    JNIEnv* env, jclass clazz, jlong handle, jfloat angularOffset
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2MotorJoint_SetAngularOffset(jointId, angularOffset);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMotorJointGetAngularOffset(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2MotorJoint_GetAngularOffset(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMotorJointSetMaxForce(
    JNIEnv* env, jclass clazz, jlong handle, jfloat maxForce
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2MotorJoint_SetMaxForce(jointId, maxForce);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMotorJointGetMaxForce(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2MotorJoint_GetMaxForce(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMotorJointSetMaxTorque(
    JNIEnv* env, jclass clazz, jlong handle, jfloat maxTorque
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2MotorJoint_SetMaxTorque(jointId, maxTorque);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMotorJointGetMaxTorque(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2MotorJoint_GetMaxTorque(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMotorJointSetCorrectionFactor(
    JNIEnv* env, jclass clazz, jlong handle, jfloat correctionFactor
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2MotorJoint_SetCorrectionFactor(jointId, correctionFactor);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMotorJointGetCorrectionFactor(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2MotorJoint_GetCorrectionFactor(jointId);
}

// ============================================================================
// Mouse Joint functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMouseJointSetTarget(
    JNIEnv* env, jclass clazz, jlong handle, jfloat x, jfloat y
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2MouseJoint_SetTarget(jointId, {x, y});
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMouseJointGetTarget(
    JNIEnv* env, jclass clazz, jlong handle, jfloatArray result
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Vec2 target = b2MouseJoint_GetTarget(jointId);
    jfloat buf[2] = { target.x, target.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMouseJointSetSpringHertz(
    JNIEnv* env, jclass clazz, jlong handle, jfloat hertz
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2MouseJoint_SetSpringHertz(jointId, hertz);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMouseJointGetSpringHertz(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2MouseJoint_GetSpringHertz(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMouseJointSetSpringDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle, jfloat dampingRatio
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2MouseJoint_SetSpringDampingRatio(jointId, dampingRatio);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMouseJointGetSpringDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2MouseJoint_GetSpringDampingRatio(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMouseJointSetMaxForce(
    JNIEnv* env, jclass clazz, jlong handle, jfloat maxForce
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2MouseJoint_SetMaxForce(jointId, maxForce);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeMouseJointGetMaxForce(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2MouseJoint_GetMaxForce(jointId);
}

// ============================================================================
// Wheel Joint functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointEnableSpring(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WheelJoint_EnableSpring(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointIsSpringEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WheelJoint_IsSpringEnabled(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointSetSpringHertz(
    JNIEnv* env, jclass clazz, jlong handle, jfloat hertz
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WheelJoint_SetSpringHertz(jointId, hertz);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointGetSpringHertz(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WheelJoint_GetSpringHertz(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointSetSpringDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle, jfloat dampingRatio
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WheelJoint_SetSpringDampingRatio(jointId, dampingRatio);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointGetSpringDampingRatio(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WheelJoint_GetSpringDampingRatio(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointEnableLimit(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WheelJoint_EnableLimit(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointIsLimitEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WheelJoint_IsLimitEnabled(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointGetLowerLimit(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WheelJoint_GetLowerLimit(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointGetUpperLimit(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WheelJoint_GetUpperLimit(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointSetLimits(
    JNIEnv* env, jclass clazz, jlong handle, jfloat lower, jfloat upper
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WheelJoint_SetLimits(jointId, lower, upper);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointEnableMotor(
    JNIEnv* env, jclass clazz, jlong handle, jboolean enabled
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WheelJoint_EnableMotor(jointId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointIsMotorEnabled(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WheelJoint_IsMotorEnabled(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointSetMotorSpeed(
    JNIEnv* env, jclass clazz, jlong handle, jfloat motorSpeed
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WheelJoint_SetMotorSpeed(jointId, motorSpeed);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointGetMotorSpeed(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WheelJoint_GetMotorSpeed(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointSetMaxMotorTorque(
    JNIEnv* env, jclass clazz, jlong handle, jfloat torque
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WheelJoint_SetMaxMotorTorque(jointId, torque);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointGetMaxMotorTorque(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WheelJoint_GetMaxMotorTorque(jointId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeWheelJointGetMotorTorque(
    JNIEnv* env, jclass clazz, jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    return b2WheelJoint_GetMotorTorque(jointId);
}

// ============================================================================
// Additional Joint functions (world, userData, constraintTuning)
// ============================================================================

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetWorld(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2WorldId worldId = b2Joint_GetWorld(jointId);
    return (jint)b2StoreWorldId(worldId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetUserData(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    void* userData = b2Joint_GetUserData(jointId);
    return (jlong)(intptr_t)userData;
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeSetUserData(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jlong userData
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Joint_SetUserData(jointId, (void*)(intptr_t)userData);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeGetConstraintTuning(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    float hertz, dampingRatio;
    b2Joint_GetConstraintTuning(jointId, &hertz, &dampingRatio);

    jfloat buf[2] = { hertz, dampingRatio };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_joints_Joint_nativeSetConstraintTuning(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat hertz,
    jfloat dampingRatio
) {
    b2JointId jointId = b2LoadJointId((uint64_t)handle);
    b2Joint_SetConstraintTuning(jointId, hertz, dampingRatio);
}

} // extern "C"
