package com.pulsealarm.app.domain.pose

/**
 * Median-of-3 filter — removes single-frame outliers (spikes).
 * Applied BEFORE One-Euro smoother.
 */
class PoseMedianFilter(private val windowSize: Int = 3) {
    private val history = ArrayDeque<List<PoseLandmark>>()

    fun filter(frame: PoseFrame): PoseFrame {
        history.addLast(frame.landmarks)
        while (history.size > windowSize) history.removeFirst()
        if (history.size < windowSize) return frame

        val out = frame.landmarks.mapIndexed { i, _ ->
            val xs = history.map { it[i].x }.sorted()
            val ys = history.map { it[i].y }.sorted()
            val zs = history.map { it[i].z }.sorted()
            val vis = history.map { it[i].visibility }.min()
            PoseLandmark(
                x = xs[xs.size / 2],
                y = ys[ys.size / 2],
                z = zs[zs.size / 2],
                visibility = vis
            )
        }
        return frame.copy(landmarks = out)
    }

    fun reset() = history.clear()
}
