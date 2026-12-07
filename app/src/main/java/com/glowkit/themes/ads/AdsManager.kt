package com.glowkit.themes.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * All ad logic in one place.
 * TEST unit ids from Google are used below. Replace them with your own AdMob ids before publishing.
 * Never click your own real ads: AdMob can ban the account.
 */
object AdIds {
    const val BANNER = "ca-app-pub-3940256099942544/9214589741"
    const val INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED = "ca-app-pub-3940256099942544/5224354917"
}

class AdsManager(private val appContext: Context) {
    private val started = AtomicBoolean(false)
    private val _ready = MutableStateFlow(false)
    /** True once ads may be requested (after the privacy/consent step). */
    val ready: StateFlow<Boolean> = _ready

    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private val _rewardedLoaded = MutableStateFlow(false)
    val rewardedLoaded: StateFlow<Boolean> = _rewardedLoaded

    private lateinit var consent: ConsentInformation

    /** Shows Google's consent form where the law needs it (EU/UK etc.), then starts the ads SDK. */
    fun gatherConsentAndStart(activity: Activity) {
        consent = UserMessagingPlatform.getConsentInformation(activity)
        val params = ConsentRequestParameters.Builder().build()
        consent.requestConsentInfoUpdate(activity, params, {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { err ->
                if (err != null) Log.w(TAG, "Consent form: ${err.message}")
                if (consent.canRequestAds()) start()
            }
        }, { err ->
            Log.w(TAG, "Consent info: ${err.message}")
            if (consent.canRequestAds()) start()
        })
        if (consent.canRequestAds()) start() // returning users: start right away
    }

    /** Settings > Privacy choices (required in consent regions). */
    fun privacyOptionsRequired(): Boolean =
        ::consent.isInitialized &&
            consent.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun showPrivacyOptions(activity: Activity) =
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { }

    private fun start() {
        if (!started.compareAndSet(false, true)) return
        Thread {
            MobileAds.initialize(appContext) {}
            _ready.value = true
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                loadInterstitial(); loadRewarded()
            }
        }.start()
    }

    private fun loadInterstitial() {
        InterstitialAd.load(appContext, AdIds.INTERSTITIAL, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad }
                override fun onAdFailedToLoad(error: LoadAdError) { interstitial = null }
            })
    }

    private fun loadRewarded() {
        RewardedAd.load(appContext, AdIds.REWARDED, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewarded = ad; _rewardedLoaded.value = true }
                override fun onAdFailedToLoad(error: LoadAdError) { rewarded = null; _rewardedLoaded.value = false }
            })
    }

    /** Full-screen ad; [then] always runs (even when no ad is available). */
    fun showInterstitial(activity: Activity, then: () -> Unit) {
        val ad = interstitial ?: return then()
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { interstitial = null; loadInterstitial(); then() }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { interstitial = null; loadInterstitial(); then() }
        }
        ad.show(activity)
    }

    /** "Watch a video to unlock". [onReward] runs only if the user watched it to the end. */
    fun showRewarded(activity: Activity, onReward: () -> Unit): Boolean {
        val ad = rewarded ?: return false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { rewarded = null; _rewardedLoaded.value = false; loadRewarded() }
        }
        ad.show(activity) { onReward() }
        return true
    }

    companion object { private const val TAG = "Ads" }
}

/** Banner at the bottom of the screen. Hidden for subscribers. */
@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    val widthDp = LocalConfiguration.current.screenWidthDp
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, widthDp))
                adUnitId = AdIds.BANNER
                loadAd(AdRequest.Builder().build())
            }
        },
        onRelease = { it.destroy() },
    )
}
