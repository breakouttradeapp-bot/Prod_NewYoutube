package com.tubeboost.ai

import android.app.Application
import com.google.android.gms.ads.MobileAds

class TubeBoostApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // ✅ Correct AdMob initialization (main thread, safe)
        MobileAds.initialize(this) {}
    }
}
