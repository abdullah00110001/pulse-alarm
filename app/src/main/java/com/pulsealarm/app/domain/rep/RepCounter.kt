package com.pulsealarm.app.domain.rep

import com.pulsealarm.app.core.util.AngleMath
import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.domain.pose.PoseFrame
import kotlin.math.abs

enum class FormState { PERFECT, NORMAL, BAD }

class RepCounter(
    val exercise: ExerciseType,
    private val thresholds: RepThresholds = RepThresholdsTable.forExercise(exercise)
) {
    private enum class State { WAITING, DOWN }
    private var state = State.WAITING
    private var lastRepAt = 0L
    private var shoulderYAtTop: Float? = null
    private var hipYAtTop: Float? = null

    var reps: Int = 0; private set
    var currentAngle: Float = 0f; private set
    var formState: FormState = FormState.NORMAL; private set
    var formMessage: String? = null; private set

    fun reset() {
        state = State.WAITING; lastRepAt = 0L; reps = 0
        currentAngle = 0f; formState = FormState.NORMAL; formMessage = null
        shoulderYAtTop = null; hipYAtTop = null
    }

    fun onFrame(frame: PoseFrame): Int {
        val angle = workingAngle(frame, true) ?: workingAngle(frame, false) ?: run {
            formState = FormState.BAD
            formMessage = "Full body not visible"
            return 0
        }
        currentAngle = angle

        val bodyOk = checkBodyStraight(frame)
        val isSquat = (exercise == ExerciseType.SQUAT)
        if (!isSquat && !bodyOk) {
            formState = FormState.BAD
            formMessage = "Keep body straight!"
            state = State.WAITING
            return 0
        }

        // Motion gate: কাঁধ/কোমর y-অক্ষে যথেষ্ট সরছে কিনা
        val yMove = motionY(frame)
        val minMove = if (isSquat) 0.06f else 0.04f

        formState = when {
            angle < thresholds.downAngle && yMove >= minMove -> FormState.PERFECT
            angle > thresholds.upAngle -> FormState.NORMAL
            else -> FormState.NORMAL
        }
        formMessage = when (formState) {
            FormState.PERFECT -> "Good! Go up"
            FormState.NORMAL -> "Go lower"
            FormState.BAD -> "Fix your form"
        }

        return when (state) {
            State.WAITING -> {
                if (angle < thresholds.downAngle && (isSquat || bodyOk) && yMove >= minMove) {
                    state = State.DOWN
                    shoulderYAtTop = frame.landmarks[PoseFrame.LEFT_SHOULDER].y
                    hipYAtTop = frame.landmarks[PoseFrame.LEFT_HIP].y
                }
                0
            }
            State.DOWN -> {
                if (angle > thresholds.upAngle) {
                    val now = frame.timestampMs
                    if (now - lastRepAt < thresholds.minRepMs) { state = State.WAITING; return 0 }
                    state = State.WAITING
                    lastRepAt = now
                    reps += 1
                    1
                } else 0
            }
        }
    }

    private fun motionY(f: PoseFrame): Float {
        val sY = f.landmarks[PoseFrame.LEFT_SHOULDER].y
        val hY = f.landmarks[PoseFrame.LEFT_HIP].y
        val top = shoulderYAtTop ?: return 0f
        val topH = hipYAtTop ?: hY
        return maxOf(abs(sY - top), abs(hY - topH))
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

    private fun checkBodyStraight(f: PoseFrame): Boolean {
        val s = PoseFrame.LEFT_SHOULDER
        val h = PoseFrame.LEFT_HIP
        val a = PoseFrame.LEFT_ANKLE
        if (!f.hasVisible(s, h, a, minVis = 0.5f)) {
            if (f.hasVisible(s, h, minVis = 0.5f)) {
                val dy = f.lm(h).y - f.lm(s).y
                return abs(dy) < 0.18f
            }
            return false
        }
        val bodyAngle = AngleMath.angle(f.lm(s), f.lm(h), f.lm(a))
        return bodyAngle >= thresholds.bodyLineMin
    }
}
