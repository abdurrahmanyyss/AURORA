package com.aurora.receivers

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.aurora.alarm.AlarmSchedulerImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ExactAlarmPermissionReceiver : BroadcastReceiver() {

    companion object {
        const val TAG = "ExactAlarmPermissionReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED) {
            return
        }

        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val canSchedule = alarmManager?.canScheduleExactAlarms() ?: false

        Log.d(TAG, "Exact alarm permission changed: canSchedule = $canSchedule")

        if (canSchedule) {
            CoroutineScope(Dispatchers.IO).launch {
                val application = context.applicationContext as? AuroraApplication
                val scheduler = application?.alarmScheduler
                scheduler?.rescheduleAllAlarms()
            }
        }
    }
}