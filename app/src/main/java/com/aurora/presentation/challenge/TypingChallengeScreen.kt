package com.aurora.presentation.challenge

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TypingChallengeScreen(onSuccess: () -> Unit) {
    val phrases = remember { listOf(
        "Wake up and chase your dreams",
        "The early bird catches the worm",
        "Today is a brand new day",
        "Success starts with getting out of bed"
    ) }
    val targetText = remember { phrases.random() }
    var userText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Type the text below:", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Text(targetText, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = userText,
            onValueChange = {
                userText = it
                if (userText.trim().equals(targetText, ignoreCase = true)) {
                    onSuccess()
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}