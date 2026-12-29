package com.pulsealarm.app.domain.pose

/**
 * Exponential moving average smoother — reduces skeleton jitter.
 */
class PoseSmoother(private val alpha: Float = 0.35f) {
    private var last: List<PoseLandmark>? = null

    fun smooth(frame: PoseFrame): PoseFrame {
        val prev = last
        val result = if (prev == null || prev.size != frame.landmarks.size) {
            frame.landmarks
        } else {
            frame.landmarks.mapIndexed { i, cur ->
                val p = prev[i]
                PoseLandmark(
                    x = alpha * cur.x + (1 - alpha) * p.x,
                    y = alpha * cur.y + (1 - alpha) * p.y,
                    z = alpha * cur.z + (1 - alpha) * p.z,
                    visibility = cur.visibility
                )
            }
        }
        last = result
        return frame.copy(landmarks = result)
    }

    fun reset() { last = null }
}
