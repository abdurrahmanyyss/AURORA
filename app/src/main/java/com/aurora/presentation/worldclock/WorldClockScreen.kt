package com.aurora.presentation.worldclock

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WorldClockScreen() {
    val cities = listOf(
        "New York" to "America/New_York",
        "London" to "Europe/London",
        "Dubai" to "Asia/Dubai",
        "Tokyo" to "Asia/Tokyo",
        "Sydney" to "Australia/Sydney"
    )

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(cities) { (city, zoneId) ->
            val timeString = remember(zoneId) {
                val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                sdf.timeZone = TimeZone.getTimeZone(zoneId)
                sdf.format(Date())
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(city, style = MaterialTheme.typography.titleMedium)
                    Text(timeString, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}