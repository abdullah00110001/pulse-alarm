package com.pulsealarm.app.domain.pose

import kotlin.math.abs
import kotlin.math.exp

/**
 * One-Euro Filter — smooth when still, fast when moving.
 * Best for pose landmarks.
 */
class PoseSmoother(
    private val minCutoff: Float = 1.7f,   // ধীর গতিতে কত স্মুথ
    private val beta: Float = 0.007f,      // দ্রুত গতিতে কত responsive
    private val dCutoff: Float = 1.0f
) {
    private var prev: List<PoseLandmark>? = null
    private var prevDx: FloatArray? = null
    private var prevDy: FloatArray? = null
    private var lastTime: Long = 0L

    fun smooth(frame: PoseFrame): PoseFrame {
        val p = prev
        if (p == null || p.size != frame.landmarks.size) {
            prev = frame.landmarks
            prevDx = FloatArray(frame.landmarks.size)
            prevDy = FloatArray(frame.landmarks.size)
            lastTime = frame.timestampMs
            return frame
        }
        val dt = ((frame.timestampMs - lastTime).coerceAtLeast(1)).toFloat() / 1000f
        lastTime = frame.timestampMs

        val out = frame.landmarks.mapIndexed { i, cur ->
            val old = p[i]
            val dx = prevDx!![i]
            val dy = prevDy!![i]
            val ndx = (cur.x - old.x) / dt
            val ndy = (cur.y - old.y) / dt
            val edx = alpha(dCutoff, dt) * ndx + (1 - alpha(dCutoff, dt)) * dx
            val edy = alpha(dCutoff, dt) * ndy + (1 - alpha(dCutoff, dt)) * dy
            prevDx!![i] = edx; prevDy!![i] = edy

            val cutoffX = minCutoff + beta * abs(edx)
            val cutoffY = minCutoff + beta * abs(edy)
            val aX = alpha(cutoffX, dt)
            val aY = alpha(cutoffY, dt)
            PoseLandmark(
                x = aX * cur.x + (1 - aX) * old.x,
                y = aY * cur.y + (1 - aY) * old.y,
                z = cur.z, visibility = cur.visibility
            )
        }
        prev = out
        return frame.copy(landmarks = out)
    }

    private fun alpha(cutoff: Float, dt: Float): Float {
        val tau = 1f / (2f * Math.PI.toFloat() * cutoff)
        return 1f / (1f + tau / dt)
    }

    fun reset() {
        prev = null; prevDx = null; prevDy = null; lastTime = 0L
    }
}
