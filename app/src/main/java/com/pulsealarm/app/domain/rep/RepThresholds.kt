package com.pulsealarm.app.domain.rep

import com.pulsealarm.app.domain.model.ExerciseType

data class RepThresholds(
    val downAngle: Float,
    val upAngle: Float,
    val minRepMs: Long,
    val bodyLineMin: Float,
    val minVisibility: Float
)

object RepThresholdsTable {
    fun forExercise(type: ExerciseType): RepThresholds = when (type) {
        ExerciseType.PUSHUP -> RepThresholds(
            downAngle = 100f,      // গভীরে যেতে হবে
            upAngle = 150f,        // পুরোপুরি উঠতে হবে
            minRepMs = 1200,       // ১.২ সেকেন্ডের কম হলে ফাঁকি
            bodyLineMin = 160f,    // শরীর সোজা রাখতেই হবে
            minVisibility = 0.65f
        )
        ExerciseType.SQUAT -> RepThresholds(
            downAngle = 105f,
            upAngle = 155f,
            minRepMs = 1200,
            bodyLineMin = 60f,
            minVisibility = 0.65f
        )
    }
}
