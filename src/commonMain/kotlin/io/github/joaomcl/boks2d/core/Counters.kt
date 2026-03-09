package io.github.joaomcl.boks2d.core

/**
 * World simulation counters for diagnostics.
 *
 * @param bodyCount Number of bodies in the world
 * @param shapeCount Number of shapes in the world
 * @param contactCount Number of contacts in the world
 * @param jointCount Number of joints in the world
 * @param islandCount Number of simulation islands
 * @param stackUsed Stack memory used in bytes
 * @param staticTreeHeight Height of the static broadphase tree
 * @param treeHeight Height of the dynamic broadphase tree
 * @param byteCount Total memory used in bytes
 * @param taskCount Number of tasks used in the last step
 */
data class Counters(
    val bodyCount: Int,
    val shapeCount: Int,
    val contactCount: Int,
    val jointCount: Int,
    val islandCount: Int,
    val stackUsed: Int,
    val staticTreeHeight: Int,
    val treeHeight: Int,
    val byteCount: Int,
    val taskCount: Int
)
