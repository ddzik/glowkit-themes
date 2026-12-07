package com.glowkit.themes.ui

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glowkit.themes.GlowkitApp
import com.glowkit.themes.data.WidgetStyle
import com.glowkit.themes.data.widgetStyleById
import com.glowkit.themes.data.widgetStyles
import com.glowkit.themes.widget.refreshAllWidgets
import com.glowkit.themes.widget.requestPinWidget
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WidgetsScreen(
    app: GlowkitApp,
    activity: Activity,
    premium: Boolean,
    modifier: Modifier,
    toast: (String) -> Unit,
    onUpgrade: () -> Unit,
) {
    var selected by remember { mutableStateOf(app.prefs.widgetStyle) }
    val style = widgetStyleById(selected)

    Column(modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())) {
        ScreenHeader("Widgets", "Pick a style, then add the clock to your home screen")
        Box(Modifier.fillMaxWidth().padding(20.dp).height(190.dp)
            .background(Brush.linearGradient(listOf(Color(0xFF3D2C8D), Color(0xFF0B7A75))), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center) {
            ClockPreview(style)
        }
        Text("Styles", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 20.dp))
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            widgetStyles.forEach { s ->
                val locked = s.premium && !premium
                Row(
                    Modifier.fillMaxWidth()
                        .background(Panel, RoundedCornerShape(16.dp))
                        .border(BorderStroke(2.dp, if (s.id == selected) Violet else Color.Transparent), RoundedCornerShape(16.dp))
                        .clickable {
                            if (locked) onUpgrade() else {
                                selected = s.id
                                app.prefs.widgetStyle = s.id
                                refreshAllWidgets(activity)
                            }
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.padding(end = 14.dp).height(36.dp).fillMaxWidth(0.18f)
                        .background(Brush.linearGradient(s.previewColors.map { Color(it) }), RoundedCornerShape(10.dp)))
                    Text(s.name, modifier = Modifier.weight(1f))
                    if (s.premium) PremiumBadge(locked)
                }
            }
        }
        Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = {
                if (!requestPinWidget(activity, mini = false)) toast("Long-press your home screen > Widgets > Glowkit")
            }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Violet)) { Text("Add clock") }
            OutlinedButton(onClick = {
                if (!requestPinWidget(activity, mini = true)) toast("Long-press your home screen > Widgets > Glowkit")
            }, modifier = Modifier.weight(1f)) { Text("Add mini clock") }
        }
        Box(Modifier.height(24.dp))
    }
}

@Composable
private fun ClockPreview(style: WidgetStyle) {
    val now = Date()
    val fg = Color(style.textColor)
    Column(
        Modifier.background(Brush.linearGradient(style.previewColors.map { Color(it) }), RoundedCornerShape(24.dp))
            .padding(horizontal = 28.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(now), color = fg, fontSize = 52.sp, fontWeight = FontWeight.Light)
        Text(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now), color = fg, fontSize = 14.sp)
    }
}
