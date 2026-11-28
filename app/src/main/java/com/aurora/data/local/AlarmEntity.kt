package com.aurora.data.local

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.aurora.data.local.ChallengeConfig
import com.aurora.data.local.DismissalBehavior

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val title: String = "",
    val daysOfWeek: List<Int> = emptyList(),
    val ringtoneUri: String = "",
    val volume: Int = 50,
    val vibrate: Boolean = true,
    val vibrationPattern: LongArray = longArrayOf(0L, 500L, 500L),
    val snoozeDuration: Int = 10,
    val maxSnoozeCount: Int = 3,
    val alarmDuration: Int = 60,
    val color: Int = 0xFF6750A4,
    val tags: List<String> = emptyList(),
    val isOneTime: Boolean = false,
    val nextScheduledTimeMillis: Long = 0L,
    val challengeConfig: ChallengeConfig? = null,
    val gradualVolume: Boolean = true,
    val dismissalBehavior: DismissalBehavior = DismissalBehavior.SWIPE,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class DismissalBehavior {
    SWIPE,
    TAP,
    PRESS_AND_HOLD,
    CHALLENGE
}