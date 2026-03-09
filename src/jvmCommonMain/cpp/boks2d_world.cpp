#include <jni.h>
#include <box2d/box2d.h>
#include <box2d/collision.h>
#include <box2d/math_functions.h>
#include <cstring>
#include <cstdint>
#include <unordered_map>
#include <utility>
#include "boks2d_utils.h"

extern "C" {

// ============================================================================
// World functions
// ============================================================================

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCreate(
    JNIEnv* env, jclass clazz,
    jfloat gravityX, jfloat gravityY,
    jfloat restitutionThreshold,
    jfloat hitEventThreshold,
    jfloat contactHertz,
    jfloat contactDampingRatio,
    jfloat maxContactPushSpeed,
    jfloat maximumLinearSpeed,
    jboolean enableSleep,
    jboolean enableContinuous
) {
    b2WorldDef def = b2DefaultWorldDef();
    def.gravity = {gravityX, gravityY};
    def.restitutionThreshold = restitutionThreshold;
    def.hitEventThreshold = hitEventThreshold;
    def.contactHertz = contactHertz;
    def.contactDampingRatio = contactDampingRatio;
    def.maxContactPushSpeed = maxContactPushSpeed;
    def.maximumLinearSpeed = maximumLinearSpeed;
    def.enableSleep = enableSleep;
    def.enableContinuous = enableContinuous;

    b2WorldId worldId = b2CreateWorld(&def);
    return (jint)b2StoreWorldId(worldId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeDestroy(
    JNIEnv* env, jclass clazz,
    jint handle
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2DestroyWorld(worldId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeStep(
    JNIEnv* env, jclass clazz,
    jint handle,
    jfloat timeStep,
    jint subStepCount
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2World_Step(worldId, timeStep, subStepCount);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetGravity(
    JNIEnv* env, jclass clazz,
    jint handle,
    jfloatArray result
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2Vec2 gravity = b2World_GetGravity(worldId);

    jfloat buf[2] = { gravity.x, gravity.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeSetGravity(
    JNIEnv* env, jclass clazz,
    jint handle,
    jfloat x, jfloat y
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2World_SetGravity(worldId, {x, y});
}

// ============================================================================
// Additional World functions
// ============================================================================

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeIsValid(
    JNIEnv* env, jclass clazz,
    jint handle
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    return b2World_IsValid(worldId);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeIsSleepingEnabled(
    JNIEnv* env, jclass clazz,
    jint handle
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    return b2World_IsSleepingEnabled(worldId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeEnableSleeping(
    JNIEnv* env, jclass clazz,
    jint handle,
    jboolean enabled
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2World_EnableSleeping(worldId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeIsContinuousEnabled(
    JNIEnv* env, jclass clazz,
    jint handle
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    return b2World_IsContinuousEnabled(worldId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeEnableContinuous(
    JNIEnv* env, jclass clazz,
    jint handle,
    jboolean enabled
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2World_EnableContinuous(worldId, enabled);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetRestitutionThreshold(
    JNIEnv* env, jclass clazz,
    jint handle
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    return b2World_GetRestitutionThreshold(worldId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeSetRestitutionThreshold(
    JNIEnv* env, jclass clazz,
    jint handle,
    jfloat threshold
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2World_SetRestitutionThreshold(worldId, threshold);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetHitEventThreshold(
    JNIEnv* env, jclass clazz,
    jint handle
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    return b2World_GetHitEventThreshold(worldId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeSetHitEventThreshold(
    JNIEnv* env, jclass clazz,
    jint handle,
    jfloat threshold
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2World_SetHitEventThreshold(worldId, threshold);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetMaximumLinearSpeed(
    JNIEnv* env, jclass clazz,
    jint handle
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    return b2World_GetMaximumLinearSpeed(worldId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeSetMaximumLinearSpeed(
    JNIEnv* env, jclass clazz,
    jint handle,
    jfloat speed
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2World_SetMaximumLinearSpeed(worldId, speed);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeSetContactTuning(
    JNIEnv* env, jclass clazz,
    jint handle,
    jfloat hertz,
    jfloat dampingRatio,
    jfloat pushSpeed
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2World_SetContactTuning(worldId, hertz, dampingRatio, pushSpeed);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeExplode(
    JNIEnv* env, jclass clazz,
    jint handle,
    jfloat posX, jfloat posY,
    jfloat radius, jfloat falloff,
    jfloat impulsePerLength, jlong maskBits
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2ExplosionDef explosionDef = b2DefaultExplosionDef();
    explosionDef.position = {posX, posY};
    explosionDef.radius = radius;
    explosionDef.falloff = falloff;
    explosionDef.impulsePerLength = impulsePerLength;
    explosionDef.maskBits = (uint64_t)maskBits;
    b2World_Explode(worldId, &explosionDef);
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetAwakeBodyCount(
    JNIEnv* env, jclass clazz,
    jint handle
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    return b2World_GetAwakeBodyCount(worldId);
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetBodyMoveEventCount(
    JNIEnv* env, jclass clazz,
    jint handle
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2BodyEvents events = b2World_GetBodyEvents(worldId);
    return events.moveCount;
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetBodyMoveEvents(
    JNIEnv* env, jclass clazz,
    jint handle,
    jfloatArray floatData,
    jlongArray bodyHandles
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2BodyEvents events = b2World_GetBodyEvents(worldId);

    jfloat* floatArr = env->GetFloatArrayElements(floatData, nullptr);
    jlong* bodyArr = env->GetLongArrayElements(bodyHandles, nullptr);

    for (int i = 0; i < events.moveCount; i++) {
        b2BodyMoveEvent& e = events.moveEvents[i];
        int offset = i * 5;
        floatArr[offset] = e.transform.p.x;
        floatArr[offset + 1] = e.transform.p.y;
        floatArr[offset + 2] = e.transform.q.c;
        floatArr[offset + 3] = e.transform.q.s;
        floatArr[offset + 4] = e.fellAsleep ? 1.0f : 0.0f;
        bodyArr[i] = (jlong)b2StoreBodyId(e.bodyId);
    }

    env->ReleaseFloatArrayElements(floatData, floatArr, 0);
    env->ReleaseLongArrayElements(bodyHandles, bodyArr, 0);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetCounters(
    JNIEnv* env, jclass clazz,
    jint handle,
    jintArray result
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2Counters counters = b2World_GetCounters(worldId);

    jint buf[10] = {
        counters.bodyCount, counters.shapeCount, counters.contactCount,
        counters.jointCount, counters.islandCount, counters.stackUsed,
        counters.staticTreeHeight, counters.treeHeight, counters.byteCount,
        counters.taskCount
    };
    env->SetIntArrayRegion(result, 0, 10, buf);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCreateFilterJoint(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jlong bodyAHandle,
    jlong bodyBHandle
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2FilterJointDef def = b2DefaultFilterJointDef();
    def.bodyIdA = b2LoadBodyId((uint64_t)bodyAHandle);
    def.bodyIdB = b2LoadBodyId((uint64_t)bodyBHandle);
    b2JointId jointId = b2CreateFilterJoint(worldId, &def);
    return (jlong)b2StoreJointId(jointId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCreateBody(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jint bodyType,
    jfloat posX, jfloat posY,
    jfloat rotCos, jfloat rotSin,
    jfloat velX, jfloat velY,
    jfloat angularVelocity,
    jfloat linearDamping,
    jfloat angularDamping,
    jfloat gravityScale,
    jfloat sleepThreshold,
    jboolean allowSleep,
    jboolean isAwake,
    jboolean fixedRotation,
    jboolean isBullet,
    jboolean isEnabled,
    jboolean allowFastRotation
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);

    b2BodyDef def = b2DefaultBodyDef();
    def.type = (b2BodyType)bodyType;
    def.position = {posX, posY};
    def.rotation = {rotCos, rotSin};
    def.linearVelocity = {velX, velY};
    def.angularVelocity = angularVelocity;
    def.linearDamping = linearDamping;
    def.angularDamping = angularDamping;
    def.gravityScale = gravityScale;
    def.sleepThreshold = sleepThreshold;
    def.enableSleep = allowSleep;
    def.isAwake = isAwake;
    def.fixedRotation = fixedRotation;
    def.isBullet = isBullet;
    def.isEnabled = isEnabled;
    def.allowFastRotation = allowFastRotation;

    b2BodyId bodyId = b2CreateBody(worldId, &def);
    return (jlong)b2StoreBodyId(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeDestroyBody(
    JNIEnv* env, jclass clazz,
    jlong bodyHandle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)bodyHandle);
    b2DestroyBody(bodyId);
}

// ============================================================================
// Joint creation functions (on World)
// ============================================================================

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCreateRevoluteJoint(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jlong bodyAHandle, jlong bodyBHandle,
    jfloat localAnchorAX, jfloat localAnchorAY,
    jfloat localAnchorBX, jfloat localAnchorBY,
    jfloat referenceAngle,
    jboolean enableSpring,
    jfloat hertz, jfloat dampingRatio,
    jboolean enableLimit,
    jfloat lowerAngle, jfloat upperAngle,
    jboolean enableMotor,
    jfloat maxMotorTorque, jfloat motorSpeed,
    jfloat targetAngle,
    jboolean collideConnected
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2BodyId bodyA = b2LoadBodyId((uint64_t)bodyAHandle);
    b2BodyId bodyB = b2LoadBodyId((uint64_t)bodyBHandle);

    b2RevoluteJointDef def = b2DefaultRevoluteJointDef();
    def.bodyIdA = bodyA;
    def.bodyIdB = bodyB;
    def.localAnchorA = {localAnchorAX, localAnchorAY};
    def.localAnchorB = {localAnchorBX, localAnchorBY};
    def.referenceAngle = referenceAngle;
    def.enableSpring = enableSpring;
    def.hertz = hertz;
    def.dampingRatio = dampingRatio;
    def.enableLimit = enableLimit;
    def.lowerAngle = lowerAngle;
    def.upperAngle = upperAngle;
    def.enableMotor = enableMotor;
    def.maxMotorTorque = maxMotorTorque;
    def.motorSpeed = motorSpeed;
    def.targetAngle = targetAngle;
    def.collideConnected = collideConnected;

    b2JointId jointId = b2CreateRevoluteJoint(worldId, &def);
    return (jlong)b2StoreJointId(jointId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCreateDistanceJoint(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jlong bodyAHandle, jlong bodyBHandle,
    jfloat localAnchorAX, jfloat localAnchorAY,
    jfloat localAnchorBX, jfloat localAnchorBY,
    jfloat length,
    jboolean enableSpring,
    jfloat hertz, jfloat dampingRatio,
    jboolean enableLimit,
    jfloat minLength, jfloat maxLength,
    jboolean enableMotor,
    jfloat maxMotorForce, jfloat motorSpeed,
    jboolean collideConnected
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2BodyId bodyA = b2LoadBodyId((uint64_t)bodyAHandle);
    b2BodyId bodyB = b2LoadBodyId((uint64_t)bodyBHandle);

    b2DistanceJointDef def = b2DefaultDistanceJointDef();
    def.bodyIdA = bodyA;
    def.bodyIdB = bodyB;
    def.localAnchorA = {localAnchorAX, localAnchorAY};
    def.localAnchorB = {localAnchorBX, localAnchorBY};
    def.length = length;
    def.enableSpring = enableSpring;
    def.hertz = hertz;
    def.dampingRatio = dampingRatio;
    def.enableLimit = enableLimit;
    def.minLength = minLength;
    def.maxLength = maxLength;
    def.enableMotor = enableMotor;
    def.maxMotorForce = maxMotorForce;
    def.motorSpeed = motorSpeed;
    def.collideConnected = collideConnected;

    b2JointId jointId = b2CreateDistanceJoint(worldId, &def);
    return (jlong)b2StoreJointId(jointId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCreateWeldJoint(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jlong bodyAHandle, jlong bodyBHandle,
    jfloat localAnchorAX, jfloat localAnchorAY,
    jfloat localAnchorBX, jfloat localAnchorBY,
    jfloat referenceAngle,
    jfloat linearHertz, jfloat angularHertz,
    jfloat linearDampingRatio, jfloat angularDampingRatio,
    jboolean collideConnected
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2BodyId bodyA = b2LoadBodyId((uint64_t)bodyAHandle);
    b2BodyId bodyB = b2LoadBodyId((uint64_t)bodyBHandle);

    b2WeldJointDef def = b2DefaultWeldJointDef();
    def.bodyIdA = bodyA;
    def.bodyIdB = bodyB;
    def.localAnchorA = {localAnchorAX, localAnchorAY};
    def.localAnchorB = {localAnchorBX, localAnchorBY};
    def.referenceAngle = referenceAngle;
    def.linearHertz = linearHertz;
    def.angularHertz = angularHertz;
    def.linearDampingRatio = linearDampingRatio;
    def.angularDampingRatio = angularDampingRatio;
    def.collideConnected = collideConnected;

    b2JointId jointId = b2CreateWeldJoint(worldId, &def);
    return (jlong)b2StoreJointId(jointId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCreateMotorJoint(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jlong bodyAHandle, jlong bodyBHandle,
    jfloat linearOffsetX, jfloat linearOffsetY,
    jfloat angularOffset,
    jfloat maxForce, jfloat maxTorque,
    jfloat correctionFactor,
    jboolean collideConnected
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2BodyId bodyA = b2LoadBodyId((uint64_t)bodyAHandle);
    b2BodyId bodyB = b2LoadBodyId((uint64_t)bodyBHandle);

    b2MotorJointDef def = b2DefaultMotorJointDef();
    def.bodyIdA = bodyA;
    def.bodyIdB = bodyB;
    def.linearOffset = {linearOffsetX, linearOffsetY};
    def.angularOffset = angularOffset;
    def.maxForce = maxForce;
    def.maxTorque = maxTorque;
    def.correctionFactor = correctionFactor;
    def.collideConnected = collideConnected;

    b2JointId jointId = b2CreateMotorJoint(worldId, &def);
    return (jlong)b2StoreJointId(jointId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCreateMouseJoint(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jlong bodyAHandle, jlong bodyBHandle,
    jfloat targetX, jfloat targetY,
    jfloat maxForce,
    jfloat hertz, jfloat dampingRatio,
    jboolean collideConnected
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2BodyId bodyA = b2LoadBodyId((uint64_t)bodyAHandle);
    b2BodyId bodyB = b2LoadBodyId((uint64_t)bodyBHandle);

    b2MouseJointDef def = b2DefaultMouseJointDef();
    def.bodyIdA = bodyA;
    def.bodyIdB = bodyB;
    def.target = {targetX, targetY};
    def.maxForce = maxForce;
    def.hertz = hertz;
    def.dampingRatio = dampingRatio;
    def.collideConnected = collideConnected;

    b2JointId jointId = b2CreateMouseJoint(worldId, &def);
    return (jlong)b2StoreJointId(jointId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCreatePrismaticJoint(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jlong bodyAHandle, jlong bodyBHandle,
    jfloat localAnchorAX, jfloat localAnchorAY,
    jfloat localAnchorBX, jfloat localAnchorBY,
    jfloat localAxisAX, jfloat localAxisAY,
    jfloat referenceAngle,
    jboolean enableSpring,
    jfloat hertz, jfloat dampingRatio,
    jboolean enableLimit,
    jfloat lowerTranslation, jfloat upperTranslation,
    jboolean enableMotor,
    jfloat maxMotorForce, jfloat motorSpeed,
    jfloat targetTranslation,
    jboolean collideConnected
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2BodyId bodyA = b2LoadBodyId((uint64_t)bodyAHandle);
    b2BodyId bodyB = b2LoadBodyId((uint64_t)bodyBHandle);

    b2PrismaticJointDef def = b2DefaultPrismaticJointDef();
    def.bodyIdA = bodyA;
    def.bodyIdB = bodyB;
    def.localAnchorA = {localAnchorAX, localAnchorAY};
    def.localAnchorB = {localAnchorBX, localAnchorBY};
    def.localAxisA = {localAxisAX, localAxisAY};
    def.referenceAngle = referenceAngle;
    def.enableSpring = enableSpring;
    def.hertz = hertz;
    def.dampingRatio = dampingRatio;
    def.enableLimit = enableLimit;
    def.lowerTranslation = lowerTranslation;
    def.upperTranslation = upperTranslation;
    def.enableMotor = enableMotor;
    def.maxMotorForce = maxMotorForce;
    def.motorSpeed = motorSpeed;
    def.targetTranslation = targetTranslation;
    def.collideConnected = collideConnected;

    b2JointId jointId = b2CreatePrismaticJoint(worldId, &def);
    return (jlong)b2StoreJointId(jointId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCreateWheelJoint(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jlong bodyAHandle, jlong bodyBHandle,
    jfloat localAnchorAX, jfloat localAnchorAY,
    jfloat localAnchorBX, jfloat localAnchorBY,
    jfloat localAxisAX, jfloat localAxisAY,
    jboolean enableSpring,
    jfloat hertz, jfloat dampingRatio,
    jboolean enableLimit,
    jfloat lowerTranslation, jfloat upperTranslation,
    jboolean enableMotor,
    jfloat maxMotorTorque, jfloat motorSpeed,
    jboolean collideConnected
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2BodyId bodyA = b2LoadBodyId((uint64_t)bodyAHandle);
    b2BodyId bodyB = b2LoadBodyId((uint64_t)bodyBHandle);

    b2WheelJointDef def = b2DefaultWheelJointDef();
    def.bodyIdA = bodyA;
    def.bodyIdB = bodyB;
    def.localAnchorA = {localAnchorAX, localAnchorAY};
    def.localAnchorB = {localAnchorBX, localAnchorBY};
    def.localAxisA = {localAxisAX, localAxisAY};
    def.enableSpring = enableSpring;
    def.hertz = hertz;
    def.dampingRatio = dampingRatio;
    def.enableLimit = enableLimit;
    def.lowerTranslation = lowerTranslation;
    def.upperTranslation = upperTranslation;
    def.enableMotor = enableMotor;
    def.maxMotorTorque = maxMotorTorque;
    def.motorSpeed = motorSpeed;
    def.collideConnected = collideConnected;

    b2JointId jointId = b2CreateWheelJoint(worldId, &def);
    return (jlong)b2StoreJointId(jointId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeDestroyJoint(
    JNIEnv* env, jclass clazz,
    jlong jointHandle
) {
    b2JointId jointId = b2LoadJointId((uint64_t)jointHandle);
    b2DestroyJoint(jointId);
}

// ============================================================================
// Raycast functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCastRayClosest(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jfloat originX, jfloat originY,
    jfloat translationX, jfloat translationY,
    jlong categoryBits, jlong maskBits,
    jfloatArray floatResult,
    jlongArray longResult
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);

    b2QueryFilter filter = {};
    filter.categoryBits = (uint64_t)categoryBits;
    filter.maskBits = (uint64_t)maskBits;

    b2RayResult result = b2World_CastRayClosest(
        worldId,
        {originX, originY},
        {translationX, translationY},
        filter
    );

    jfloat floatBuf[5] = { result.point.x, result.point.y, result.normal.x, result.normal.y, result.fraction };
    env->SetFloatArrayRegion(floatResult, 0, 5, floatBuf);

    jlong longBuf[2] = { result.hit ? 1 : 0, result.hit ? (jlong)b2StoreShapeId(result.shapeId) : 0 };
    env->SetLongArrayRegion(longResult, 0, 2, longBuf);
}

// ============================================================================
// Event functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetContactEventCounts(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jintArray result
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2ContactEvents events = b2World_GetContactEvents(worldId);

    jint buf[3] = { events.beginCount, events.endCount, events.hitCount };
    env->SetIntArrayRegion(result, 0, 3, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetContactEventData(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jlongArray beginShapes,
    jlongArray endShapes,
    jlongArray hitShapes,
    jfloatArray hitFloats
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2ContactEvents events = b2World_GetContactEvents(worldId);

    if (events.beginCount > 0) {
        jlong* arr = env->GetLongArrayElements(beginShapes, nullptr);
        for (int i = 0; i < events.beginCount; i++) {
            arr[i * 2] = (jlong)b2StoreShapeId(events.beginEvents[i].shapeIdA);
            arr[i * 2 + 1] = (jlong)b2StoreShapeId(events.beginEvents[i].shapeIdB);
        }
        env->ReleaseLongArrayElements(beginShapes, arr, 0);
    }

    if (events.endCount > 0) {
        jlong* arr = env->GetLongArrayElements(endShapes, nullptr);
        for (int i = 0; i < events.endCount; i++) {
            arr[i * 2] = (jlong)b2StoreShapeId(events.endEvents[i].shapeIdA);
            arr[i * 2 + 1] = (jlong)b2StoreShapeId(events.endEvents[i].shapeIdB);
        }
        env->ReleaseLongArrayElements(endShapes, arr, 0);
    }

    if (events.hitCount > 0) {
        jlong* arr = env->GetLongArrayElements(hitShapes, nullptr);
        jfloat* floats = env->GetFloatArrayElements(hitFloats, nullptr);
        for (int i = 0; i < events.hitCount; i++) {
            arr[i * 2] = (jlong)b2StoreShapeId(events.hitEvents[i].shapeIdA);
            arr[i * 2 + 1] = (jlong)b2StoreShapeId(events.hitEvents[i].shapeIdB);
            int offset = i * 5;
            floats[offset] = events.hitEvents[i].point.x;
            floats[offset + 1] = events.hitEvents[i].point.y;
            floats[offset + 2] = events.hitEvents[i].normal.x;
            floats[offset + 3] = events.hitEvents[i].normal.y;
            floats[offset + 4] = events.hitEvents[i].approachSpeed;
        }
        env->ReleaseLongArrayElements(hitShapes, arr, 0);
        env->ReleaseFloatArrayElements(hitFloats, floats, 0);
    }
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetSensorEventCounts(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jintArray result
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2SensorEvents events = b2World_GetSensorEvents(worldId);

    jint buf[2] = { events.beginCount, events.endCount };
    env->SetIntArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetSensorEventData(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jlongArray beginShapes,
    jlongArray endShapes
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2SensorEvents events = b2World_GetSensorEvents(worldId);

    if (events.beginCount > 0) {
        jlong* arr = env->GetLongArrayElements(beginShapes, nullptr);
        for (int i = 0; i < events.beginCount; i++) {
            arr[i * 2] = (jlong)b2StoreShapeId(events.beginEvents[i].sensorShapeId);
            arr[i * 2 + 1] = (jlong)b2StoreShapeId(events.beginEvents[i].visitorShapeId);
        }
        env->ReleaseLongArrayElements(beginShapes, arr, 0);
    }

    if (events.endCount > 0) {
        jlong* arr = env->GetLongArrayElements(endShapes, nullptr);
        for (int i = 0; i < events.endCount; i++) {
            arr[i * 2] = (jlong)b2StoreShapeId(events.endEvents[i].sensorShapeId);
            arr[i * 2 + 1] = (jlong)b2StoreShapeId(events.endEvents[i].visitorShapeId);
        }
        env->ReleaseLongArrayElements(endShapes, arr, 0);
    }
}

// ============================================================================
// Box2D global functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Box2D_nativeGetVersion(
    JNIEnv* env, jclass clazz,
    jintArray result
) {
    b2Version version = b2GetVersion();

    jint buf[3] = { version.major, version.minor, version.revision };
    env->SetIntArrayRegion(result, 0, 3, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Box2D_nativeSetLengthUnitsPerMeter(
    JNIEnv* env, jclass clazz,
    jfloat lengthUnitsPerMeter
) {
    b2SetLengthUnitsPerMeter(lengthUnitsPerMeter);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_Box2D_nativeGetLengthUnitsPerMeter(
    JNIEnv* env, jclass clazz
) {
    return b2GetLengthUnitsPerMeter();
}

// ============================================================================
// Additional World functions (userData)
// ============================================================================

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeGetUserData(
    JNIEnv* env, jclass clazz,
    jint handle
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    void* userData = b2World_GetUserData(worldId);
    return (jlong)(intptr_t)userData;
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeSetUserData(
    JNIEnv* env, jclass clazz,
    jint handle,
    jlong userData
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)handle);
    b2World_SetUserData(worldId, (void*)(intptr_t)userData);
}

} // extern "C"

// ============================================================================
// World query callback functions (C++ section - outside extern "C")
// ============================================================================

// Helper: Fill a b2QueryFilter from category/mask bits
static b2QueryFilter makeQueryFilter(jlong categoryBits, jlong maskBits) {
    b2QueryFilter filter = {};
    filter.categoryBits = (uint64_t)categoryBits;
    filter.maskBits = (uint64_t)maskBits;
    return filter;
}

// ============================================================================
// Callback context structs and trampolines
// ============================================================================

struct OverlapCtx {
    JNIEnv* env;
    jobject callback;
    jmethodID invokeMethod;
    jclass shapeClass;
    jmethodID shapeConstructor;
    jclass boolClass;
    jmethodID boolValue;
};

static bool overlapTrampoline(b2ShapeId shapeId, void* context) {
    auto* c = (OverlapCtx*)context;
    jobject shape = c->env->NewObject(c->shapeClass, c->shapeConstructor, (jlong)b2StoreShapeId(shapeId));
    jobject boolResult = c->env->CallObjectMethod(c->callback, c->invokeMethod, shape);
    return c->env->CallBooleanMethod(boolResult, c->boolValue);
}

struct CastCtx {
    JNIEnv* env;
    jobject callback;
    jmethodID invokeMethod;
    jclass shapeClass;
    jmethodID shapeConstructor;
    jclass vec2Class;
    jmethodID vec2Constructor;
    jclass floatClass;
    jmethodID floatValueOf;
    jmethodID floatValue;
};

static float castTrampoline(b2ShapeId shapeId, b2Vec2 point, b2Vec2 normal, float fraction, void* context) {
    auto* c = (CastCtx*)context;
    jobject shape = c->env->NewObject(c->shapeClass, c->shapeConstructor, (jlong)b2StoreShapeId(shapeId));
    jobject pointObj = c->env->NewObject(c->vec2Class, c->vec2Constructor, point.x, point.y);
    jobject normalObj = c->env->NewObject(c->vec2Class, c->vec2Constructor, normal.x, normal.y);
    jobject fractionObj = c->env->CallStaticObjectMethod(c->floatClass, c->floatValueOf, fraction);
    jobject resultObj = c->env->CallObjectMethod(c->callback, c->invokeMethod, shape, pointObj, normalObj, fractionObj);
    return c->env->CallFloatMethod(resultObj, c->floatValue);
}

struct CollideMoverCtx {
    JNIEnv* env;
    jobject callback;
    jmethodID invokeMethod;
    jclass shapeClass;
    jmethodID shapeConstructor;
    jclass vec2Class;
    jmethodID vec2Constructor;
    jclass planeClass;
    jmethodID planeConstructor;
    jclass planeResultClass;
    jmethodID planeResultConstructor;
    jclass boolClass;
    jmethodID boolValue;
};

static bool collideMoverTrampoline(b2ShapeId shapeId, const b2PlaneResult* planeResult, void* context) {
    auto* c = (CollideMoverCtx*)context;
    jobject shape = c->env->NewObject(c->shapeClass, c->shapeConstructor, (jlong)b2StoreShapeId(shapeId));
    jobject normalVec = c->env->NewObject(c->vec2Class, c->vec2Constructor, planeResult->plane.normal.x, planeResult->plane.normal.y);
    jobject plane = c->env->NewObject(c->planeClass, c->planeConstructor, normalVec, planeResult->plane.offset);
    jobject pointVec = c->env->NewObject(c->vec2Class, c->vec2Constructor, planeResult->point.x, planeResult->point.y);
    jobject prObj = c->env->NewObject(c->planeResultClass, c->planeResultConstructor, plane, pointVec, (jboolean)planeResult->hit);
    jobject boolResult = c->env->CallObjectMethod(c->callback, c->invokeMethod, shape, prObj);
    return c->env->CallBooleanMethod(boolResult, c->boolValue);
}

// Persistent callback trampolines for custom filter and pre-solve
struct PersistentCtx {
    JNIEnv* env;
    jobject callback; // global ref
    jmethodID invokeMethod;
    jclass shapeClass;
    jmethodID shapeConstructor;
    jclass boolClass;
    jmethodID boolValue;
};

static std::unordered_map<uint32_t, PersistentCtx*> g_customFilterCtxMap;
static std::unordered_map<uint32_t, PersistentCtx*> g_preSolveCtxMap;

static bool persistentCustomFilterTrampoline(b2ShapeId shapeIdA, b2ShapeId shapeIdB, void* context) {
    auto* ctx = (PersistentCtx*)context;
    JNIEnv* env = ctx->env;
    jobject shapeA = env->NewObject(ctx->shapeClass, ctx->shapeConstructor, (jlong)b2StoreShapeId(shapeIdA));
    jobject shapeB = env->NewObject(ctx->shapeClass, ctx->shapeConstructor, (jlong)b2StoreShapeId(shapeIdB));
    jobject boolResult = env->CallObjectMethod(ctx->callback, ctx->invokeMethod, shapeA, shapeB);
    return env->CallBooleanMethod(boolResult, ctx->boolValue);
}

static bool persistentPreSolveTrampoline(b2ShapeId shapeIdA, b2ShapeId shapeIdB, b2Manifold* manifold, void* context) {
    auto* ctx = (PersistentCtx*)context;
    JNIEnv* env = ctx->env;
    jobject shapeA = env->NewObject(ctx->shapeClass, ctx->shapeConstructor, (jlong)b2StoreShapeId(shapeIdA));
    jobject shapeB = env->NewObject(ctx->shapeClass, ctx->shapeConstructor, (jlong)b2StoreShapeId(shapeIdB));
    jobject boolResult = env->CallObjectMethod(ctx->callback, ctx->invokeMethod, shapeA, shapeB);
    return env->CallBooleanMethod(boolResult, ctx->boolValue);
}

// Friction/Restitution: no context pointer, use thread-local globals
static thread_local JNIEnv* g_frEnv = nullptr;
static thread_local jobject g_frCallback = nullptr;
static thread_local jmethodID g_frInvoke = nullptr;

static float globalFrictionTrampoline(float frictionA, int materialIdA, float frictionB, int materialIdB) {
    if (!g_frEnv || !g_frCallback) return frictionA * frictionB;
    jclass floatClass = g_frEnv->FindClass("java/lang/Float");
    jmethodID floatValueOf = g_frEnv->GetStaticMethodID(floatClass, "valueOf", "(F)Ljava/lang/Float;");
    jmethodID floatValue = g_frEnv->GetMethodID(floatClass, "floatValue", "()F");
    jclass intClass = g_frEnv->FindClass("java/lang/Integer");
    jmethodID intValueOf = g_frEnv->GetStaticMethodID(intClass, "valueOf", "(I)Ljava/lang/Integer;");
    jobject arg1 = g_frEnv->CallStaticObjectMethod(floatClass, floatValueOf, frictionA);
    jobject arg2 = g_frEnv->CallStaticObjectMethod(intClass, intValueOf, materialIdA);
    jobject arg3 = g_frEnv->CallStaticObjectMethod(floatClass, floatValueOf, frictionB);
    jobject arg4 = g_frEnv->CallStaticObjectMethod(intClass, intValueOf, materialIdB);
    jobject resultObj = g_frEnv->CallObjectMethod(g_frCallback, g_frInvoke, arg1, arg2, arg3, arg4);
    return g_frEnv->CallFloatMethod(resultObj, floatValue);
}

static thread_local JNIEnv* g_resEnv = nullptr;
static thread_local jobject g_resCallback = nullptr;
static thread_local jmethodID g_resInvoke = nullptr;

static float globalRestitutionTrampoline(float restitutionA, int materialIdA, float restitutionB, int materialIdB) {
    if (!g_resEnv || !g_resCallback) return restitutionA > restitutionB ? restitutionA : restitutionB;
    jclass floatClass = g_resEnv->FindClass("java/lang/Float");
    jmethodID floatValueOf = g_resEnv->GetStaticMethodID(floatClass, "valueOf", "(F)Ljava/lang/Float;");
    jmethodID floatValue = g_resEnv->GetMethodID(floatClass, "floatValue", "()F");
    jclass intClass = g_resEnv->FindClass("java/lang/Integer");
    jmethodID intValueOf = g_resEnv->GetStaticMethodID(intClass, "valueOf", "(I)Ljava/lang/Integer;");
    jobject arg1 = g_resEnv->CallStaticObjectMethod(floatClass, floatValueOf, restitutionA);
    jobject arg2 = g_resEnv->CallStaticObjectMethod(intClass, intValueOf, materialIdA);
    jobject arg3 = g_resEnv->CallStaticObjectMethod(floatClass, floatValueOf, restitutionB);
    jobject arg4 = g_resEnv->CallStaticObjectMethod(intClass, intValueOf, materialIdB);
    jobject resultObj = g_resEnv->CallObjectMethod(g_resCallback, g_resInvoke, arg1, arg2, arg3, arg4);
    return g_resEnv->CallFloatMethod(resultObj, floatValue);
}

// Global refs for friction/restitution callbacks (keyed by world handle)
static std::unordered_map<uint32_t, jobject> g_frictionGlobalRefs;
static std::unordered_map<uint32_t, jobject> g_restitutionGlobalRefs;

// ============================================================================
// JNI exports for query callbacks
// ============================================================================

extern "C" {

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeOverlapAABB(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jfloat lbX, jfloat lbY, jfloat ubX, jfloat ubY,
    jlong categoryBits, jlong maskBits,
    jobject callback, jintArray result
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);

    jclass funcClass = env->GetObjectClass(callback);
    jmethodID invokeMethod = env->GetMethodID(funcClass, "invoke", "(Ljava/lang/Object;)Ljava/lang/Object;");
    jclass shapeClass = env->FindClass("io/github/joaomcl/boks2d/shapes/Shape");
    jmethodID shapeConstructor = env->GetMethodID(shapeClass, "<init>", "(J)V");
    jclass boolClass = env->FindClass("java/lang/Boolean");
    jmethodID boolValue = env->GetMethodID(boolClass, "booleanValue", "()Z");

    OverlapCtx ctx = {env, callback, invokeMethod, shapeClass, shapeConstructor, boolClass, boolValue};

    b2AABB aabb;
    aabb.lowerBound = {lbX, lbY};
    aabb.upperBound = {ubX, ubY};

    b2TreeStats stats = b2World_OverlapAABB(
        worldId, aabb,
        makeQueryFilter(categoryBits, maskBits),
        overlapTrampoline, &ctx
    );

    jint buf[2] = { stats.nodeVisits, stats.leafVisits };
    env->SetIntArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeOverlapShape(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jfloatArray points, jint pointCount, jfloat radius,
    jlong categoryBits, jlong maskBits,
    jobject callback, jintArray result
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);

    b2ShapeProxy proxy;
    fillB2ShapeProxy(proxy, env, points, pointCount, radius);

    jclass funcClass = env->GetObjectClass(callback);
    jmethodID invokeMethod = env->GetMethodID(funcClass, "invoke", "(Ljava/lang/Object;)Ljava/lang/Object;");
    jclass shapeClass = env->FindClass("io/github/joaomcl/boks2d/shapes/Shape");
    jmethodID shapeConstructor = env->GetMethodID(shapeClass, "<init>", "(J)V");
    jclass boolClass = env->FindClass("java/lang/Boolean");
    jmethodID boolValue = env->GetMethodID(boolClass, "booleanValue", "()Z");

    OverlapCtx ctx = {env, callback, invokeMethod, shapeClass, shapeConstructor, boolClass, boolValue};

    b2TreeStats stats = b2World_OverlapShape(
        worldId, &proxy,
        makeQueryFilter(categoryBits, maskBits),
        overlapTrampoline, &ctx
    );

    jint buf[2] = { stats.nodeVisits, stats.leafVisits };
    env->SetIntArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCastRay(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jfloat originX, jfloat originY,
    jfloat translationX, jfloat translationY,
    jlong categoryBits, jlong maskBits,
    jobject callback, jintArray result
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);

    jclass funcClass = env->GetObjectClass(callback);
    jmethodID invokeMethod = env->GetMethodID(funcClass, "invoke",
        "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;");
    jclass shapeClass = env->FindClass("io/github/joaomcl/boks2d/shapes/Shape");
    jmethodID shapeConstructor = env->GetMethodID(shapeClass, "<init>", "(J)V");
    jclass vec2Class = env->FindClass("io/github/joaomcl/boks2d/math/Vec2");
    jmethodID vec2Constructor = env->GetMethodID(vec2Class, "<init>", "(FF)V");
    jclass floatClass = env->FindClass("java/lang/Float");
    jmethodID floatValueOf = env->GetStaticMethodID(floatClass, "valueOf", "(F)Ljava/lang/Float;");
    jmethodID floatValue = env->GetMethodID(floatClass, "floatValue", "()F");

    CastCtx ctx = {env, callback, invokeMethod, shapeClass, shapeConstructor, vec2Class, vec2Constructor, floatClass, floatValueOf, floatValue};

    b2TreeStats stats = b2World_CastRay(
        worldId,
        {originX, originY},
        {translationX, translationY},
        makeQueryFilter(categoryBits, maskBits),
        castTrampoline, &ctx
    );

    jint buf[2] = { stats.nodeVisits, stats.leafVisits };
    env->SetIntArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCastShape(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jfloatArray points, jint pointCount, jfloat radius,
    jfloat translationX, jfloat translationY,
    jlong categoryBits, jlong maskBits,
    jobject callback, jintArray result
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);

    b2ShapeProxy proxy;
    fillB2ShapeProxy(proxy, env, points, pointCount, radius);

    jclass funcClass = env->GetObjectClass(callback);
    jmethodID invokeMethod = env->GetMethodID(funcClass, "invoke",
        "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;");
    jclass shapeClass = env->FindClass("io/github/joaomcl/boks2d/shapes/Shape");
    jmethodID shapeConstructor = env->GetMethodID(shapeClass, "<init>", "(J)V");
    jclass vec2Class = env->FindClass("io/github/joaomcl/boks2d/math/Vec2");
    jmethodID vec2Constructor = env->GetMethodID(vec2Class, "<init>", "(FF)V");
    jclass floatClass = env->FindClass("java/lang/Float");
    jmethodID floatValueOf = env->GetStaticMethodID(floatClass, "valueOf", "(F)Ljava/lang/Float;");
    jmethodID floatValue = env->GetMethodID(floatClass, "floatValue", "()F");

    CastCtx ctx = {env, callback, invokeMethod, shapeClass, shapeConstructor, vec2Class, vec2Constructor, floatClass, floatValueOf, floatValue};

    b2TreeStats stats = b2World_CastShape(
        worldId, &proxy,
        {translationX, translationY},
        makeQueryFilter(categoryBits, maskBits),
        castTrampoline, &ctx
    );

    jint buf[2] = { stats.nodeVisits, stats.leafVisits };
    env->SetIntArrayRegion(result, 0, 2, buf);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCastMover(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jfloat c1x, jfloat c1y, jfloat c2x, jfloat c2y, jfloat radius,
    jfloat translationX, jfloat translationY,
    jlong categoryBits, jlong maskBits
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2Capsule capsule = {};
    capsule.center1 = {c1x, c1y};
    capsule.center2 = {c2x, c2y};
    capsule.radius = radius;
    return b2World_CastMover(worldId, &capsule, {translationX, translationY}, makeQueryFilter(categoryBits, maskBits));
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeCollideMover(
    JNIEnv* env, jclass clazz,
    jint worldHandle,
    jfloat c1x, jfloat c1y, jfloat c2x, jfloat c2y, jfloat radius,
    jlong categoryBits, jlong maskBits,
    jobject callback
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    b2Capsule capsule = {};
    capsule.center1 = {c1x, c1y};
    capsule.center2 = {c2x, c2y};
    capsule.radius = radius;

    jclass funcClass = env->GetObjectClass(callback);
    jmethodID invokeMethod = env->GetMethodID(funcClass, "invoke",
        "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;");
    jclass shapeClass = env->FindClass("io/github/joaomcl/boks2d/shapes/Shape");
    jmethodID shapeConstructor = env->GetMethodID(shapeClass, "<init>", "(J)V");
    jclass vec2Class = env->FindClass("io/github/joaomcl/boks2d/math/Vec2");
    jmethodID vec2Constructor = env->GetMethodID(vec2Class, "<init>", "(FF)V");
    jclass planeClass = env->FindClass("io/github/joaomcl/boks2d/math/Plane");
    jmethodID planeConstructor = env->GetMethodID(planeClass, "<init>",
        "(Lio/github/joaomcl/boks2d/math/Vec2;F)V");
    jclass planeResultClass = env->FindClass("io/github/joaomcl/boks2d/collision/PlaneResult");
    jmethodID planeResultConstructor = env->GetMethodID(planeResultClass, "<init>",
        "(Lio/github/joaomcl/boks2d/math/Plane;Lio/github/joaomcl/boks2d/math/Vec2;Z)V");
    jclass boolClass = env->FindClass("java/lang/Boolean");
    jmethodID boolValue = env->GetMethodID(boolClass, "booleanValue", "()Z");

    CollideMoverCtx ctx = {env, callback, invokeMethod, shapeClass, shapeConstructor, vec2Class, vec2Constructor,
               planeClass, planeConstructor, planeResultClass, planeResultConstructor, boolClass, boolValue};

    b2World_CollideMover(
        worldId, &capsule,
        makeQueryFilter(categoryBits, maskBits),
        collideMoverTrampoline, &ctx
    );
}

// ============================================================================
// Persistent world callbacks (custom filter, pre-solve, friction, restitution)
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeSetCustomFilterCallback(
    JNIEnv* env, jclass clazz,
    jint worldHandle, jobject callback
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    uint32_t key = (uint32_t)worldHandle;

    // Clean up old callback
    auto it = g_customFilterCtxMap.find(key);
    if (it != g_customFilterCtxMap.end()) {
        env->DeleteGlobalRef(it->second->callback);
        env->DeleteGlobalRef(it->second->shapeClass);
        env->DeleteGlobalRef(it->second->boolClass);
        delete it->second;
        g_customFilterCtxMap.erase(it);
    }

    if (callback != nullptr) {
        jobject globalRef = env->NewGlobalRef(callback);
        jclass funcClass = env->GetObjectClass(callback);
        jmethodID invokeMethod = env->GetMethodID(funcClass, "invoke",
            "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;");
        jclass shapeClass = (jclass)env->NewGlobalRef(env->FindClass("io/github/joaomcl/boks2d/shapes/Shape"));
        jmethodID shapeConstructor = env->GetMethodID(shapeClass, "<init>", "(J)V");
        jclass boolClass = (jclass)env->NewGlobalRef(env->FindClass("java/lang/Boolean"));
        jmethodID boolValue = env->GetMethodID(boolClass, "booleanValue", "()Z");
        auto* ctx = new PersistentCtx{env, globalRef, invokeMethod, shapeClass, shapeConstructor, boolClass, boolValue};
        g_customFilterCtxMap[key] = ctx;
        b2World_SetCustomFilterCallback(worldId, persistentCustomFilterTrampoline, ctx);
    } else {
        b2World_SetCustomFilterCallback(worldId, nullptr, nullptr);
    }
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeSetPreSolveCallback(
    JNIEnv* env, jclass clazz,
    jint worldHandle, jobject callback
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    uint32_t key = (uint32_t)worldHandle;

    // Clean up old callback
    auto it = g_preSolveCtxMap.find(key);
    if (it != g_preSolveCtxMap.end()) {
        env->DeleteGlobalRef(it->second->callback);
        env->DeleteGlobalRef(it->second->shapeClass);
        env->DeleteGlobalRef(it->second->boolClass);
        delete it->second;
        g_preSolveCtxMap.erase(it);
    }

    if (callback != nullptr) {
        jobject globalRef = env->NewGlobalRef(callback);
        jclass funcClass = env->GetObjectClass(callback);
        jmethodID invokeMethod = env->GetMethodID(funcClass, "invoke",
            "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;");
        jclass shapeClass = (jclass)env->NewGlobalRef(env->FindClass("io/github/joaomcl/boks2d/shapes/Shape"));
        jmethodID shapeConstructor = env->GetMethodID(shapeClass, "<init>", "(J)V");
        jclass boolClass = (jclass)env->NewGlobalRef(env->FindClass("java/lang/Boolean"));
        jmethodID boolValue = env->GetMethodID(boolClass, "booleanValue", "()Z");
        auto* ctx = new PersistentCtx{env, globalRef, invokeMethod, shapeClass, shapeConstructor, boolClass, boolValue};
        g_preSolveCtxMap[key] = ctx;
        b2World_SetPreSolveCallback(worldId, persistentPreSolveTrampoline, ctx);
    } else {
        b2World_SetPreSolveCallback(worldId, nullptr, nullptr);
    }
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeSetFrictionCallback(
    JNIEnv* env, jclass clazz,
    jint worldHandle, jobject callback
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    uint32_t key = (uint32_t)worldHandle;

    // Clean old global ref
    auto it = g_frictionGlobalRefs.find(key);
    if (it != g_frictionGlobalRefs.end()) {
        env->DeleteGlobalRef(it->second);
        g_frictionGlobalRefs.erase(it);
    }

    if (callback != nullptr) {
        jobject globalRef = env->NewGlobalRef(callback);
        g_frictionGlobalRefs[key] = globalRef;

        g_frEnv = env;
        g_frCallback = globalRef;
        jclass funcClass = env->GetObjectClass(globalRef);
        g_frInvoke = env->GetMethodID(funcClass, "invoke",
            "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;");

        b2World_SetFrictionCallback(worldId, globalFrictionTrampoline);
    } else {
        g_frEnv = nullptr;
        g_frCallback = nullptr;
        b2World_SetFrictionCallback(worldId, nullptr);
    }
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_World_nativeSetRestitutionCallback(
    JNIEnv* env, jclass clazz,
    jint worldHandle, jobject callback
) {
    b2WorldId worldId = b2LoadWorldId((uint32_t)worldHandle);
    uint32_t key = (uint32_t)worldHandle;

    // Clean old global ref
    auto it = g_restitutionGlobalRefs.find(key);
    if (it != g_restitutionGlobalRefs.end()) {
        env->DeleteGlobalRef(it->second);
        g_restitutionGlobalRefs.erase(it);
    }

    if (callback != nullptr) {
        jobject globalRef = env->NewGlobalRef(callback);
        g_restitutionGlobalRefs[key] = globalRef;

        g_resEnv = env;
        g_resCallback = globalRef;
        jclass funcClass = env->GetObjectClass(globalRef);
        g_resInvoke = env->GetMethodID(funcClass, "invoke",
            "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;");

        b2World_SetRestitutionCallback(worldId, globalRestitutionTrampoline);
    } else {
        g_resEnv = nullptr;
        g_resCallback = nullptr;
        b2World_SetRestitutionCallback(worldId, nullptr);
    }
}

// ============================================================================
// Box2D — computeRotationBetweenUnitVectors
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Box2D_nativeComputeRotationBetweenUnitVectors(
    JNIEnv* env, jclass clazz,
    jfloat v1x, jfloat v1y, jfloat v2x, jfloat v2y,
    jfloatArray result
) {
    b2Rot rot = b2ComputeRotationBetweenUnitVectors({v1x, v1y}, {v2x, v2y});
    jfloat arr[2] = {rot.c, rot.s};
    env->SetFloatArrayRegion(result, 0, 2, arr);
}

} // extern "C"
