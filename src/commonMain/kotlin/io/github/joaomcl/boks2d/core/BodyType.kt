package io.github.joaomcl.boks2d.core

/**
 * The body simulation type.
 */
enum class BodyType {
    /**
     * Zero mass, zero velocity, may be manually moved.
     * Use for ground, walls, and other immovable objects.
     */
    Static,

    /**
     * Zero mass, velocity set by user, moved by solver.
     * Use for moving platforms, elevators, etc.
     */
    Kinematic,

    /**
     * Positive mass, velocity determined by forces, moved by solver.
     * Use for players, enemies, projectiles, etc.
     */
    Dynamic
}
