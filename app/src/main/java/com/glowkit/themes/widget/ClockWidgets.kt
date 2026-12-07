package com.glowkit.themes.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.glowkit.themes.MainActivity
import com.glowkit.themes.R
import com.glowkit.themes.data.Prefs
import com.glowkit.themes.data.widgetStyleById

/** Big clock + date. The time ticks by itself (TextClock), so no battery-hungry updates. */
class ClockWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { manager.updateAppWidget(it, buildViews(context, R.layout.widget_clock, hasDate = true)) }
    }
}

/** Small time-only clock. */
class MiniClockWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { manager.updateAppWidget(it, buildViews(context, R.layout.widget_mini, hasDate = false)) }
    }
}

internal fun buildViews(context: Context, layout: Int, hasDate: Boolean): RemoteViews {
    val style = widgetStyleById(Prefs(context).widgetStyle)
    return RemoteViews(context.packageName, layout).apply {
        setInt(R.id.widget_root, "setBackgroundResource", style.background)
        setTextColor(R.id.widget_time, style.textColor)
        if (hasDate) setTextColor(R.id.widget_date, style.textColor)
        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).putExtra(MainActivity.EXTRA_TAB, "widgets"),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        setOnClickPendingIntent(R.id.widget_root, open)
    }
}

/** Call after the user picks a new style so widgets already on the home screen repaint. */
fun refreshAllWidgets(context: Context) {
    val mgr = AppWidgetManager.getInstance(context)
    mgr.getAppWidgetIds(ComponentName(context, ClockWidget::class.java)).forEach {
        mgr.updateAppWidget(it, buildViews(context, R.layout.widget_clock, true))
    }
    mgr.getAppWidgetIds(ComponentName(context, MiniClockWidget::class.java)).forEach {
        mgr.updateAppWidget(it, buildViews(context, R.layout.widget_mini, false))
    }
}

/** Asks the launcher to place a widget (Android 8+, supported launchers). Returns false if not possible. */
fun requestPinWidget(context: Context, mini: Boolean): Boolean {
    val mgr = AppWidgetManager.getInstance(context)
    if (android.os.Build.VERSION.SDK_INT < 26 || !mgr.isRequestPinAppWidgetSupported) return false
    val cls = if (mini) MiniClockWidget::class.java else ClockWidget::class.java
    return mgr.requestPinAppWidget(ComponentName(context, cls), null, null)
}
