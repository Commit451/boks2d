#include <jni.h>
#include <box2d/box2d.h>
#include <box2d/collision.h>
#include <box2d/math_functions.h>
#include <cstdint>
#include "boks2d_utils.h"

// ============================================================================
// Distance functions
// ============================================================================

extern "C" {

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Distance_nativeSegmentDistance(
    JNIEnv* env, jclass clazz,
    jfloat p1x, jfloat p1y, jfloat q1x, jfloat q1y,
    jfloat p2x, jfloat p2y, jfloat q2x, jfloat q2y,
    jfloatArray result
) {
    b2SegmentDistanceResult r = b2SegmentDistance(
        {p1x, p1y}, {q1x, q1y},
        {p2x, p2y}, {q2x, q2y}
    );
    jfloat buf[7] = {
        r.closest1.x, r.closest1.y,
        r.closest2.x, r.closest2.y,
        r.fraction1, r.fraction2,
        r.distanceSquared
    };
    env->SetFloatArrayRegion(result, 0, 7, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Distance_nativeShapeDistance(
    JNIEnv* env, jclass clazz,
    jfloatArray proxyAPoints, jint proxyACount, jfloat proxyARadius,
    jfloatArray proxyBPoints, jint proxyBCount, jfloat proxyBRadius,
    jfloat transformAX, jfloat transformAY, jfloat transformACos, jfloat transformASin,
    jfloat transformBX, jfloat transformBY, jfloat transformBCos, jfloat transformBSin,
    jboolean useRadii,
    jfloatArray result
) {
    b2DistanceInput input = {};
    fillB2ShapeProxy(input.proxyA, env, proxyAPoints, proxyACount, proxyARadius);
    fillB2ShapeProxy(input.proxyB, env, proxyBPoints, proxyBCount, proxyBRadius);
    input.transformA = {{transformAX, transformAY}, {transformACos, transformASin}};
    input.transformB = {{transformBX, transformBY}, {transformBCos, transformBSin}};
    input.useRadii = useRadii;

    b2SimplexCache cache = {};
    cache.count = 0;

    b2DistanceOutput output = b2ShapeDistance(&input, &cache, nullptr, 0);

    jfloat buf[8] = {
        output.pointA.x, output.pointA.y,
        output.pointB.x, output.pointB.y,
        output.normal.x, output.normal.y,
        output.distance,
        (jfloat)output.iterations
    };
    env->SetFloatArrayRegion(result, 0, 8, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Distance_nativeShapeCast(
    JNIEnv* env, jclass clazz,
    jfloatArray proxyAPoints, jint proxyACount, jfloat proxyARadius,
    jfloatArray proxyBPoints, jint proxyBCount, jfloat proxyBRadius,
    jfloat transformAX, jfloat transformAY, jfloat transformACos, jfloat transformASin,
    jfloat transformBX, jfloat transformBY, jfloat transformBCos, jfloat transformBSin,
    jfloat translationBX, jfloat translationBY,
    jfloat maxFraction,
    jboolean canEncroach,
    jfloatArray result
) {
    b2ShapeCastPairInput input = {};
    fillB2ShapeProxy(input.proxyA, env, proxyAPoints, proxyACount, proxyARadius);
    fillB2ShapeProxy(input.proxyB, env, proxyBPoints, proxyBCount, proxyBRadius);
    input.transformA = {{transformAX, transformAY}, {transformACos, transformASin}};
    input.transformB = {{transformBX, transformBY}, {transformBCos, transformBSin}};
    input.translationB = {translationBX, translationBY};
    input.maxFraction = maxFraction;
    input.canEncroach = canEncroach;

    b2CastOutput output = b2ShapeCast(&input);

    jfloat buf[6] = {
        output.normal.x, output.normal.y,
        output.point.x, output.point.y,
        output.fraction,
        output.hit ? 1.0f : 0.0f
    };
    env->SetFloatArrayRegion(result, 0, 6, buf);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Distance_nativeMakeProxy(
    JNIEnv* env, jclass clazz,
    jfloatArray points, jint count, jfloat radius,
    jfloatArray resultPoints, jfloatArray resultInfo
) {
    jfloat* pts = env->GetFloatArrayElements(points, nullptr);
    b2Vec2 vecs[B2_MAX_POLYGON_VERTICES];
    for (int i = 0; i < count && i < B2_MAX_POLYGON_VERTICES; i++) {
        vecs[i] = {pts[i * 2], pts[i * 2 + 1]};
    }
    env->ReleaseFloatArrayElements(points, pts, JNI_ABORT);

    b2ShapeProxy proxy = b2MakeProxy(vecs, count, radius);

    jfloat resPts[16]; // max 8 vertices * 2
    for (int i = 0; i < proxy.count && i < 8; i++) {
        resPts[i * 2] = proxy.points[i].x;
        resPts[i * 2 + 1] = proxy.points[i].y;
    }
    env->SetFloatArrayRegion(resultPoints, 0, proxy.count * 2, resPts);

    jfloat info[2] = {(jfloat)proxy.count, proxy.radius};
    env->SetFloatArrayRegion(resultInfo, 0, 2, info);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Distance_nativeMakeOffsetProxy(
    JNIEnv* env, jclass clazz,
    jfloatArray points, jint count, jfloat radius,
    jfloat posX, jfloat posY,
    jfloat rotCos, jfloat rotSin,
    jfloatArray resultPoints, jfloatArray resultInfo
) {
    jfloat* pts = env->GetFloatArrayElements(points, nullptr);
    b2Vec2 vecs[B2_MAX_POLYGON_VERTICES];
    for (int i = 0; i < count && i < B2_MAX_POLYGON_VERTICES; i++) {
        vecs[i] = {pts[i * 2], pts[i * 2 + 1]};
    }
    env->ReleaseFloatArrayElements(points, pts, JNI_ABORT);

    b2ShapeProxy proxy = b2MakeOffsetProxy(vecs, count, radius, {posX, posY}, {rotCos, rotSin});

    jfloat resPts[16];
    for (int i = 0; i < proxy.count && i < 8; i++) {
        resPts[i * 2] = proxy.points[i].x;
        resPts[i * 2 + 1] = proxy.points[i].y;
    }
    env->SetFloatArrayRegion(resultPoints, 0, proxy.count * 2, resPts);

    jfloat info[2] = {(jfloat)proxy.count, proxy.radius};
    env->SetFloatArrayRegion(resultInfo, 0, 2, info);
}

} // extern "C"

// ============================================================================
// Geometry functions (local helpers - not exported)
// ============================================================================

// Helper: fill b2Hull from float array
static void fillHull(b2Hull& hull, JNIEnv* env, jfloatArray points, jint count) {
    jfloat* pts = env->GetFloatArrayElements(points, nullptr);
    hull.count = count;
    for (int i = 0; i < count && i < B2_MAX_POLYGON_VERTICES; i++) {
        hull.points[i] = {pts[i * 2], pts[i * 2 + 1]};
    }
    env->ReleaseFloatArrayElements(points, pts, JNI_ABORT);
}

// Helper: fill b2Polygon from verts float array via b2ComputeHull + b2MakePolygon
static b2Polygon makeNativePolygon(JNIEnv* env, jfloatArray verts, jint vertCount, jfloat radius) {
    jfloat* pts = env->GetFloatArrayElements(verts, nullptr);
    b2Vec2 points[B2_MAX_POLYGON_VERTICES];
    for (int i = 0; i < vertCount && i < B2_MAX_POLYGON_VERTICES; i++) {
        points[i] = {pts[i * 2], pts[i * 2 + 1]};
    }
    env->ReleaseFloatArrayElements(verts, pts, JNI_ABORT);
    b2Hull hull = b2ComputeHull(points, vertCount);
    return b2MakePolygon(&hull, radius);
}

// Helper: write b2Polygon to result float array
// Format: [count, radius, v0x, v0y, v1x, v1y, ...]
static void writePolygonResult(JNIEnv* env, jfloatArray result, const b2Polygon& poly) {
    jfloat arr[18]; // 2 header + 8 verts * 2
    arr[0] = (jfloat)poly.count;
    arr[1] = poly.radius;
    for (int i = 0; i < poly.count && i < B2_MAX_POLYGON_VERTICES; i++) {
        arr[2 + i * 2] = poly.vertices[i].x;
        arr[3 + i * 2] = poly.vertices[i].y;
    }
    env->SetFloatArrayRegion(result, 0, 2 + poly.count * 2, arr);
}

// Helper: write b2CastOutput to result float array
// Format: [normalX, normalY, pointX, pointY, fraction, iterations, hit]
static void writeCastOutputResult(JNIEnv* env, jfloatArray result, const b2CastOutput& output) {
    jfloat arr[7] = {
        output.normal.x, output.normal.y,
        output.point.x, output.point.y,
        output.fraction,
        (jfloat)output.iterations,
        output.hit ? 1.0f : 0.0f
    };
    env->SetFloatArrayRegion(result, 0, 7, arr);
}

// Helper: deserialize collision planes from float array
// Each plane: [normalX, normalY, offset, pushLimit, push, clipVelocity(0/1)]
static void deserializeCollisionPlanes(JNIEnv* env, jfloatArray planesArr, jint count, b2CollisionPlane* out) {
    jfloat* data = env->GetFloatArrayElements(planesArr, nullptr);
    for (int i = 0; i < count; i++) {
        int off = i * 6;
        out[i].plane.normal = {data[off], data[off + 1]};
        out[i].plane.offset = data[off + 2];
        out[i].pushLimit = data[off + 3];
        out[i].push = data[off + 4];
        out[i].clipVelocity = data[off + 5] != 0.0f;
    }
    env->ReleaseFloatArrayElements(planesArr, data, JNI_ABORT);
}

// Helper: write b2MassData to result float array
// Format: [mass, centerX, centerY, rotationalInertia]
static void writeMassDataResult(JNIEnv* env, jfloatArray result, const b2MassData& data) {
    jfloat arr[4] = {data.mass, data.center.x, data.center.y, data.rotationalInertia};
    env->SetFloatArrayRegion(result, 0, 4, arr);
}

// Helper: write b2AABB to result float array
// Format: [lbX, lbY, ubX, ubY]
static void writeAABBResult(JNIEnv* env, jfloatArray result, const b2AABB& aabb) {
    jfloat arr[4] = {aabb.lowerBound.x, aabb.lowerBound.y, aabb.upperBound.x, aabb.upperBound.y};
    env->SetFloatArrayRegion(result, 0, 4, arr);
}

// Helper: fill b2ShapeCastInput from proxy data
static void fillShapeCastInput(b2ShapeCastInput& input, JNIEnv* env,
    jfloatArray proxyPoints, jint proxyCount, jfloat proxyRadius,
    jfloat tx, jfloat ty, jfloat maxFraction
) {
    jfloat* pts = env->GetFloatArrayElements(proxyPoints, nullptr);
    input.proxy.count = proxyCount;
    input.proxy.radius = proxyRadius;
    for (int i = 0; i < proxyCount && i < B2_MAX_POLYGON_VERTICES; i++) {
        input.proxy.points[i] = {pts[i * 2], pts[i * 2 + 1]};
    }
    env->ReleaseFloatArrayElements(proxyPoints, pts, JNI_ABORT);
    input.translation = {tx, ty};
    input.maxFraction = maxFraction;
}

extern "C" {

// ============================================================================
// Geometry functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeComputeHull(
    JNIEnv* env, jclass clazz,
    jfloatArray points, jint count, jfloatArray result
) {
    jfloat* pts = env->GetFloatArrayElements(points, nullptr);
    b2Vec2 vecs[B2_MAX_POLYGON_VERTICES];
    for (int i = 0; i < count && i < B2_MAX_POLYGON_VERTICES; i++) {
        vecs[i] = {pts[i * 2], pts[i * 2 + 1]};
    }
    env->ReleaseFloatArrayElements(points, pts, JNI_ABORT);

    b2Hull hull = b2ComputeHull(vecs, count);

    jfloat arr[17];
    arr[0] = (jfloat)hull.count;
    for (int i = 0; i < hull.count; i++) {
        arr[1 + i * 2] = hull.points[i].x;
        arr[2 + i * 2] = hull.points[i].y;
    }
    env->SetFloatArrayRegion(result, 0, 1 + hull.count * 2, arr);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeValidateHull(
    JNIEnv* env, jclass clazz,
    jfloatArray points, jint count
) {
    b2Hull hull;
    fillHull(hull, env, points, count);
    return b2ValidateHull(&hull);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeMakePolygon(
    JNIEnv* env, jclass clazz,
    jfloatArray hullPoints, jint hullCount, jfloat radius, jfloatArray result
) {
    b2Hull hull;
    fillHull(hull, env, hullPoints, hullCount);
    b2Polygon poly = b2MakePolygon(&hull, radius);
    writePolygonResult(env, result, poly);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeMakeOffsetPolygon(
    JNIEnv* env, jclass clazz,
    jfloatArray hullPoints, jint hullCount,
    jfloat posX, jfloat posY, jfloat rotCos, jfloat rotSin,
    jfloatArray result
) {
    b2Hull hull;
    fillHull(hull, env, hullPoints, hullCount);
    b2Polygon poly = b2MakeOffsetPolygon(&hull, {posX, posY}, {rotCos, rotSin});
    writePolygonResult(env, result, poly);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeMakeOffsetRoundedPolygon(
    JNIEnv* env, jclass clazz,
    jfloatArray hullPoints, jint hullCount,
    jfloat posX, jfloat posY, jfloat rotCos, jfloat rotSin, jfloat radius,
    jfloatArray result
) {
    b2Hull hull;
    fillHull(hull, env, hullPoints, hullCount);
    b2Polygon poly = b2MakeOffsetRoundedPolygon(&hull, {posX, posY}, {rotCos, rotSin}, radius);
    writePolygonResult(env, result, poly);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeMakeSquare(
    JNIEnv* env, jclass clazz,
    jfloat halfWidth, jfloatArray result
) {
    b2Polygon poly = b2MakeSquare(halfWidth);
    writePolygonResult(env, result, poly);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeMakeBox(
    JNIEnv* env, jclass clazz,
    jfloat halfWidth, jfloat halfHeight, jfloatArray result
) {
    b2Polygon poly = b2MakeBox(halfWidth, halfHeight);
    writePolygonResult(env, result, poly);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeMakeRoundedBox(
    JNIEnv* env, jclass clazz,
    jfloat halfWidth, jfloat halfHeight, jfloat radius, jfloatArray result
) {
    b2Polygon poly = b2MakeRoundedBox(halfWidth, halfHeight, radius);
    writePolygonResult(env, result, poly);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeMakeOffsetBox(
    JNIEnv* env, jclass clazz,
    jfloat halfWidth, jfloat halfHeight,
    jfloat cx, jfloat cy, jfloat rotCos, jfloat rotSin,
    jfloatArray result
) {
    b2Polygon poly = b2MakeOffsetBox(halfWidth, halfHeight, {cx, cy}, {rotCos, rotSin});
    writePolygonResult(env, result, poly);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeMakeOffsetRoundedBox(
    JNIEnv* env, jclass clazz,
    jfloat halfWidth, jfloat halfHeight,
    jfloat cx, jfloat cy, jfloat rotCos, jfloat rotSin, jfloat radius,
    jfloatArray result
) {
    b2Polygon poly = b2MakeOffsetRoundedBox(halfWidth, halfHeight, {cx, cy}, {rotCos, rotSin}, radius);
    writePolygonResult(env, result, poly);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeTransformPolygon(
    JNIEnv* env, jclass clazz,
    jfloat px, jfloat py, jfloat rotCos, jfloat rotSin,
    jfloatArray verts, jint vertCount, jfloat radius,
    jfloatArray result
) {
    b2Polygon poly = makeNativePolygon(env, verts, vertCount, radius);
    b2Transform transform = {};
    transform.p = {px, py};
    transform.q = {rotCos, rotSin};
    b2Polygon transformed = b2TransformPolygon(transform, &poly);
    writePolygonResult(env, result, transformed);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativePointInCircle(
    JNIEnv* env, jclass clazz,
    jfloat px, jfloat py, jfloat cx, jfloat cy, jfloat radius
) {
    b2Circle circle = {};
    circle.center = {cx, cy};
    circle.radius = radius;
    return b2PointInCircle({px, py}, &circle);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativePointInCapsule(
    JNIEnv* env, jclass clazz,
    jfloat px, jfloat py,
    jfloat c1x, jfloat c1y, jfloat c2x, jfloat c2y, jfloat radius
) {
    b2Capsule capsule = {};
    capsule.center1 = {c1x, c1y};
    capsule.center2 = {c2x, c2y};
    capsule.radius = radius;
    return b2PointInCapsule({px, py}, &capsule);
}

JNIEXPORT jboolean JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativePointInPolygon(
    JNIEnv* env, jclass clazz,
    jfloat px, jfloat py,
    jfloatArray verts, jint vertCount, jfloat radius
) {
    b2Polygon poly = makeNativePolygon(env, verts, vertCount, radius);
    return b2PointInPolygon({px, py}, &poly);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeRayCastCircle(
    JNIEnv* env, jclass clazz,
    jfloat ox, jfloat oy, jfloat tx, jfloat ty, jfloat maxFraction,
    jfloat cx, jfloat cy, jfloat radius,
    jfloatArray result
) {
    b2RayCastInput input = {};
    input.origin = {ox, oy};
    input.translation = {tx, ty};
    input.maxFraction = maxFraction;
    b2Circle circle = {};
    circle.center = {cx, cy};
    circle.radius = radius;
    b2CastOutput output = b2RayCastCircle(&input, &circle);
    writeCastOutputResult(env, result, output);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeRayCastCapsule(
    JNIEnv* env, jclass clazz,
    jfloat ox, jfloat oy, jfloat tx, jfloat ty, jfloat maxFraction,
    jfloat c1x, jfloat c1y, jfloat c2x, jfloat c2y, jfloat radius,
    jfloatArray result
) {
    b2RayCastInput input = {};
    input.origin = {ox, oy};
    input.translation = {tx, ty};
    input.maxFraction = maxFraction;
    b2Capsule capsule = {};
    capsule.center1 = {c1x, c1y};
    capsule.center2 = {c2x, c2y};
    capsule.radius = radius;
    b2CastOutput output = b2RayCastCapsule(&input, &capsule);
    writeCastOutputResult(env, result, output);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeRayCastSegment(
    JNIEnv* env, jclass clazz,
    jfloat ox, jfloat oy, jfloat tx, jfloat ty, jfloat maxFraction,
    jfloat p1x, jfloat p1y, jfloat p2x, jfloat p2y, jboolean oneSided,
    jfloatArray result
) {
    b2RayCastInput input = {};
    input.origin = {ox, oy};
    input.translation = {tx, ty};
    input.maxFraction = maxFraction;
    b2Segment segment = {};
    segment.point1 = {p1x, p1y};
    segment.point2 = {p2x, p2y};
    b2CastOutput output = b2RayCastSegment(&input, &segment, oneSided);
    writeCastOutputResult(env, result, output);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeRayCastPolygon(
    JNIEnv* env, jclass clazz,
    jfloat ox, jfloat oy, jfloat tx, jfloat ty, jfloat maxFraction,
    jfloatArray verts, jint vertCount, jfloat radius,
    jfloatArray result
) {
    b2RayCastInput input = {};
    input.origin = {ox, oy};
    input.translation = {tx, ty};
    input.maxFraction = maxFraction;
    b2Polygon poly = makeNativePolygon(env, verts, vertCount, radius);
    b2CastOutput output = b2RayCastPolygon(&input, &poly);
    writeCastOutputResult(env, result, output);
}

// ============================================================================
// CharacterMover functions
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_CharacterMover_nativeSolvePlanes(
    JNIEnv* env, jclass clazz,
    jfloat dx, jfloat dy,
    jfloatArray planesArr, jint planeCount,
    jfloatArray result
) {
    b2CollisionPlane planes[16]; // max reasonable count
    int count = planeCount < 16 ? planeCount : 16;
    deserializeCollisionPlanes(env, planesArr, count, planes);

    b2PlaneSolverResult solverResult = b2SolvePlanes({dx, dy}, planes, count);

    jfloat arr[3] = {solverResult.translation.x, solverResult.translation.y, (jfloat)solverResult.iterationCount};
    env->SetFloatArrayRegion(result, 0, 3, arr);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_CharacterMover_nativeClipVector(
    JNIEnv* env, jclass clazz,
    jfloat vx, jfloat vy,
    jfloatArray planesArr, jint planeCount,
    jfloatArray result
) {
    b2CollisionPlane planes[16];
    int count = planeCount < 16 ? planeCount : 16;
    deserializeCollisionPlanes(env, planesArr, count, planes);

    b2Vec2 clipped = b2ClipVector({vx, vy}, planes, count);

    jfloat arr[2] = {clipped.x, clipped.y};
    env->SetFloatArrayRegion(result, 0, 2, arr);
}

// ============================================================================
// Geometry — Mass computation
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeComputeCircleMass(
    JNIEnv* env, jclass clazz,
    jfloat cx, jfloat cy, jfloat radius, jfloat density,
    jfloatArray result
) {
    b2Circle circle = {};
    circle.center = {cx, cy};
    circle.radius = radius;
    b2MassData data = b2ComputeCircleMass(&circle, density);
    writeMassDataResult(env, result, data);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeComputeCapsuleMass(
    JNIEnv* env, jclass clazz,
    jfloat c1x, jfloat c1y, jfloat c2x, jfloat c2y, jfloat radius, jfloat density,
    jfloatArray result
) {
    b2Capsule capsule = {};
    capsule.center1 = {c1x, c1y};
    capsule.center2 = {c2x, c2y};
    capsule.radius = radius;
    b2MassData data = b2ComputeCapsuleMass(&capsule, density);
    writeMassDataResult(env, result, data);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeComputePolygonMass(
    JNIEnv* env, jclass clazz,
    jfloatArray verts, jint vertCount, jfloat radius, jfloat density,
    jfloatArray result
) {
    b2Polygon poly = makeNativePolygon(env, verts, vertCount, radius);
    b2MassData data = b2ComputePolygonMass(&poly, density);
    writeMassDataResult(env, result, data);
}

// ============================================================================
// Geometry — AABB computation
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeComputeCircleAABB(
    JNIEnv* env, jclass clazz,
    jfloat cx, jfloat cy, jfloat radius,
    jfloat px, jfloat py, jfloat rotCos, jfloat rotSin,
    jfloatArray result
) {
    b2Circle circle = {};
    circle.center = {cx, cy};
    circle.radius = radius;
    b2Transform transform = {};
    transform.p = {px, py};
    transform.q = {rotCos, rotSin};
    b2AABB aabb = b2ComputeCircleAABB(&circle, transform);
    writeAABBResult(env, result, aabb);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeComputeCapsuleAABB(
    JNIEnv* env, jclass clazz,
    jfloat c1x, jfloat c1y, jfloat c2x, jfloat c2y, jfloat radius,
    jfloat px, jfloat py, jfloat rotCos, jfloat rotSin,
    jfloatArray result
) {
    b2Capsule capsule = {};
    capsule.center1 = {c1x, c1y};
    capsule.center2 = {c2x, c2y};
    capsule.radius = radius;
    b2Transform transform = {};
    transform.p = {px, py};
    transform.q = {rotCos, rotSin};
    b2AABB aabb = b2ComputeCapsuleAABB(&capsule, transform);
    writeAABBResult(env, result, aabb);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeComputePolygonAABB(
    JNIEnv* env, jclass clazz,
    jfloatArray verts, jint vertCount, jfloat radius,
    jfloat px, jfloat py, jfloat rotCos, jfloat rotSin,
    jfloatArray result
) {
    b2Polygon poly = makeNativePolygon(env, verts, vertCount, radius);
    b2Transform transform = {};
    transform.p = {px, py};
    transform.q = {rotCos, rotSin};
    b2AABB aabb = b2ComputePolygonAABB(&poly, transform);
    writeAABBResult(env, result, aabb);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeComputeSegmentAABB(
    JNIEnv* env, jclass clazz,
    jfloat p1x, jfloat p1y, jfloat p2x, jfloat p2y,
    jfloat px, jfloat py, jfloat rotCos, jfloat rotSin,
    jfloatArray result
) {
    b2Segment segment = {};
    segment.point1 = {p1x, p1y};
    segment.point2 = {p2x, p2y};
    b2Transform transform = {};
    transform.p = {px, py};
    transform.q = {rotCos, rotSin};
    b2AABB aabb = b2ComputeSegmentAABB(&segment, transform);
    writeAABBResult(env, result, aabb);
}

// ============================================================================
// Geometry — Shape casts
// ============================================================================

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeShapeCastCircle(
    JNIEnv* env, jclass clazz,
    jfloatArray proxyPoints, jint proxyCount, jfloat proxyRadius,
    jfloat tx, jfloat ty, jfloat maxFraction,
    jfloat cx, jfloat cy, jfloat radius,
    jfloatArray result
) {
    b2ShapeCastInput input;
    fillShapeCastInput(input, env, proxyPoints, proxyCount, proxyRadius, tx, ty, maxFraction);
    b2Circle circle = {};
    circle.center = {cx, cy};
    circle.radius = radius;
    b2CastOutput output = b2ShapeCastCircle(&input, &circle);
    writeCastOutputResult(env, result, output);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeShapeCastCapsule(
    JNIEnv* env, jclass clazz,
    jfloatArray proxyPoints, jint proxyCount, jfloat proxyRadius,
    jfloat tx, jfloat ty, jfloat maxFraction,
    jfloat c1x, jfloat c1y, jfloat c2x, jfloat c2y, jfloat radius,
    jfloatArray result
) {
    b2ShapeCastInput input;
    fillShapeCastInput(input, env, proxyPoints, proxyCount, proxyRadius, tx, ty, maxFraction);
    b2Capsule capsule = {};
    capsule.center1 = {c1x, c1y};
    capsule.center2 = {c2x, c2y};
    capsule.radius = radius;
    b2CastOutput output = b2ShapeCastCapsule(&input, &capsule);
    writeCastOutputResult(env, result, output);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeShapeCastSegment(
    JNIEnv* env, jclass clazz,
    jfloatArray proxyPoints, jint proxyCount, jfloat proxyRadius,
    jfloat tx, jfloat ty, jfloat maxFraction,
    jfloat p1x, jfloat p1y, jfloat p2x, jfloat p2y,
    jfloatArray result
) {
    b2ShapeCastInput input;
    fillShapeCastInput(input, env, proxyPoints, proxyCount, proxyRadius, tx, ty, maxFraction);
    b2Segment segment = {};
    segment.point1 = {p1x, p1y};
    segment.point2 = {p2x, p2y};
    b2CastOutput output = b2ShapeCastSegment(&input, &segment);
    writeCastOutputResult(env, result, output);
}

JNIEXPORT void JNICALL
Java_io_github_joaomcl_boks2d_collision_Geometry_nativeShapeCastPolygon(
    JNIEnv* env, jclass clazz,
    jfloatArray proxyPoints, jint proxyCount, jfloat proxyRadius,
    jfloat tx, jfloat ty, jfloat maxFraction,
    jfloatArray verts, jint vertCount, jfloat radius,
    jfloatArray result
) {
    b2ShapeCastInput input;
    fillShapeCastInput(input, env, proxyPoints, proxyCount, proxyRadius, tx, ty, maxFraction);
    b2Polygon poly = makeNativePolygon(env, verts, vertCount, radius);
    b2CastOutput output = b2ShapeCastPolygon(&input, &poly);
    writeCastOutputResult(env, result, output);
}

} // extern "C"
