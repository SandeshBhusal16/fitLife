package com.aayushKumarDev.fitlife

import android.app.Application
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for FitLife.
 *
 * This class is annotated with @HiltAndroidApp which triggers Hilt's code generation
 * and creates the application-level dependency injection container.
 *
 * All dependency injection setup and app-wide initialization should be done here.
 */
@HiltAndroidApp
class FitLifeApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Firebase Crashlytics
        // Only collect crash reports in release builds
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG)

        // Set custom keys for better crash reporting
        FirebaseCrashlytics.getInstance().setCustomKey("app_version", BuildConfig.VERSION_NAME)
        FirebaseCrashlytics.getInstance().setCustomKey("version_code", BuildConfig.VERSION_CODE)
    }
}
