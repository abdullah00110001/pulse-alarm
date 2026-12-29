package com.pulsealarm.app

import android.app.Application
import com.pulsealarm.app.data.local.AppDatabase
import com.pulsealarm.app.data.repository.AlarmEventRepository
import com.pulsealarm.app.data.repository.AlarmRepository

class PulseAlarmApp : Application() {
    val database by lazy { AppDatabase.get(this) }
    val alarmRepository by lazy { AlarmRepository(database.alarmDao()) }
    val alarmEventRepository by lazy { AlarmEventRepository(database.alarmEventDao()) }
}
