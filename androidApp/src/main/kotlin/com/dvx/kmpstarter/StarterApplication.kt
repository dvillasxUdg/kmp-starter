package com.dvx.kmpstarter

import android.app.Application

class StarterApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startApp(
            context = this,
            config =
                AppConfig(
                    environment = AppEnvironment.fromId(BuildConfig.FLAVOR),
                    versionName = BuildConfig.VERSION_NAME,
                    buildNumber = BuildConfig.VERSION_CODE.toString(),
                ),
        )
    }
}
