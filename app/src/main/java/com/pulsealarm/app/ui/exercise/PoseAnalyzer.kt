package com.pulsealarm.app.ui.exercise

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.domain.model.SetupState
import com.pulsealarm.app.domain.model.ViewMode
import com.pulsealarm.app.domain.pose.*
import com.pulsealarm.app.domain.rep.FormEvaluator
import com.pulsealarm.app.domain.rep.FormState
import com.pulsealarm.app.domain.rep.RepCounter
import com.pulsealarm.app.domain.rep.RepThresholds

class PoseAnalyzer(
    exercise: ExerciseType,
    initialView: ViewMode,
    private val onUpdate: (PoseUpdate) -> Unit
) : ImageAnalysis.Analyzer {
    private val detector = PoseDetection.getClient(
        PoseDetectorOptions.Builder().setDetectorMode(PoseDetectorOptions.STREAM_MODE).build()
    )
    private val smoother = PoseSmoother(minCutoff = 1.5f, beta = 0.01f)
    private val counter = RepCounter(exercise, initialView)
    private val form = FormEvaluator()
    private var lastTs = 0L; private val minGap = 40L
    private var framesSeen = 0

    fun updateView(v: ViewMode) = counter.updateView(v)
    fun updateThresholds(t: RepThresholds) = counter.updateThresholds(t)
    fun resetCounter() = counter.reset()

    override fun analyze(image: ImageProxy) {
        val now = System.currentTimeMillis()
        if (now - lastTs < minGap) { image.close(); return }
        lastTs = now
        val media = image.image ?: run { image.close(); return }
        val input = InputImage.fromMediaImage(media, image.imageInfo.rotationDegrees)

        detector.process(input).addOnSuccessListener { pose ->
            val raw = toPoseFrame(pose, image.width, image.height) ?: return@addOnSuccessListener
            val smooth = smoother.smooth(raw)
            framesSeen++

            val detectedView = SetupChecker.detectView(smooth)
            val setupState = SetupChecker.checkSetup(smooth, detectedView)

            val counted = counter.onFrame(smooth)
            form.onFrame(counter.formState != FormState.BAD)

            onUpdate(PoseUpdate(
                frame = smooth, reps = counter.reps, counted = counted,
                angle = counter.currentAngle, formState = counter.formState,
                formMessage = counter.formMessage, formScore = form.score(),
                setupState = setupState, detectedView = detectedView,
                isInactive = counter.isInactive
            ))
        }.addOnCompleteListener { image.close() }
    }

    private fun toPoseFrame(pose: Pose, w: Int, h: Int): PoseFrame? {
        val pts = pose.allPoseLandmarks
        if (pts.size < 33) return null
        val landmarks = pts.map { p ->
            PoseLandmark(
                x = p.position.x / w, y = p.position.y / h,
                z = runCatching { p.position3D.z }.getOrDefault(0f),
                visibility = p.inFrameLikelihood
            )
        }
        return PoseFrame(landmarks, System.currentTimeMillis(), w, h)
    }
}

data class PoseUpdate(
    val frame: PoseFrame, val reps: Int, val counted: Boolean,
    val angle: Float, val formState: FormState,
    val formMessage: String?, val formScore: Int,
    val setupState: SetupState = SetupState.CHECKING,
    val detectedView: ViewMode = ViewMode.UNKNOWN,
    val isInactive: Boolean = false
)
