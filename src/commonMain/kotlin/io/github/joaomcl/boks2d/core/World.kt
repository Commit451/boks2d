package io.github.joaomcl.boks2d.core

import io.github.joaomcl.boks2d.collision.*
import io.github.joaomcl.boks2d.joints.*
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.Capsule
import io.github.joaomcl.boks2d.shapes.Shape

/**
 * A physics world that contains bodies and manages simulation.
 *
 * @param def World configuration. Use WorldDef() for defaults or customize as needed.
 */
expect class World(def: WorldDef) {
    /**
     * Advance the simulation by one time step.
     *
     * @param timeStep The time to simulate (typically 1/60 second)
     * @param subStepCount Number of sub-steps for improved accuracy (default: 4)
     */
    fun step(timeStep: Float, subStepCount: Int = 4)

    /**
     * Create a new body in this world.
     *
     * @param def The body definition
     * @return The created body
     */
    fun createBody(def: BodyDef): Body

    /**
     * Destroy a body and remove it from the world.
     *
     * @param body The body to destroy
     */
    fun destroyBody(body: Body)

    /**
     * The gravity vector.
     */
    var gravity: Vec2

    /**
     * Destroy this world and all its contents.
     * After calling this, the world should not be used.
     */
    fun destroy()

    // Joint creation methods

    /** Create a revolute (hinge) joint. */
    fun createRevoluteJoint(def: RevoluteJointDef): Joint

    /** Create a distance joint. */
    fun createDistanceJoint(def: DistanceJointDef): Joint

    /** Create a weld joint. */
    fun createWeldJoint(def: WeldJointDef): Joint

    /** Create a motor joint. */
    fun createMotorJoint(def: MotorJointDef): Joint

    /** Create a mouse joint. */
    fun createMouseJoint(def: MouseJointDef): Joint

    /** Create a prismatic (slider) joint. */
    fun createPrismaticJoint(def: PrismaticJointDef): Joint

    /** Create a wheel joint. */
    fun createWheelJoint(def: WheelJointDef): Joint

    /** Destroy a joint. */
    fun destroyJoint(joint: Joint)

    // Query methods

    /**
     * Cast a ray and return the closest hit.
     *
     * @param origin The starting point of the ray
     * @param translation The ray direction and length (origin + translation = end point)
     * @param filter Query filter to select which shapes to test
     * @return The result of the raycast
     */
    fun castRayClosest(
        origin: Vec2,
        translation: Vec2,
        filter: QueryFilter = QueryFilter.Default
    ): RayResult

    // World properties

    /** Check if this world reference is valid. */
    val isValid: Boolean

    /** Enable or disable sleeping. */
    var isSleepingEnabled: Boolean

    /** Enable or disable continuous collision. */
    var isContinuousEnabled: Boolean

    /** The restitution speed threshold, usually in m/s. Collisions above this speed have restitution applied. */
    var restitutionThreshold: Float

    /** The hit event speed threshold, usually in m/s. Collisions above this speed generate hit events. */
    var hitEventThreshold: Float

    /** The maximum linear speed, usually in m/s. */
    var maximumLinearSpeed: Float

    /**
     * Adjust contact tuning parameters.
     * @param hertz The contact stiffness (cycles per second)
     * @param dampingRatio The contact bounciness with 1 being critical damping
     * @param pushSpeed The maximum contact constraint push out speed (meters per second)
     */
    fun setContactTuning(hertz: Float, dampingRatio: Float, pushSpeed: Float)

    /**
     * Apply a radial explosion.
     * @param explosionDef The explosion definition
     */
    fun explode(explosionDef: ExplosionDef)

    /** Get the number of awake bodies. */
    val awakeBodyCount: Int

    /**
     * Get body move events from the last simulation step.
     * Body move events indicate bodies that have moved and can be used to update game objects.
     */
    fun getBodyEvents(): BodyEvents

    /** Get world simulation counters for diagnostics. */
    fun getCounters(): Counters

    /**
     * Create a filter joint to disable collision between two bodies.
     * This is more efficient than using collision filtering when you need to
     * disable collision between a specific pair of bodies.
     */
    fun createFilterJoint(def: FilterJointDef): Joint

    // Contact events

    /**
     * Get contact events from the last simulation step.
     *
     * Call this after World.step() to get information about:
     * - New contacts (beginEvents)
     * - Ended contacts (endEvents)
     * - High-speed impacts (hitEvents)
     *
     * @return The contact events from the last step
     */
    fun getContactEvents(): ContactEvents

    // Sensor events

    /**
     * Get sensor events from the last simulation step.
     *
     * Sensors are shapes with `isSensor = true` that detect overlaps
     * without generating collision responses. Enable events with
     * `enableSensorEvents = true` in ShapeDef.
     *
     * @return The sensor events from the last step
     */
    fun getSensorEvents(): SensorEvents

    /**
     * User data stored as a Long. Can be used as a key in a Map<Long, T> for
     * associating arbitrary objects with this world.
     */
    var userData: Long

    // Query methods with callbacks

    /**
     * Query an AABB for overlapping shapes. The callback is called for each shape found.
     * Return true from the callback to continue the query, false to stop.
     *
     * @param aabb The axis-aligned bounding box to query
     * @param filter Query filter to select which shapes to test
     * @param callback Called for each overlapping shape. Return true to continue.
     * @return Tree traversal statistics
     */
    fun overlapAABB(aabb: AABB, filter: QueryFilter = QueryFilter.Default, callback: (Shape) -> Boolean): TreeStats

    /**
     * Query for shapes overlapping a shape proxy. The callback is called for each shape found.
     * Return true from the callback to continue the query, false to stop.
     *
     * @param proxy The shape proxy to test
     * @param filter Query filter to select which shapes to test
     * @param callback Called for each overlapping shape. Return true to continue.
     * @return Tree traversal statistics
     */
    fun overlapShape(proxy: ShapeProxy, filter: QueryFilter = QueryFilter.Default, callback: (Shape) -> Boolean): TreeStats

    /**
     * Cast a ray against the world. The callback is called for each shape hit.
     * Return the fraction to clip the ray for the next hit, 0 to terminate, or 1 to not clip.
     *
     * @param origin The starting point of the ray
     * @param translation The ray direction and length
     * @param filter Query filter to select which shapes to test
     * @param callback Called for each shape hit. Parameters: shape, point, normal, fraction. Return fraction to clip.
     * @return Tree traversal statistics
     */
    fun castRay(origin: Vec2, translation: Vec2, filter: QueryFilter = QueryFilter.Default, callback: (Shape, Vec2, Vec2, Float) -> Float): TreeStats

    /**
     * Cast a shape against the world. The callback is called for each shape hit.
     *
     * @param proxy The shape proxy to cast
     * @param translation The cast translation
     * @param filter Query filter to select which shapes to test
     * @param callback Called for each shape hit. Parameters: shape, point, normal, fraction. Return fraction to clip.
     * @return Tree traversal statistics
     */
    fun castShape(proxy: ShapeProxy, translation: Vec2, filter: QueryFilter = QueryFilter.Default, callback: (Shape, Vec2, Vec2, Float) -> Float): TreeStats

    /**
     * Cast a capsule mover and return the closest hit fraction.
     * This is a simplified query for character movement.
     *
     * @param mover The capsule mover
     * @param translation The desired movement translation
     * @param filter Query filter to select which shapes to test
     * @return The closest hit fraction (1.0 if no hit)
     */
    fun castMover(mover: Capsule, translation: Vec2, filter: QueryFilter = QueryFilter.Default): Float

    /**
     * Collide a capsule mover with the world. The callback receives collision planes.
     *
     * @param mover The capsule mover
     * @param filter Query filter to select which shapes to test
     * @param callback Called for each collision. Parameters: shape, planeResult. Return true to continue.
     */
    fun collideMover(mover: Capsule, filter: QueryFilter = QueryFilter.Default, callback: (Shape, PlaneResult) -> Boolean)

    /**
     * Set a custom collision filter callback. This is called before contact creation.
     * Return false to disable a contact between two shapes.
     *
     * @param callback The filter callback, or null to remove. Parameters: shapeA, shapeB. Return true to allow contact.
     */
    fun setCustomFilterCallback(callback: ((Shape, Shape) -> Boolean)?)

    /**
     * Set a pre-solve callback. This is called after contact creation but before the solver.
     * Return false to disable the contact for this step.
     *
     * @param callback The pre-solve callback, or null to remove.
     */
    fun setPreSolveCallback(callback: ((Shape, Shape) -> Boolean)?)

    /**
     * Set a custom friction callback for computing friction between two surfaces.
     *
     * @param callback The friction callback, or null to remove. Parameters: frictionA, materialIdA, frictionB, materialIdB. Return friction value.
     */
    fun setFrictionCallback(callback: ((Float, Int, Float, Int) -> Float)?)

    /**
     * Set a custom restitution callback for computing restitution between two surfaces.
     *
     * @param callback The restitution callback, or null to remove. Parameters: restitutionA, materialIdA, restitutionB, materialIdB. Return restitution value.
     */
    fun setRestitutionCallback(callback: ((Float, Int, Float, Int) -> Float)?)
}
