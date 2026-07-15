package com.qrmaster.app.ads

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages App Open Ads — shown when app comes to foreground.
 * Shows once per cold start, then every 4th foreground resume.
 */
@Singleton
class AppOpenAdManager @Inject constructor(
    private val adManager: AdManager
) {
    private var resumeCount = 0
    private var showOnResume = true

    fun initialize(application: Application) {
        // Load first app open ad
        adManager.loadAppOpenAd(application)

        // Observe app lifecycle
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                // App came to foreground
                resumeCount++

                if (showOnResume && resumeCount > 1) {
                    val activity = getCurrentActivity(application)
                    if (activity != null) {
                        adManager.showAppOpenAdIfReady(activity)
                    }
                }

                // Show app open ad every 4th resume (reduces fatigue)
                showOnResume = resumeCount % 4 == 0
            }
        })
    }

    private fun getCurrentActivity(application: Application): Activity? {
        return try {
            val activityThread = Class.forName("android.app.ActivityThread")
            val currentActivityThread = activityThread.getMethod("currentActivityThread").invoke(null)
            val activities = currentActivityThread?.javaClass?.getMethod("getActivities")?.invoke(currentActivityThread) as? List<*>
            activities?.lastOrNull() as? Activity
        } catch (e: Exception) {
            Log.w("AppOpenAdManager", "Could not get current activity", e)
            null
        }
    }
}
