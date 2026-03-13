import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.singleWindowApplication
import kotlinx.coroutines.delay
import kotlin.math.PI

private const val BODY_COUNT = 700
private val BG = Color(0xFF1A1A1A)

fun main() = singleWindowApplication(title = "physics benchmark — tumbler") {
    val visualizations = remember {
        listOf(Boks2DVisualization(), KBox2DVisualization(), Dyn4jVisualization())
            .also { list -> list.forEach { it.setup(BODY_COUNT) } }
    }

    DisposableEffect(Unit) {
        onDispose { visualizations.forEach { it.destroy() } }
    }

    data class Frame(val positions: List<List<Pair<Float, Float>>>, val angles: List<Float>)

    var frame by remember {
        mutableStateOf(Frame(visualizations.map { it.getPositions() }, visualizations.map { it.getContainerAngle() }))
    }

    LaunchedEffect(Unit) {
        while (true) {
            visualizations.forEach { it.step() }
            frame = Frame(visualizations.map { it.getPositions() }, visualizations.map { it.getContainerAngle() })
            delay(16)
        }
    }

    Row(Modifier.fillMaxSize().background(BG)) {
        visualizations.forEachIndexed { index, viz ->
            SimulationPanel(
                name = viz.name,
                positions = frame.positions.getOrElse(index) { emptyList() },
                containerAngle = frame.angles.getOrElse(index) { 0f },
                containerHalfSize = viz.containerHalfSize,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            if (index < visualizations.lastIndex) {
                Spacer(Modifier.width(48.dp))
            }
        }
    }
}

@Composable
private fun SimulationPanel(
    name: String,
    positions: List<Pair<Float, Float>>,
    containerAngle: Float,
    containerHalfSize: Float,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier.background(BG)) {
        val viewportHalf = containerHalfSize * 1.6f
        val scale = minOf(size.width, size.height) / (viewportHalf * 2)
        val cx = size.width / 2f
        val cy = size.height / 2f

        fun toScreen(px: Float, py: Float) = Offset(cx + px * scale, cy - py * scale)

        val containerScreenHalf = containerHalfSize * scale
        val angleDeg = -(containerAngle * 180f / PI.toFloat())
        withTransform({
            translate(cx, cy)
            rotate(angleDeg, pivot = Offset.Zero)
        }) {
            drawRect(
                color = Color(0xFF555566),
                topLeft = Offset(-containerScreenHalf, -containerScreenHalf),
                size = Size(containerScreenHalf * 2, containerScreenHalf * 2),
                style = Stroke(width = 3f)
            )
        }

        val radius = (BenchmarkConfig.bodyRadius * scale).coerceAtLeast(2f)
        positions.forEach { (px, py) ->
            drawCircle(Color(0xFF4488FF), radius = radius, center = toScreen(px, py))
        }

        val label = textMeasurer.measure(name, TextStyle(
            color = Color.White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        ))

        drawText(
            label,
            topLeft = Offset(
                cx - label.size.width / 2f,
                cy - containerScreenHalf - label.size.height - 148f
            )
        )
    }
}
