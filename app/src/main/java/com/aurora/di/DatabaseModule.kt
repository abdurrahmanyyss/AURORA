package com.aurora.di

import android.content.Context
import androidx.room.Room
import com.aurora.data.local.AlarmDatabase
import com.aurora.data.local.AlarmDao
import com.aurora.data.local.SettingsDao
import com.aurora.data.repository.AlarmRepository
import com.aurora.data.repository.AlarmRepositoryImpl
import com.aurora.data.repository.SettingsRepository
import com.aurora.data.repository.SettingsRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAlarmDatabase(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): AlarmDatabase {
        return AlarmDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideAlarmDao(database: AlarmDatabase): AlarmDao {
        return database.alarmDao()
    }

    @Provides
    @Singleton
    fun provideSettingsDao(database: AlarmDatabase): SettingsDao {
        return database.settingsDao()
    }

    @Provides
    @Singleton
    fun provideAlarmRepository(impl: AlarmRepositoryImpl): AlarmRepository {
        return impl
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): SettingsRepository {
        return SettingsRepositoryImpl(context)
    }
}