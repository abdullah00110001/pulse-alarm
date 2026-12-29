package com.pulsealarm.app.domain.rep

import com.pulsealarm.app.core.util.AngleMath
import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.domain.pose.PoseFrame

/**
 * State machine: WAITING -> (down reached) -> DOWN -> (up reached) -> rep++.
 * Hysteresis prevents noise from counting reps.
 */
class RepCounter(
    val exercise: ExerciseType,
    private val thresholds: RepThresholds = RepThresholdsTable.forExercise(exercise)
) {
    private enum class State { WAITING, DOWN }

    private var state = State.WAITING
    private var lastRepAt = 0L

    var reps: Int = 0
        private set

    var currentAngle: Float = 0f
        private set

    var lastFormOk: Boolean = true
        private set

    var lastFormMessage: String? = null
        private set

    fun reset() {
        state = State.WAITING
        lastRepAt = 0L
        reps = 0
        currentAngle = 0f
        lastFormOk = true
        lastFormMessage = null
    }

    /**
     * Feed one pose frame. Returns delta reps (0 or 1).
     */
    fun onFrame(frame: PoseFrame): Int {
        val angle = computeWorkingAngle(frame) ?: run {
            lastFormMessage = "Show your full body"
            lastFormOk = false
            return 0
        }
        currentAngle = angle
        lastFormOk = checkForm(frame)
        lastFormMessage = if (lastFormOk) null else formHint()

        return when (state) {
            State.WAITING -> {
                if (angle < thresholds.downAngle) state = State.DOWN
                0
            }
            State.DOWN -> {
                if (angle > thresholds.upAngle) {
                    state = State.WAITING
                    val now = frame.timestampMs
                    if (now - lastRepAt < thresholds.minRepMs) return 0
                    lastRepAt = now
                    reps += 1
                    1
                } else 0
            }
        }
    }

    private fun computeWorkingAngle(f: PoseFrame): Float? {
        return when (exercise) {
            ExerciseType.PUSHUP -> {
                if (!f.hasVisible(PoseFrame.LEFT_SHOULDER, PoseFrame.LEFT_ELBOW, PoseFrame.LEFT_WRIST,
                        minVis = thresholds.minVisibility)) return null
                AngleMath.angle(
                    f.lm(PoseFrame.LEFT_SHOULDER),
                    f.lm(PoseFrame.LEFT_ELBOW),
                    f.lm(PoseFrame.LEFT_WRIST)
                )
            }
            ExerciseType.SQUAT -> {
                if (!f.hasVisible(PoseFrame.LEFT_HIP, PoseFrame.LEFT_KNEE, PoseFrame.LEFT_ANKLE,
                        minVis = thresholds.minVisibility)) return null
                AngleMath.angle(
                    f.lm(PoseFrame.LEFT_HIP),
                    f.lm(PoseFrame.LEFT_KNEE),
                    f.lm(PoseFrame.LEFT_ANKLE)
                )
            }
        }
    }

    private fun checkForm(f: PoseFrame): Boolean {
        return when (exercise) {
            ExerciseType.PUSHUP -> {
                if (!f.hasVisible(PoseFrame.LEFT_SHOULDER, PoseFrame.LEFT_HIP, PoseFrame.LEFT_ANKLE,
                        minVis = thresholds.minVisibility)) return true
                val body = AngleMath.angle(
                    f.lm(PoseFrame.LEFT_SHOULDER),
                    f.lm(PoseFrame.LEFT_HIP),
                    f.lm(PoseFrame.LEFT_ANKLE)
                )
                body >= thresholds.bodyLineMin
            }
            ExerciseType.SQUAT -> true
        }
    }

    private fun formHint(): String = when (exercise) {
        ExerciseType.PUSHUP -> "Keep your body straight"
        ExerciseType.SQUAT  -> "Go lower"
    }
}
