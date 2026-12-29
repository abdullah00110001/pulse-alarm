package com.pulsealarm.app.data.repository

import com.pulsealarm.app.data.local.dao.AlarmEventDao
import com.pulsealarm.app.data.local.entity.AlarmEventEntity
import kotlinx.coroutines.flow.Flow

class AlarmEventRepository(private val dao: AlarmEventDao) {
    val all: Flow<List<AlarmEventEntity>> = dao.getAll()
    suspend fun insert(e: AlarmEventEntity): Long = dao.insert(e)
    suspend fun update(e: AlarmEventEntity) = dao.update(e)
}
