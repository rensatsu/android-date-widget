package io.github.rensatsu.datewidget

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast

/** Invisible hop that opens the calendar at the moment of the tap, so the day is never stale. */
class OpenCalendarActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val now = Uri.parse("content://com.android.calendar/time/${System.currentTimeMillis()}")
        val opened = tryStart(Intent(Intent.ACTION_VIEW, now)) ||
            tryStart(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR))
        if (!opened) Toast.makeText(this, R.string.no_calendar, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun tryStart(intent: Intent): Boolean = try {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
