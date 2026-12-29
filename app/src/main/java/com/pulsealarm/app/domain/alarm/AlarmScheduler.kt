package com.pulsealarm.app.domain.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.pulsealarm.app.data.local.entity.AlarmEntity
import com.pulsealarm.app.receiver.AlarmReceiver

object AlarmScheduler {
    private const val REQ = 1000

    private fun pendingIntent(
        ctx: Context,
        alarmId: Long,
        hour: Int,
        minute: Int,
        exercise: String,
        reps: Int,
        name: String
    ): PendingIntent {
        val requestCode = REQ + alarmId.toInt()
        val intent = Intent(ctx, AlarmReceiver::class.java).apply {
            action = "com.pulsealarm.app.ACTION_ALARM"
            putExtra("alarmId", alarmId)
            putExtra("hour", hour)
            putExtra("minute", minute)
            putExtra("exercise", exercise)
            putExtra("reps", reps)
            putExtra("name", name)
        }
        return PendingIntent.getBroadcast(
            ctx,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(ctx: Context, alarm: AlarmEntity) {
        if (!alarm.enabled) return
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = NextAlarmCalculator.nextTrigger(alarm.hour, alarm.minute, alarm.repeatDaysMask)
        val pi = pendingIntent(
            ctx, alarm.id, alarm.hour, alarm.minute,
            alarm.exerciseType, alarm.requiredReps, alarm.name
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, pi), pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun rescheduleAfterFire(
        ctx: Context,
        alarmId: Long,
        hour: Int,
        minute: Int,
        exercise: String,
        reps: Int,
        name: String
    ) {
        val now = System.currentTimeMillis() + 1000
        val triggerAt = NextAlarmCalculator.nextTrigger(hour, minute, 0b1111111, now)
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(ctx, alarmId, hour, minute, exercise, reps, name)
        try {
            am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, pi), pi)
        } catch (e: Exception) { /* ignore */ }
    }

    fun cancel(ctx: Context, alarm: AlarmEntity) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(
            ctx, alarm.id, alarm.hour, alarm.minute,
            alarm.exerciseType, alarm.requiredReps, alarm.name
        )
        am.cancel(pi)
    }
}
