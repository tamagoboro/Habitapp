package com.tamagoboro.habitapp

import android.app.Application
import com.tamagoboro.habitapp.work.Scheduler

class HabitApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notifications.createChannel(this)
        Scheduler.scheduleMidnight(this)
        Scheduler.scheduleReminder(this)
    }
}
