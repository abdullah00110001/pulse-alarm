package com.pulsealarm.app.ui.exercise

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.domain.pose.PoseFrame
import com.pulsealarm.app.domain.pose.PoseLandmark
import com.pulsealarm.app.domain.pose.PoseSmoother
import com.pulsealarm.app.domain.rep.FormEvaluator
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

    private val smoother = PoseSmoother()
    private val counter = RepCounter(exercise)
    private val form = FormEvaluator()

    override fun analyze(image: ImageProxy) {
        val mediaImage = image.image ?: run { image.close(); return }
        val input = InputImage.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)

        detector.process(input)
            .addOnSuccessListener { pose ->
                val frame = toPoseFrame(pose, image.width, image.height)
                if (frame != null) {
                    val smooth = smoother.smooth(frame)
                    val delta = counter.onFrame(smooth)
                    form.onFrame(counter.lastFormOk)
                    onUpdate(
                        PoseUpdate(
                            frame = smooth,
                            reps = counter.reps,
                            lastDelta = delta,
                            angle = counter.currentAngle,
                            formOk = counter.lastFormOk,
                            formMessage = counter.lastFormMessage,
                            formScore = form.score()
                        )
                    )
                }
            }
            .addOnCompleteListener { image.close() }
    }

    fun close() {
        detector.close()
    }

    private fun toPoseFrame(pose: Pose, w: Int, h: Int): PoseFrame? {
        val points = pose.allPoseLandmarks
        if (points.size < 33) return null

        val landmarks = points.map { p ->
            val pos3D = runCatching { p.position3D }.getOrNull()
            val z = pos3D?.z ?: 0f
            PoseLandmark(
                x = p.position.x / w,
                y = p.position.y / h,
                z = z,
                visibility = p.inFrameLikelihood
            )
        }

        return PoseFrame(
            landmarks = landmarks,
            timestampMs = System.currentTimeMillis(),
            imageWidth = w,
            imageHeight = h
        )
    }
}

data class PoseUpdate(
    val frame: PoseFrame,
    val reps: Int,
    val lastDelta: Int,
    val angle: Float,
    val formOk: Boolean,
    val formMessage: String?,
    val formScore: Int
)
