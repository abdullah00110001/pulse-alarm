package com.pulsealarm.app.ui.exercise

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.pulsealarm.app.domain.pose.PoseFrame
import com.pulsealarm.app.domain.rep.FormState
import com.pulsealarm.app.ui.theme.AccentAmber
import com.pulsealarm.app.ui.theme.Danger
import com.pulsealarm.app.ui.theme.Success

@Composable
fun SkeletonOverlay(frame: PoseFrame, formState: FormState, mirror: Boolean = false) {
    val color = when (formState) {
        FormState.PERFECT -> AccentAmber  // ছবির মতোই গোল্ডেন কমলা
        FormState.NORMAL  -> AccentAmber
        FormState.BAD     -> Danger
    }
    val glow = color.copy(alpha = 0.25f)

    // শুধু মূল হাড়গুলো (ছবির মতো) — মুখ/আঙুল বাদ
    val pairs = listOf(
        11 to 12,  // left shoulder - right shoulder
        11 to 13, 13 to 15,  // left arm
        12 to 14, 14 to 16,  // right arm
        11 to 23, 12 to 24,  // torso
        23 to 24,            // hips
        23 to 25, 25 to 27,  // left leg
        24 to 26, 26 to 28   // right leg
    )
    val jointIds = listOf(11,12,13,14,15,16,23,24,25,26,27,28)

    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        fun pt(i: Int): Offset {
            val lm = frame.landmarks[i]
            val nx = if (mirror) 1f - lm.x else lm.x
            return Offset(nx * w, lm.y * h)
        }

        // 1) Glow lines
        pairs.forEach { (a, b) ->
            if (frame.landmarks[a].visibility > 0.5f && frame.landmarks[b].visibility > 0.5f) {
                drawLine(glow, pt(a), pt(b), strokeWidth = 22f, cap = StrokeCap.Round)
            }
        }
        // 2) Crisp lines
        pairs.forEach { (a, b) ->
            if (frame.landmarks[a].visibility > 0.5f && frame.landmarks[b].visibility > 0.5f) {
                drawLine(color, pt(a), pt(b), strokeWidth = 6f, cap = StrokeCap.Round)
            }
        }
        // 3) Joints — শুধু মূল জয়েন্টগুলোতে রিং
        jointIds.forEach { i ->
            val lm = frame.landmarks[i]
            if (lm.visibility > 0.5f) {
                drawCircle(color.copy(alpha = 0.35f), radius = 14f, center = pt(i))
                drawCircle(Color(0xFF2A1A00), radius = 10f, center = pt(i))
                drawCircle(color, radius = 7f, center = pt(i), style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
            }
        }
    }
}
