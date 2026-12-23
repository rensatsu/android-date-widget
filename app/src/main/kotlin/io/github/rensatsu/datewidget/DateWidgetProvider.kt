package io.github.rensatsu.datewidget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

/**
 * With a system font the date is a TextClock, which rolls over at midnight by itself.
 * With a bundled font it is an image, which has to be redrawn after midnight.
 */
class DateWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REDRAW,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            // The system-default pattern depends on the locale.
            Intent.ACTION_LOCALE_CHANGED -> {
                val manager = AppWidgetManager.getInstance(context)
                onUpdate(context, manager, allWidgetIds(context, manager))
            }
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, widgetIds: IntArray) {
        for (id in widgetIds) {
            manager.updateAppWidget(id, buildViews(context, WidgetSettings.load(context, id)))
        }
        val hasImage = allWidgetIds(context, manager).any {
            WidgetSettings.load(context, it).effectiveFont.fontRes != null
        }
        if (hasImage) scheduleRedraw(context)
    }

    private fun allWidgetIds(context: Context, manager: AppWidgetManager): IntArray =
        manager.getAppWidgetIds(ComponentName(context, DateWidgetProvider::class.java))

    /** Doesn't wake the device: if it sleeps through midnight, the redraw runs when it wakes up. */
    private fun scheduleRedraw(context: Context) {
        val midnight = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault())
        val redraw = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, DateWidgetProvider::class.java).setAction(ACTION_REDRAW),
            PendingIntent.FLAG_IMMUTABLE,
        )
        context.getSystemService(AlarmManager::class.java).setWindow(
            AlarmManager.RTC,
            midnight.toInstant().toEpochMilli(),
            // The shortest window Android allows without the exact alarm permission.
            Duration.ofMinutes(10).toMillis(),
            redraw,
        )
    }

    override fun onDeleted(context: Context, widgetIds: IntArray) {
        for (id in widgetIds) WidgetSettings.delete(context, id)
    }

    companion object {
        private const val ACTION_REDRAW = "io.github.rensatsu.datewidget.REDRAW"

        fun buildViews(
            context: Context,
            settings: WidgetSettings,
            clickable: Boolean = true,
        ): RemoteViews {
            val font = settings.effectiveFont
            val layout = if (settings.color.shadow) font.layout else font.layoutNoShadow
            val pattern = settings.resolvePattern(context)

            return RemoteViews(context.packageName, layout).apply {
                if (font.fontRes != null) {
                    val text = DateFormat.format(pattern, Date())
                    val image = DateImage(context, text, font.fontRes, settings.sizeSp)
                    setImageViewBitmap(R.id.date_image, image.text())
                    setColor(R.id.date_image, "setColorFilter", settings.color.colorRes)
                    setContentDescription(R.id.date_image, text)
                    if (settings.color.shadow) {
                        setImageViewBitmap(R.id.date_shadow, image.shadow())
                        setViewVisibility(R.id.date_shadow, View.VISIBLE)
                    } else {
                        setViewVisibility(R.id.date_shadow, View.GONE)
                    }
                } else {
                    setCharSequence(R.id.date, "setFormat12Hour", pattern)
                    setCharSequence(R.id.date, "setFormat24Hour", pattern)
                    setTextViewTextSize(
                        R.id.date, TypedValue.COMPLEX_UNIT_SP, settings.sizeSp.toFloat()
                    )
                    setColor(R.id.date, "setTextColor", settings.color.colorRes)
                }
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
