package com.aurora.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AlarmBroadcastReceiver : BroadcastReceiver() {

    companion object {
        const val TAG = "AlarmBroadcastReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AlarmSchedulerImpl.ACTION_ALARM_TRIGGER) {
            return
        }

        val alarmId = intent.getLongExtra(AlarmSchedulerImpl.EXTRA_ALARM_ID, -1)
        if (alarmId == -1L) {
            Log.e(TAG, "Received alarm trigger without alarm ID")
            return
        }

        Log.d(TAG, "Alarm triggered: $alarmId")

        val ringingIntent = Intent(context, AlarmRingingService::class.java).apply {
            putExtra(AlarmSchedulerImpl.EXTRA_ALARM_ID, alarmId)
            action = AlarmRingingService.ACTION_START_RINGING
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(ringingIntent)
        } else {
            context.startService(ringingIntent)
        }
    }
}