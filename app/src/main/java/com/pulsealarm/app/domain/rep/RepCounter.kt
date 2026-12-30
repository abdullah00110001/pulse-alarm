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
    private var topShoulderY: Float? = null
    private var topHipY: Float? = null

    var reps: Int = 0; private set
    var currentAngle: Float = 0f; private set
    var formState: FormState = FormState.NORMAL; private set
    var formMessage: String? = null; private set

    fun reset() {
        state = State.WAITING; lastRepAt = 0L; reps = 0
        currentAngle = 0f; formState = FormState.NORMAL; formMessage = null
        topShoulderY = null; topHipY = null
    }

    fun onFrame(frame: PoseFrame): Int {
        val angle = workingAngle(frame) ?: run {
            formState = FormState.BAD
            formMessage = "Show your body"
            return 0
        }
        currentAngle = angle

        val isSquat = exercise == ExerciseType.SQUAT
        val bodyOk = if (isSquat) true else checkBodyStraight(frame)

        if (!bodyOk) {
            formState = FormState.BAD
            formMessage = "Keep body straight!"
            state = State.WAITING
            return 0
        }

        // ফ্রন্ট ভিউ motion: কাঁধ বা কোমরের Y কীভাবে বদলাচ্ছে
        val yMove = motionY(frame)
        val minMove = if (isSquat) 0.04f else 0.03f

        // ফ্রন্ট ভিউ ডিটেকশন (body vertical/horizontal নয়) — একই Y মোশন
        val frontView = isFrontView(frame)

        formState = when {
            angle < thresholds.downAngle -> FormState.PERFECT
            angle > thresholds.upAngle -> FormState.NORMAL
            else -> FormState.NORMAL
        }
        formMessage = when (formState) {
            FormState.PERFECT -> "Good! Go up"
            FormState.NORMAL -> "Go lower"
            FormState.BAD -> "Fix form"
        }

        // স্টেট মেশিন: DOWN ↔ UP
        return when (state) {
            State.WAITING -> {
                val wentDown = if (frontView) (yMove >= minMove) else (angle < thresholds.downAngle)
                if (wentDown) {
                    state = State.DOWN
                    topShoulderY = frame.landmarks[PoseFrame.LEFT_SHOULDER].y
                    topHipY = frame.landmarks[PoseFrame.LEFT_HIP].y
                }
                0
            }
            State.DOWN -> {
                val cameUp = if (frontView) (yMove >= minMove && angle > thresholds.upAngle) else (angle > thresholds.upAngle)
                if (cameUp) {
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

    private fun isFrontView(f: PoseFrame): Boolean {
        // কাঁধ-কোমর 거리 প্রায় সোজা -> ফ্রন্ট ভিউ
        val sY = f.lm(PoseFrame.LEFT_SHOULDER).y
        val hY = f.lm(PoseFrame.LEFT_HIP).y
        return abs(sY - hY) < 0.15f
    }

    private fun motionY(f: PoseFrame): Float {
        val sY = f.lm(PoseFrame.LEFT_SHOULDER).y
        val hY = f.lm(PoseFrame.LEFT_HIP).y
        val topS = topShoulderY ?: return 0f
        val topH = topHipY ?: hY
        return maxOf(abs(sY - topS), abs(hY - topH))
    }

    private fun workingAngle(f: PoseFrame): Float? {
        return when (exercise) {
            ExerciseType.PUSHUP -> {
                val l = AngleMath.angle(
                    f.lm(PoseFrame.LEFT_SHOULDER), f.lm(PoseFrame.LEFT_ELBOW), f.lm(PoseFrame.LEFT_WRIST)
                )
                val r = AngleMath.angle(
                    f.lm(PoseFrame.RIGHT_SHOULDER), f.lm(PoseFrame.RIGHT_ELBOW), f.lm(PoseFrame.RIGHT_WRIST)
                )
                if (f.hasVisible(PoseFrame.LEFT_SHOULDER, PoseFrame.LEFT_ELBOW, PoseFrame.LEFT_WRIST, minVis = thresholds.minVisibility)) l
                else if (f.hasVisible(PoseFrame.RIGHT_SHOULDER, PoseFrame.RIGHT_ELBOW, PoseFrame.RIGHT_WRIST, minVis = thresholds.minVisibility)) r
                else null
            }
            ExerciseType.SQUAT -> {
                val l = AngleMath.angle(
                    f.lm(PoseFrame.LEFT_HIP), f.lm(PoseFrame.LEFT_KNEE), f.lm(PoseFrame.LEFT_ANKLE)
                )
                val r = AngleMath.angle(
                    f.lm(PoseFrame.RIGHT_HIP), f.lm(PoseFrame.RIGHT_KNEE), f.lm(PoseFrame.RIGHT_ANKLE)
                )
                if (f.hasVisible(PoseFrame.LEFT_HIP, PoseFrame.LEFT_KNEE, PoseFrame.LEFT_ANKLE, minVis = thresholds.minVisibility)) l
                else if (f.hasVisible(PoseFrame.RIGHT_HIP, PoseFrame.RIGHT_KNEE, PoseFrame.RIGHT_ANKLE, minVis = thresholds.minVisibility)) r
                else null
            }
        }
    }

    private fun checkBodyStraight(f: PoseFrame): Boolean {
        val s = PoseFrame.LEFT_SHOULDER
        val h = PoseFrame.LEFT_HIP
        val a = PoseFrame.LEFT_ANKLE
        if (!f.hasVisible(s, h, a, minVis = 0.4f)) {
            if (f.hasVisible(s, h, minVis = 0.4f)) {
                val dy = abs(f.lm(h).y - f.lm(s).y)
                return dy < 0.18f
            }
            return false
        }
        val bodyAngle = AngleMath.angle(f.lm(s), f.lm(h), f.lm(a))
        return bodyAngle >= thresholds.bodyLineMin
    }
}
