package io.github.joaomcl.boks2d.cmpapp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.joaomcl.boks2d.cmpapp.simulation.ShapeState
import io.github.joaomcl.boks2d.cmpapp.simulation.Simulation
import androidx.compose.runtime.withFrameMillis
import kotlinx.coroutines.isActive
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.math.PI

private const val WORLD_WIDTH = 16f
private const val WORLD_HEIGHT = 12f

@Composable
@Preview
fun App() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Boks2DDemo()
    }
}

@Composable
fun Boks2DDemo() {
    val simulation = remember { Simulation() }

    var shapeStates by remember { mutableStateOf(listOf<ShapeState>()) }
    var fps by remember { mutableIntStateOf(0) }
    var bodyCount by remember { mutableIntStateOf(0) }
    var frameTimeUs by remember { mutableLongStateOf(0L) }
    var targetBodyCount by remember { mutableIntStateOf(simulation.targetBodyCount) }

    LaunchedEffect(Unit) {
        while (isActive) {
            withFrameMillis { frameTimeMillis ->
                simulation.update(frameTimeMillis)
                shapeStates = simulation.shapeStates
                fps = simulation.fps
                bodyCount = simulation.bodyCount
                frameTimeUs = simulation.frameTimeUs
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { simulation.destroy() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PhysicsCanvas(
            shapeStates = shapeStates,
            obstacleStates = simulation.obstacleStates,
            walls = simulation.walls
        )
        DebugOverlay(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            platformName = getPlatform().name,
            fps = fps,
            frameTimeUs = frameTimeUs,
            bodyCount = bodyCount,
            targetBodyCount = targetBodyCount,
            onDecrease = {
                simulation.targetBodyCount -= 100
                targetBodyCount = simulation.targetBodyCount
            },
            onIncrease = {
                simulation.targetBodyCount += 100
                targetBodyCount = simulation.targetBodyCount
            }
        )
    }
}

@Composable
private fun PhysicsCanvas(
    shapeStates: List<ShapeState>,
    obstacleStates: List<ShapeState>,
    walls: List<Simulation.WallInfo>
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A2E))
    ) {
        val scale = minOf(size.width / WORLD_WIDTH, size.height / WORLD_HEIGHT)
        val offsetX = (size.width - WORLD_WIDTH * scale) / 2f
        val offsetY = (size.height - WORLD_HEIGHT * scale) / 2f

        obstacleStates.forEach { state ->
            when (state) {
                is ShapeState.Box -> drawBox(state, scale, offsetX, offsetY)
                is ShapeState.Circle -> drawCircle(state, scale, offsetX, offsetY)
            }
        }

        walls.forEach { wall ->
            drawWall(wall.x, wall.y, wall.halfWidth, wall.halfHeight, scale, offsetX, offsetY)
        }

        shapeStates.forEach { state ->
            when (state) {
                is ShapeState.Box -> drawBox(state, scale, offsetX, offsetY)
                is ShapeState.Circle -> drawCircle(state, scale, offsetX, offsetY)
            }
        }
    }
}

@Composable
private fun DebugOverlay(
    modifier: Modifier = Modifier,
    platformName: String,
    fps: Int,
    frameTimeUs: Long,
    bodyCount: Int,
    targetBodyCount: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = "$platformName\n$fps FPS\n${frameTimeUs}µs\n$bodyCount/$targetBodyCount bodies",
            color = Color.White,
            fontSize = 15.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(60.dp))
        Row(modifier = Modifier.padding(top = 8.dp)) {
            Button(onClick = onDecrease) { Text("-100") }
            Button(onClick = onIncrease, modifier = Modifier.padding(start = 8.dp)) { Text("+100") }
        }
    }
}


private fun DrawScope.drawBox(state: ShapeState.Box, scale: Float, offsetX: Float, offsetY: Float) {
    val centerX = toCanvasX(state.x, scale, offsetX)
    val centerY = toCanvasY(state.y, scale, offsetY)

    withTransform({
        translate(centerX, centerY)
        rotate(-state.angle * 180f / PI.toFloat(), Offset.Zero)
    }) {
        val w = state.halfWidth * 2 * scale
        val h = state.halfHeight * 2 * scale
        drawRect(
            color = Color(state.color),
            topLeft = Offset(-w / 2, -h / 2),
            size = Size(w, h)
        )
    }
}

private fun DrawScope.drawCircle(
    state: ShapeState.Circle,
    scale: Float,
    offsetX: Float,
    offsetY: Float
) {
    val centerX = toCanvasX(state.x, scale, offsetX)
    val centerY = toCanvasY(state.y, scale, offsetY)
    val radius = state.radius * scale

    drawCircle(
        color = Color(state.color),
        radius = radius,
        center = Offset(centerX, centerY)
    )

    // line to show rotation
    withTransform({
        translate(centerX, centerY)
        rotate(-state.angle * 180f / PI.toFloat(), Offset.Zero)
    }) {
        drawLine(
            color = Color.White.copy(alpha = 0.5f),
            start = Offset.Zero,
            end = Offset(radius * 0.8f, 0f),
            strokeWidth = 2f
        )
    }
}

private fun DrawScope.drawWall(
    x: Float,
    y: Float,
    halfWidth: Float,
    halfHeight: Float,
    scale: Float,
    offsetX: Float,
    offsetY: Float
) {
    val centerX = toCanvasX(x, scale, offsetX)
    val centerY = toCanvasY(y, scale, offsetY)
    val w = halfWidth * 2 * scale
    val h = halfHeight * 2 * scale

    drawRect(
        color = Color(0xFF37474F),
        topLeft = Offset(centerX - w / 2, centerY - h / 2),
        size = Size(w, h)
    )
}

private fun toCanvasX(physX: Float, scale: Float, offsetX: Float) = offsetX + physX * scale
private fun toCanvasY(physY: Float, scale: Float, offsetY: Float) =
    offsetY + (WORLD_HEIGHT - physY) * scale
