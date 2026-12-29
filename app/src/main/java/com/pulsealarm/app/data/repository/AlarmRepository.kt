package com.pulsealarm.app.data.repository

import com.pulsealarm.app.data.local.dao.AlarmDao
import com.pulsealarm.app.data.local.entity.AlarmEntity
import kotlinx.coroutines.flow.Flow

class AlarmRepository(private val dao: AlarmDao) {
    val all: Flow<List<AlarmEntity>> = dao.getAll()
    suspend fun get(id: Long) = dao.getById(id)
    suspend fun save(alarm: AlarmEntity) = dao.upsert(alarm)
    suspend fun delete(alarm: AlarmEntity) = dao.delete(alarm)
    suspend fun setEnabled(id: Long, enabled: Boolean) = dao.setEnabled(id, enabled)
}
