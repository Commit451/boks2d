package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.collision.AABB
import io.github.joaomcl.boks2d.collision.ContactData
import io.github.joaomcl.boks2d.joints.Joint
import io.github.joaomcl.boks2d.math.Rot
import io.github.joaomcl.boks2d.math.Transform
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.*

/**
 * A rigid body in the physics world.
 */
expect class Body {
    /**
     * Get or set the body type (Static, Kinematic, or Dynamic).
     */
    var type: BodyType

    /**
     * Check if this body reference is valid.
     */
    val isValid: Boolean

    /**
     * Get the world position of the body's origin.
     */
    val position: Vec2

    /**
     * Get the body's rotation.
     */
    val rotation: Rot

    /**
     * The body's transform (position + rotation).
     */
    var transform: Transform

    /**
     * The body's angle in radians.
     */
    val angle: Float

    /**
     * The linear velocity of the body's center of mass.
     */
    var linearVelocity: Vec2

    /**
     * The angular velocity in radians per second.
     */
    var angularVelocity: Float

    /**
     * Apply a force at a world point.
     * If the force is not applied at the center of mass, it will generate a torque.
     *
     * @param force The world force vector (usually in Newtons)
     * @param point The world position of the point of application
     * @param wake Whether to wake up the body if sleeping
     */
    fun applyForce(force: Vec2, point: Vec2, wake: Boolean = true)

    /**
     * Apply a force to the center of mass.
     *
     * @param force The world force vector (usually in Newtons)
     * @param wake Whether to wake up the body if sleeping
     */
    fun applyForceToCenter(force: Vec2, wake: Boolean = true)

    /**
     * Apply an impulse at a world point.
     * This immediately modifies the velocity.
     *
     * @param impulse The world impulse vector (usually in N*s or kg*m/s)
     * @param point The world position of the point of application
     * @param wake Whether to wake up the body if sleeping
     */
    fun applyLinearImpulse(impulse: Vec2, point: Vec2, wake: Boolean = true)

    /**
     * Apply an impulse to the center of mass.
     *
     * @param impulse The world impulse vector (usually in N*s or kg*m/s)
     * @param wake Whether to wake up the body if sleeping
     */
    fun applyLinearImpulseToCenter(impulse: Vec2, wake: Boolean = true)

    /**
     * Apply a torque.
     *
     * @param torque The torque about the z-axis (usually in N*m)
     * @param wake Whether to wake up the body if sleeping
     */
    fun applyTorque(torque: Float, wake: Boolean = true)

    /**
     * Apply an angular impulse.
     *
     * @param impulse The angular impulse (usually in kg*m*m/s)
     * @param wake Whether to wake up the body if sleeping
     */
    fun applyAngularImpulse(impulse: Float, wake: Boolean = true)

    /**
     * Get the mass of the body (usually in kilograms).
     */
    val mass: Float

    /**
     * Get the rotational inertia about the center of mass.
     */
    val inertia: Float

    /**
     * Get the world center of mass position.
     */
    val worldCenter: Vec2

    /**
     * Get the local center of mass position.
     */
    val localCenterOfMass: Vec2

    /**
     * Is this body awake?
     */
    var isAwake: Boolean

    /**
     * Is this body enabled?
     */
    var isEnabled: Boolean

    /**
     * The gravity scale.
     */
    var gravityScale: Float

    /**
     * Linear damping. Controls how quickly the linear velocity decreases.
     */
    var linearDamping: Float

    /**
     * Angular damping. Controls how quickly the angular velocity decreases.
     */
    var angularDamping: Float

    /**
     * Whether sleep is enabled for this body.
     */
    var isSleepEnabled: Boolean

    /**
     * The sleep threshold speed. A body will not sleep below this speed.
     */
    var sleepThreshold: Float

    /**
     * Whether this body has fixed rotation (cannot rotate).
     */
    var isFixedRotation: Boolean

    /**
     * Whether this body is a bullet (uses continuous collision detection).
     */
    var isBullet: Boolean

    // Coordinate transforms

    /**
     * Get a local point given a world point.
     */
    fun getLocalPoint(worldPoint: Vec2): Vec2

    /**
     * Get a world point given a local point.
     */
    fun getWorldPoint(localPoint: Vec2): Vec2

    /**
     * Get a local vector given a world vector.
     */
    fun getLocalVector(worldVector: Vec2): Vec2

    /**
     * Get a world vector given a local vector.
     */
    fun getWorldVector(localVector: Vec2): Vec2

    // Events

    /**
     * Enable or disable contact events for all shapes on this body.
     */
    fun enableContactEvents(enabled: Boolean)

    /**
     * Enable or disable hit events for all shapes on this body.
     */
    fun enableHitEvents(enabled: Boolean)

    // Target transform (for kinematic bodies)

    /**
     * Set the target transform for a kinematic body. This will be reached
     * over the given time step.
     */
    fun setTargetTransform(target: Transform, timeStep: Float)

    // Velocity queries

    /**
     * Get the linear velocity of a local point on the body (in world coordinates).
     */
    fun getLocalPointVelocity(localPoint: Vec2): Vec2

    /**
     * Get the linear velocity of a world point attached to the body.
     */
    fun getWorldPointVelocity(worldPoint: Vec2): Vec2

    // Mass data

    /**
     * Set the mass data for this body.
     */
    fun setMassData(massData: MassData)

    /**
     * Get the mass data for this body.
     */
    fun getMassData(): MassData

    /**
     * Recompute the body mass properties from all attached shapes.
     */
    fun applyMassFromShapes()

    // Shape/Joint/Contact queries

    /**
     * Get the number of shapes attached to this body.
     */
    val shapeCount: Int

    /**
     * Get all shapes attached to this body.
     */
    fun getShapes(): List<Shape>

    /**
     * Get the number of joints connected to this body.
     */
    val jointCount: Int

    /**
     * Get all joints connected to this body.
     */
    fun getJoints(): List<Joint>

    /**
     * Get the maximum number of contacts for this body (capacity).
     */
    val contactCount: Int

    /**
     * Get contact data for this body.
     */
    fun getContactData(): List<ContactData>

    // Shape creation methods

    /**
     * Create a circle shape and attach it to this body.
     *
     * @param def The shape definition (density, friction, etc.)
     * @param circle The circle geometry
     * @return The created shape
     */
    fun createCircleShape(def: ShapeDef, circle: Circle): Shape

    /**
     * Create a capsule shape and attach it to this body.
     *
     * @param def The shape definition (density, friction, etc.)
     * @param capsule The capsule geometry
     * @return The created shape
     */
    fun createCapsuleShape(def: ShapeDef, capsule: Capsule): Shape

    /**
     * Create a polygon shape and attach it to this body.
     *
     * @param def The shape definition (density, friction, etc.)
     * @param polygon The polygon geometry
     * @return The created shape
     */
    fun createPolygonShape(def: ShapeDef, polygon: Polygon): Shape

    /**
     * Create a segment (line) shape and attach it to this body.
     *
     * @param def The shape definition (density, friction, etc.)
     * @param segment The segment geometry
     * @return The created shape
     */
    fun createSegmentShape(def: ShapeDef, segment: Segment): Shape

    /**
     * Compute the axis-aligned bounding box of all shapes attached to this body.
     * This may not encompass the body origin. If there are no shapes attached
     * then the returned AABB is empty and centered on the body origin.
     */
    val aabb: AABB

    /**
     * Create a chain shape and attach it to this body.
     *
     * @param def The chain definition
     * @return The created chain
     */
    fun createChain(def: ChainDef): Chain

    /**
     * The body's name. Useful for debugging.
     */
    var name: String?

    /**
     * User data stored as a Long. Can be used as a key in a Map<Long, T> for
     * associating arbitrary objects with this body.
     */
    var userData: Long

    /**
     * Get the world that owns this body.
     */
    val world: World
}
