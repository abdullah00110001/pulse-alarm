package com.pulsealarm.app.core.util

import java.util.Calendar

object DateTimeUtils {
    /** bit 0=Mon, 1=Tue, ... 6=Sun */
    fun dayBit(calendar: Calendar): Int {
        // Calendar.DAY_OF_WEEK: 1=Sun, 2=Mon ... 7=Sat
        val d = calendar.get(Calendar.DAY_OF_WEEK)
        return when (d) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6 // Sunday
        }
    }

    fun isDaySet(mask: Int, calendar: Calendar): Boolean =
        (mask and (1 shl dayBit(calendar))) != 0

    fun formatTime(hour: Int, minute: Int): String =
        "%02d:%02d".format(hour, minute)
}
