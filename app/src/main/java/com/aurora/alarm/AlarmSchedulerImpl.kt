package com.aurora.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.aurora.data.local.AlarmEntity
import com.aurora.data.repository.AlarmRepository
import com.aurora.domain.usecase.AlarmScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AlarmSchedulerImpl(
    private val context: Context,
    private val alarmManager: AlarmManager,
    private val alarmRepository: AlarmRepository
) : AlarmScheduler {

    private val TAG = "AlarmScheduler"

    companion object {
        const val ACTION_ALARM_TRIGGER = "com.aurora.ACTION_ALARM_TRIGGER"
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val REQUEST_CODE_BASE = 10000
    }

    override suspend fun scheduleAlarm(alarm: AlarmEntity) = withContext(Dispatchers.IO) {
        if (!alarm.enabled) {
            cancelAlarm(alarm.id)
            return@withContext
        }

        val triggerTime = calculateNextTriggerTime(alarm)
        if (triggerTime <= System.currentTimeMillis()) {
            Log.w(TAG, "Alarm ${alarm.id} trigger time is in the past, skipping")
            return@withContext
        }

        val pendingIntent = createPendingIntent(alarm.id)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.e(TAG, "Cannot schedule exact alarms - permission denied for alarm ${alarm.id}")
                return@withContext
            }
        }

        try {
            val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, createShowIntent(alarm.id))

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }

            alarmRepository.updateNextScheduledTime(alarm.id, triggerTime)
            Log.d(TAG, "Scheduled alarm ${alarm.id} for ${java.util.Date(triggerTime)}")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException scheduling alarm ${alarm.id}", e)
        } catch (e: Exception) {
            Log.e(TAG, "Error scheduling alarm ${alarm.id}", e)
        }
    }

    override suspend fun cancelAlarm(alarmId: Long) = withContext(Dispatchers.IO) {
        val pendingIntent = createPendingIntent(alarmId)
        alarmManager.cancel(pendingIntent)
        alarmRepository.updateNextScheduledTime(alarmId, 0)
        Log.d(TAG, "Cancelled alarm $alarmId")
    }

    override suspend fun rescheduleAllAlarms() = withContext(Dispatchers.IO) {
        val alarms = alarmRepository.getEnabledAlarms()
        for (alarm in alarms) {
            scheduleAlarm(alarm)
        }
        Log.d(TAG, "Rescheduled ${alarms.size} alarms")
    }

    private fun calculateNextTriggerTime(alarm: AlarmEntity): Long {
        val calendar = java.util.Calendar.getInstance()
        val now = System.currentTimeMillis()
        calendar.timeInMillis = now

        calendar.set(java.util.Calendar.HOUR_OF_DAY, alarm.hour)
        calendar.set(java.util.Calendar.MINUTE, alarm.minute)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)

        var triggerTime = calendar.timeInMillis

        if (alarm.daysOfWeek.isEmpty()) {
            if (triggerTime <= now) {
                if (alarm.isOneTime) {
                    return 0
                }
                triggerTime += 24 * 60 * 60 * 1000
            }
        } else {
            val currentDay = calendar.get(java.util.Calendar.DAY_OF_WEEK)
            val targetDays = alarm.daysOfWeek.sorted()

            var daysToAdd = -1
            for (day in targetDays) {
                if (day > currentDay || (day == currentDay && triggerTime > now)) {
                    daysToAdd = day - currentDay
                    break
                }
            }

            if (daysToAdd == -1) {
                daysToAdd = (targetDays[0] + 7) - currentDay
            }

            if (daysToAdd > 0) {
                calendar.add(java.util.Calendar.DAY_OF_WEEK, daysToAdd)
                triggerTime = calendar.timeInMillis
            } else if (triggerTime <= now) {
                calendar.add(java.util.Calendar.DAY_OF_WEEK, 7)
                triggerTime = calendar.timeInMillis
            }
        }

        return triggerTime
    }

    private fun createPendingIntent(alarmId: Long): PendingIntent {
        val intent = Intent(context, AlarmBroadcastReceiver::class.java).apply {
            action = ACTION_ALARM_TRIGGER
            putExtra(EXTRA_ALARM_ID, alarmId)
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BASE + alarmId.hashCode(),
            intent,
            flags
        )
    }

    private fun createShowIntent(alarmId: Long): PendingIntent {
        val intent = Intent(context, AlarmRingingActivity::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarmId)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        return PendingIntent.getActivity(
            context,
            REQUEST_CODE_BASE + 1000 + alarmId.hashCode(),
            intent,
            flags
        )
    }
}