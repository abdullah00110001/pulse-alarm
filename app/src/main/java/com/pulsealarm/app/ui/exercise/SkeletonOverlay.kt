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
        FormState.PERFECT -> Success
        FormState.NORMAL  -> AccentAmber
        FormState.BAD     -> Danger
    }
    val glow = color.copy(alpha = 0.22f)

    val pairs = listOf(
        11 to 12,
        11 to 13, 13 to 15,
        12 to 14, 14 to 16,
        11 to 23, 12 to 24,
        23 to 24,
        23 to 25, 25 to 27,
        24 to 26, 26 to 28
    )
    val joints = listOf(11,12,13,14,15,16,23,24,25,26,27,28)

    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        fun pt(i: Int): Offset {
            val lm = frame.landmarks[i]
            val nx = if (mirror) 1f - lm.x else lm.x
            return Offset(nx * w, lm.y * h)
        }

        // glow layer
        pairs.forEach { (a, b) ->
            if (frame.landmarks[a].visibility > 0.4f && frame.landmarks[b].visibility > 0.4f) {
                drawLine(glow, pt(a), pt(b), strokeWidth = 24f, cap = StrokeCap.Round)
            }
        }
        // crisp line
        pairs.forEach { (a, b) ->
            if (frame.landmarks[a].visibility > 0.4f && frame.landmarks[b].visibility > 0.4f) {
                drawLine(color, pt(a), pt(b), strokeWidth = 6f, cap = StrokeCap.Round)
            }
        }
        // joints
        joints.forEach { i ->
            val lm = frame.landmarks[i]
            if (lm.visibility > 0.4f) {
                drawCircle(color.copy(alpha = 0.30f), radius = 15f, center = pt(i))
                drawCircle(Color(0xFF2A1A00), radius = 10f, center = pt(i))
                drawCircle(color, radius = 7f, center = pt(i), style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
            }
        }
    }
}
