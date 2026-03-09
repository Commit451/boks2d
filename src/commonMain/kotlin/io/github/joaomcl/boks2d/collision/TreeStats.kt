package io.github.joaomcl.boks2d.collision

/**
 * Statistics from a broadphase tree query.
 *
 * @param nodeVisits Number of internal nodes visited during the query
 * @param leafVisits Number of leaf nodes visited during the query
 */
data class TreeStats(
    val nodeVisits: Int,
    val leafVisits: Int
)
