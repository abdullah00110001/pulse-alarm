package com.pulsealarm.app.domain.alarm

import android.content.Context
import java.util.Calendar

object EmergencyLimit {
    private const val PREFS = "emergency_prefs"
    private const val KEY_COUNT = "count"
    private const val KEY_MONTH = "month"
    private const val MAX = 3

    private fun monthKey(): Int {
        val c = Calendar.getInstance()
        return c.get(Calendar.YEAR) * 100 + c.get(Calendar.MONTH)
    }

    fun remaining(ctx: Context): Int {
        val sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (sp.getInt(KEY_MONTH, -1) != monthKey()) return MAX
        return (MAX - sp.getInt(KEY_COUNT, 0)).coerceAtLeast(0)
    }

    fun canUnlock(ctx: Context): Boolean = remaining(ctx) > 0

    fun recordUse(ctx: Context) {
        val sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val mk = monthKey()
        val prevMonth = sp.getInt(KEY_MONTH, -1)
        val prevCount = if (prevMonth == mk) sp.getInt(KEY_COUNT, 0) else 0
        sp.edit().putInt(KEY_MONTH, mk).putInt(KEY_COUNT, prevCount + 1).apply()
    }
}
