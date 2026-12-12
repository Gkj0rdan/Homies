package com.homies.men

import android.app.Application
import com.airbnb.lottie.LottieCompositionFactory
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class HomiesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Pre-warm Lottie composition cache on app startup
        LottieCompositionFactory.fromRawRes(this, R.raw.homies)
    }
}
