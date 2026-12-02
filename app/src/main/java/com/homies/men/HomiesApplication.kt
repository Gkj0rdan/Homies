package com.homies.men

import android.app.Activity
import android.app.Application
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import com.airbnb.lottie.LottieCompositionFactory
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class HomiesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Enforce FLAG_SECURE across every Activity in the app process (including third-party SDK screens)
        // to block screenshots, screen recordings, casting, and recents previews.
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                secureActivityWindow(activity)
            }

            override fun onActivityStarted(activity: Activity) {
                secureActivityWindow(activity)
            }

            override fun onActivityResumed(activity: Activity) {
                secureActivityWindow(activity)
            }

            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })

        // Pre-warm Lottie composition cache on app startup
        LottieCompositionFactory.fromRawRes(this, R.raw.homies)
    }

    private fun secureActivityWindow(activity: Activity) {
        activity.window?.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.setRecentsScreenshotEnabled(false)
        }
    }
}
