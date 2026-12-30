package com.pulsealarm.app.ui.exercise

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.domain.pose.*
import com.pulsealarm.app.domain.rep.FormEvaluator
import com.pulsealarm.app.domain.rep.FormState
import com.pulsealarm.app.domain.rep.RepCounter

class PoseAnalyzer(
    private val exercise: ExerciseType,
    private val onUpdate: (PoseUpdate) -> Unit
) : ImageAnalysis.Analyzer {

    private val detector = PoseDetection.getClient(
        PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
            .build()
    )

    private val median = PoseMedianFilter(3)
    private val oneEuro = PoseSmoother(minCutoff = 1.5f, beta = 0.01f)
    private val counter = RepCounter(exercise)
    private val form = FormEvaluator()

    private var lastProcessedTs = 0L
    private val minFrameGapMs = 40L  // ~25 fps max

    override fun analyze(image: ImageProxy) {
        val now = System.currentTimeMillis()
        if (now - lastProcessedTs < minFrameGapMs) { image.close(); return }
        lastProcessedTs = now

        val mediaImage = image.image ?: run { image.close(); return }
        val input = InputImage.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)

        detector.process(input)
            .addOnSuccessListener { pose ->
                val raw = toPoseFrame(pose, image.width, image.height) ?: return@addOnSuccessListener
                val med = median.filter(raw)       // Step 1: spike removal
                val smooth = oneEuro.smooth(med)   // Step 2: one-euro

                val delta = counter.onFrame(smooth)
                form.onFrame(counter.formState != FormState.BAD)

                onUpdate(
                    PoseUpdate(
                        frame = smooth,
                        reps = counter.reps,
                        lastDelta = delta,
                        angle = counter.currentAngle,
                        formState = counter.formState,
                        formMessage = counter.formMessage,
                        formScore = form.score()
                    )
                )
            }
            .addOnCompleteListener { image.close() }
    }

    private fun toPoseFrame(pose: Pose, w: Int, h: Int): PoseFrame? {
        val points = pose.allPoseLandmarks
        if (points.size < 33) return null
        val landmarks = points.map { p ->
            val pos3D = runCatching { p.position3D }.getOrNull()
            PoseLandmark(
                x = p.position.x / w,
                y = p.position.y / h,
                z = pos3D?.z ?: 0f,
                visibility = p.inFrameLikelihood
            )
        }
        return PoseFrame(landmarks, System.currentTimeMillis(), w, h)
    }
}

data class PoseUpdate(
    val frame: PoseFrame,
    val reps: Int,
    val lastDelta: Int,
    val angle: Float,
    val formState: FormState,
    val formMessage: String?,
    val formScore: Int
)
