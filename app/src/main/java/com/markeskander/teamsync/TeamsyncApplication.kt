package com.markeskander.teamsync

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TeamsyncApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize any global configurations here
    }
}