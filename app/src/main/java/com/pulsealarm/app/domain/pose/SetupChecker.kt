package com.pulsealarm.app.domain.pose

import com.pulsealarm.app.domain.model.SetupState
import com.pulsealarm.app.domain.model.ViewMode
import kotlin.math.abs

object SetupChecker {
    /** নাক-কাঁধ offset angle দিয়ে ভিউ ডিটেক্ট */
    fun detectView(f: PoseFrame): ViewMode {
        val nose = f.lm(0); val ls = f.lm(PoseFrame.LEFT_SHOULDER); val rs = f.lm(PoseFrame.RIGHT_SHOULDER)
        if (nose.visibility < 0.3f || (ls.visibility < 0.3f && rs.visibility < 0.3f)) return ViewMode.UNKNOWN
        val sX = if (ls.visibility > rs.visibility) ls.x else rs.x
        val sY = if (ls.visibility > rs.visibility) ls.y else rs.y
        val dx = nose.x - sX; val dy = nose.y - sY
        val deg = abs(Math.toDegrees(kotlin.math.atan2(dx.toDouble(), dy.toDouble()))).toFloat()
        return when {
            deg < 25f -> ViewMode.SIDE
            deg > 55f -> ViewMode.FRONT
            else -> ViewMode.UNKNOWN
        }
    }

    /** পুরো শরীর ও দূরত্ব ঠিক আছে কিনা */
    fun checkSetup(f: PoseFrame, view: ViewMode): SetupState {
        val need = listOf(PoseFrame.LEFT_SHOULDER, PoseFrame.RIGHT_SHOULDER,
            PoseFrame.LEFT_HIP, PoseFrame.RIGHT_HIP,
            PoseFrame.LEFT_KNEE, PoseFrame.RIGHT_KNEE,
            PoseFrame.LEFT_ANKLE, PoseFrame.RIGHT_ANKLE)
        val visibleCount = need.count { f.lm(it).visibility > 0.4f }
        if (visibleCount < 6) return SetupState.NO_BODY

        // দূরত্ব যাচাই — কাঁধ-কোমরের Y দূরত্ব
        val sy = (f.lm(PoseFrame.LEFT_SHOULDER).y + f.lm(PoseFrame.RIGHT_SHOULDER).y) / 2f
        val hy = (f.lm(PoseFrame.LEFT_HIP).y + f.lm(PoseFrame.RIGHT_HIP).y) / 2f
        val torso = abs(hy - sy)
        if (torso < 0.12f) return SetupState.TOO_FAR
        if (torso > 0.55f) return SetupState.TOO_CLOSE

        return SetupState.READY
    }
}
