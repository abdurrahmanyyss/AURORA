package com.aurora.presentation.alarm

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aurora.R
import com.aurora.data.local.AlarmEntity
import com.aurora.data.local.ChallengeConfig
import com.aurora.data.local.ChallengeType
import com.aurora.data.repository.AlarmRepository
import com.aurora.domain.usecase.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class AddEditAlarmViewModel @Inject constructor(
    private val alarmRepository: AlarmRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _alarmState = MutableStateFlow<AlarmEntity?>(null)
    val alarmState = _alarmState.asStateFlow()

    private val _hour = MutableStateFlow(7)
    val hour = _hour.asStateFlow()

    private val _minute = MutableStateFlow(0)
    val minute = _minute.asStateFlow()

    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()

    private val _daysOfWeek = MutableStateFlow<Set<Int>>(emptySet())
    val daysOfWeek = _daysOfWeek.asStateFlow()

    private val _isOneTime = MutableStateFlow(false)
    val isOneTime = _isOneTime.asStateFlow()

    private val _vibrate = MutableStateFlow(true)
    val vibrate = _vibrate.asStateFlow()

    private val _volume = MutableStateFlow(0.8f)
    val volume = _volume.asStateFlow()

    private val _snoozeMinutes = MutableStateFlow(10)
    val snoozeMinutes = _snoozeMinutes.asStateFlow()

    private val _challengeType = MutableStateFlow("NONE")
    val challengeType = _challengeType.asStateFlow()

    fun loadAlarm(alarmId: Long) {
        if (alarmId <= 0) {
            // Default new alarm time to next rounded hour
            val cal = Calendar.getInstance()
            _hour.value = (cal.get(Calendar.HOUR_OF_DAY) + 1) % 24
            _minute.value = 0
            return
        }
        viewModelScope.launch {
            alarmRepository.getAlarmById(alarmId)?.let { alarm ->
                _alarmState.value = alarm
                _hour.value = alarm.hour
                _minute.value = alarm.minute
                _title.value = alarm.title
                _daysOfWeek.value = alarm.daysOfWeek.toSet()
                _isOneTime.value = alarm.isOneTime
                _vibrate.value = alarm.vibrate
                _volume.value = alarm.volume
                _snoozeMinutes.value = alarm.snoozeMinutes
                _challengeType.value = alarm.challengeConfig.type
            }
        }
    }

    fun setTime(h: Int, m: Int) {
        _hour.value = h
        _minute.value = m
    }

    fun setTitle(t: String) {
        _title.value = t
    }

    fun toggleDay(day: Int) {
        val current = _daysOfWeek.value.toMutableSet()
        if (current.contains(day)) current.remove(day) else current.add(day)
        _daysOfWeek.value = current
    }

    fun setOneTime(oneTime: Boolean) {
        _isOneTime.value = oneTime
    }

    fun setVibrate(v: Boolean) {
        _vibrate.value = v
    }

    fun setVolume(vol: Float) {
        _volume.value = vol
    }

    fun setSnoozeMinutes(min: Int) {
        _snoozeMinutes.value = min
    }

    fun setChallengeType(type: String) {
        _challengeType.value = type
    }

    fun saveAlarm(onSaved: () -> Unit) {
        viewModelScope.launch {
            val existing = _alarmState.value
            val challengeTypeEnum = ChallengeType.valueOf(_challengeType.value)
            val alarm = AlarmEntity(
                id = existing?.id ?: 0L,
                title = _title.value,
                hour = _hour.value,
                minute = _minute.value,
                daysOfWeek = _daysOfWeek.value.toList(),
                isOneTime = _isOneTime.value,
                enabled = true,
                vibrate = _vibrate.value,
                volume = _volume.value,
                snoozeMinutes = _snoozeMinutes.value,
                challengeConfig = ChallengeConfig(type = challengeTypeEnum),
                createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            val id = if (alarm.id == 0L) {
                alarmRepository.insertAlarm(alarm)
            } else {
                alarmRepository.updateAlarm(alarm)
                alarm.id
            }

            val savedAlarm = alarm.copy(id = id)
            alarmScheduler.scheduleAlarm(savedAlarm)
            onSaved()
        }
    }

    fun deleteAlarm(onDeleted: () -> Unit) {
        val id = _alarmState.value?.id ?: return
        viewModelScope.launch {
            alarmScheduler.cancelAlarm(id)
            alarmRepository.deleteAlarm(id)
            onDeleted()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAlarmScreen(
    alarmId: Long,
    onBack: () -> Unit,
    viewModel: AddEditAlarmViewModel = hiltViewModel()
) {
    LaunchedEffect(alarmId) {
        viewModel.loadAlarm(alarmId)
    }

    val hour by viewModel.hour.collectAsState()
    val minute by viewModel.minute.collectAsState()
    val title by viewModel.title.collectAsState()
    val daysOfWeek by viewModel.daysOfWeek.collectAsState()
    val isOneTime by viewModel.isOneTime.collectAsState()
    val vibrate by viewModel.vibrate.collectAsState()
    val volume by viewModel.volume.collectAsState()
    val snoozeMinutes by viewModel.snoozeMinutes.collectAsState()
    val challengeType by viewModel.challengeType.collectAsState()
    val alarmState by viewModel.alarmState.collectAsState()

    var showTimePicker by remember { mutableStateOf(false) }

    val daysMap = listOf(
        Calendar.SUNDAY to "S",
        Calendar.MONDAY to "M",
        Calendar.TUESDAY to "T",
        Calendar.WEDNESDAY to "W",
        Calendar.THURSDAY to "T",
        Calendar.FRIDAY to "F",
        Calendar.SATURDAY to "S"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (alarmId > 0) stringResource(R.string.edit_alarm) else stringResource(R.string.add_alarm))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (alarmId > 0) {
                        IconButton(onClick = { viewModel.deleteAlarm(onBack) }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_alarm))
                        }
                    }
                    IconButton(onClick = { viewModel.saveAlarm(onBack) }) {
                        Icon(Icons.Default.Check, contentDescription = "Save")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Time Display / Picker Launcher
            Card(
                onClick = { showTimePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = String.format("%02d:%02d", hour, minute),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tap to change time",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Title Field
            OutlinedTextField(
                value = title,
                onValueChange = { viewModel.setTitle(it) },
                label = { Text("Label") },
                placeholder = { Text(stringResource(R.string.alarm_title_default)) },
                modifier = Modifier.fillMaxWidth()
            )

            // Repeat Days Picker
            Text(
                text = stringResource(R.string.repeat),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                daysMap.forEach { (dayInt, dayLabel) ->
                    val selected = daysOfWeek.contains(dayInt)
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.toggleDay(dayInt) },
                        label = { Text(dayLabel) }
                    )
                }
            }

            // Challenge Selection
            Text(
                text = stringResource(R.string.challenge),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            val challenges = listOf(
                "NONE" to "None",
                "MATH" to stringResource(R.string.challenge_math),
                "MEMORY" to stringResource(R.string.challenge_memory),
                "TYPING" to stringResource(R.string.challenge_typing),
                "SHAKE" to stringResource(R.string.challenge_shake),
                "STEPS" to stringResource(R.string.challenge_steps),
                "QR_CODE" to stringResource(R.string.challenge_qr),
                "BARCODE" to stringResource(R.string.challenge_barcode)
            )

            Column {
                challenges.forEach { (typeKey, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setChallengeType(typeKey) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (challengeType == typeKey),
                            onClick = { viewModel.setChallengeType(typeKey) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(label, fontSize = 16.sp)
                    }
                }
            }

            // Vibrate Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.vibrate), fontSize = 16.sp)
                Switch(checked = vibrate, onCheckedChange = { viewModel.setVibrate(it) })
            }

            // Volume Slider
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${stringResource(R.string.volume)}: ${(volume * 100).toInt()}%",
                    fontSize = 16.sp
                )
                Slider(
                    value = volume,
                    onValueChange = { viewModel.setVolume(it) },
                    valueRange = 0f..1f
                )
            }
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setTime(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            },
            text = {
                TimePicker(state = timePickerState)
            }
        )
    }
}