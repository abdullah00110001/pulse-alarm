package com.pulsealarm.app.data.local.dao

import androidx.room.*
import com.pulsealarm.app.data.local.entity.AlarmEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmEventDao {
    @Query("SELECT * FROM alarm_events ORDER BY ringAt DESC")
    fun getAll(): Flow<List<AlarmEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: AlarmEventEntity): Long

    @Update
    suspend fun update(event: AlarmEventEntity)

    @Query("SELECT * FROM alarm_events WHERE alarmId = :alarmId AND scheduledAt >= :from AND scheduledAt <= :to LIMIT 1")
    suspend fun findForAlarm(alarmId: Long, from: Long, to: Long): AlarmEventEntity?
}
