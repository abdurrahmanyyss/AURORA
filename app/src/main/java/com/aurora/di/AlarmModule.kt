package com.aurora.di

import android.app.AlarmManager
import android.content.Context
import com.aurora.alarm.AlarmSchedulerImpl
import com.aurora.domain.usecase.AlarmScheduler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AlarmModule {

    @Provides
    @Singleton
    fun provideAlarmManager(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): AlarmManager {
        return context.getSystemService(AlarmManager::class.java)
    }

    @Provides
    @Singleton
    fun provideAlarmScheduler(
        alarmManager: AlarmManager,
        alarmRepository: com.aurora.data.repository.AlarmRepository,
        @dagger.hilt.android.qualifiers.ApplicationContext context: Context
    ): AlarmScheduler {
        return AlarmSchedulerImpl(context, alarmManager, alarmRepository)
    }
}