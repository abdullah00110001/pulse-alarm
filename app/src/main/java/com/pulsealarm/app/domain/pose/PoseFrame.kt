package com.pulsealarm.app.domain.pose

/**
 * One captured frame with 33 landmarks (ML Kit Pose index order).
 */
data class PoseFrame(
    val landmarks: List<PoseLandmark>,
    val timestampMs: Long,
    val imageWidth: Int,
    val imageHeight: Int
) {
    // Common indices in ML Kit Pose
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

    fun hasVisible(vararg indices: Int, minVis: Float = 0.6f): Boolean =
        indices.all { landmarks[it].isVisible(minVis) }
}
