package com.glowkit.themes

import android.app.Application
import com.glowkit.themes.ads.AdsManager
import com.glowkit.themes.billing.BillingManager
import com.glowkit.themes.data.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class GlowkitApp : Application() {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    lateinit var prefs: Prefs; private set
    lateinit var ads: AdsManager; private set
    lateinit var billing: BillingManager; private set

    /** Debug builds only: lets you test premium without paying. */
    val debugPremium = MutableStateFlow(false)

    /** One switch for "is this person a paying subscriber?" */
    lateinit var premium: StateFlow<Boolean>; private set

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        ads = AdsManager(this)
        billing = BillingManager(this).also { it.start() }
        debugPremium.value = BuildConfig.DEBUG && prefs.debugPremium
        premium = combine(billing.premium, debugPremium) { a, b -> a || b }
            .stateIn(scope, SharingStarted.Eagerly, false)
    }

    fun setDebugPremium(on: Boolean) {
        prefs.debugPremium = on
        debugPremium.value = on
    }
}
