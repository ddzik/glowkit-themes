package com.glowkit.themes.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.glowkit.themes.GlowkitApp
import com.glowkit.themes.ads.BannerAd
import com.glowkit.themes.data.wallpaperById
import kotlinx.coroutines.launch

enum class Tab(val label: String, val icon: ImageVector) {
    Wallpapers("Wallpapers", androidx.compose.material.icons.Icons.Filled.Wallpaper),
    Icons("Icons", androidx.compose.material.icons.Icons.Filled.Apps),
    Widgets("Widgets", androidx.compose.material.icons.Icons.Filled.Widgets),
    Premium("Premium", androidx.compose.material.icons.Icons.Filled.WorkspacePremium),
}

@Composable
fun AppRoot(
    app: GlowkitApp,
    activity: Activity,
    tab: MutableState<Tab>,
    openWallpaper: MutableState<String?>,
) {
    val premium by app.premium.collectAsStateWithLifecycle()
    val adsReady by app.ads.ready.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val toast: (String) -> Unit = { msg -> scope.launch { snackbar.showSnackbar(msg) } }

    val detail = openWallpaper.value?.let { wallpaperById(it) }
    if (detail != null) {
        BackHandler { openWallpaper.value = null }
        WallpaperDetailScreen(app, activity, detail, premium, onBack = { openWallpaper.value = null },
            onUpgrade = { openWallpaper.value = null; tab.value = Tab.Premium })
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            Column {
                if (!premium && adsReady) BannerAd()
                NavigationBar {
                    Tab.entries.forEach { t ->
                        NavigationBarItem(
                            selected = tab.value == t,
                            onClick = { tab.value = t },
                            icon = { Icon(t.icon, contentDescription = null) },
                            label = { Text(t.label) },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = Violet.copy(alpha = 0.35f)),
                        )
                    }
                }
            }
        },
    ) { pad ->
        val m = Modifier.padding(pad)
        when (tab.value) {
            Tab.Wallpapers -> WallpapersScreen(app, premium, m) { openWallpaper.value = it.id }
            Tab.Icons -> IconsScreen(activity, m, toast)
            Tab.Widgets -> WidgetsScreen(app, activity, premium, m, toast) { tab.value = Tab.Premium }
            Tab.Premium -> PremiumScreen(app, activity, premium, m)
        }
    }
}
