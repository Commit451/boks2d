# Boks2D

Kotlin Multiplatform bindings for the [Box2D](https://box2d.org/) physics engine.

## Supported Platforms

- **JVM** (Desktop — macOS, Linux, Windows)
- **Android**
- **iOS** (arm64, simulator arm64, simulator x64)

## Installation

```kotlin
// build.gradle.kts
dependencies {
    implementation("io.github.joaomcl:boks2d:<version>")
}
```

## Usage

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

## Building from Source

```bash
git clone --recurse-submodules https://github.com/joaomcl/boks2d.git
```

Or if already cloned:
```bash
git submodule update --init --recursive
```

## License

MIT
