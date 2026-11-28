package com.aurora.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {

    @Query("SELECT * FROM alarms ORDER BY nextScheduledTimeMillis ASC")
    fun getAllAlarms(): Flow<List<AlarmEntity>>

    @Query("SELECT * FROM alarms WHERE enabled = 1 ORDER BY nextScheduledTimeMillis ASC")
    fun getEnabledAlarms(): Flow<List<AlarmEntity>>

    @Query("SELECT * FROM alarms WHERE id = :alarmId")
    suspend fun getAlarmById(alarmId: Long): AlarmEntity?

    @Query("SELECT * FROM alarms WHERE nextScheduledTimeMillis > 0 AND nextScheduledTimeMillis <= :maxTime ORDER BY nextScheduledTimeMillis ASC")
    suspend fun getAlarmsDueBy(maxTime: Long): List<AlarmEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: AlarmEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarms(alarms: List<AlarmEntity>): List<Long>

    @Update
    suspend fun updateAlarm(alarm: AlarmEntity)

    @Update
    suspend fun updateAlarms(alarms: List<AlarmEntity>)

    @Delete
    suspend fun deleteAlarm(alarm: AlarmEntity)

    @Query("DELETE FROM alarms WHERE id = :alarmId")
    suspend fun deleteAlarmById(alarmId: Long)

    @Query("UPDATE alarms SET enabled = :enabled WHERE id = :alarmId")
    suspend fun updateAlarmStatus(alarmId: Long, enabled: Boolean)

    @Query("UPDATE alarms SET nextScheduledTimeMillis = :nextTime, updatedAt = :updatedAt WHERE id = :alarmId")
    suspend fun updateNextScheduledTime(alarmId: Long, nextTime: Long, updatedAt: Long)

    @Query("DELETE FROM alarms WHERE isOneTime = 1 AND enabled = 0 AND nextScheduledTimeMillis < :beforeTime")
    suspend fun cleanupOldOneTimeAlarms(beforeTime: Long)
}