package com.glowkit.themes.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.glowkit.themes.BuildConfig
import com.glowkit.themes.GlowkitApp

@Composable
fun PremiumScreen(app: GlowkitApp, activity: Activity, premium: Boolean, modifier: Modifier) {
    val plans by app.billing.plans.collectAsStateWithLifecycle()
    val status by app.billing.status.collectAsStateWithLifecycle()
    val debugOn by app.debugPremium.collectAsStateWithLifecycle()

    Column(modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.fillMaxWidth().background(BrandBrush, RoundedCornerShape(28.dp)).padding(24.dp)) {
            Text("Glowkit Premium", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(if (premium) "You're Premium. Thank you!" else "Everything unlocked, no ads.", color = Color.White)
        }
        listOf(
            "All premium wallpapers, including new weekly drops",
            "All premium widget styles",
            "No ads, anywhere",
            "Support an independent creator",
        ).forEach { line ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, null, tint = Gold, modifier = Modifier.size(20.dp))
                Text(line, modifier = Modifier.padding(start = 10.dp))
            }
        }
        if (!premium) {
            if (plans.isEmpty()) {
                // Shown until the subscriptions exist in Play Console and the app is installed from Play.
                PlanCard("Monthly", "$1.99 / month (example)", null) {}
                PlanCard("Yearly", "$11.99 / year (example)", "Save 50%") {}
                Text(status.ifEmpty { "Plans load from Google Play." }, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            } else {
                plans.forEach { p ->
                    PlanCard(p.title, p.price, if (p.productId.contains("year")) "Best value" else null) { app.billing.buy(activity, p) }
                }
            }
        }
        TextButton(onClick = { app.billing.refreshPurchases() }) { Text("Restore purchases") }
        if (app.ads.privacyOptionsRequired()) {
            TextButton(onClick = { app.ads.showPrivacyOptions(activity) }) { Text("Privacy choices") }
        }
        Text("Subscriptions renew automatically. Cancel anytime in Google Play > Payments & subscriptions.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (BuildConfig.DEBUG) {
            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("Test mode: pretend I'm Premium", modifier = Modifier.weight(1f))
                Switch(checked = debugOn, onCheckedChange = { app.setDebugPremium(it) })
            }
        }
    }
}

@Composable
private fun PlanCard(title: String, price: String, tag: String?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Text(price, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (tag != null) Text(tag, color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp,
            modifier = Modifier.background(Gold, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp))
    }
}
