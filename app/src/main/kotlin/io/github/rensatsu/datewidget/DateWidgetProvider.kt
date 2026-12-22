package io.github.rensatsu.datewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.view.Gravity
import android.widget.RemoteViews

/** The date itself is a TextClock, so it rolls over at midnight without any alarms. */
class DateWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        // The system-default pattern depends on the locale.
        if (intent.action == Intent.ACTION_LOCALE_CHANGED) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, DateWidgetProvider::class.java))
            onUpdate(context, manager, ids)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, widgetIds: IntArray) {
        for (id in widgetIds) {
            manager.updateAppWidget(id, buildViews(context, WidgetSettings.load(context, id)))
        }
    }

    override fun onDeleted(context: Context, widgetIds: IntArray) {
        for (id in widgetIds) WidgetSettings.delete(context, id)
    }

    companion object {
        fun buildViews(
            context: Context,
            settings: WidgetSettings,
            clickable: Boolean = true,
        ): RemoteViews {
            val layout =
                if (settings.color.shadow) R.layout.widget_date else R.layout.widget_date_no_shadow
            val pattern = settings.resolvePattern(context)

            return RemoteViews(context.packageName, layout).apply {
                setCharSequence(R.id.date, "setFormat12Hour", pattern)
                setCharSequence(R.id.date, "setFormat24Hour", pattern)
                setTextViewTextSize(R.id.date, TypedValue.COMPLEX_UNIT_SP, settings.sizeSp.toFloat())
                setColor(R.id.date, "setTextColor", settings.color.colorRes)
                setInt(
                    android.R.id.background,
                    "setGravity",
                    settings.alignment.gravity or Gravity.CENTER_VERTICAL,
                )
                if (clickable) {
                    val openCalendar = PendingIntent.getActivity(
                        context,
                        0,
                        Intent(context, OpenCalendarActivity::class.java),
                        PendingIntent.FLAG_IMMUTABLE,
                    )
                    setOnClickPendingIntent(android.R.id.background, openCalendar)
                }
            }
        }
    }
}
