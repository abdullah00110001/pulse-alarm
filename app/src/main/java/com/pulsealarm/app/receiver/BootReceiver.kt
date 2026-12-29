package com.pulsealarm.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pulsealarm.app.PulseAlarmApp
import com.pulsealarm.app.domain.alarm.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as PulseAlarmApp
        CoroutineScope(Dispatchers.IO).launch {
            val alarms = app.alarmRepository.all.first()
            alarms.filter { it.enabled }.forEach { AlarmScheduler.schedule(context, it) }
        }
    }
}
