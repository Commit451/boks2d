package io.github.joaomcl.boks2d.joints

import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.core.World
import io.github.joaomcl.boks2d.math.Vec2

/**
 * Base class for all joints.
 * A joint connects two bodies and constrains their relative motion.
 *
 * Type-specific functions are prefixed with the joint type name. Calling a type-specific
 * function on the wrong joint type will result in undefined behavior.
 */
expect class Joint {
    /** Check if this joint reference is valid. Joints may be destroyed by the user or during world destruction. */
    val isValid: Boolean

    /** The joint type. */
    val type: JointType

    /** Get body A on this joint. */
    val bodyA: Body

    /** Get body B on this joint. */
    val bodyB: Body

    /** The local anchor point on body A. */
    var localAnchorA: Vec2

    /** The local anchor point on body B. */
    var localAnchorB: Vec2

    /** The reference angle for joints that use it (revolute, prismatic, weld). */
    var referenceAngle: Float

    /** The local axis A for joints that use it (prismatic, wheel). */
    var localAxisA: Vec2

    /** Whether connected bodies should collide. */
    var collideConnected: Boolean

    /** Wake up the connected bodies. */
    fun wakeBodies()

    /** Get the current constraint force for this joint, usually in Newtons. */
    val constraintForce: Vec2

    /** Get the current constraint torque for this joint, usually in Newton-meters. */
    val constraintTorque: Float

    /** Get the current linear separation for this joint. */
    val linearSeparation: Float

    /** Get the current angular separation for this joint. */
    val angularSeparation: Float

    /** Get the world that owns this joint. */
    val world: World

    /**
     * User data stored as a Long. Can be used as a key in a Map<Long, T> for
     * associating arbitrary objects with this joint.
     */
    var userData: Long

    /**
     * Get the constraint tuning for this joint.
     * @return Pair of (hertz, dampingRatio)
     */
    fun getConstraintTuning(): Pair<Float, Float>

    /**
     * Set the constraint tuning for this joint.
     * @param hertz The stiffness frequency in Hertz
     * @param dampingRatio The damping ratio (dimensionless)
     */
    fun setConstraintTuning(hertz: Float, dampingRatio: Float)

    // ========================================================================
    // Distance Joint functions
    // ========================================================================

    /** Set the rest length of a distance joint. */
    fun distanceJointSetLength(length: Float)

    /** Get the rest length of a distance joint. */
    fun distanceJointGetLength(): Float

    /** Enable/disable the distance joint spring. */
    fun distanceJointEnableSpring(enabled: Boolean)

    /** Is the distance joint spring enabled? */
    fun distanceJointIsSpringEnabled(): Boolean

    /** Set the distance joint spring stiffness in Hertz. */
    fun distanceJointSetSpringHertz(hertz: Float)

    /** Get the distance joint spring stiffness in Hertz. */
    fun distanceJointGetSpringHertz(): Float

    /** Set the distance joint spring damping ratio (dimensionless). */
    fun distanceJointSetSpringDampingRatio(dampingRatio: Float)

    /** Get the distance joint spring damping ratio (dimensionless). */
    fun distanceJointGetSpringDampingRatio(): Float

    /** Enable/disable the distance joint length limit. */
    fun distanceJointEnableLimit(enabled: Boolean)

    /** Is the distance joint length limit enabled? */
    fun distanceJointIsLimitEnabled(): Boolean

    /** Set the distance joint length range [minLength, maxLength]. */
    fun distanceJointSetLengthRange(minLength: Float, maxLength: Float)

    /** Get the distance joint minimum length. */
    fun distanceJointGetMinLength(): Float

    /** Get the distance joint maximum length. */
    fun distanceJointGetMaxLength(): Float

    /** Get the current distance joint length. */
    fun distanceJointGetCurrentLength(): Float

    /** Enable/disable the distance joint motor. */
    fun distanceJointEnableMotor(enabled: Boolean)

    /** Is the distance joint motor enabled? */
    fun distanceJointIsMotorEnabled(): Boolean

    /** Set the distance joint motor speed, usually in meters per second. */
    fun distanceJointSetMotorSpeed(motorSpeed: Float)

    /** Get the distance joint motor speed, usually in meters per second. */
    fun distanceJointGetMotorSpeed(): Float

    /** Set the distance joint maximum motor force, usually in Newtons. */
    fun distanceJointSetMaxMotorForce(force: Float)

    /** Get the distance joint maximum motor force, usually in Newtons. */
    fun distanceJointGetMaxMotorForce(): Float

    /** Get the distance joint current motor force, usually in Newtons. */
    fun distanceJointGetMotorForce(): Float

    // ========================================================================
    // Revolute Joint functions
    // ========================================================================

    /** Enable/disable the revolute joint spring. */
    fun revoluteJointEnableSpring(enabled: Boolean)

    /** Is the revolute joint spring enabled? */
    fun revoluteJointIsSpringEnabled(): Boolean

    /** Set the revolute joint spring stiffness in Hertz. */
    fun revoluteJointSetSpringHertz(hertz: Float)

    /** Get the revolute joint spring stiffness in Hertz. */
    fun revoluteJointGetSpringHertz(): Float

    /** Set the revolute joint spring damping ratio (dimensionless). */
    fun revoluteJointSetSpringDampingRatio(dampingRatio: Float)

    /** Get the revolute joint spring damping ratio (dimensionless). */
    fun revoluteJointGetSpringDampingRatio(): Float

    /** Set the revolute joint target angle in radians. */
    fun revoluteJointSetTargetAngle(angle: Float)

    /** Get the revolute joint target angle in radians. */
    fun revoluteJointGetTargetAngle(): Float

    /** Get the revolute joint current angle in radians. */
    fun revoluteJointGetAngle(): Float

    /** Enable/disable the revolute joint limit. */
    fun revoluteJointEnableLimit(enabled: Boolean)

    /** Is the revolute joint limit enabled? */
    fun revoluteJointIsLimitEnabled(): Boolean

    /** Get the revolute joint lower limit in radians. */
    fun revoluteJointGetLowerLimit(): Float

    /** Get the revolute joint upper limit in radians. */
    fun revoluteJointGetUpperLimit(): Float

    /** Set the revolute joint limits in radians. */
    fun revoluteJointSetLimits(lower: Float, upper: Float)

    /** Enable/disable the revolute joint motor. */
    fun revoluteJointEnableMotor(enabled: Boolean)

    /** Is the revolute joint motor enabled? */
    fun revoluteJointIsMotorEnabled(): Boolean

    /** Set the revolute joint motor speed in radians per second. */
    fun revoluteJointSetMotorSpeed(motorSpeed: Float)

    /** Get the revolute joint motor speed in radians per second. */
    fun revoluteJointGetMotorSpeed(): Float

    /** Get the revolute joint current motor torque, usually in Newton-meters. */
    fun revoluteJointGetMotorTorque(): Float

    /** Set the revolute joint maximum motor torque, usually in Newton-meters. */
    fun revoluteJointSetMaxMotorTorque(torque: Float)

    /** Get the revolute joint maximum motor torque, usually in Newton-meters. */
    fun revoluteJointGetMaxMotorTorque(): Float

    // ========================================================================
    // Prismatic Joint functions
    // ========================================================================

    /** Enable/disable the prismatic joint spring. */
    fun prismaticJointEnableSpring(enabled: Boolean)

    /** Is the prismatic joint spring enabled? */
    fun prismaticJointIsSpringEnabled(): Boolean

    /** Set the prismatic joint spring stiffness in Hertz. */
    fun prismaticJointSetSpringHertz(hertz: Float)

    /** Get the prismatic joint spring stiffness in Hertz. */
    fun prismaticJointGetSpringHertz(): Float

    /** Set the prismatic joint spring damping ratio (dimensionless). */
    fun prismaticJointSetSpringDampingRatio(dampingRatio: Float)

    /** Get the prismatic joint spring damping ratio (dimensionless). */
    fun prismaticJointGetSpringDampingRatio(): Float

    /** Set the prismatic joint target translation. */
    fun prismaticJointSetTargetTranslation(translation: Float)

    /** Get the prismatic joint target translation. */
    fun prismaticJointGetTargetTranslation(): Float

    /** Enable/disable the prismatic joint limit. */
    fun prismaticJointEnableLimit(enabled: Boolean)

    /** Is the prismatic joint limit enabled? */
    fun prismaticJointIsLimitEnabled(): Boolean

    /** Get the prismatic joint lower limit. */
    fun prismaticJointGetLowerLimit(): Float

    /** Get the prismatic joint upper limit. */
    fun prismaticJointGetUpperLimit(): Float

    /** Set the prismatic joint limits. */
    fun prismaticJointSetLimits(lower: Float, upper: Float)

    /** Enable/disable the prismatic joint motor. */
    fun prismaticJointEnableMotor(enabled: Boolean)

    /** Is the prismatic joint motor enabled? */
    fun prismaticJointIsMotorEnabled(): Boolean

    /** Set the prismatic joint motor speed, usually in meters per second. */
    fun prismaticJointSetMotorSpeed(motorSpeed: Float)

    /** Get the prismatic joint motor speed, usually in meters per second. */
    fun prismaticJointGetMotorSpeed(): Float

    /** Set the prismatic joint maximum motor force, usually in Newtons. */
    fun prismaticJointSetMaxMotorForce(force: Float)

    /** Get the prismatic joint maximum motor force, usually in Newtons. */
    fun prismaticJointGetMaxMotorForce(): Float

    /** Get the prismatic joint current motor force, usually in Newtons. */
    fun prismaticJointGetMotorForce(): Float

    /** Get the current prismatic joint translation. */
    fun prismaticJointGetTranslation(): Float

    /** Get the current prismatic joint speed. */
    fun prismaticJointGetSpeed(): Float

    // ========================================================================
    // Weld Joint functions
    // ========================================================================

    /** Set the weld joint linear stiffness in Hertz. 0 is rigid. */
    fun weldJointSetLinearHertz(hertz: Float)

    /** Get the weld joint linear stiffness in Hertz. */
    fun weldJointGetLinearHertz(): Float

    /** Set the weld joint linear damping ratio (dimensionless). */
    fun weldJointSetLinearDampingRatio(dampingRatio: Float)

    /** Get the weld joint linear damping ratio (dimensionless). */
    fun weldJointGetLinearDampingRatio(): Float

    /** Set the weld joint angular stiffness in Hertz. 0 is rigid. */
    fun weldJointSetAngularHertz(hertz: Float)

    /** Get the weld joint angular stiffness in Hertz. */
    fun weldJointGetAngularHertz(): Float

    /** Set the weld joint angular damping ratio (dimensionless). */
    fun weldJointSetAngularDampingRatio(dampingRatio: Float)

    /** Get the weld joint angular damping ratio (dimensionless). */
    fun weldJointGetAngularDampingRatio(): Float

    // ========================================================================
    // Motor Joint functions
    // ========================================================================

    /** Set the motor joint linear offset target. */
    fun motorJointSetLinearOffset(offset: Vec2)

    /** Get the motor joint linear offset target. */
    fun motorJointGetLinearOffset(): Vec2

    /** Set the motor joint angular offset target in radians. */
    fun motorJointSetAngularOffset(angularOffset: Float)

    /** Get the motor joint angular offset target in radians. */
    fun motorJointGetAngularOffset(): Float

    /** Set the motor joint maximum force, usually in Newtons. */
    fun motorJointSetMaxForce(maxForce: Float)

    /** Get the motor joint maximum force, usually in Newtons. */
    fun motorJointGetMaxForce(): Float

    /** Set the motor joint maximum torque, usually in Newton-meters. */
    fun motorJointSetMaxTorque(maxTorque: Float)

    /** Get the motor joint maximum torque, usually in Newton-meters. */
    fun motorJointGetMaxTorque(): Float

    /** Set the motor joint correction factor, usually in [0, 1]. */
    fun motorJointSetCorrectionFactor(correctionFactor: Float)

    /** Get the motor joint correction factor, usually in [0, 1]. */
    fun motorJointGetCorrectionFactor(): Float

    // ========================================================================
    // Mouse Joint functions
    // ========================================================================

    /** Set the mouse joint target. */
    fun mouseJointSetTarget(target: Vec2)

    /** Get the mouse joint target. */
    fun mouseJointGetTarget(): Vec2

    /** Set the mouse joint spring stiffness in Hertz. */
    fun mouseJointSetSpringHertz(hertz: Float)

    /** Get the mouse joint spring stiffness in Hertz. */
    fun mouseJointGetSpringHertz(): Float

    /** Set the mouse joint spring damping ratio (dimensionless). */
    fun mouseJointSetSpringDampingRatio(dampingRatio: Float)

    /** Get the mouse joint spring damping ratio (dimensionless). */
    fun mouseJointGetSpringDampingRatio(): Float

    /** Set the mouse joint maximum force, usually in Newtons. */
    fun mouseJointSetMaxForce(maxForce: Float)

    /** Get the mouse joint maximum force, usually in Newtons. */
    fun mouseJointGetMaxForce(): Float

    // ========================================================================
    // Wheel Joint functions
    // ========================================================================

    /** Enable/disable the wheel joint spring. */
    fun wheelJointEnableSpring(enabled: Boolean)

    /** Is the wheel joint spring enabled? */
    fun wheelJointIsSpringEnabled(): Boolean

    /** Set the wheel joint spring stiffness in Hertz. */
    fun wheelJointSetSpringHertz(hertz: Float)

    /** Get the wheel joint spring stiffness in Hertz. */
    fun wheelJointGetSpringHertz(): Float

    /** Set the wheel joint spring damping ratio (dimensionless). */
    fun wheelJointSetSpringDampingRatio(dampingRatio: Float)

    /** Get the wheel joint spring damping ratio (dimensionless). */
    fun wheelJointGetSpringDampingRatio(): Float

    /** Enable/disable the wheel joint limit. */
    fun wheelJointEnableLimit(enabled: Boolean)

    /** Is the wheel joint limit enabled? */
    fun wheelJointIsLimitEnabled(): Boolean

    /** Get the wheel joint lower limit. */
    fun wheelJointGetLowerLimit(): Float

    /** Get the wheel joint upper limit. */
    fun wheelJointGetUpperLimit(): Float

    /** Set the wheel joint limits. */
    fun wheelJointSetLimits(lower: Float, upper: Float)

    /** Enable/disable the wheel joint motor. */
    fun wheelJointEnableMotor(enabled: Boolean)

    /** Is the wheel joint motor enabled? */
    fun wheelJointIsMotorEnabled(): Boolean

    /** Set the wheel joint motor speed in radians per second. */
    fun wheelJointSetMotorSpeed(motorSpeed: Float)

    /** Get the wheel joint motor speed in radians per second. */
    fun wheelJointGetMotorSpeed(): Float

    /** Set the wheel joint maximum motor torque, usually in Newton-meters. */
    fun wheelJointSetMaxMotorTorque(torque: Float)

    /** Get the wheel joint maximum motor torque, usually in Newton-meters. */
    fun wheelJointGetMaxMotorTorque(): Float

    /** Get the wheel joint current motor torque, usually in Newton-meters. */
    fun wheelJointGetMotorTorque(): Float
}
