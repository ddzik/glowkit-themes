package com.glowkit.themes.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glowkit.themes.data.WallpaperSpec
import com.glowkit.themes.data.renderWallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Renders a wallpaper preview in the background so scrolling stays smooth. */
@Composable
fun rememberWallpaperBitmap(spec: WallpaperSpec, w: Int, h: Int): Bitmap? =
    produceState<Bitmap?>(null, spec.id, w, h) {
        val t0 = System.currentTimeMillis()
        value = withContext(Dispatchers.Default) {
            runCatching { renderWallpaper(spec, w, h) }
                .onFailure { Log.e("Glowkit", "Render failed for ${spec.id} ${w}x$h", it) }
                .getOrNull()
        }
        Log.d("Glowkit", "Rendered ${spec.id} ${w}x$h in ${System.currentTimeMillis() - t0}ms ok=${value != null}")
    }.value

@Composable
fun ScreenHeader(title: String, subtitle: String) {
    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)) {
        Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PremiumBadge(locked: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier
            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (locked) Icons.Filled.Lock else Icons.Filled.WorkspacePremium, null,
            tint = Gold, modifier = Modifier.size(14.dp),
        )
        Box(Modifier.width(4.dp))
        Text("PRO", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
