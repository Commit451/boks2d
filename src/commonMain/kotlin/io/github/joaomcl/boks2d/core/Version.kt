package io.github.joaomcl.boks2d.core

/**
 * Box2D library version.
 *
 * @param major The major version number
 * @param minor The minor version number
 * @param revision The revision number
 */
data class Version(
    val major: Int,
    val minor: Int,
    val revision: Int
) {
    override fun toString(): String = "$major.$minor.$revision"
}
