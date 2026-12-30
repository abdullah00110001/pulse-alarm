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
            downAngle = 110f,
            upAngle = 145f,
            minRepMs = 1000,
            bodyLineMin = 130f,     // ফ্রন্ট ভিউতে শরীর লম্বা থাকে না, তাই শিথিল
            minVisibility = 0.5f
        )
        ExerciseType.SQUAT -> RepThresholds(
            downAngle = 115f,       // ফ্রন্ট ভিউতে হাঁটুর কোণ কম আসে
            upAngle = 150f,
            minRepMs = 1000,
            bodyLineMin = 60f,
            minVisibility = 0.5f
        )
    }
}
