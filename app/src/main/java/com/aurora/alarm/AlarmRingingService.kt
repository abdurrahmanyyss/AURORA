package com.aurora.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import androidx.core.app.NotificationCompat
import com.aurora.data.local.AlarmEntity
import com.aurora.data.repository.AlarmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class AlarmRingingService : Service() {

    companion object {
        const val TAG = "AlarmRingingService"
        const val ACTION_START_RINGING = "com.aurora.ACTION_START_RINGING"
        const val ACTION_STOP_RINGING = "com.aurora.ACTION_STOP_RINGING"
        const val ACTION_SNOOZE = "com.aurora.ACTION_SNOOZE"
        const val ACTION_DISMISS = "com.aurora.ACTION_DISMISS"
        const val CHANNEL_ID = "alarm_ringing"
        const val NOTIFICATION_ID = 1001
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_SNOOZE_COUNT = "extra_snooze_count"
    }

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var notificationManager: NotificationManager? = null
    private var audioManager: AudioManager? = null
    private var currentAlarm: AlarmEntity? = null
    private var snoozeCount = 0
    private var scope = CoroutineScope(Dispatchers.IO)
    private var job: Job? = null

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(NotificationManager::class.java)
        audioManager = getSystemService(AudioManager::class.java)
        vibrator = getSystemService(Vibrator::class.java)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START_RINGING
        val alarmId = intent?.getLongExtra(EXTRA_ALARM_ID, -1) ?: -1

        when (action) {
            ACTION_START_RINGING -> {
                if (alarmId != -1) {
                    startRinging(alarmId)
                }
            }
            ACTION_STOP_RINGING -> stopRinging()
            ACTION_SNOOZE -> snoozeAlarm(alarmId)
            ACTION_DISMISS -> dismissAlarm(alarmId)
        }

        return START_STICKY
    }

    private fun startRinging(alarmId: Long) {
        job = scope.launch {
            val repository = (applicationContext as AuroraApplication).alarmRepository
            val alarm = repository.getAlarmById(alarmId) ?: return@launch

            currentAlarm = alarm
            snoozeCount = 0

            acquireWakeLock()
            startForeground(NOTIFICATION_ID, buildNotification(alarm))
            playAlarmSound(alarm)
            startVibration(alarm)
            launchRingingActivity(alarmId)
        }
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(PowerManager::class.java)
        wakeLock = powerManager.newWakeLock(
            PowerManager.FULL_WAKE_LOCK or
            PowerManager.ACQUIRE_CAUSES_WAKEUP or
            PowerManager.ON_AFTER_RELEASE,
            "Aurora::AlarmWakeLock"
        )
        wakeLock?.acquire(10 * 60 * 1000) // Max 10 minutes
    }

    private fun releaseWakeLock() {
        wakeLock?.release()
        wakeLock = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarm Ringing",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Active alarm ringing notification"
                setSound(null, null)
                enableVibration(false)
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(alarm: AlarmEntity): Notification {
        val dismissIntent = Intent(this, AlarmRingingService::class.java).apply {
            action = ACTION_DISMISS
            putExtra(EXTRA_ALARM_ID, alarm.id)
        }
        val dismissPendingIntent = PendingIntent.getService(
            this,
            0,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(this, AlarmRingingService::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_ALARM_ID, alarm.id)
            putExtra(EXTRA_SNOOZE_COUNT, snoozeCount + 1)
        }
        val snoozePendingIntent = PendingIntent.getService(
            this,
            1,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            putExtra(AlarmSchedulerImpl.EXTRA_ALARM_ID, alarm.id)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            2,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(alarm.title.ifBlank { "Alarm" })
            .setContentText("Alarm ringing at ${formatTime(alarm.hour, alarm.minute)}")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setOngoing(true)
            .setAutoCancel(false)
            .addAction(NotificationCompat.Action.Builder(
                android.R.drawable.ic_media_pause,
                "Snooze",
                snoozePendingIntent
            ).build())
            .addAction(NotificationCompat.Action.Builder(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Dismiss",
                dismissPendingIntent
            ).build())
            .build()
    }

    private fun playAlarmSound(alarm: AlarmEntity) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer()

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setFlags(AudioAttributes.FLAG_AUDIBILITY_ENFORCED or AudioAttributes.FLAG_BYPASS_INTERRUPTION_POLICY)
                .build()

            mediaPlayer?.setAudioAttributes(audioAttributes)
            mediaPlayer?.setLooping(true)
            mediaPlayer?.setVolume(alarm.volume / 100f, alarm.volume / 100f)

            val uri = if (alarm.ringtoneUri.isNotEmpty()) {
                Uri.parse(alarm.ringtoneUri)
            } else {
                android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI
            }

            mediaPlayer?.setDataSource(this, uri)
            mediaPlayer?.prepareAsync()
            mediaPlayer?.setOnPreparedListener { it.start() }
            mediaPlayer?.setOnErrorListener { _, _, _ -> true }
        } catch (e: Exception) {
            Log.e(TAG, "Error playing alarm sound", e)
        }
    }

    private fun startVibration(alarm: AlarmEntity) {
        if (!alarm.vibrate || vibrator == null) return

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createWaveform(
                    alarm.vibrationPattern,
                    -1
                )
                vibrator?.vibrate(effect, AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build()
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(alarm.vibrationPattern, -1)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error starting vibration", e)
        }
    }

    private fun stopVibration() {
        vibrator?.cancel()
    }

    private fun launchRingingActivity(alarmId: Long) {
        val intent = Intent(this, AlarmRingingActivity::class.java).apply {
            putExtra(AlarmSchedulerImpl.EXTRA_ALARM_ID, alarmId)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK or
                Intent.FLAG_ACTIVITY_NO_HISTORY
            )
        }
        startActivity(intent)
    }

    private fun stopRinging() {
        job?.cancel()
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        stopVibration()
        releaseWakeLock()
        notificationManager?.cancel(NOTIFICATION_ID)
        stopForeground(true)
        stopSelf()
    }

    private fun snoozeAlarm(alarmId: Long) {
        val alarm = currentAlarm ?: return

        if (snoozeCount >= alarm.maxSnoozeCount) {
            dismissAlarm(alarmId)
            return
        }

        snoozeCount++
        val snoozeTimeMillis = System.currentTimeMillis() + (alarm.snoozeDuration * 60 * 1000L)

        val alarmManager = getSystemService(AlarmManager::class.java)
        val pendingIntent = createPendingIntent(alarmId, snoozeCount)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        snoozeTimeMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    snoozeTimeMillis,
                    pendingIntent
                )
            }

            stopRinging()
        } catch (e: Exception) {
            Log.e(TAG, "Error scheduling snooze", e)
        }
    }

    private fun dismissAlarm(alarmId: Long) {
        scope.launch {
            val repository = (applicationContext as AuroraApplication).alarmRepository
            val alarm = repository.getAlarmById(alarmId)
            alarm?.let {
                if (it.isOneTime) {
                    repository.updateAlarmStatus(it.id, false)
                }
            }
        }
        stopRinging()
    }

    private fun createPendingIntent(alarmId: Long, snoozeCount: Int): PendingIntent {
        val intent = Intent(this, AlarmBroadcastReceiver::class.java).apply {
            action = AlarmSchedulerImpl.ACTION_ALARM_TRIGGER
            putExtra(AlarmSchedulerImpl.EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_SNOOZE_COUNT, snoozeCount)
        }

        return PendingIntent.getBroadcast(
            this,
            AlarmSchedulerImpl.REQUEST_CODE_BASE + alarmId.hashCode() + snoozeCount,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun formatTime(hour: Int, minute: Int): String {
        return java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
            .format(java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, hour)
                set(java.util.Calendar.MINUTE, minute)
            }.time)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopRinging()
        scope.cancel()
        super.onDestroy()
    }
}