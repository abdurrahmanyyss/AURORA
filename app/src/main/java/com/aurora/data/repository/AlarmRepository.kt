package com.aurora.data.repository

import com.aurora.data.local.AlarmEntity

interface AlarmRepository {
    suspend fun getAllAlarms(): List<AlarmEntity>
    suspend fun getEnabledAlarms(): List<AlarmEntity>
    suspend fun getAlarmById(id: Long): AlarmEntity?
    suspend fun insertAlarm(alarm: AlarmEntity): Long
    suspend fun updateAlarm(alarm: AlarmEntity)
    suspend fun deleteAlarm(id: Long)
    suspend fun updateAlarmStatus(id: Long, enabled: Boolean)
    suspend fun updateNextScheduledTime(id: Long, nextTime: Long)

    // Backup/Restore
    suspend fun exportAlarms(): String
    suspend fun importAlarms(json: String): Int
}