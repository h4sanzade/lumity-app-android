package com.materialdesign.lumity_app_android

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class LumityApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        // Release builds intentionally plant no Timber tree: logging is a no-op rather than
        // relying on ProGuard to strip calls, so no PII/token payload is ever constructed.
    }
}
