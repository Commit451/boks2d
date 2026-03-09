package io.github.joaomcl.boks2d.shapes

/**
 * Shape types supported by Box2D.
 */
enum class ShapeType {
    /** A circle shape. */
    Circle,

    /** A capsule shape (two circles connected by a rectangle). */
    Capsule,

    /** A line segment shape. */
    Segment,

    /** A convex polygon shape. */
    Polygon
}
