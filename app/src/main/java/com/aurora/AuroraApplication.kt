package com.aurora

import android.app.Application
import com.aurora.alarm.AlarmScheduler
import com.aurora.data.repository.AlarmRepository
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AuroraApplication : Application() {

    lateinit var alarmRepository: AlarmRepository
    lateinit var alarmScheduler: AlarmScheduler

    override fun onCreate() {
        super.onCreate()
    }
}