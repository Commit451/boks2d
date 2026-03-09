#pragma once
#include <jni.h>
#include <box2d/box2d.h>

// Helper: serialize b2ContactData array into JNI arrays
static inline void serializeContactData(
    JNIEnv* env,
    b2ContactData* contacts, int count,
    jlongArray shapeHandles, jfloatArray floatData
) {
    jlong* shapeArr = env->GetLongArrayElements(shapeHandles, nullptr);
    jfloat* floatArr = env->GetFloatArrayElements(floatData, nullptr);

    for (int i = 0; i < count; i++) {
        shapeArr[i * 2] = (jlong)b2StoreShapeId(contacts[i].shapeIdA);
        shapeArr[i * 2 + 1] = (jlong)b2StoreShapeId(contacts[i].shapeIdB);

        int offset = i * 9;
        b2Manifold& m = contacts[i].manifold;
        floatArr[offset] = m.normal.x;
        floatArr[offset + 1] = m.normal.y;
        if (m.pointCount >= 1) {
            floatArr[offset + 2] = m.points[0].point.x;
            floatArr[offset + 3] = m.points[0].point.y;
            floatArr[offset + 4] = m.points[0].normalImpulse;
        }
        if (m.pointCount >= 2) {
            floatArr[offset + 5] = m.points[1].point.x;
            floatArr[offset + 6] = m.points[1].point.y;
            floatArr[offset + 7] = m.points[1].normalImpulse;
        }
        floatArr[offset + 8] = (float)m.pointCount;
    }

    env->ReleaseLongArrayElements(shapeHandles, shapeArr, 0);
    env->ReleaseFloatArrayElements(floatData, floatArr, 0);
}

// Helper: fill a b2ShapeProxy from JNI float array
static inline void fillB2ShapeProxy(b2ShapeProxy& proxy, JNIEnv* env, jfloatArray points, jint count, jfloat radius) {
    jfloat* pts = env->GetFloatArrayElements(points, nullptr);
    proxy.count = count;
    proxy.radius = radius;
    for (int i = 0; i < count && i < B2_MAX_POLYGON_VERTICES; i++) {
        proxy.points[i] = {pts[i * 2], pts[i * 2 + 1]};
    }
    env->ReleaseFloatArrayElements(points, pts, JNI_ABORT);
}
