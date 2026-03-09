package io.github.joaomcl.boks2d.shapes

import io.github.joaomcl.boks2d.collision.AABB
import io.github.joaomcl.boks2d.collision.CastOutput
import io.github.joaomcl.boks2d.collision.ContactData
import io.github.joaomcl.boks2d.core.Body
import io.github.joaomcl.boks2d.core.MassData
import io.github.joaomcl.boks2d.core.World
import io.github.joaomcl.boks2d.math.Vec2

/**
 * A shape attached to a body.
 * Shapes define the collision geometry and physical properties.
 */
expect class Shape {
    /** Check if this shape reference is valid. Shapes may be destroyed by the user or during world destruction. */
    val isValid: Boolean

    /** Get the type of this shape. */
    val type: ShapeType

    /** Get the body that this shape is attached to. */
    val body: Body

    /** Check if this shape is a sensor. */
    val isSensor: Boolean

    /** The density of this shape. */
    var density: Float

    /** Set the density with control over body mass update. */
    fun setDensity(density: Float, updateBodyMass: Boolean = true)

    /** The friction of this shape. */
    var friction: Float

    /** The restitution (bounciness) of this shape. */
    var restitution: Float

    /** The collision filter. */
    var filter: Filter

    /**
     * Test a point for overlap with this shape.
     * @param point The world point to test
     * @return true if the point is inside the shape
     */
    fun testPoint(point: Vec2): Boolean

    /** Get the axis-aligned bounding box of this shape in world coordinates. */
    val aabb: AABB

    /** Destroy this shape. */
    fun destroy(updateBodyMass: Boolean = true)

    /** Enable or disable sensor events for this shape. */
    fun enableSensorEvents(enabled: Boolean)

    /** Are sensor events enabled for this shape? */
    val areSensorEventsEnabled: Boolean

    /** Enable or disable contact events for this shape. */
    fun enableContactEvents(enabled: Boolean)

    /** Are contact events enabled for this shape? */
    val areContactEventsEnabled: Boolean

    /** Enable or disable hit events for this shape. */
    fun enableHitEvents(enabled: Boolean)

    /** Are hit events enabled for this shape? */
    val areHitEventsEnabled: Boolean

    /** Enable or disable pre-solve events for this shape. */
    fun enablePreSolveEvents(enabled: Boolean)

    /** Are pre-solve events enabled for this shape? */
    val arePreSolveEventsEnabled: Boolean

    /** Get the circle geometry. Only valid if type is Circle. */
    fun getCircle(): Circle

    /** Get the capsule geometry. Only valid if type is Capsule. */
    fun getCapsule(): Capsule

    /** Get the polygon geometry. Only valid if type is Polygon. */
    fun getPolygon(): Polygon

    /** Get the segment geometry. Only valid if type is Segment. */
    fun getSegment(): Segment

    /** Set the circle geometry. Only valid if type is Circle. */
    fun setCircle(circle: Circle)

    /** Set the capsule geometry. Only valid if type is Capsule. */
    fun setCapsule(capsule: Capsule)

    /** Set the polygon geometry. Only valid if type is Polygon. */
    fun setPolygon(polygon: Polygon)

    /** Set the segment geometry. Only valid if type is Segment. */
    fun setSegment(segment: Segment)

    /**
     * Cast a ray against this shape.
     * @param origin The ray origin in world space
     * @param translation The ray direction and length
     * @return The cast result
     */
    fun rayCast(origin: Vec2, translation: Vec2): CastOutput

    /**
     * Get the closest point on this shape to the given target point.
     * @param target The target point in world space
     * @return The closest point on the shape surface
     */
    fun getClosestPoint(target: Vec2): Vec2

    /** Get the contact capacity for this shape. */
    val contactCount: Int

    /** Get contact data for this shape. */
    fun getContactData(): List<ContactData>

    /** Get the sensor overlap capacity. */
    val sensorCount: Int

    /** Get the shapes overlapping with this sensor. Only valid for sensors. */
    fun getSensorOverlaps(): List<Shape>

    /** Get the world that owns this shape. */
    val world: World

    /**
     * User data stored as a Long. Can be used as a key in a Map<Long, T> for
     * associating arbitrary objects with this shape.
     */
    var userData: Long

    /** The material identifier for this shape. */
    var material: Int

    /** The surface material properties. */
    var surfaceMaterial: SurfaceMaterial

    /** Get the chain segment for this shape. Only valid if type is ChainSegment. */
    fun getChainSegment(): ChainSegment

    /** Get the parent chain for this shape, or null if not part of a chain. */
    fun getParentChain(): Chain?

    /** Get the mass data for this shape based on its geometry and density. */
    fun getMassData(): MassData
}
