package com.qrmaster.app.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.*
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdManager @Inject constructor() {

    companion object {
        private const val TAG = "AdManager"

        // ═══ TEST AD UNIT IDs ═══════════════════════════════════════════
        // These are Google's official test ad unit IDs. Safe for development.
        // Replace with your production IDs before publishing.

        const val BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
        const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
        const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
        const val REWARDED_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/5354046379"
        const val NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
        const val APP_OPEN_AD_UNIT_ID = "ca-app-pub-3940256099942544/9257390921"

        // Test device ID (your device will show test ads)
        const val TEST_DEVICE_ID = "YOUR_TEST_DEVICE_ID"

        // Ad display interval (ms) — prevents ad fatigue
        const val INTERSTITIAL_INTERVAL = 45_000L  // 45 seconds between interstitials
        const val REWARDED_INTERVAL = 30_000L       // 30 seconds between rewarded
    }

    // ═══ AD STATE ════════════════════════════════════════════════════════

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var appOpenAd: AppOpenAd? = null
    private var nativeAd: NativeAd? = null

    private var lastInterstitialTime = 0L
    private var lastRewardedTime = 0L
    private var interstitialCount = 0
    private var totalImpressions = 0

    private var isInitialized = false
    private var adLoadCallbacks = mutableMapOf<String, Boolean>()

    // ═══ INITIALIZATION ═══════════════════════════════════════════════════

    fun initialize(context: Context) {
        if (isInitialized) return

        MobileAds.initialize(context) { status ->
            val adapterStatusMap = status.adapterStatusMap
            Log.d(TAG, "AdMob initialized with ${adapterStatusMap.size} adapters")
            isInitialized = true

            // Configure request configuration for test ads
            val configuration = RequestConfiguration.Builder()
                .setTestDeviceIds(listOf(TEST_DEVICE_ID))
                .build()
            MobileAds.setRequestConfiguration(configuration)

            // Start preloading ads
            preloadAllAds(context)
        }
    }

    // ═══ PRELOADING ═══════════════════════════════════════════════════════

    fun preloadAllAds(context: Context) {
        loadInterstitial(context)
        loadRewarded(context)
        loadRewardedInterstitial(context)
        loadAppOpenAd(context)
        preloadNativeAd(context)
    }

    fun loadInterstitial(context: Context) {
        if (interstitialAd != null) return

        val request = buildAdRequest()
        InterstitialAd.load(
            context,
            INTERSTITIAL_AD_UNIT_ID,
            request,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    adLoadCallbacks["interstitial"] = true
                    setupInterstitialCallbacks(ad)
                    Log.d(TAG, "Interstitial ad loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    adLoadCallbacks["interstitial"] = false
                    Log.w(TAG, "Interstitial ad failed: ${error.message}")
                }
            }
        )
    }

    fun loadRewarded(context: Context) {
        if (rewardedAd != null) return

        val request = buildAdRequest()
        RewardedAd.load(
            context,
            REWARDED_AD_UNIT_ID,
            request,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    adLoadCallbacks["rewarded"] = true
                    setupRewardedCallbacks(ad)
                    Log.d(TAG, "Rewarded ad loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    adLoadCallbacks["rewarded"] = false
                    Log.w(TAG, "Rewarded ad failed: ${error.message}")
                }
            }
        )
    }

    fun loadRewardedInterstitial(context: Context) {
        if (rewardedInterstitialAd != null) return

        val request = buildAdRequest()
        RewardedInterstitialAd.load(
            context,
            REWARDED_INTERSTITIAL_AD_UNIT_ID,
            request,
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    rewardedInterstitialAd = ad
                    adLoadCallbacks["rewarded_interstitial"] = true
                    setupRewardedInterstitialCallbacks(ad)
                    Log.d(TAG, "Rewarded interstitial ad loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedInterstitialAd = null
                    adLoadCallbacks["rewarded_interstitial"] = false
                    Log.w(TAG, "Rewarded interstitial ad failed: ${error.message}")
                }
            }
        )
    }

    fun loadAppOpenAd(context: Context) {
        if (appOpenAd != null) return

        val request = buildAdRequest()
        AppOpenAd.load(
            context,
            APP_OPEN_AD_UNIT_ID,
            request,
            AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    adLoadCallbacks["app_open"] = true
                    Log.d(TAG, "App open ad loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    appOpenAd = null
                    adLoadCallbacks["app_open"] = false
                    Log.w(TAG, "App open ad failed: ${error.message}")
                }
            }
        )
    }

    fun preloadNativeAd(context: Context) {
        if (nativeAd != null) return

        val request = buildAdRequest()
        NativeAd.Builder(context)
            .setAdUnitId(NATIVE_AD_UNIT_ID)
            .setAdListener(object : AdListener() {
                override fun onAdLoaded() {
                    Log.d(TAG, "Native ad loaded")
                }
            })
            .setNativeAdOptions(
                NativeAdOptions.Builder()
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .setRequestMultipleImages(false)
                    .build()
            )
            .withAdListener(object : AdListener() {
                override fun onAdLoaded() {
                    adLoadCallbacks["native"] = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    adLoadCallbacks["native"] = false
                    Log.w(TAG, "Native ad failed: ${error.message}")
                }
            })
            .build()
            .loadAd(request)
    }

    // ═══ SHOW ADS ═════════════════════════════════════════════════════════

    fun showInterstitialIfReady(activity: Activity, forceShow: Boolean = false): Boolean {
        val now = System.currentTimeMillis()
        interstitialCount++

        // Show every 2nd generation or if forced, respecting interval
        val shouldShow = forceShow ||
            (interstitialCount % 2 == 0 && now - lastInterstitialTime > INTERSTITIAL_INTERVAL)

        if (shouldShow && interstitialAd != null) {
            interstitialAd?.show(activity)
            lastInterstitialTime = now
            totalImpressions++
            interstitialAd = null
            loadInterstitial(activity)
            return true
        }
        return false
    }

    fun showRewardedIfReady(
        activity: Activity,
        onReward: () -> Unit,
        onDismissed: () -> Unit = {}
    ): Boolean {
        val now = System.currentTimeMillis()
        if (now - lastRewardedTime < REWARDED_INTERVAL) return false

        if (rewardedAd != null) {
            rewardedAd?.let { ad ->
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        rewardedAd = null
                        lastRewardedTime = System.currentTimeMillis()
                        totalImpressions++
                        loadRewarded(activity)
                        onDismissed()
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        rewardedAd = null
                        loadRewarded(activity)
                        onDismissed()
                    }
                }
                ad.show(activity) {
                    onReward()
                }
            }
            return true
        }
        return false
    }

    fun showRewardedInterstitialIfReady(
        activity: Activity,
        onReward: () -> Unit,
        onDismissed: () -> Unit = {}
    ): Boolean {
        if (rewardedInterstitialAd != null) {
            rewardedInterstitialAd?.let { ad ->
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        rewardedInterstitialAd = null
                        totalImpressions++
                        loadRewardedInterstitial(activity)
                        onDismissed()
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        rewardedInterstitialAd = null
                        loadRewardedInterstitial(activity)
                        onDismissed()
                    }
                }
                ad.show(activity) {
                    onReward()
                }
            }
            return true
        }
        return false
    }

    fun showAppOpenAdIfReady(activity: Activity): Boolean {
        if (appOpenAd != null) {
            appOpenAd?.let { ad ->
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        appOpenAd = null
                        totalImpressions++
                        loadAppOpenAd(activity)
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        appOpenAd = null
                        loadAppOpenAd(activity)
                    }
                }
                ad.show(activity)
            }
            return true
        }
        return false
    }

    // ═══ GETTERS ══════════════════════════════════════════════════════════

    fun isInterstitialReady(): Boolean = interstitialAd != null
    fun isRewardedReady(): Boolean = rewardedAd != null
    fun isRewardedInterstitialReady(): Boolean = rewardedInterstitialAd != null
    fun isAppOpenAdReady(): Boolean = appOpenAd != null
    fun getTotalImpressions(): Int = totalImpressions
    fun getInterstitialCount(): Int = interstitialCount

    // ═══ CALLBACKS ════════════════════════════════════════════════════════

    private fun setupInterstitialCallbacks(ad: InterstitialAd) {
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                totalImpressions++
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
            }
        }
    }

    private fun setupRewardedCallbacks(ad: RewardedAd) {
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                totalImpressions++
                // Preload next
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
            }
        }
    }

    private fun setupRewardedInterstitialCallbacks(ad: RewardedInterstitialAd) {
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedInterstitialAd = null
                totalImpressions++
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedInterstitialAd = null
            }
        }
    }

    // ═══ HELPERS ══════════════════════════════════════════════════════════

    private fun buildAdRequest(): AdRequest {
        return AdRequest.Builder().build()
    }

    fun destroy() {
        interstitialAd = null
        rewardedAd = null
        rewardedInterstitialAd = null
        appOpenAd = null
        nativeAd?.destroy()
        nativeAd = null
    }
}
