package com.pulsealarm.app.domain.pose

data class PoseFrame(
    val landmarks: List<PoseLandmark>,
    val timestampMs: Long,
    val imageWidth: Int,
    val imageHeight: Int
) {
    companion object {
        const val LEFT_SHOULDER = 11
        const val RIGHT_SHOULDER = 12
        const val LEFT_ELBOW = 13
        const val RIGHT_ELBOW = 14
        const val LEFT_WRIST = 15
        const val RIGHT_WRIST = 16
        const val LEFT_HIP = 23
        const val RIGHT_HIP = 24
        const val LEFT_KNEE = 25
        const val RIGHT_KNEE = 26
        const val LEFT_ANKLE = 27
        const val RIGHT_ANKLE = 28
    }

    fun lm(index: Int): PoseLandmark = landmarks[index]

    fun hasVisible(vararg indices: Int, minVis: Float = 0.5f): Boolean =
        indices.all { landmarks[it].isVisible(minVis) }

    /** average visibility of selected joint group */
    fun avgVis(vararg indices: Int): Float =
        indices.map { landmarks[it].visibility }.average().toFloat()
}
