package com.pulsealarm.app.ui.exercise

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.pulsealarm.app.domain.pose.PoseFrame
import com.pulsealarm.app.domain.pose.SkeletonStyle
import com.pulsealarm.app.ui.theme.AccentAmber
import com.pulsealarm.app.ui.theme.Danger

@Composable
fun SkeletonOverlay(frame: PoseFrame, formOk: Boolean, mirror: Boolean = true) {
    val color = if (formOk) AccentAmber else Danger
    val glow = color.copy(alpha = 0.25f)

    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        fun pt(i: Int): Offset {
            val lm = frame.landmarks[i]
            val nx = if (mirror) 1f - lm.x else lm.x
            return Offset(nx * w, lm.y * h)
        }
        // glow pass
        SkeletonStyle.PAIRS.forEach { (a, b) ->
            if (frame.landmarks[a].visibility > 0.5f && frame.landmarks[b].visibility > 0.5f) {
                drawLine(glow, pt(a), pt(b), strokeWidth = 18f, cap = StrokeCap.Round)
            }
        }
        // crisp pass
        SkeletonStyle.PAIRS.forEach { (a, b) ->
            if (frame.landmarks[a].visibility > 0.5f && frame.landmarks[b].visibility > 0.5f) {
                drawLine(color, pt(a), pt(b), strokeWidth = 6f, cap = StrokeCap.Round)
            }
        }
        // filled joints
        frame.landmarks.forEachIndexed { i, lm ->
            if (lm.visibility > 0.5f) {
                drawCircle(Color.White, radius = 10f, center = pt(i))
                drawCircle(color, radius = 6f, center = pt(i))
            }
        }
    }
}
