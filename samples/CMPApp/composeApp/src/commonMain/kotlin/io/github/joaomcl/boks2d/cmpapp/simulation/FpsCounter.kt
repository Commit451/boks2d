package io.github.joaomcl.boks2d.cmpapp.simulation

import kotlin.time.TimeSource

class FpsCounter {
    private val timeSource = TimeSource.Monotonic
    private var frameCount = 0
    private var lastFpsMark = timeSource.markNow()

    var fps: Int = 0
        private set

    fun frame() {
        frameCount++
        val elapsed = lastFpsMark.elapsedNow()

        if (elapsed.inWholeMilliseconds >= 1000) {
            fps = (frameCount * 1000 / elapsed.inWholeMilliseconds).toInt()
            frameCount = 0
            lastFpsMark = timeSource.markNow()
        }
    }

    fun reset() {
        frameCount = 0
        lastFpsMark = timeSource.markNow()
        fps = 0
    }
}
