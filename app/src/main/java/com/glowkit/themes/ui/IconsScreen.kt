package com.glowkit.themes.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.unit.dp
import com.glowkit.themes.R

/** Launchers that support icon packs, and how to ask each one to apply ours. */
private data class Launcher(val name: String, val pkg: String, val intent: (String) -> Intent)

private val launchers = listOf(
    Launcher("Nova Launcher", "com.teslacoilsw.launcher") { me ->
        Intent("com.teslacoilsw.launcher.APPLY_ICON_THEME")
            .setPackage("com.teslacoilsw.launcher")
            .putExtra("com.teslacoilsw.launcher.extra.ICON_THEME_TYPE", "GO")
            .putExtra("com.teslacoilsw.launcher.extra.ICON_THEME_PACKAGE", me)
    },
    Launcher("Lawnchair", "app.lawnchair") { me ->
        Intent("app.lawnchair.APPLY_ICONS").setPackage("app.lawnchair").putExtra("packageName", me)
    },
    Launcher("Smart Launcher", "ginlemon.flowerfree") { me ->
        Intent("ginlemon.smartlauncher.setGSLTHEME").putExtra("package", me)
    },
)

@SuppressLint("DiscouragedApi")
@Composable
fun IconsScreen(activity: Activity, modifier: Modifier, toast: (String) -> Unit) {
    val ctx = LocalContext.current
    val names = stringArrayResource(R.array.icon_pack)

    fun applyIcons() {
        val me = ctx.packageName
        val installed = launchers.firstOrNull {
            runCatching { ctx.packageManager.getPackageInfo(it.pkg, 0) }.isSuccess
        }
        if (installed != null) {
            runCatching { activity.startActivity(installed.intent(me).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                .onSuccess { toast("Applying in ${installed.name}…") }
                .onFailure { toast("Open ${installed.name} settings > Look & feel > Icon style, then pick Glowkit.") }
        } else {
            toast("Your phone's own launcher can't use icon packs. Install a launcher like Nova or Lawnchair, then tap Apply again.")
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(span = { GridItemSpan(4) }) {
            Column {
                ScreenHeader("Icon pack", "Glow: ${names.size} hand-made icons, plus a matching frame for every other app")
                Column(
                    Modifier.fillMaxWidth().padding(top = 8.dp)
                        .background(Panel, RoundedCornerShape(20.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Works with Nova, Lawnchair, Smart Launcher, Niagara and most other launchers.",
                        style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = ::applyIcons, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Violet)) { Text("Apply icon pack") }
                }
            }
        }
        items(names.toList()) { n ->
            val id = ctx.resources.getIdentifier(n, "drawable", ctx.packageName)
            if (id != 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(id), n, Modifier.fillMaxWidth().aspectRatio(1f))
                    Text(n.removePrefix("gk_").replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
