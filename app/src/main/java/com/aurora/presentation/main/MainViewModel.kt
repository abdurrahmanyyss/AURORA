package com.aurora.presentation.main

import android.app.AlarmManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aurora.data.repository.AlarmRepository
import com.aurora.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sharingStarted
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val alarmRepository: AlarmRepository,
    private val settingsRepository: SettingsRepository,
    private val context: Context
) : ViewModel() {

    private val _alarms = MutableStateFlow<List<com.aurora.data.local.AlarmEntity>>(emptyList())
    val alarms = _alarms
        .distinctUntilChanged()
        .stateIn(viewModelScope, sharingStarted.WhileSubscribed(), emptyList())

    private val _nextAlarm = MutableStateFlow<com.aurora.data.local.AlarmEntity?>(null)
    val nextAlarm = _nextAlarm
        .distinctUntilChanged()
        .stateIn(viewModelScope, sharingStarted.WhileSubscribed(), null)

    private val _timeUntilNextAlarm = MutableStateFlow<String>("")
    val timeUntilNextAlarm = _timeUntilNextAlarm
        .distinctUntilChanged()
        .stateIn(viewModelScope, sharingStarted.WhileSubscribed(), "")

    private val _permissions = MutableStateFlow(PermissionState(false, false, false))
    val permissions = _permissions
        .distinctUntilChanged()
        .stateIn(viewModelScope, sharingStarted.WhileSubscribed(), PermissionState(false, false, false))

    private val _showPermissionDialog = MutableStateFlow(false)
    val showPermissionDialog = _showPermissionDialog
        .distinctUntilChanged()
        .stateIn(viewModelScope, sharingStarted.WhileSubscribed(), false)

    init {
        loadAlarms()
        checkPermissions()
        startCountdownTimer()
    }

    private fun loadAlarms() {
        viewModelScope.launch {
            alarmRepository.getAllAlarms().collect { alarmList ->
                _alarms.value = alarmList
                updateNextAlarm(alarmList)
            }
        }
    }

    private fun updateNextAlarm(alarmList: List<com.aurora.data.local.AlarmEntity>) {
        val enabledAlarms = alarmList.filter { it.enabled && it.nextScheduledTimeMillis > 0 }
            .sortedBy { it.nextScheduledTimeMillis }
        _nextAlarm.value = enabledAlarms.firstOrNull()
    }

    private fun startCountdownTimer() {
        viewModelScope.launch {
            while (true) {
                updateCountdown()
                kotlinx.coroutines.delay(1000)
            }
        }
    }

    private fun updateCountdown() {
        _nextAlarm.value?.let { alarm ->
            val now = System.currentTimeMillis()
            val diff = alarm.nextScheduledTimeMillis - now
            if (diff > 0) {
                _timeUntilNextAlarm.value = formatDuration(diff)
            } else {
                _timeUntilNextAlarm.value = "Ringing..."
            }
        } ?: run {
            _timeUntilNextAlarm.value = ""
        }
    }

    fun toggleAlarm(alarmId: Long, enabled: Boolean) {
        viewModelScope.launch {
            alarmRepository.updateAlarmStatus(alarmId, enabled)
        }
    }

    fun checkPermissions() {
        val exactAlarm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.canScheduleExactAlarms()
        } else true

        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true

        val fullScreen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.canScheduleExactAlarms() // Simplified check
        } else true

        _permissions.value = PermissionState(exactAlarm, notification, fullScreen)

        if (!exactAlarm || !notification || !fullScreen) {
            _showPermissionDialog.value = true
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        val current = _permissions.value
        _permissions.value = current.copy(notification = granted)
        if (granted) {
            checkPermissions()
        }
    }

    fun dismissPermissionDialog() {
        _showPermissionDialog.value = false
    }

    private fun formatDuration(millis: Long): String {
        val hours = millis / (1000 * 60 * 60)
        val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
        val seconds = (millis % (1000 * 60)) / 1000

        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m ${seconds}s"
            else -> "${seconds}s"
        }
    }
}

data class PermissionState(
    val exactAlarm: Boolean,
    val notification: Boolean,
    val fullScreen: Boolean
)