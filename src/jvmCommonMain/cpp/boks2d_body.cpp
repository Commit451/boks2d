#include <jni.h>
#include <box2d/box2d.h>
#include <box2d/collision.h>
#include <cstring>
#include <cstdint>
#include "boks2d_utils.h"

// Helper to populate a b2ShapeDef from JNI parameters
static void populateShapeDef(
    b2ShapeDef& shapeDef,
    jfloat density, jfloat friction, jfloat restitution,
    jfloat rollingResistance, jfloat tangentSpeed,
    jboolean isSensor,
    jlong categoryBits, jlong maskBits, jint groupIndex,
    jboolean enableSensorEvents, jboolean enableContactEvents,
    jboolean enableHitEvents, jboolean enablePreSolveEvents,
    jboolean invokeContactCreation, jboolean updateBodyMass
) {
    shapeDef.density = density;
    shapeDef.material.friction = friction;
    shapeDef.material.restitution = restitution;
    shapeDef.material.rollingResistance = rollingResistance;
    shapeDef.material.tangentSpeed = tangentSpeed;
    shapeDef.isSensor = isSensor;
    shapeDef.filter.categoryBits = (uint64_t)categoryBits;
    shapeDef.filter.maskBits = (uint64_t)maskBits;
    shapeDef.filter.groupIndex = groupIndex;
    shapeDef.enableSensorEvents = enableSensorEvents;
    shapeDef.enableContactEvents = enableContactEvents;
    shapeDef.enableHitEvents = enableHitEvents;
    shapeDef.enablePreSolveEvents = enablePreSolveEvents;
    shapeDef.invokeContactCreation = invokeContactCreation;
    shapeDef.updateBodyMass = updateBodyMass;
}

extern "C" {

// ============================================================================
// Body functions
// ============================================================================

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetType(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return (jint)b2Body_GetType(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetType(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jint type
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetType(bodyId, (b2BodyType)type);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetPosition(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Vec2 pos = b2Body_GetPosition(bodyId);

    jfloat buf[2] = { pos.x, pos.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetRotation(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Rot rot = b2Body_GetRotation(bodyId);

    jfloat buf[2] = { rot.c, rot.s };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetAngle(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Rot rot = b2Body_GetRotation(bodyId);
    return b2Rot_GetAngle(rot);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetLinearVelocity(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Vec2 vel = b2Body_GetLinearVelocity(bodyId);

    jfloat buf[2] = { vel.x, vel.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetAngularVelocity(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_GetAngularVelocity(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetLinearVelocity(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat x, jfloat y
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetLinearVelocity(bodyId, {x, y});
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetAngularVelocity(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat velocity
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetAngularVelocity(bodyId, velocity);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetTransform(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat posX, jfloat posY,
    jfloat rotCos, jfloat rotSin
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetTransform(bodyId, {posX, posY}, {rotCos, rotSin});
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeApplyForce(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat forceX, jfloat forceY,
    jfloat pointX, jfloat pointY,
    jboolean wake
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_ApplyForce(bodyId, {forceX, forceY}, {pointX, pointY}, wake);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeApplyForceToCenter(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat forceX, jfloat forceY,
    jboolean wake
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_ApplyForceToCenter(bodyId, {forceX, forceY}, wake);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeApplyTorque(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat torque,
    jboolean wake
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_ApplyTorque(bodyId, torque, wake);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeApplyLinearImpulse(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat impulseX, jfloat impulseY,
    jfloat pointX, jfloat pointY,
    jboolean wake
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_ApplyLinearImpulse(bodyId, {impulseX, impulseY}, {pointX, pointY}, wake);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeApplyLinearImpulseToCenter(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat impulseX, jfloat impulseY,
    jboolean wake
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_ApplyLinearImpulseToCenter(bodyId, {impulseX, impulseY}, wake);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeApplyAngularImpulse(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat impulse,
    jboolean wake
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_ApplyAngularImpulse(bodyId, impulse, wake);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetMass(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_GetMass(bodyId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetInertia(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_GetRotationalInertia(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetWorldCenter(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Vec2 center = b2Body_GetWorldCenterOfMass(bodyId);

    jfloat buf[2] = { center.x, center.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeIsAwake(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_IsAwake(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetAwake(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean awake
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetAwake(bodyId, awake);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeIsEnabled(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_IsEnabled(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetEnabled(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean enabled
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    if (enabled) {
        b2Body_Enable(bodyId);
    } else {
        b2Body_Disable(bodyId);
    }
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetGravityScale(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_GetGravityScale(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetGravityScale(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat scale
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetGravityScale(bodyId, scale);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeIsValid(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_IsValid(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetLocalCenterOfMass(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Vec2 center = b2Body_GetLocalCenterOfMass(bodyId);
    jfloat buf[2] = { center.x, center.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetLinearDamping(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_GetLinearDamping(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetLinearDamping(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat damping
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetLinearDamping(bodyId, damping);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetAngularDamping(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_GetAngularDamping(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetAngularDamping(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat damping
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetAngularDamping(bodyId, damping);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeIsSleepEnabled(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_IsSleepEnabled(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeEnableSleep(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean enabled
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_EnableSleep(bodyId, enabled);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetSleepThreshold(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_GetSleepThreshold(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetSleepThreshold(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat threshold
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetSleepThreshold(bodyId, threshold);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeIsFixedRotation(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_IsFixedRotation(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetFixedRotation(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean fixed
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetFixedRotation(bodyId, fixed);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeIsBullet(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_IsBullet(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetBullet(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean bullet
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetBullet(bodyId, bullet);
}

// Coordinate transforms

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetLocalPoint(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat x, jfloat y,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Vec2 local = b2Body_GetLocalPoint(bodyId, {x, y});
    jfloat buf[2] = { local.x, local.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetWorldPoint(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat x, jfloat y,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Vec2 world = b2Body_GetWorldPoint(bodyId, {x, y});
    jfloat buf[2] = { world.x, world.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetLocalVector(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat x, jfloat y,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Vec2 local = b2Body_GetLocalVector(bodyId, {x, y});
    jfloat buf[2] = { local.x, local.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetWorldVector(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat x, jfloat y,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Vec2 world = b2Body_GetWorldVector(bodyId, {x, y});
    jfloat buf[2] = { world.x, world.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

// Events

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeEnableContactEvents(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean enabled
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_EnableContactEvents(bodyId, enabled);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeEnableHitEvents(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean enabled
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_EnableHitEvents(bodyId, enabled);
}

// Target transform

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetTargetTransform(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat posX, jfloat posY,
    jfloat rotCos, jfloat rotSin,
    jfloat timeStep
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Transform transform = {};
    transform.p = {posX, posY};
    transform.q = {rotCos, rotSin};
    b2Body_SetTargetTransform(bodyId, transform, timeStep);
}

// Velocity queries

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetLocalPointVelocity(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat x, jfloat y,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Vec2 vel = b2Body_GetLocalPointVelocity(bodyId, {x, y});
    jfloat buf[2] = { vel.x, vel.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetWorldPointVelocity(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat x, jfloat y,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Vec2 vel = b2Body_GetWorldPointVelocity(bodyId, {x, y});
    jfloat buf[2] = { vel.x, vel.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

// Mass data

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetMassData(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat mass,
    jfloat centerX, jfloat centerY,
    jfloat rotationalInertia
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2MassData massData = {};
    massData.mass = mass;
    massData.center = {centerX, centerY};
    massData.rotationalInertia = rotationalInertia;
    b2Body_SetMassData(bodyId, massData);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetMassData(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2MassData massData = b2Body_GetMassData(bodyId);
    jfloat buf[4] = { massData.mass, massData.center.x, massData.center.y, massData.rotationalInertia };
    env->SetFloatArrayRegion(result, 0, 4, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeApplyMassFromShapes(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_ApplyMassFromShapes(bodyId);
}

// Shape/Joint/Contact queries

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetShapeCount(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_GetShapeCount(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetShapes(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jlongArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    int count = b2Body_GetShapeCount(bodyId);
    if (count == 0) return;

    b2ShapeId* shapes = new b2ShapeId[count];
    b2Body_GetShapes(bodyId, shapes, count);

    jlong* arr = env->GetLongArrayElements(result, nullptr);
    for (int i = 0; i < count; i++) {
        arr[i] = (jlong)b2StoreShapeId(shapes[i]);
    }
    env->ReleaseLongArrayElements(result, arr, 0);
    delete[] shapes;
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetJointCount(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_GetJointCount(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetJoints(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jlongArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    int count = b2Body_GetJointCount(bodyId);
    if (count == 0) return;

    b2JointId* joints = new b2JointId[count];
    b2Body_GetJoints(bodyId, joints, count);

    jlong* arr = env->GetLongArrayElements(result, nullptr);
    for (int i = 0; i < count; i++) {
        arr[i] = (jlong)b2StoreJointId(joints[i]);
    }
    env->ReleaseLongArrayElements(result, arr, 0);
    delete[] joints;
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetContactCapacity(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    return b2Body_GetContactCapacity(bodyId);
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetContactData(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jint capacity,
    jlongArray shapeHandles,
    jfloatArray floatData
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    if (capacity == 0) return 0;

    b2ContactData* contacts = new b2ContactData[capacity];
    int count = b2Body_GetContactData(bodyId, contacts, capacity);
    serializeContactData(env, contacts, count, shapeHandles, floatData);
    delete[] contacts;
    return count;
}

// Shape creation on Body

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeCreateCircleShape(
    JNIEnv* env, jclass clazz,
    jlong bodyHandle,
    jfloat centerX, jfloat centerY,
    jfloat radius,
    jfloat density,
    jfloat friction,
    jfloat restitution,
    jfloat rollingResistance,
    jfloat tangentSpeed,
    jboolean isSensor,
    jlong categoryBits,
    jlong maskBits,
    jint groupIndex,
    jboolean enableSensorEvents,
    jboolean enableContactEvents,
    jboolean enableHitEvents,
    jboolean enablePreSolveEvents,
    jboolean invokeContactCreation,
    jboolean updateBodyMass
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)bodyHandle);

    b2Circle circle = {};
    circle.center = {centerX, centerY};
    circle.radius = radius;

    b2ShapeDef shapeDef = b2DefaultShapeDef();
    populateShapeDef(shapeDef, density, friction, restitution,
        rollingResistance, tangentSpeed, isSensor,
        categoryBits, maskBits, groupIndex,
        enableSensorEvents, enableContactEvents, enableHitEvents,
        enablePreSolveEvents, invokeContactCreation, updateBodyMass);

    b2ShapeId shapeId = b2CreateCircleShape(bodyId, &shapeDef, &circle);
    return (jlong)b2StoreShapeId(shapeId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeCreatePolygonShape(
    JNIEnv* env, jclass clazz,
    jlong bodyHandle,
    jfloatArray vertices,
    jint vertexCount,
    jfloat radius,
    jfloat density,
    jfloat friction,
    jfloat restitution,
    jfloat rollingResistance,
    jfloat tangentSpeed,
    jboolean isSensor,
    jlong categoryBits,
    jlong maskBits,
    jint groupIndex,
    jboolean enableSensorEvents,
    jboolean enableContactEvents,
    jboolean enableHitEvents,
    jboolean enablePreSolveEvents,
    jboolean invokeContactCreation,
    jboolean updateBodyMass
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)bodyHandle);

    jfloat* verts = env->GetFloatArrayElements(vertices, nullptr);

    b2Vec2 points[B2_MAX_POLYGON_VERTICES];
    for (int i = 0; i < vertexCount && i < B2_MAX_POLYGON_VERTICES; i++) {
        points[i] = {verts[i * 2], verts[i * 2 + 1]};
    }

    env->ReleaseFloatArrayElements(vertices, verts, JNI_ABORT);

    b2Hull hull = b2ComputeHull(points, vertexCount);
    b2Polygon polygon = b2MakePolygon(&hull, radius);

    b2ShapeDef shapeDef = b2DefaultShapeDef();
    populateShapeDef(shapeDef, density, friction, restitution,
        rollingResistance, tangentSpeed, isSensor,
        categoryBits, maskBits, groupIndex,
        enableSensorEvents, enableContactEvents, enableHitEvents,
        enablePreSolveEvents, invokeContactCreation, updateBodyMass);

    b2ShapeId shapeId = b2CreatePolygonShape(bodyId, &shapeDef, &polygon);
    return (jlong)b2StoreShapeId(shapeId);
}

// ============================================================================
// Additional Body functions (capsule, segment, AABB)
// ============================================================================

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeCreateCapsuleShape(
    JNIEnv* env, jclass clazz,
    jlong bodyHandle,
    jfloat center1X, jfloat center1Y,
    jfloat center2X, jfloat center2Y,
    jfloat radius,
    jfloat density,
    jfloat friction,
    jfloat restitution,
    jfloat rollingResistance,
    jfloat tangentSpeed,
    jboolean isSensor,
    jlong categoryBits,
    jlong maskBits,
    jint groupIndex,
    jboolean enableSensorEvents,
    jboolean enableContactEvents,
    jboolean enableHitEvents,
    jboolean enablePreSolveEvents,
    jboolean invokeContactCreation,
    jboolean updateBodyMass
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)bodyHandle);

    b2Capsule capsule = {};
    capsule.center1 = {center1X, center1Y};
    capsule.center2 = {center2X, center2Y};
    capsule.radius = radius;

    b2ShapeDef shapeDef = b2DefaultShapeDef();
    populateShapeDef(shapeDef, density, friction, restitution,
        rollingResistance, tangentSpeed, isSensor,
        categoryBits, maskBits, groupIndex,
        enableSensorEvents, enableContactEvents, enableHitEvents,
        enablePreSolveEvents, invokeContactCreation, updateBodyMass);

    b2ShapeId shapeId = b2CreateCapsuleShape(bodyId, &shapeDef, &capsule);
    return (jlong)b2StoreShapeId(shapeId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeCreateSegmentShape(
    JNIEnv* env, jclass clazz,
    jlong bodyHandle,
    jfloat point1X, jfloat point1Y,
    jfloat point2X, jfloat point2Y,
    jfloat density,
    jfloat friction,
    jfloat restitution,
    jfloat rollingResistance,
    jfloat tangentSpeed,
    jboolean isSensor,
    jlong categoryBits,
    jlong maskBits,
    jint groupIndex,
    jboolean enableSensorEvents,
    jboolean enableContactEvents,
    jboolean enableHitEvents,
    jboolean enablePreSolveEvents,
    jboolean invokeContactCreation,
    jboolean updateBodyMass
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)bodyHandle);

    b2Segment segment = {};
    segment.point1 = {point1X, point1Y};
    segment.point2 = {point2X, point2Y};

    b2ShapeDef shapeDef = b2DefaultShapeDef();
    populateShapeDef(shapeDef, density, friction, restitution,
        rollingResistance, tangentSpeed, isSensor,
        categoryBits, maskBits, groupIndex,
        enableSensorEvents, enableContactEvents, enableHitEvents,
        enablePreSolveEvents, invokeContactCreation, updateBodyMass);

    b2ShapeId shapeId = b2CreateSegmentShape(bodyId, &shapeDef, &segment);
    return (jlong)b2StoreShapeId(shapeId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetAABB(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2AABB aabb = b2Body_ComputeAABB(bodyId);

    jfloat buf[4] = { aabb.lowerBound.x, aabb.lowerBound.y, aabb.upperBound.x, aabb.upperBound.y };
    env->SetFloatArrayRegion(result, 0, 4, buf);
}

// ============================================================================
// Additional Body functions (name, userData, world)
// ============================================================================

JNIEXPORT jstring JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetName(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    const char* name = b2Body_GetName(bodyId);
    if (name == nullptr || name[0] == '\0') {
        return nullptr;
    }
    return env->NewStringUTF(name);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetName(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jstring name
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    if (name == nullptr) {
        b2Body_SetName(bodyId, nullptr);
    } else {
        const char* utf = env->GetStringUTFChars(name, nullptr);
        b2Body_SetName(bodyId, utf);
        env->ReleaseStringUTFChars(name, utf);
    }
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetUserData(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    void* userData = b2Body_GetUserData(bodyId);
    return (jlong)(intptr_t)userData;
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeSetUserData(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jlong userData
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2Body_SetUserData(bodyId, (void*)(intptr_t)userData);
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeGetWorld(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)handle);
    b2WorldId worldId = b2Body_GetWorld(bodyId);
    return (jint)b2StoreWorldId(worldId);
}

// ============================================================================
// Body.createChain
// ============================================================================

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_core_Body_nativeCreateChain(
    JNIEnv* env, jclass clazz,
    jlong bodyHandle,
    jfloatArray points,
    jint pointCount,
    jboolean isLoop,
    jfloatArray materials,
    jint materialCount,
    jlong categoryBits,
    jlong maskBits,
    jint groupIndex,
    jboolean enableSensorEvents
) {
    b2BodyId bodyId = b2LoadBodyId((uint64_t)bodyHandle);

    jfloat* pts = env->GetFloatArrayElements(points, nullptr);

    b2Vec2* vecs = new b2Vec2[pointCount];
    for (int i = 0; i < pointCount; i++) {
        vecs[i] = {pts[i * 2], pts[i * 2 + 1]};
    }
    env->ReleaseFloatArrayElements(points, pts, JNI_ABORT);

    b2ChainDef chainDef = b2DefaultChainDef();
    chainDef.points = vecs;
    chainDef.count = pointCount;
    chainDef.isLoop = isLoop;
    chainDef.filter.categoryBits = (uint64_t)categoryBits;
    chainDef.filter.maskBits = (uint64_t)maskBits;
    chainDef.filter.groupIndex = groupIndex;
    chainDef.enableSensorEvents = enableSensorEvents;

    b2SurfaceMaterial* mats = nullptr;
    if (materials != nullptr && materialCount > 0) {
        jfloat* matArr = env->GetFloatArrayElements(materials, nullptr);
        mats = new b2SurfaceMaterial[materialCount];
        for (int i = 0; i < materialCount; i++) {
            int offset = i * 6;
            mats[i].friction = matArr[offset];
            mats[i].restitution = matArr[offset + 1];
            mats[i].rollingResistance = matArr[offset + 2];
            mats[i].tangentSpeed = matArr[offset + 3];
            mats[i].userMaterialId = (int)matArr[offset + 4];
            memcpy(&mats[i].customColor, &matArr[offset + 5], sizeof(float));
        }
        env->ReleaseFloatArrayElements(materials, matArr, JNI_ABORT);
        chainDef.materials = mats;
        chainDef.materialCount = materialCount;
    }

    b2ChainId chainId = b2CreateChain(bodyId, &chainDef);

    delete[] vecs;
    delete[] mats;

    return (jlong)b2StoreChainId(chainId);
}

} // extern "C"
