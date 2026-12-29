package com.pulsealarm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val name: String,
    val exerciseType: String,      // "PUSHUP" or "SQUAT"
    val requiredReps: Int,
    val repeatDaysMask: Int,       // bitmask Mon..Sun (bit 0 = Mon)
    val soundUri: String? = null,
    val enabled: Boolean = true,
    val snoozeEnabled: Boolean = true
)
