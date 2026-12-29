package com.pulsealarm.app.domain.alarm

import com.pulsealarm.app.core.util.DateTimeUtils
import java.util.Calendar

object NextAlarmCalculator {
    /**
     * Returns next trigger epoch ms for this alarm (or null if repeatDaysMask=0 & past today).
     */
    fun nextTrigger(hour: Int, minute: Int, repeatDaysMask: Int, now: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // If repeat mask zero → fire once at next occurrence (today or tomorrow)
        if (repeatDaysMask == 0) {
            if (cal.timeInMillis <= now) cal.add(Calendar.DAY_OF_YEAR, 1)
            return cal.timeInMillis
        }
        // Check today first if not past
        if (cal.timeInMillis > now && DateTimeUtils.isDaySet(repeatDaysMask, cal)) {
            return cal.timeInMillis
        }
        // Walk forward up to 7 days
        repeat(8) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
            if (DateTimeUtils.isDaySet(repeatDaysMask, cal)) return cal.timeInMillis
        }
        return cal.timeInMillis
    }
}
