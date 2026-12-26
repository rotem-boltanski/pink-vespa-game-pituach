package com.example.rotemboltpituach

import android.app.Application
import android.content.Context
import org.osmdroid.config.Configuration

/** Created once, before any screen. The place to initialize the singletons. */
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        SharedPreferencesManager.init(this)
        SignalManager.init(this)

        // Map settings: where to cache map images, and how to identify to the map server
        val mapConfig = Configuration.getInstance()
        mapConfig.load(this, getSharedPreferences("MAP_FILE", Context.MODE_PRIVATE))
        mapConfig.userAgentValue = "ThaiBeachScooterDrive/1.0"
    }
}
