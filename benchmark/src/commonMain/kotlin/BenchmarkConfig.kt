import kotlin.math.sqrt

object BenchmarkConfig {
    val bodyCounts = generateSequence(100) { it * 2 }.takeWhile { it <= 3200 }.toList()
    const val warmupSteps = 300
    const val measureSteps = 1000
    const val gravityY = -10f
    const val wallThickness = 1f
    const val bodyRadius = 0.25f
    const val bodySpacing = 0.65f
    const val tumblerAngularVelocity = 0.5f
    const val friction = 0.3f
    const val restitution = 0.1f
    const val density = 1f

    fun tumblerHalfSize(bodyCount: Int): Float {
        val cols = sqrt(bodyCount.toFloat()).toInt().coerceAtLeast(1)
        return cols * bodySpacing / 2f + wallThickness * 2f
    }
}
