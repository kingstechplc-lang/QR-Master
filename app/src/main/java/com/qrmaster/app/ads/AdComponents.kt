package com.qrmaster.app.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.*
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

// ═══ BANNER AD COMPONENT ═══════════════════════════════════════════════════
@Composable
fun BannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = AdManager.BANNER_AD_UNIT_ID,
    adSize: AdSize = AdSize.BANNER
) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current

    if (isInPreview) {
        // Show placeholder in preview
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(60.dp)
        )
        return
    }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(adSize)
                this.adUnitId = adUnitId
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        Log.d("BannerAd", "Banner ad loaded")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w("BannerAd", "Banner ad failed: ${error.message}")
                    }

                    override fun onAdImpression() {
                        Log.d("BannerAd", "Banner ad impression")
                    }

                    override fun onAdClicked() {
                        Log.d("BannerAd", "Banner ad clicked")
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        },
        update = { adView ->
            adView.loadAd(AdRequest.Builder().build())
        }
    )
}

// ═══ INLINE BANNER (for embedding in lists) ══════════════════════════════
@Composable
fun InlineBannerAd(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        BannerAd(
            modifier = Modifier.fillMaxWidth(),
            adSize = AdSize.LARGE_BANNER
        )
    }
}

// ═══ MEDIUM RECTANGLE BANNER ═════════════════════════════════════════════
@Composable
fun MediumRectangleAd(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        BannerAd(
            modifier = Modifier.fillMaxWidth(),
            adSize = AdSize.MEDIUM_RECTANGLE
        )
    }
}

// ═══ AD BANNER WRAPPER (adds spacing) ═════════════════════════════════════
@Composable
fun AdBannerWrapper(
    modifier: Modifier = Modifier,
    showBanner: Boolean = true,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier) {
        content()

        if (showBanner) {
            Spacer(modifier = Modifier.height(8.dp))
            BannerAd(modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
