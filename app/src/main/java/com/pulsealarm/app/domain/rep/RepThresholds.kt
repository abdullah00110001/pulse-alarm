package com.pulsealarm.app.domain.rep

import com.pulsealarm.app.domain.model.ExerciseType

/**
 * Thresholds tuned per exercise. Kept here (JSON-like) so tuning
 * is easy without touching the state machine.
 */
data class RepThresholds(
    val downAngle: Float,      // must go below this
    val upAngle: Float,        // must go above this to finish rep
    val minRepMs: Long,        // anti-cheat: reps faster than this ignored
    val bodyLineMin: Float,    // shoulder-hip-ankle straightness
    val minVisibility: Float
)

object RepThresholdsTable {
    fun forExercise(type: ExerciseType): RepThresholds = when (type) {
        ExerciseType.PUSHUP -> RepThresholds(
            downAngle = 95f,
            upAngle = 155f,
            minRepMs = 800,
            bodyLineMin = 160f,
            minVisibility = 0.6f
        )
        ExerciseType.SQUAT -> RepThresholds(
            downAngle = 100f,
            upAngle = 160f,
            minRepMs = 800,
            bodyLineMin = 60f,   // torso upright tolerance
            minVisibility = 0.6f
        )
    }
}
