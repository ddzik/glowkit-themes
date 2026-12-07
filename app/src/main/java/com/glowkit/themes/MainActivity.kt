package com.glowkit.themes

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.glowkit.themes.ui.AppRoot
import com.glowkit.themes.ui.GlowkitTheme
import com.glowkit.themes.ui.Tab

class MainActivity : ComponentActivity() {
    private val startTab = mutableStateOf(Tab.Wallpapers)
    private val startWallpaper = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        readIntent(intent)
        val app = application as GlowkitApp
        app.ads.gatherConsentAndStart(this)
        setContent {
            GlowkitTheme {
                AppRoot(app, this, startTab, startWallpaper)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readIntent(intent)
    }

    private fun readIntent(intent: Intent?) {
        // Launchers open us with icon-pack actions: jump straight to the Icons tab.
        if (intent?.action?.let { it.contains("THEME", ignoreCase = true) || it.contains("theme") } == true) {
            startTab.value = Tab.Icons
        }
        intent?.getStringExtra(EXTRA_TAB)?.let { t ->
            Tab.entries.firstOrNull { it.name.equals(t, ignoreCase = true) }?.let { startTab.value = it }
        }
        startWallpaper.value = intent?.getStringExtra(EXTRA_WALLPAPER)
    }

    companion object {
        const val EXTRA_TAB = "tab"
        const val EXTRA_WALLPAPER = "wallpaper"
    }
}
