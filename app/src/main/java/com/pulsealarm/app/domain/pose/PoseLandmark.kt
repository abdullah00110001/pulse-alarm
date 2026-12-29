package com.pulsealarm.app.domain.pose

data class PoseLandmark(
    val x: Float,
    val y: Float,
    val z: Float,
    val visibility: Float
) {
    fun isVisible(min: Float = 0.6f): Boolean = visibility >= min
}
