package io.github.joaomcl.boks2d.joints

/**
 * Joint types supported by Box2D.
 */
enum class JointType {
    /** Keeps two bodies at a fixed distance */
    Distance,

    /** Applies force/torque to reach target position/angle */
    Motor,

    /** Follows a target point (for mouse interaction) */
    Mouse,

    /** Allows translation along an axis (slider) */
    Prismatic,

    /** Allows rotation around a point (hinge) */
    Revolute,

    /** Welds two bodies together rigidly */
    Weld,

    /** Simulates a wheel with suspension */
    Wheel,

    /** Disables collision between two bodies */
    Filter
}
