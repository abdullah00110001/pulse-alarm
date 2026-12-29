package com.pulsealarm.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pulsealarm.app.data.local.dao.AlarmDao
import com.pulsealarm.app.data.local.dao.AlarmEventDao
import com.pulsealarm.app.data.local.entity.AlarmEntity
import com.pulsealarm.app.data.local.entity.AlarmEventEntity

@Database(entities = [AlarmEntity::class, AlarmEventEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun alarmEventDao(): AlarmEventDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "pulse_alarm.db"
            ).build().also { INSTANCE = it }
        }
    }
}
