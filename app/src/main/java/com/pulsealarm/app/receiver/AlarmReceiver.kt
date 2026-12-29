package com.pulsealarm.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.pulsealarm.app.domain.alarm.AlarmScheduler
import com.pulsealarm.app.service.AlarmRingService

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra("alarmId", 0L)
        val hour = intent.getIntExtra("hour", 0)
        val minute = intent.getIntExtra("minute", 0)
        val exercise = intent.getStringExtra("exercise") ?: "PUSHUP"
        val reps = intent.getIntExtra("reps", 20)
        val name = intent.getStringExtra("name") ?: "Alarm"

        // reschedule next
        if (alarmId > 0) AlarmScheduler.rescheduleAfterFire(context, alarmId, hour, minute, exercise, reps, name)

        val svc = Intent(context, AlarmRingService::class.java).apply {
            action = AlarmRingService.ACTION_START
            putExtra("alarmId", alarmId)
            putExtra("exercise", exercise)
            putExtra("reps", reps)
            putExtra("name", name)
        }
        ContextCompat.startForegroundService(context, svc)
    }
}
