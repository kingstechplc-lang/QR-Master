package com.qrmaster.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.google.android.gms.ads.MobileAds
import com.qrmaster.app.ads.AdManager
import com.qrmaster.app.ads.AppOpenAdManager
import com.qrmaster.app.notification.NotificationHelper
import com.qrmaster.app.util.ThemeManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class QRMasterApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var adManager: AdManager

    @Inject
    lateinit var appOpenAdManager: AppOpenAdManager

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        ThemeManager.init(this)
        NotificationHelper.createNotificationChannel(this)

        // Initialize AdMob
        adManager.initialize(this)
        appOpenAdManager.initialize(this)
    }
}
