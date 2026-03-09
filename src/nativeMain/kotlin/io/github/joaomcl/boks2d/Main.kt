package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.collision.*
import io.github.joaomcl.boks2d.core.*
import io.github.joaomcl.boks2d.joints.*
import io.github.joaomcl.boks2d.math.*
import io.github.joaomcl.boks2d.shapes.*

fun main() {
    println("Boks2D - Box2D bindings for Kotlin Multiplatform")
    println()

    // Create a world with gravity
    val world = World(WorldDef(gravity = Vec2(0f, -10f)))
    println("Created world with gravity: ${world.gravity}")

    // Create a static ground body with a box shape
    val groundDef = BodyDef(
        type = BodyType.Static,
        position = Vec2(0f, -10f)
    )
    val ground = world.createBody(groundDef)
    val groundShape = ground.createPolygonShape(
        ShapeDef(enableContactEvents = true),
        Polygon.makeBox(50f, 10f)  // Large ground platform
    )
    println("Created ground body at: ${ground.position} with box shape")

    // Create a dynamic body with a circle shape (with contact events enabled)
    val bodyDef = BodyDef(
        type = BodyType.Dynamic,
        position = Vec2(0f, 4f)
    )
    val body = world.createBody(bodyDef)
    val circleShape = body.createCircleShape(
        ShapeDef(
            density = 1f,
            friction = 0.3f,
            restitution = 0.5f,
            enableContactEvents = true,
            enableHitEvents = true
        ),
        Circle(radius = 0.5f)
    )
    println("Created dynamic body at: ${body.position} with circle shape (radius=0.5)")
    println("  Body mass: ${body.mass} kg")

    // Simulate for 1 second (60 steps at 1/60 second each)
    val timeStep = 1f / 60f
    println()
    println("Simulating with contact event monitoring...")

    var totalBeginEvents = 0
    var totalHitEvents = 0

    repeat(60) { step ->
        world.step(timeStep, 4)

        // Check for contact events after each step
        val events = world.getContactEvents()
        if (events.hasEvents) {
            if (events.beginEvents.isNotEmpty()) {
                totalBeginEvents += events.beginEvents.size
                println("  Step $step: ${events.beginEvents.size} contact(s) began")
            }
            if (events.hitEvents.isNotEmpty()) {
                totalHitEvents += events.hitEvents.size
                events.hitEvents.forEach { hit ->
                    println("  Step $step: HIT! speed=${hit.approachSpeed} m/s at ${hit.point}")
                }
            }
        }
    }

    println("After 1 second, body position: ${body.position}")
    println("  Body is awake: ${body.isAwake}")
    println("  Total begin events: $totalBeginEvents, hit events: $totalHitEvents")
    println()

    // Test point inside circle
    val testPoint = body.position
    println("Point ${testPoint} inside circle: ${circleShape.testPoint(testPoint)}")

    // Test Joints
    println()
    println("Testing Joints...")

    // Create a second dynamic body to connect with a joint
    val body2Def = BodyDef(
        type = BodyType.Dynamic,
        position = Vec2(2f, 4f)
    )
    val body2 = world.createBody(body2Def)
    body2.createCircleShape(
        ShapeDef(density = 1f),
        Circle(radius = 0.5f)
    )
    println("Created second dynamic body at: ${body2.position}")

    // Create a distance joint between the two bodies
    val distanceJointDef = DistanceJointDef(
        bodyA = body,
        bodyB = body2,
        localAnchorA = Vec2.Zero,
        localAnchorB = Vec2.Zero,
        length = 2f
    )
    val distanceJoint = world.createDistanceJoint(distanceJointDef)
    println("Created distance joint (length=2m, type=${distanceJoint.type})")

    // Simulate a bit to see joint effect
    repeat(60) {
        world.step(timeStep, 4)
    }
    println("After 1 more second:")
    println("  body1 position: ${body.position}")
    println("  body2 position: ${body2.position}")

    // Create a revolute joint (hinge) between ground and body
    val revoluteJointDef = RevoluteJointDef(
        bodyA = ground,
        bodyB = body,
        localAnchorA = Vec2(0f, 10f),  // Top of ground
        localAnchorB = Vec2.Zero,       // Center of body
        enableMotor = true,
        motorSpeed = 1f,
        maxMotorTorque = 10f
    )
    val revoluteJoint = world.createRevoluteJoint(revoluteJointDef)
    println("Created revolute joint (motor enabled, type=${revoluteJoint.type})")

    // Destroy the distance joint (body2 will fall freely now)
    world.destroyJoint(distanceJoint)
    println("Destroyed distance joint")

    repeat(30) {
        world.step(timeStep, 4)
    }
    println("After 0.5 more seconds (distance joint destroyed):")
    println("  body1 position: ${body.position} (constrained by revolute)")
    println("  body2 position: ${body2.position} (falling freely)")

    // Test Queries
    println()
    println("Testing Queries...")

    // Get AABB of body and shape
    val bodyAABB = body.aabb
    println("Body AABB: lower=${bodyAABB.lowerBound}, upper=${bodyAABB.upperBound}")
    println("  center=${bodyAABB.center}, size=${bodyAABB.width}x${bodyAABB.height}")

    val shapeAABB = circleShape.aabb
    println("Circle shape AABB: lower=${shapeAABB.lowerBound}, upper=${shapeAABB.upperBound}")

    // Cast a ray from above, pointing down
    val rayOrigin = Vec2(0f, 10f)
    val rayDirection = Vec2(0f, -20f)  // 20 units down
    val rayResult = world.castRayClosest(rayOrigin, rayDirection)

    println("Raycast from $rayOrigin direction $rayDirection:")
    if (rayResult.hit) {
        println("  Hit! point=${rayResult.point}, normal=${rayResult.normal}, fraction=${rayResult.fraction}")
    } else {
        println("  No hit")
    }

    // Cast a ray that misses
    val missOrigin = Vec2(100f, 10f)  // Far away
    val missResult = world.castRayClosest(missOrigin, rayDirection)
    println("Raycast from $missOrigin (should miss): hit=${missResult.hit}")

    // Test Sensors
    println()
    println("Testing Sensors...")

    // Create a sensor (trigger zone) - a box that detects when things enter
    val sensorBodyDef = BodyDef(
        type = BodyType.Static,
        position = Vec2(5f, 0f)  // Positioned to the right
    )
    val sensorBody = world.createBody(sensorBodyDef)
    val sensorShape = sensorBody.createPolygonShape(
        ShapeDef(
            isSensor = true,           // This makes it a sensor (no collision response)
            enableSensorEvents = true   // Enable sensor events
        ),
        Polygon.makeBox(2f, 2f)  // 4x4 trigger zone
    )
    println("Created sensor at ${sensorBody.position} (4x4 box)")

    // Create a ball that will pass through the sensor (no gravity so it moves straight)
    val ballDef = BodyDef(
        type = BodyType.Dynamic,
        position = Vec2(0f, 0f),
        linearVelocity = Vec2(10f, 0f),  // Moving right towards the sensor
        gravityScale = 0f                 // Ignore gravity
    )
    val ball = world.createBody(ballDef)
    ball.createCircleShape(
        ShapeDef(enableSensorEvents = true),
        Circle(radius = 0.3f)
    )
    println("Created ball at ${ball.position} moving right at 10 m/s (no gravity)")

    // Simulate and watch for sensor events
    var sensorTriggered = false
    var sensorExited = false

    repeat(180) { step ->  // 3 seconds to ensure ball passes through
        world.step(timeStep, 4)

        val sensorEvents = world.getSensorEvents()
        if (sensorEvents.hasEvents) {
            sensorEvents.beginEvents.forEach { event ->
                sensorTriggered = true
                println("  Step $step: Ball ENTERED sensor zone!")
            }
            sensorEvents.endEvents.forEach { event ->
                sensorExited = true
                println("  Step $step: Ball EXITED sensor zone!")
            }
        }
    }

    println("After 3 seconds, ball position: ${ball.position}")
    println("  Sensor triggered: $sensorTriggered, exited: $sensorExited")

    // Cleanup
    world.destroyBody(ground)
    world.destroyBody(body)
    world.destroyBody(body2)
    world.destroyBody(sensorBody)
    world.destroyBody(ball)
    world.destroy()

    println()
    println("World destroyed. Done!")
}
