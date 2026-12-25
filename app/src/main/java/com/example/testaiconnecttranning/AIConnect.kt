package com.example.testaiconnecttranning

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class AIConnect(): Application {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@AIConnect)

        }

    }
}