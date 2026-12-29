package com.pulsealarm.app.core.util

import com.pulsealarm.app.domain.pose.PoseLandmark
import kotlin.math.acos
import kotlin.math.sqrt

object AngleMath {
    /** Angle at point b (a-b-c), in degrees 0..180 */
    fun angle(a: PoseLandmark, b: PoseLandmark, c: PoseLandmark): Float {
        val abx = a.x - b.x
        val aby = a.y - b.y
        val cbx = c.x - b.x
        val cby = c.y - b.y
        val dot = abx * cbx + aby * cby
        val magAB = sqrt(abx * abx + aby * aby)
        val magCB = sqrt(cbx * cbx + cby * cby)
        if (magAB == 0f || magCB == 0f) return 0f
        val cos = (dot / (magAB * magCB)).coerceIn(-1f, 1f)
        return Math.toDegrees(acos(cos.toDouble())).toFloat()
    }
}
