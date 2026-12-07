package com.glowkit.themes.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Small on-device storage: which items were unlocked with a rewarded ad, chosen widget style, etc. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("glowkit", Context.MODE_PRIVATE)

    private val _unlocked = MutableStateFlow(sp.getStringSet(KEY_UNLOCKED, emptySet())!!.toSet())
    val unlocked: StateFlow<Set<String>> = _unlocked

    fun unlock(id: String) {
        val next = _unlocked.value + id
        sp.edit().putStringSet(KEY_UNLOCKED, next).apply()
        _unlocked.value = next
    }

    var widgetStyle: String
        get() = sp.getString(KEY_WIDGET_STYLE, widgetStyles.first().id)!!
        set(v) { sp.edit().putString(KEY_WIDGET_STYLE, v).apply() }

    /** Counts wallpaper applies so we only show a full-screen ad every few times. */
    fun bumpApplyCount(): Int {
        val n = sp.getInt(KEY_APPLY_COUNT, 0) + 1
        sp.edit().putInt(KEY_APPLY_COUNT, n).apply()
        return n
    }

    /** Debug-only switch so you can try premium without a real Play Store purchase. */
    var debugPremium: Boolean
        get() = sp.getBoolean(KEY_DEBUG_PREMIUM, false)
        set(v) { sp.edit().putBoolean(KEY_DEBUG_PREMIUM, v).apply() }

    companion object {
        private const val KEY_UNLOCKED = "unlocked"
        private const val KEY_WIDGET_STYLE = "widget_style"
        private const val KEY_APPLY_COUNT = "apply_count"
        private const val KEY_DEBUG_PREMIUM = "debug_premium"
    }
}
