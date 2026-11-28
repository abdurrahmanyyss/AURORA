package com.aurora.presentation.challenge

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

@Composable
fun MathChallengeScreen(
    onSuccess: () -> Unit
) {
    var num1 by remember { mutableStateOf(Random.nextInt(10, 50)) }
    var num2 by remember { mutableStateOf(Random.nextInt(10, 50)) }
    var answerText by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    val expectedAnswer = num1 + num2

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Solve to Dismiss Alarm",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "$num1 + $num2 = ?",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = answerText,
            onValueChange = {
                answerText = it
                isError = false
            },
            label = { Text("Your Answer") },
            isError = isError,
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        if (isError) {
            Text(
                text = "Incorrect, try again!",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (answerText.toIntOrNull() == expectedAnswer) {
                    onSuccess()
                } else {
                    isError = true
                    answerText = ""
                }
            },
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("Submit", fontSize = 18.sp)
        }
    }
}