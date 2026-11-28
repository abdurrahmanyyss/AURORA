package com.aurora.presentation.challenge

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StepsChallengeScreen(
    targetSteps: Int = 50,
    onSuccess: () -> Unit
) {
    var steps by remember { mutableStateOf(0) }
    var isActive by remember { mutableStateOf(false) }
    val context = LocalContext.current

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        if (stepCounter != null) {
            var initialSteps = 0
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    if (event != null && isActive) {
                        if (initialSteps == 0) {
                            initialSteps = event.values[0].toInt()
                        }
                        steps = (event.values[0].toInt() - initialSteps).coerceAtLeast(0)
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }

            sensorManager.registerListener(listener, stepCounter, SensorManager.SENSOR_DELAY_NORMAL)

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        } else {
            // Fallback: simulate steps for testing
            isActive = true
            val job = kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                while (isActive && steps < targetSteps) {
                    kotlinx.coroutines.delay(500)
                    steps++
                }
            }
            onDispose {
                isActive = false
                job.cancel()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Walk to dismiss",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(16.dp))

        Text(
            text = "$steps / $targetSteps steps",
            fontSize = 72.sp,
            fontWeight = FontWeight.Bold,
            color = if (steps >= targetSteps) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )

        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(24.dp))

        CircularProgressIndicator(
            progress = (steps.toFloat() / targetSteps).coerceIn(0f, 1f),
            modifier = Modifier.size(120.dp),
            strokeWidth = 12.dp,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(16.dp))

        if (steps >= targetSteps) {
            Text(
                text = "Challenge complete!",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = { onSuccess() },
                modifier = Modifier.padding(top = 16.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Dismiss Alarm", fontSize = 18.sp)
            }
        } else {
            Text(
                text = "Keep walking...",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}