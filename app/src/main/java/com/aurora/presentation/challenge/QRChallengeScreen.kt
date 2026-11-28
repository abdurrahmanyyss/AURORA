package com.aurora.presentation.challenge

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Point
import android.os.Bundle
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QRChallengeScreen(
    onSuccess: () -> Unit,
    challengeData: String = ""
) {
    val context = LocalContext.current
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var scannedCode by remember { mutableStateOf<String?>(null) }
    var isScanning by remember { mutableStateOf(false) }

    // Generate QR code on first composition
    LaunchedEffect(Unit) {
        qrBitmap = withContext(Dispatchers.IO) {
            generateQRCode(challengeData, 300, 300)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Scan QR Code to Dismiss Alarm",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(24.dp))

        qrBitmap?.let { bitmap ->
            androidx.compose.ui.graphics.ImageBitmap.asImageBitmap(bitmap)?.let { imageBitmap ->
                androidx.compose.foundation.Image(
                    bitmap = imageBitmap,
                    contentDescription = "QR Code for alarm challenge",
                    modifier = Modifier.size(300.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Use another device to scan this code",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // In a real implementation, this would use CameraX ML Kit barcode scanning
        // For now, we'll simulate with a button
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            OutlinedTextField(
                value = scannedCode ?: "",
                onValueChange = { scannedCode = it },
                label = { Text("Enter scanned code (for testing)") },
                modifier = Modifier.fillMaxWidth(0.8f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (scannedCode?.trim() == challengeData.trim()) {
                        onSuccess()
                    }
                },
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Text("Verify Code", fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun BarcodeChallengeScreen(
    onSuccess: () -> Unit,
    challengeData: String = ""
) {
    val context = LocalContext.current
    var barcodeBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var scannedCode by remember { mutableStateOf<String?>(null) }

    // Generate barcode on first composition
    LaunchedEffect(Unit) {
        barcodeBitmap = withContext(Dispatchers.IO) {
            generateBarcode(challengeData, 300, 150)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Scan Barcode to Dismiss Alarm",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(24.dp))

        barcodeBitmap?.let { bitmap ->
            androidx.compose.ui.graphics.ImageBitmap.asImageBitmap(bitmap)?.let { imageBitmap ->
                androidx.compose.foundation.Image(
                    bitmap = imageBitmap,
                    contentDescription = "Barcode for alarm challenge",
                    modifier = Modifier
                        .width(300.dp)
                        .height(150.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Use another device to scan this barcode",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            OutlinedTextField(
                value = scannedCode ?: "",
                onValueChange = { scannedCode = it },
                label = { Text("Enter scanned code (for testing)") },
                modifier = Modifier.fillMaxWidth(0.8f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (scannedCode?.trim() == challengeData.trim()) {
                        onSuccess()
                    }
                },
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Text("Verify Code", fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun StepsChallengeScreen(
    onSuccess: () -> Unit,
    requiredSteps: Int = 50
) {
    var currentSteps by remember { mutableStateOf(0) }
    var isCounting by remember { mutableStateOf(false) }

    // In a real implementation, this would use SensorManager with TYPE_STEP_COUNTER or TYPE_STEP_DETECTOR
    // For now, we'll simulate with buttons

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Walk $requiredSteps Steps to Dismiss Alarm",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Progress indicator
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$currentSteps / $requiredSteps",
                fontSize = 48.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            androidx.compose.material3.LinearProgressIndicator(
                progress = (currentSteps.toFloat() / requiredSteps).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth(0.8f).height(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${((currentSteps.toFloat() / requiredSteps) * 100).toInt()}% complete",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    currentSteps = (currentSteps + 1).coerceAtMost(requiredSteps)
                    if (currentSteps >= requiredSteps) onSuccess()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Simulate Step", fontSize = 16.sp)
            }

            Button(
                onClick = {
                    currentSteps = requiredSteps
                    onSuccess()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Text("Complete Now (Test)", fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "In production, this uses the device step counter sensor automatically",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// Helper functions for QR/Barcode generation
private fun generateQRCode(content: String, width: Int, height: Int): Bitmap {
    return try {
        val writer = MultiFormatWriter()
        val bitMatrix: BitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, width, height)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        bitmap
    } catch (e: Exception) {
        Log.e("QRChallenge", "Error generating QR code", e)
        Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565).apply { eraseColor(Color.WHITE) }
    }
}

private fun generateBarcode(content: String, width: Int, height: Int): Bitmap {
    return try {
        val writer = MultiFormatWriter()
        val bitMatrix: BitMatrix = writer.encode(content, BarcodeFormat.CODE_128, width, height)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        bitmap
    } catch (e: Exception) {
        Log.e("BarcodeChallenge", "Error generating barcode", e)
        Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565).apply { eraseColor(Color.WHITE) }
    }
}