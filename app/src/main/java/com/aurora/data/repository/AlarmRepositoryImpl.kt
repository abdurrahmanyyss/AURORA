package com.aurora.data.repository

import com.aurora.data.local.AlarmDao
import com.aurora.data.local.AlarmEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class AlarmRepositoryImpl(
    private val alarmDao: AlarmDao
) : AlarmRepository {

    private val gson = Gson()

    override suspend fun getAllAlarms(): List<AlarmEntity> {
        return alarmDao.getAllAlarms().first()
    }

    override suspend fun getEnabledAlarms(): List<AlarmEntity> {
        return alarmDao.getEnabledAlarms().first()
    }

    override suspend fun getAlarmById(id: Long): AlarmEntity? {
        return alarmDao.getAlarmById(id)
    }

    override suspend fun insertAlarm(alarm: AlarmEntity): Long {
        return alarmDao.insertAlarm(alarm)
    }

    override suspend fun updateAlarm(alarm: AlarmEntity) {
        alarmDao.updateAlarm(alarm)
    }

    override suspend fun deleteAlarm(id: Long) {
        alarmDao.deleteAlarmById(id)
    }

    override suspend fun updateAlarmStatus(id: Long, enabled: Boolean) {
        alarmDao.updateAlarmStatus(id, enabled)
    }

    override suspend fun updateNextScheduledTime(id: Long, nextTime: Long) {
        alarmDao.updateNextScheduledTime(id, nextTime, System.currentTimeMillis())
    }

    override suspend fun exportAlarms(): String = withContext(Dispatchers.IO) {
        val alarms = alarmDao.getAllAlarms().first()
        gson.toJson(alarms)
    }

    override suspend fun importAlarms(json: String): Int = withContext(Dispatchers.IO) {
        val type = TypeToken.getParameterized(List::class.java, AlarmEntity::class.java).type
        val alarms = gson.fromJson<List<AlarmEntity>>(json, type) ?: emptyList()
        var count = 0
        for (alarm in alarms) {
            // Insert as new alarm (id will be auto-generated)
            val newAlarm = alarm.copy(id = 0L, createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
            alarmDao.insertAlarm(newAlarm)
            count++
        }
        count
    }
}