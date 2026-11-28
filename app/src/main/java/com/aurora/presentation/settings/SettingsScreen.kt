package com.aurora.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewModelScope
import com.aurora.R
import com.aurora.data.repository.AlarmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val alarmRepository: AlarmRepository
) : androidx.lifecycle.ViewModel() {

    private val _exportResult = MutableStateFlow<String?>(null)
    val exportResult = _exportResult.asStateFlow()

    private val _importResult = MutableStateFlow<String?>(null)
    val importResult = _importResult.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun exportAlarms() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val json = alarmRepository.exportAlarms()
                _exportResult.value = json
            } catch (e: Exception) {
                _exportResult.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun importAlarms(json: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val count = alarmRepository.importAlarms(json)
                _importResult.value = "Successfully imported $count alarms"
            } catch (e: Exception) {
                _importResult.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearResults() {
        _exportResult.value = null
        _importResult.value = null
    }
}

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    var is24HourFormat by remember { mutableStateOf(true) }
    var selectedTheme by remember { mutableStateOf("System") }
    var exportJson by remember { mutableStateOf("") }
    var importJson by remember { mutableStateOf("") }
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

    val exportResult by viewModel.exportResult.collectAsState()
    val importResult by viewModel.importResult.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.headlineMedium
        )

        Divider()

        // Time Format Setting
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = stringResource(R.string.time_format), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (is24HourFormat) stringResource(R.string.format_24h) else stringResource(R.string.format_12h),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = is24HourFormat,
                onCheckedChange = { is24HourFormat = it }
            )
        }

        Divider()

        // Theme Setting
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(text = stringResource(R.string.theme), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("System", "Light", "Dark").forEach { theme ->
                    FilterChip(
                        selected = selectedTheme == theme,
                        onClick = { selectedTheme = theme },
                        label = { Text(theme) }
                    )
                }
            }
        }

        Divider()

        // Backup & Restore
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(text = stringResource(R.string.backup_restore), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.exportAlarms() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(text = stringResource(R.string.export_alarms))
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showImportDialog = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                Text(text = stringResource(R.string.import_alarms))
            }
        }
    }

    // Export Result Dialog
    if (exportResult != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearResults() },
            confirmButton = {
                TextButton(onClick = { viewModel.clearResults() }) {
                    Text("OK")
                }
            },
            text = {
                Column(
                    modifier = Modifier.padding(16.dp).width(280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Exported Alarms (JSON)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = exportResult,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 20,
                        overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                    )
                    Text("Copy this JSON to backup your alarms", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // Import Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    if (importJson.isNotBlank()) {
                        viewModel.importAlarms(importJson)
                        showImportDialog = false
                    }
                }) {
                    Text("Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel")
                }
            },
            text = {
                Column(
                    modifier = Modifier.padding(16.dp).width(280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Import Alarms", style = MaterialTheme.typography.titleMedium)
                    Text("Paste the exported JSON below:", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = importJson,
                        onValueChange = { importJson = it },
                        label = { Text("JSON") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 10,
                        keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                            imeAction = androidx.compose.ui.text.input.ImeAction.Done
                        )
                    )
                    importResult?.let { result ->
                        Text(result, style = MaterialTheme.typography.bodySmall, color = if (result.startsWith("Error")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                    }
                }
            }
        )
    }
}