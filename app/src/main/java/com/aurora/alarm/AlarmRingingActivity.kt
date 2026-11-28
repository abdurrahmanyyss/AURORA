package com.aurora.alarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.setContent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.data.local.AlarmEntity
import com.aurora.data.local.ChallengeType
import com.aurora.data.repository.AlarmRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmRingingActivity : AppCompatActivity() {

    companion object {
        const val TAG = "AlarmRingingActivity"
        const val EXTRA_SNOOZE_COUNT = "extra_snooze_count"
    }

    private var alarmRepository: AlarmRepository? = null
    private var alarmId: Long = -1
    private var alarm: AlarmEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set full screen flags for lock screen display
        window.addFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN or
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setTurnScreenOn(true)
            setShowWhenLocked(true)
        }

        alarmRepository = (application as AuroraApplication).alarmRepository
        alarmId = intent.getLongExtra(AlarmSchedulerImpl.EXTRA_ALARM_ID, -1)

        if (alarmId == -1) {
            finish()
            return
        }

        loadAlarm()
        setContent { AlarmRingingScreen() }
    }

    private fun loadAlarm() {
        lifecycleScope.launch(Dispatchers.IO) {
            alarm = alarmRepository?.getAlarmById(alarmId)
        }
    }

    private var challengeStarted = false

    @Composable
    fun AlarmRingingScreen() {
        var showChallenge by remember { mutableStateOf(alarm?.challengeConfig?.type != ChallengeType.NONE) }

        if (showChallenge) {
            when (alarm?.challengeConfig?.type) {
                ChallengeType.MATH -> com.aurora.presentation.challenge.MathChallengeScreen(onSuccess = { dismissAlarm() })
                ChallengeType.MEMORY -> com.aurora.presentation.challenge.MemoryChallengeScreen(onSuccess = { dismissAlarm() })
                ChallengeType.TYPING -> com.aurora.presentation.challenge.TypingChallengeScreen(onSuccess = { dismissAlarm() })
                ChallengeType.SHAKE -> com.aurora.presentation.challenge.ShakeChallengeScreen(onSuccess = { dismissAlarm() })
                ChallengeType.STEPS -> com.aurora.presentation.challenge.StepsChallengeScreen(onSuccess = { dismissAlarm() })
                ChallengeType.QR_CODE -> com.aurora.presentation.challenge.QRChallengeScreen(onSuccess = { dismissAlarm() }, challengeData = alarm?.challengeConfig?.data ?: "AURORA-ALARM-${System.currentTimeMillis()}")
                ChallengeType.BARCODE -> com.aurora.presentation.challenge.BarcodeChallengeScreen(onSuccess = { dismissAlarm() }, challengeData = alarm?.challengeConfig?.data ?: "AURORA-ALARM-${System.currentTimeMillis()}")
                else -> AlarmControls()
            }
        } else {
            AlarmControls()
        }
    }

    @Composable
    fun AlarmControls() {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = alarm?.title?.ifBlank { "Alarm" } ?: "Alarm",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(16.dp))

            Text(
                text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                    .format(java.util.Date()),
                fontSize = 96.sp,
                fontWeight = FontWeight.Thin,
                textAlign = TextAlign.Center
            )

            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(32.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { snoozeAlarm() },
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color(0xFF6750A4)
                    )
                ) {
                    Text(
                        text = "Snooze ${alarm?.snoozeDuration ?: 10} min",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(16.dp))

                Button(
                    onClick = { dismissAlarm() },
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color(0xFFB3261E)
                    )
                ) {
                    Text(
                        text = "Dismiss",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    private fun snoozeAlarm() {
        val snoozeIntent = Intent(this, AlarmRingingService::class.java).apply {
            action = AlarmRingingService.ACTION_SNOOZE
            putExtra(AlarmRingingService.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmRingingService.EXTRA_SNOOZE_COUNT, 1)
        }
        startService(snoozeIntent)
        finish()
    }

    private fun dismissAlarm() {
        val dismissIntent = Intent(this, AlarmRingingService::class.java).apply {
            action = AlarmRingingService.ACTION_DISMISS
            putExtra(AlarmRingingService.EXTRA_ALARM_ID, alarmId)
        }
        startService(dismissIntent)
        finish()
    }

    override fun onBackPressed() {
        // Prevent accidental dismissal
    }
}