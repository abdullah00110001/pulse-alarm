package com.pulsealarm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarm_events")
data class AlarmEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val alarmId: Long,
    val scheduledAt: Long,
    val ringAt: Long,
    val startAt: Long? = null,
    val finishAt: Long? = null,
    val repsDone: Int = 0,
    val repsRequired: Int = 0,
    val exerciseType: String = "PUSHUP",
    val result: String = "PENDING",  // PENDING | COMPLETED | SKIPPED | EMERGENCY
    val formScore: Int? = null
)
