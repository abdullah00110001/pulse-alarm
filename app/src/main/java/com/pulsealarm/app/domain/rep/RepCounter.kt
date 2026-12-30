package com.pulsealarm.app.domain.rep

import com.pulsealarm.app.core.util.AngleMath
import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.domain.model.ViewMode
import com.pulsealarm.app.domain.pose.PoseFrame
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.abs as kabs

enum class FormState { PERFECT, NORMAL, BAD }
enum class RepState { S1, S2, S3 }

class RepCounter(
    val exercise: ExerciseType,
    var view: ViewMode,
    var thresholds: RepThresholds = RepThresholdsTable.forExercise(exercise, view)
) {
    private var state: RepState = RepState.S1
    private var stateSeq = mutableListOf<RepState>()
    private var lastRepAt = 0L
    private var lastMotionAt = 0L
    private var baselineY: Float? = null

    var reps: Int = 0; private set
    var currentAngle: Float = 0f; private set
    var formState: FormState = FormState.NORMAL; private set
    var formMessage: String? = null; private set
    var repJustCounted: Boolean = false; private set
    var isInactive: Boolean = false; private set

    fun reset() {
        state = RepState.S1; stateSeq.clear(); lastRepAt = 0L
        lastMotionAt = System.currentTimeMillis(); reps = 0
        currentAngle = 0f; formState = FormState.NORMAL; formMessage = null
        baselineY = null; repJustCounted = false; isInactive = false
    }

    fun updateView(newView: ViewMode) {
        if (newView != view) {
            view = newView
            thresholds = RepThresholdsTable.forExercise(exercise, view)
            reset()
        }
    }
    fun updateThresholds(t: RepThresholds) { thresholds = t }

    fun onFrame(frame: PoseFrame): Boolean {
        repJustCounted = false
        val now = frame.timestampMs

        // Inactivity check — ৮ সেকেন্ড motion নেই
        if (now - lastMotionAt > 8000) {
            isInactive = true
            formMessage = "Are you still there?"
            return false
        }

        return when (view) {
            ViewMode.SIDE  -> processSide(frame)
            ViewMode.FRONT -> processFront(frame)
            ViewMode.UNKNOWN -> processSide(frame)
        }
    }

    // ─── সাইড ভিউ: কোণ + ৩-স্টেট + ফর্ম ───
    private fun processSide(f: PoseFrame): Boolean {
        val angle = workingAngle(f) ?: run {
            formState = FormState.BAD; formMessage = "Show your body"; return false
        }
        currentAngle = angle
        lastMotionAt = f.timestampMs

        // ফর্ম চেক
        val formError = checkSideForm(f)
        if (formError != null) {
            formState = FormState.BAD
            formMessage = formError
            return false
        }

        // ৩-স্টেট নির্ধারণ
        val newState = when {
            angle > thresholds.upAngle   -> RepState.S1
            angle > thresholds.midAngle  -> RepState.S2
            angle <= thresholds.downAngle -> RepState.S3
            else -> RepState.S2
        }

        if (newState != state) {
            state = newState
            stateSeq.add(newState)
            if (stateSeq.size > 5) stateSeq.removeAt(0)
            lastMotionAt = f.timestampMs
        }

        formState = when (state) {
            RepState.S3 -> FormState.PERFECT
            RepState.S2 -> FormState.NORMAL
            RepState.S1 -> FormState.NORMAL
        }
        formMessage = when (state) {
            RepState.S1 -> "Go down"
            RepState.S2 -> "Go deeper"
            RepState.S3 -> "Push up!"
        }

        return tryCountRep(f)
    }

    // ─── ফ্রন্ট ভিউ: Y-মোশন + ২-সিগন্যাল ───
    private fun processFront(f: PoseFrame): Boolean {
        val y = bodyY(f) ?: run {
            formState = FormState.BAD; formMessage = "Show your body"; return false
        }
        if (baselineY == null) {
            baselineY = y; formMessage = "Ready"; formState = FormState.NORMAL
            lastMotionAt = f.timestampMs; return false
        }
        val moved = kabs(y - baselineY!!)
        val movedPct = moved // Y already normalized 0..1

        // সহায়ক সিগন্যাল (কনুই প্রস্থ বা হাঁটুর প্রস্থ)
        val aux = auxiliarySignal(f)

        val isDown = moved >= thresholds.minYMove && aux >= 0.8f
        val isUp   = moved < thresholds.minYMove * 0.5f

        val newState = when {
            isUp   -> RepState.S1
            isDown -> RepState.S3
            else   -> RepState.S2
        }
        if (newState != state) {
            state = newState
            stateSeq.add(newState)
            if (stateSeq.size > 5) stateSeq.removeAt(0)
            lastMotionAt = f.timestampMs
        }
        formState = when (state) {
            RepState.S3 -> FormState.PERFECT
            RepState.S2 -> FormState.NORMAL
            RepState.S1 -> FormState.NORMAL
        }
        formMessage = when (state) {
            RepState.S1 -> "Go down"
            RepState.S2 -> "Keep going"
            RepState.S3 -> "Come up"
        }

        return tryCountRep(f)
    }

    private fun tryCountRep(f: PoseFrame): Boolean {
        // সিকোয়েন্স: [S2, S3, S2] → রেপ (S1-এ ফিরলে রিসেট)
        if (state == RepState.S1 && stateSeq.isNotEmpty()) {
            val seq = stateSeq.map { it.name }.joinToString(",")
            val ok = seq.contains("S2,S3") && seq.startsWith("S3") == false
            // সহজ চেক: S3 দেখা গেছে + শেষে S1-এ ফিরেছে
            val hadS3 = stateSeq.contains(RepState.S3)
            val hadS2 = stateSeq.contains(RepState.S2)
            if (ok && hadS3 && hadS2) {
                val now = f.timestampMs
                if (now - lastRepAt >= thresholds.minRepMs) {
                    reps += 1
                    lastRepAt = now
                    repJustCounted = true
                    stateSeq.clear()
                    return true
                }
            }
            stateSeq.clear()
        }
        return false
    }

    private fun checkSideForm(f: PoseFrame): String? {
        if (exercise == ExerciseType.PUSHUP && thresholds.bodyLineMin > 0f) {
            val s = PoseFrame.LEFT_SHOULDER; val h = PoseFrame.LEFT_HIP; val a = PoseFrame.LEFT_ANKLE
            if (f.hasVisible(s, h, a, minVis = 0.4f)) {
                val body = AngleMath.angle(f.lm(s), f.lm(h), f.lm(a))
                if (body < thresholds.bodyLineMin) return "Keep body straight"
            }
        }
        if (exercise == ExerciseType.SQUAT) {
            // knee over toes চেক
            val h = PoseFrame.LEFT_HIP; val k = PoseFrame.LEFT_KNEE; val a = PoseFrame.LEFT_ANKLE
            if (f.hasVisible(h, k, a, minVis = 0.4f)) {
                val shinAngle = angleWithVertical(f.lm(k), f.lm(a))
                if (shinAngle > 30f) return "Knees behind toes"
            }
            // torso lean চেক
            val s = PoseFrame.LEFT_SHOULDER
            if (f.hasVisible(s, PoseFrame.LEFT_HIP, minVis = 0.4f)) {
                val torso = angleWithVertical(f.lm(s), f.lm(PoseFrame.LEFT_HIP))
                if (torso > 45f) return "Don't lean forward"
                if (torso < 10f && currentAngle < 130f) return "Don't lean back"
            }
        }
        return null
    }

    /** উল্লম্ব রেখার সাথে কোণ (ডিগ্রি) */
    private fun angleWithVertical(p1: com.pulsealarm.app.domain.pose.PoseLandmark,
                                  p2: com.pulsealarm.app.domain.pose.PoseLandmark): Float {
        val dx = p1.x - p2.x
        val dy = p1.y - p2.y
        val rad = atan2(dx, dy)
        return kabs(Math.toDegrees(rad.toDouble()).toFloat())
    }

    private fun bodyY(f: PoseFrame): Float? {
        val sY = (f.lm(PoseFrame.LEFT_SHOULDER).y + f.lm(PoseFrame.RIGHT_SHOULDER).y) / 2f
        val hY = (f.lm(PoseFrame.LEFT_HIP).y + f.lm(PoseFrame.RIGHT_HIP).y) / 2f
        val sVis = minOf(f.lm(PoseFrame.LEFT_SHOULDER).visibility, f.lm(PoseFrame.RIGHT_SHOULDER).visibility)
        val hVis = minOf(f.lm(PoseFrame.LEFT_HIP).visibility, f.lm(PoseFrame.RIGHT_HIP).visibility)
        return when {
            exercise == ExerciseType.PUSHUP && sVis >= thresholds.minVisibility -> sY
            exercise == ExerciseType.SQUAT && hVis >= thresholds.minVisibility -> hY
            else -> null
        }
    }

    /** সহায়ক সিগন্যাল: পুশ-আপে কনুইয়ের প্রস্থ, স্কোয়াটে হাঁটুর প্রস্থ (ratio 0.8–1.5) */
    private fun auxiliarySignal(f: PoseFrame): Float {
        return when (exercise) {
            ExerciseType.PUSHUP -> {
                val sw = kabs(f.lm(PoseFrame.RIGHT_SHOULDER).x - f.lm(PoseFrame.LEFT_SHOULDER).x).coerceAtLeast(0.01f)
                val ew = kabs(f.lm(PoseFrame.RIGHT_ELBOW).x - f.lm(PoseFrame.LEFT_ELBOW).x)
                (ew / sw).coerceIn(0.5f, 2.0f)
            }
            ExerciseType.SQUAT -> {
                val hw = kabs(f.lm(PoseFrame.RIGHT_HIP).x - f.lm(PoseFrame.LEFT_HIP).x).coerceAtLeast(0.01f)
                val kw = kabs(f.lm(PoseFrame.RIGHT_KNEE).x - f.lm(PoseFrame.LEFT_KNEE).x)
                (kw / hw).coerceIn(0.5f, 2.0f)
            }
        }
    }

    private fun workingAngle(f: PoseFrame): Float? {
        return when (exercise) {
            ExerciseType.PUSHUP -> avgAngle(f,
                PoseFrame.LEFT_SHOULDER, PoseFrame.LEFT_ELBOW, PoseFrame.LEFT_WRIST,
                PoseFrame.RIGHT_SHOULDER, PoseFrame.RIGHT_ELBOW, PoseFrame.RIGHT_WRIST)
            ExerciseType.SQUAT -> avgAngle(f,
                PoseFrame.LEFT_HIP, PoseFrame.LEFT_KNEE, PoseFrame.LEFT_ANKLE,
                PoseFrame.RIGHT_HIP, PoseFrame.RIGHT_KNEE, PoseFrame.RIGHT_ANKLE)
        }
    }

    private fun avgAngle(f: PoseFrame, a: Int, b: Int, c: Int, a2: Int, b2: Int, c2: Int): Float? {
        val okL = f.hasVisible(a, b, c, minVis = thresholds.minVisibility)
        val okR = f.hasVisible(a2, b2, c2, minVis = thresholds.minVisibility)
        val l = if (okL) AngleMath.angle(f.lm(a), f.lm(b), f.lm(c)) else null
        val r = if (okR) AngleMath.angle(f.lm(a2), f.lm(b2), f.lm(c2)) else null
        return when {
            l != null && r != null -> (l + r) / 2f
            l != null -> l
            r != null -> r
            else -> null
        }
    }
}
