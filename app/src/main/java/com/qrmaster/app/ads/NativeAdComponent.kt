package com.qrmaster.app.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.ViewGroup
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.*
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

// ═══ NATIVE AD COMPONENT ═══════════════════════════════════════════════════
@Composable
fun NativeAdCard(
    modifier: Modifier = Modifier,
    adUnitId: String = AdManager.NATIVE_AD_UNIT_ID
) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    LaunchedEffect(Unit) {
        if (!isInPreview) {
            val adLoader = AdLoader.Builder(context, adUnitId)
                .forNativeAd { ad ->
                    nativeAd?.destroy()
                    nativeAd = ad
                }
                .withAdListener(object : AdListener() {
                    override fun onAdLoaded() {
                        Log.d("NativeAd", "Native ad loaded")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w("NativeAd", "Native ad failed: ${error.message}")
                    }
                })
                .withNativeAdOptions(
                    NativeAdOptions.Builder()
                        .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                        .build()
                )
                .build()

            adLoader.loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            nativeAd?.destroy()
        }
    }

    if (isInPreview) {
        // Preview placeholder
        androidx.compose.foundation.layout.Box(
            modifier = modifier
                .fillMaxWidth()
                .then(Modifier)
        )
        return
    }

    val currentNativeAd = nativeAd
    if (currentNativeAd != null) {
        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = { ctx ->
                NativeAdView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    setNativeAd(currentNativeAd)
                }
            },
            update = { adView ->
                (adView as NativeAdView).setNativeAd(currentNativeAd)
            }
        )
    }
}

// ═══ LIST NATIVE AD (for history/feed) ════════════════════════════════════
@Composable
fun ListNativeAd(
    index: Int,
    showEvery: Int = 5,
    modifier: Modifier = Modifier
) {
    if (index > 0 && index % showEvery == 0) {
        NativeAdCard(modifier = modifier)
    }
}
