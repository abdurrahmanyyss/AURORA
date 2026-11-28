package com.aurora.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.aurora.alarm.AlarmSchedulerImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TimeChangeReceiver : BroadcastReceiver() {

    companion object {
        const val TAG = "TimeChangeReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED -> {
                Log.d(TAG, "Time/Timezone/Date changed: ${intent.action}")

                CoroutineScope(Dispatchers.IO).launch {
                    val application = context.applicationContext as? AuroraApplication
                    val scheduler = application?.alarmScheduler
                    scheduler?.rescheduleAllAlarms()
                }
            }
        }
    }
}