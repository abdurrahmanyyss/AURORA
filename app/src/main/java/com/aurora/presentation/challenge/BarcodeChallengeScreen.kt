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
fun BarcodeChallengeScreen(
    onSuccess: () -> Unit,
    challengeData: String = ""
) {
    val context = LocalContext.current
    var barcodeBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var scannedCode by remember { mutableStateOf<String?>(null) }

    // Generate barcode on first composition
    DisposableEffect(Unit) {
        lifecycleScope.launch(Dispatchers.IO) {
            val data = if (challengeData.isNotEmpty()) challengeData else "AURORA-ALARM-${System.currentTimeMillis()}"
            val bitmap = withContext(Dispatchers.Default) {
                generateBarcode(data, 400, 200)
            }
            barcodeBitmap = bitmap
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Scan the barcode",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(16.dp))

        Text(
            text = "Use a barcode scanner app or camera",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(24.dp))

        barcodeBitmap?.let { bitmap ->
            androidx.compose.ui.graphics.ImageBitmap.asImageBitmap(bitmap).let { imageBitmap ->
                androidx.compose.foundation.Image(
                    bitmap = imageBitmap,
                    contentDescription = "Barcode to scan",
                    modifier = Modifier.size(300.dp, 150.dp)
                )
            }
        } ?: CircularProgressIndicator(modifier = Modifier.size(48.dp))

        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(24.dp))

        Text(
            text = challengeData.ifBlank { "AURORA-ALARM-${System.currentTimeMillis()}" },
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(24.dp))

        // Simulated scan button for testing
        if (!isScanning) {
            Button(
                onClick = {
                    isScanning = true
                    lifecycleScope.launch {
                        kotlinx.coroutines.delay(2000)
                        scannedCode = challengeData.ifBlank { "AURORA-ALARM-${System.currentTimeMillis()}" }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Simulate Scan (for testing)", fontSize = 18.sp)
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(modifier = Modifier.size(48.dp))
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(16.dp))
                Text("Scanning...", fontSize = 16.sp)
                scannedCode?.let { code ->
                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.padding(16.dp))
                    Text("Scanned: $code", fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    Button(
                        onClick = { onSuccess() },
                        modifier = Modifier.fillMaxWidth().height(56.dp).padding(top = 16.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Dismiss Alarm", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

private fun generateBarcode(data: String, width: Int, height: Int): Bitmap {
    val writer = MultiFormatWriter()
    val bitMatrix: BitMatrix = writer.encode(
        data,
        BarcodeFormat.CODE_128,
        width,
        height
    )

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    for (x in 0 until width) {
        for (y in 0 until height) {
            bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
        }
    }
    return bitmap
}