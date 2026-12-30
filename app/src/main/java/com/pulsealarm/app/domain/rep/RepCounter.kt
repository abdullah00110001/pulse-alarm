package com.pulsealarm.app.domain.rep

import com.pulsealarm.app.core.util.AngleMath
import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.domain.pose.PoseFrame

class RepCounter(
    val exercise: ExerciseType,
    private val thresholds: RepThresholds = RepThresholdsTable.forExercise(exercise)
) {
    private enum class State { WAITING, DOWN }
    private var state = State.WAITING
    private var lastRepAt = 0L

    var reps: Int = 0; private set
    var currentAngle: Float = 0f; private set
    var lastFormOk: Boolean = true; private set
    var lastFormMessage: String? = null; private set

    fun reset() {
        state = State.WAITING; lastRepAt = 0L; reps = 0
        currentAngle = 0f; lastFormOk = true; lastFormMessage = null
    }

    fun onFrame(frame: PoseFrame): Int {
        // Try LEFT then RIGHT side (whichever visible)
        val angle = workingAngle(frame, left = true)
            ?: workingAngle(frame, left = false)
            ?: run {
                lastFormMessage = "Show your body"
                lastFormOk = false
                return 0
            }
        currentAngle = angle

        // Light form check — no blocking
        lastFormOk = true
        lastFormMessage = null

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

    private fun workingAngle(f: PoseFrame, left: Boolean): Float? {
        return when (exercise) {
            ExerciseType.PUSHUP -> {
                val s = if (left) PoseFrame.LEFT_SHOULDER else PoseFrame.RIGHT_SHOULDER
                val e = if (left) PoseFrame.LEFT_ELBOW else PoseFrame.RIGHT_ELBOW
                val w = if (left) PoseFrame.LEFT_WRIST else PoseFrame.RIGHT_WRIST
                if (!f.hasVisible(s, e, w, minVis = thresholds.minVisibility)) return null
                AngleMath.angle(f.lm(s), f.lm(e), f.lm(w))
            }
            ExerciseType.SQUAT -> {
                val h = if (left) PoseFrame.LEFT_HIP else PoseFrame.RIGHT_HIP
                val k = if (left) PoseFrame.LEFT_KNEE else PoseFrame.RIGHT_KNEE
                val a = if (left) PoseFrame.LEFT_ANKLE else PoseFrame.RIGHT_ANKLE
                if (!f.hasVisible(h, k, a, minVis = thresholds.minVisibility)) return null
                AngleMath.angle(f.lm(h), f.lm(k), f.lm(a))
            }
        }
    }
}
