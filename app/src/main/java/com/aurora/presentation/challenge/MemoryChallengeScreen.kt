package com.aurora.presentation.challenge

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun MemoryChallengeScreen(onSuccess: () -> Unit) {
    val items = remember { (1..8).flatMap { listOf(it, it) }.shuffled() }
    var flipped = remember { mutableStateListOf<Int>() }
    var matched = remember { mutableStateListOf<Int>() }
    var isProcessing by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Find matching pairs", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(4), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEachIndexed { index, value ->
                item {
                    Card(
                        modifier = Modifier.size(70.dp).clickable {
                            if (!isProcessing && !flipped.contains(index) && !matched.contains(index)) {
                                flipped.add(index)
                                if (flipped.size == 2) {
                                    isProcessing = true
                                    if (items[flipped[0]] == items[flipped[1]]) {
                                        matched.addAll(flipped)
                                        flipped.clear()
                                        isProcessing = false
                                        if (matched.size == items.size) onSuccess()
                                    } else {
                                        // Delay to show flipped card
                                        kotlinx.coroutines.GlobalScope.launch {
                                            delay(1000)
                                            flipped.clear()
                                            isProcessing = false
                                        }
                                    }
                                }
                            }
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = if (matched.contains(index) || flipped.contains(index)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            if (matched.contains(index) || flipped.contains(index)) {
                                Text(value.toString(), style = MaterialTheme.typography.headlineMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}