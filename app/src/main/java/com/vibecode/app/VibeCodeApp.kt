package com.vibecode.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * VibeCode Application class.
 * Initializes Hilt dependency injection framework.
 */
@HiltAndroidApp
class VibeCodeApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Application-level initialization can go here
        // (e.g., crash reporting, analytics, logging)
    }
}
