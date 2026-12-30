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

@Composable
fun SkeletonOverlay(frame: PoseFrame, formOk: Boolean, mirror: Boolean = true) {
    val lineColor = AccentAmber              // সবসময় কমলা
    val glow = lineColor.copy(alpha = 0.30f)

    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        fun pt(i: Int): Offset {
            val lm = frame.landmarks[i]
            val nx = if (mirror) 1f - lm.x else lm.x
            return Offset(nx * w, lm.y * h)
        }

        // Glow lines
        SkeletonStyle.PAIRS.forEach { (a, b) ->
            if (frame.landmarks[a].visibility > 0.5f && frame.landmarks[b].visibility > 0.5f) {
                drawLine(glow, pt(a), pt(b), strokeWidth = 22f, cap = StrokeCap.Round)
            }
        }
        // Crisp lines
        SkeletonStyle.PAIRS.forEach { (a, b) ->
            if (frame.landmarks[a].visibility > 0.5f && frame.landmarks[b].visibility > 0.5f) {
                drawLine(lineColor, pt(a), pt(b), strokeWidth = 7f, cap = StrokeCap.Round)
            }
        }
        // Joints — white inner + amber outer
        frame.landmarks.forEachIndexed { i, lm ->
            if (lm.visibility > 0.5f) {
                drawCircle(Color.White, radius = 12f, center = pt(i))
                drawCircle(lineColor, radius = 7f, center = pt(i))
            }
        }
    }
}
