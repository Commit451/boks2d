# Module Boks2D

Kotlin Multiplatform bindings for the [Box2D](https://box2d.org/) physics engine.

## Getting Started

```kotlin
// Create world with gravity
val world = World(WorldDef(gravity = Vec2(0f, -10f)))

// Create a dynamic body
val body = world.createBody(BodyDef(
    type = BodyType.Dynamic,
    position = Vec2(0f, 4f)
))

// Add a box shape
body.createPolygonShape(
    ShapeDef(density = 1f, friction = 0.3f),
    Polygon.makeBox(1f, 1f)
)

// Simulate
world.step(1f / 60f, 4)

// Cleanup
world.destroy()
```

## Resources

- [Box2D Documentation](https://box2d.org/documentation/)
- [GitHub Repository](https://github.com/joaomcl/boks2d)

# Package io.github.joaomcl.boks2d.core

Core classes: World, Body, BodyDef, WorldDef.

# Package io.github.joaomcl.boks2d.shapes

Shape definitions: Circle, Polygon, Capsule, Segment.

# Package io.github.joaomcl.boks2d.joints

Joint types: Revolute, Distance, Weld, Mouse, Prismatic, Wheel, Motor.

# Package io.github.joaomcl.boks2d.collision

Collision detection, raycasting, AABB queries and sensor events.

# Package io.github.joaomcl.boks2d.math

Math utilities: Vec2, Rot.
