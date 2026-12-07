package com.glowkit.themes.ui

import android.app.Activity
import android.app.WallpaperManager
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.glowkit.themes.GlowkitApp
import com.glowkit.themes.data.WallStyle
import com.glowkit.themes.data.WallpaperSpec
import com.glowkit.themes.data.allWallpapers
import com.glowkit.themes.data.renderWallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WallpapersScreen(app: GlowkitApp, premium: Boolean, modifier: Modifier, onOpen: (WallpaperSpec) -> Unit) {
    val unlocked by app.prefs.unlocked.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf<WallStyle?>(null) }
    val items = allWallpapers.filter { filter == null || it.style == filter }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            Column {
                ScreenHeader("Wallpapers", "${allWallpapers.size} original designs, more every week")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(horizontal = 8.dp)) {
                    item { FilterChip(filter == null, { filter = null }, { Text("All") }) }
                    items(WallStyle.entries) { s -> FilterChip(filter == s, { filter = s }, { Text(s.name) }) }
                }
            }
        }
        items(items, key = { it.id }) { spec ->
            val locked = spec.premium && !premium && spec.id !in unlocked
            WallpaperTile(spec, locked) { onOpen(spec) }
        }
    }
}

@Composable
private fun WallpaperTile(spec: WallpaperSpec, locked: Boolean, onClick: () -> Unit) {
    val bmp = rememberWallpaperBitmap(spec, 270, 540)
    Box(
        Modifier
            .aspectRatio(0.5f)
            .clip(RoundedCornerShape(20.dp))
            .background(Panel)
            .clickable(onClick = onClick)
    ) {
        if (bmp != null) Image(bmp.asImageBitmap(), spec.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        if (spec.premium) PremiumBadge(locked, Modifier.align(Alignment.TopEnd).padding(8.dp))
        Text(
            spec.name, color = Color.White, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.35f))
                .padding(10.dp),
        )
    }
}

@Composable
fun WallpaperDetailScreen(
    app: GlowkitApp,
    activity: Activity,
    spec: WallpaperSpec,
    premium: Boolean,
    onBack: () -> Unit,
    onUpgrade: () -> Unit,
) {
    val ctx = LocalContext.current
    val unlocked by app.prefs.unlocked.collectAsStateWithLifecycle()
    val rewardedReady by app.ads.rewardedLoaded.collectAsStateWithLifecycle()
    val locked = spec.premium && !premium && spec.id !in unlocked
    val dm = ctx.resources.displayMetrics
    val preview = rememberWallpaperBitmap(spec, dm.widthPixels / 2, dm.heightPixels / 2)
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    fun apply(which: Int) {
        busy = true
        scope.launch {
            val ok = withContext(Dispatchers.Default) {
                runCatching {
                    val full = renderWallpaper(spec, dm.widthPixels, dm.heightPixels)
                    val wm = WallpaperManager.getInstance(ctx)
                    if (Build.VERSION.SDK_INT >= 24) wm.setBitmap(full, null, true, which) else wm.setBitmap(full)
                }.isSuccess
            }
            busy = false
            message = if (ok) "Wallpaper set!" else "Couldn't set wallpaper on this phone."
            // Free users see a full-screen ad every 3rd apply.
            if (ok && !premium && app.prefs.bumpApplyCount() % 3 == 0) app.ads.showInterstitial(activity) {}
        }
    }

    Box(Modifier.fillMaxSize().background(Ink)) {
        if (preview != null) Image(preview.asImageBitmap(), spec.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding().padding(8.dp)
            .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(50))) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(spec.name, style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.weight(1f))
                if (spec.premium) PremiumBadge(locked)
            }
            message?.let { Text(it, color = Gold) }
            when {
                busy -> Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                locked -> {
                    Button(onClick = onUpgrade, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Violet)) { Text("Unlock everything with Premium") }
                    OutlinedButton(
                        enabled = rewardedReady,
                        onClick = {
                            val shown = app.ads.showRewarded(activity) { app.prefs.unlock(spec.id); message = "Unlocked! Enjoy." }
                            if (!shown) message = "No video available right now. Try again in a moment."
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(if (rewardedReady) "Watch a short video to unlock this one" else "Loading video…", color = Color.White) }
                }
                else -> {
                    Button(onClick = { apply(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Violet)) { Text("Set as wallpaper") }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { apply(WallpaperManager.FLAG_SYSTEM) }, modifier = Modifier.weight(1f)) { Text("Home only", color = Color.White) }
                        OutlinedButton(onClick = { apply(WallpaperManager.FLAG_LOCK) }, modifier = Modifier.weight(1f)) { Text("Lock only", color = Color.White) }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
