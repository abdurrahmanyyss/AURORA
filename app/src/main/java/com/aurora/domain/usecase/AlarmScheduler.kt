package com.aurora.domain.usecase

import com.aurora.data.local.AlarmEntity
import com.aurora.data.repository.AlarmRepository

interface AlarmScheduler {
    suspend fun scheduleAlarm(alarm: AlarmEntity)
    suspend fun cancelAlarm(alarmId: Long)
    suspend fun rescheduleAllAlarms()
}