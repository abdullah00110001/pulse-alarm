package com.pulsealarm.app.domain.rep

import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.domain.model.ViewMode

data class RepThresholds(
    val downAngle: Float,      // s3 (deep)
    val midAngle: Float,       // s2 boundary (up -> mid)
    val upAngle: Float,        // s1
    val minRepMs: Long,
    val minYMove: Float,       // ফ্রন্ট ভিউ
    val bodyLineMin: Float,    // সাইডে শরীর সোজা
    val minVisibility: Float
)

object RepThresholdsTable {
    fun forExercise(type: ExerciseType, view: ViewMode): RepThresholds = when (type to view) {
        ExerciseType.PUSHUP to ViewMode.SIDE -> RepThresholds(
            downAngle = 95f, midAngle = 120f, upAngle = 155f,
            minRepMs = 900, minYMove = 0f, bodyLineMin = 160f, minVisibility = 0.55f
        )
        ExerciseType.PUSHUP to ViewMode.FRONT -> RepThresholds(
            downAngle = 0f, midAngle = 0f, upAngle = 0f,
            minRepMs = 900, minYMove = 0.05f, bodyLineMin = 0f, minVisibility = 0.45f
        )
        ExerciseType.SQUAT to ViewMode.SIDE -> RepThresholds(
            downAngle = 100f, midAngle = 130f, upAngle = 160f,
            minRepMs = 900, minYMove = 0f, bodyLineMin = 0f, minVisibility = 0.55f
        )
        ExerciseType.SQUAT to ViewMode.FRONT -> RepThresholds(
            downAngle = 0f, midAngle = 0f, upAngle = 0f,
            minRepMs = 900, minYMove = 0.08f, bodyLineMin = 0f, minVisibility = 0.45f
        )
        else -> RepThresholds(95f, 120f, 155f, 900, 0.05f, 0f, 0.5f)
    }
}
