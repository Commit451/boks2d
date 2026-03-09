#include <jni.h>
#include <box2d/box2d.h>
#include <cstring>
#include <cstdint>
#include "boks2d_utils.h"

extern "C" {

// ============================================================================
// Shape functions
// ============================================================================

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeIsValid(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_IsValid(shapeId);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeIsSensor(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_IsSensor(shapeId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetDensity(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_GetDensity(shapeId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeSetDensity(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat density,
    jboolean updateBodyMass
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Shape_SetDensity(shapeId, density, updateBodyMass);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetFriction(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_GetFriction(shapeId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeSetFriction(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat friction
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Shape_SetFriction(shapeId, friction);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetRestitution(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_GetRestitution(shapeId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeSetRestitution(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat restitution
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Shape_SetRestitution(shapeId, restitution);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeTestPoint(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat x, jfloat y
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_TestPoint(shapeId, {x, y});
}

// ============================================================================
// Additional Shape functions (filter, AABB)
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetFilter(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jlongArray result
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Filter filter = b2Shape_GetFilter(shapeId);

    jlong buf[3] = { (jlong)filter.categoryBits, (jlong)filter.maskBits, (jlong)filter.groupIndex };
    env->SetLongArrayRegion(result, 0, 3, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeSetFilter(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jlong categoryBits,
    jlong maskBits,
    jint groupIndex
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Filter filter = {};
    filter.categoryBits = (uint64_t)categoryBits;
    filter.maskBits = (uint64_t)maskBits;
    filter.groupIndex = groupIndex;
    b2Shape_SetFilter(shapeId, filter);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetAABB(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2AABB aabb = b2Shape_GetAABB(shapeId);

    jfloat buf[4] = { aabb.lowerBound.x, aabb.lowerBound.y, aabb.upperBound.x, aabb.upperBound.y };
    env->SetFloatArrayRegion(result, 0, 4, buf);
}

// ============================================================================
// New Shape functions
// ============================================================================

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetType(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return (jint)b2Shape_GetType(shapeId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetBody(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2BodyId bodyId = b2Shape_GetBody(shapeId);
    return (jlong)b2StoreBodyId(bodyId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeDestroyShape(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean updateBodyMass
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2DestroyShape(shapeId, updateBodyMass);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeEnableSensorEvents(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean enabled
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Shape_EnableSensorEvents(shapeId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeAreSensorEventsEnabled(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_AreSensorEventsEnabled(shapeId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeEnableContactEvents(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean enabled
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Shape_EnableContactEvents(shapeId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeAreContactEventsEnabled(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_AreContactEventsEnabled(shapeId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeEnableHitEvents(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean enabled
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Shape_EnableHitEvents(shapeId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeAreHitEventsEnabled(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_AreHitEventsEnabled(shapeId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeEnablePreSolveEvents(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jboolean enabled
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Shape_EnablePreSolveEvents(shapeId, enabled);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeArePreSolveEventsEnabled(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_ArePreSolveEventsEnabled(shapeId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetCircle(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Circle circle = b2Shape_GetCircle(shapeId);

    jfloat buf[3] = { circle.center.x, circle.center.y, circle.radius };
    env->SetFloatArrayRegion(result, 0, 3, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetCapsule(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Capsule capsule = b2Shape_GetCapsule(shapeId);

    jfloat buf[5] = { capsule.center1.x, capsule.center1.y, capsule.center2.x, capsule.center2.y, capsule.radius };
    env->SetFloatArrayRegion(result, 0, 5, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetPolygon(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray vertexData,
    jfloatArray info
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Polygon polygon = b2Shape_GetPolygon(shapeId);

    jfloat* verts = env->GetFloatArrayElements(vertexData, nullptr);
    for (int i = 0; i < polygon.count; i++) {
        verts[i * 2] = polygon.vertices[i].x;
        verts[i * 2 + 1] = polygon.vertices[i].y;
    }
    env->ReleaseFloatArrayElements(vertexData, verts, 0);

    jfloat infoBuf[2] = { polygon.radius, (float)polygon.count };
    env->SetFloatArrayRegion(info, 0, 2, infoBuf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetSegment(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Segment segment = b2Shape_GetSegment(shapeId);

    jfloat buf[4] = { segment.point1.x, segment.point1.y, segment.point2.x, segment.point2.y };
    env->SetFloatArrayRegion(result, 0, 4, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeSetCircle(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat centerX, jfloat centerY,
    jfloat radius
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Circle circle = {};
    circle.center = {centerX, centerY};
    circle.radius = radius;
    b2Shape_SetCircle(shapeId, &circle);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeSetCapsule(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat center1X, jfloat center1Y,
    jfloat center2X, jfloat center2Y,
    jfloat radius
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Capsule capsule = {};
    capsule.center1 = {center1X, center1Y};
    capsule.center2 = {center2X, center2Y};
    capsule.radius = radius;
    b2Shape_SetCapsule(shapeId, &capsule);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeSetPolygon(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray vertices,
    jint count,
    jfloat radius
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);

    jfloat* verts = env->GetFloatArrayElements(vertices, nullptr);
    b2Vec2 points[B2_MAX_POLYGON_VERTICES];
    for (int i = 0; i < count && i < B2_MAX_POLYGON_VERTICES; i++) {
        points[i] = {verts[i * 2], verts[i * 2 + 1]};
    }
    env->ReleaseFloatArrayElements(vertices, verts, JNI_ABORT);

    b2Hull hull = b2ComputeHull(points, count);
    b2Polygon polygon = b2MakePolygon(&hull, radius);
    b2Shape_SetPolygon(shapeId, &polygon);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeSetSegment(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat point1X, jfloat point1Y,
    jfloat point2X, jfloat point2Y
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Segment segment = {};
    segment.point1 = {point1X, point1Y};
    segment.point2 = {point2X, point2Y};
    b2Shape_SetSegment(shapeId, &segment);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeRayCast(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat originX, jfloat originY,
    jfloat translationX, jfloat translationY,
    jfloatArray floatResult,
    jintArray intResult
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);

    b2RayCastInput input = {};
    input.origin = {originX, originY};
    input.translation = {translationX, translationY};
    input.maxFraction = 1.0f;

    b2CastOutput output = b2Shape_RayCast(shapeId, &input);

    jfloat floatBuf[5] = { output.normal.x, output.normal.y, output.point.x, output.point.y, output.fraction };
    env->SetFloatArrayRegion(floatResult, 0, 5, floatBuf);

    jint intBuf[2] = { output.iterations, output.hit ? 1 : 0 };
    env->SetIntArrayRegion(intResult, 0, 2, intBuf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetClosestPoint(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat targetX, jfloat targetY,
    jfloatArray result
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Vec2 closest = b2Shape_GetClosestPoint(shapeId, {targetX, targetY});

    jfloat buf[2] = { closest.x, closest.y };
    env->SetFloatArrayRegion(result, 0, 2, buf);
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetContactCapacity(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_GetContactCapacity(shapeId);
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetShapeContactData(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jint capacity,
    jlongArray shapeHandles,
    jfloatArray floatData
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    if (capacity == 0) return 0;

    b2ContactData* contacts = new b2ContactData[capacity];
    int count = b2Shape_GetContactData(shapeId, contacts, capacity);
    serializeContactData(env, contacts, count, shapeHandles, floatData);
    delete[] contacts;
    return count;
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetSensorCapacity(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_GetSensorCapacity(shapeId);
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetSensorOverlaps(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jint capacity,
    jlongArray result
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    if (capacity == 0) return 0;

    b2ShapeId* overlaps = new b2ShapeId[capacity];
    int count = b2Shape_GetSensorOverlaps(shapeId, overlaps, capacity);

    jlong* arr = env->GetLongArrayElements(result, nullptr);
    for (int i = 0; i < count; i++) {
        arr[i] = (jlong)b2StoreShapeId(overlaps[i]);
    }
    env->ReleaseLongArrayElements(result, arr, 0);
    delete[] overlaps;
    return count;
}

// ============================================================================
// Additional Shape functions (world, userData, material, surfaceMaterial, etc.)
// ============================================================================

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetWorld(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2WorldId worldId = b2Shape_GetWorld(shapeId);
    return (jint)b2StoreWorldId(worldId);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetUserData(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    void* userData = b2Shape_GetUserData(shapeId);
    return (jlong)(intptr_t)userData;
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeSetUserData(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jlong userData
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Shape_SetUserData(shapeId, (void*)(intptr_t)userData);
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetMaterial(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    return b2Shape_GetMaterial(shapeId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeSetMaterial(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jint material
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2Shape_SetMaterial(shapeId, material);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetSurfaceMaterial(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2SurfaceMaterial mat = b2Shape_GetSurfaceMaterial(shapeId);

    float colorBits;
    memcpy(&colorBits, &mat.customColor, sizeof(float));
    jfloat buf[6] = { mat.friction, mat.restitution, mat.rollingResistance, mat.tangentSpeed, (float)mat.userMaterialId, colorBits };
    env->SetFloatArrayRegion(result, 0, 6, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeSetSurfaceMaterial(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat friction,
    jfloat restitution,
    jfloat rollingResistance,
    jfloat tangentSpeed,
    jint userMaterialId,
    jfloat customColor
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2SurfaceMaterial mat = {};
    mat.friction = friction;
    mat.restitution = restitution;
    mat.rollingResistance = rollingResistance;
    mat.tangentSpeed = tangentSpeed;
    mat.userMaterialId = userMaterialId;
    memcpy(&mat.customColor, &customColor, sizeof(float));
    b2Shape_SetSurfaceMaterial(shapeId, mat);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetChainSegment(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2ChainSegment chainSeg = b2Shape_GetChainSegment(shapeId);

    jfloat buf[9] = {
        chainSeg.ghost1.x, chainSeg.ghost1.y,
        chainSeg.segment.point1.x, chainSeg.segment.point1.y,
        chainSeg.segment.point2.x, chainSeg.segment.point2.y,
        chainSeg.ghost2.x, chainSeg.ghost2.y,
        (float)chainSeg.chainId
    };
    env->SetFloatArrayRegion(result, 0, 9, buf);
}

JNIEXPORT jlong JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetParentChain(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2ChainId chainId = b2Shape_GetParentChain(shapeId);
    if (!b2Chain_IsValid(chainId)) {
        return 0;
    }
    return (jlong)b2StoreChainId(chainId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Shape_nativeGetMassData(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloatArray result
) {
    b2ShapeId shapeId = b2LoadShapeId((uint64_t)handle);
    b2MassData massData = b2Shape_GetMassData(shapeId);

    jfloat buf[4] = { massData.mass, massData.center.x, massData.center.y, massData.rotationalInertia };
    env->SetFloatArrayRegion(result, 0, 4, buf);
}

// ============================================================================
// Chain functions
// ============================================================================

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_shapes_Chain_nativeIsValid(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ChainId chainId = b2LoadChainId((uint64_t)handle);
    return b2Chain_IsValid(chainId);
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_shapes_Chain_nativeGetWorld(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ChainId chainId = b2LoadChainId((uint64_t)handle);
    b2WorldId worldId = b2Chain_GetWorld(chainId);
    return (jint)b2StoreWorldId(worldId);
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_shapes_Chain_nativeGetSegmentCount(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ChainId chainId = b2LoadChainId((uint64_t)handle);
    return b2Chain_GetSegmentCount(chainId);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Chain_nativeGetSegments(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jlongArray result
) {
    b2ChainId chainId = b2LoadChainId((uint64_t)handle);
    int count = b2Chain_GetSegmentCount(chainId);
    if (count == 0) return;

    b2ShapeId* segments = new b2ShapeId[count];
    b2Chain_GetSegments(chainId, segments, count);

    jlong* arr = env->GetLongArrayElements(result, nullptr);
    for (int i = 0; i < count; i++) {
        arr[i] = (jlong)b2StoreShapeId(segments[i]);
    }
    env->ReleaseLongArrayElements(result, arr, 0);
    delete[] segments;
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Chain_nativeSetFriction(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat friction
) {
    b2ChainId chainId = b2LoadChainId((uint64_t)handle);
    b2Chain_SetFriction(chainId, friction);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Chain_nativeSetRestitution(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jfloat restitution
) {
    b2ChainId chainId = b2LoadChainId((uint64_t)handle);
    b2Chain_SetRestitution(chainId, restitution);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Chain_nativeSetMaterial(
    JNIEnv* env, jclass clazz,
    jlong handle,
    jint material
) {
    b2ChainId chainId = b2LoadChainId((uint64_t)handle);
    b2Chain_SetMaterial(chainId, material);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_shapes_Chain_nativeDestroy(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ChainId chainId = b2LoadChainId((uint64_t)handle);
    b2DestroyChain(chainId);
}

// ============================================================================
// Chain getters (friction, restitution, material)
// ============================================================================

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_shapes_Chain_nativeGetFriction(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ChainId chainId = b2LoadChainId((uint64_t)handle);
    return b2Chain_GetFriction(chainId);
}

JNIEXPORT jfloat JNICALL
Java_io_github_joaomcl_boks2d_shapes_Chain_nativeGetRestitution(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ChainId chainId = b2LoadChainId((uint64_t)handle);
    return b2Chain_GetRestitution(chainId);
}

JNIEXPORT jint JNICALL
Java_io_github_joaomcl_boks2d_shapes_Chain_nativeGetMaterial(
    JNIEnv* env, jclass clazz,
    jlong handle
) {
    b2ChainId chainId = b2LoadChainId((uint64_t)handle);
    return b2Chain_GetMaterial(chainId);
}

} // extern "C"
