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
            downAngle = 110f,     // আগে 95° — সহজ
            upAngle = 145f,       // আগে 155°
            minRepMs = 600,       // আগে 800ms
            bodyLineMin = 130f,   // আগে 160° — ঢিলেঢালা
            minVisibility = 0.5f  // আগে 0.6
        )
        ExerciseType.SQUAT -> RepThresholds(
            downAngle = 110f,
            upAngle = 150f,
            minRepMs = 600,
            bodyLineMin = 60f,
            minVisibility = 0.5f
        )
    }
}
