package com.nexide

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NexApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
