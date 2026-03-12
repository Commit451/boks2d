package io.github.joaomcl.boks2d.cmpapp.simulation

sealed class ShapeState {
    abstract val x: Float
    abstract val y: Float
    abstract val angle: Float
    abstract val color: Long // ARGB hex

    data class Box(
        override val x: Float,
        override val y: Float,
        override val angle: Float,
        override val color: Long,
        val halfWidth: Float,
        val halfHeight: Float
    ) : ShapeState()

    data class Circle(
        override val x: Float,
        override val y: Float,
        override val angle: Float,
        override val color: Long,
        val radius: Float
    ) : ShapeState()
}
