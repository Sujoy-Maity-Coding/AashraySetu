package com.sujoy.aashraysetu

import android.app.Application
import com.sujoy.aashraysetu.Notifications.MeetingNotifications
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AashraySetuApp : Application() {

    override fun onCreate() {
        super.onCreate()
        MeetingNotifications.createChannel(this)
    }
}