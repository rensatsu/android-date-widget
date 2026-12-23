package io.github.rensatsu.datewidget

import android.content.Context
import android.text.format.DateFormat
import android.view.Gravity

enum class WidgetColor(val label: Int, val colorRes: Int, val shadow: Boolean) {
    WHITE(R.string.color_white, android.R.color.white, true),
    BLACK(R.string.color_black, android.R.color.black, false),
    ACCENT_LIGHT(R.string.color_accent_light, android.R.color.system_accent1_100, true),
    ACCENT_DARK(R.string.color_accent_dark, android.R.color.system_accent1_700, false),
}

/**
 * A widget's views live in the launcher, which can only take a font from a layout file.
 * Hence one pair of layouts per font instead of setting the typeface from code.
 */
enum class WidgetFont(val label: Int, val layout: Int, val layoutNoShadow: Int) {
    SYSTEM(R.string.font_system, R.layout.widget_date, R.layout.widget_date_no_shadow),
    SYSTEM_CASUAL(
        R.string.font_system_casual,
        R.layout.widget_date_system_casual,
        R.layout.widget_date_system_casual_no_shadow,
    ),
    IBM_PLEX_SANS(
        R.string.font_ibm_plex_sans,
        R.layout.widget_date_ibm_plex_sans,
        R.layout.widget_date_ibm_plex_sans_no_shadow,
    ),
    GOOGLE_SANS(
        R.string.font_google_sans,
        R.layout.widget_date_google_sans,
        R.layout.widget_date_google_sans_no_shadow,
    ),
    SOURCE_SANS(
        R.string.font_source_sans,
        R.layout.widget_date_source_sans,
        R.layout.widget_date_source_sans_no_shadow,
    ),
    JOST(
        R.string.font_jost,
        R.layout.widget_date_jost,
        R.layout.widget_date_jost_no_shadow,
    ),
    NUNITO_SANS(
        R.string.font_nunito_sans,
        R.layout.widget_date_nunito_sans,
        R.layout.widget_date_nunito_sans_no_shadow,
    ),
}

enum class Alignment(val label: Int, val gravity: Int) {
    START(R.string.align_start, Gravity.START),
    CENTER(R.string.align_center, Gravity.CENTER_HORIZONTAL),
    END(R.string.align_end, Gravity.END),
}

data class WidgetSettings(
    /** Date pattern; empty means the system's own order for the current locale. */
    val pattern: String,
    val font: WidgetFont = WidgetFont.SYSTEM,
    val sizeSp: Int = 24,
    val color: WidgetColor = WidgetColor.WHITE,
    val alignment: Alignment = Alignment.CENTER,
) {
    fun resolvePattern(context: Context): String = pattern.ifEmpty { systemPattern(context) }

    fun save(context: Context, widgetId: Int) {
        prefs(context).edit()
            .putString("pattern_$widgetId", pattern)
            .putString("font_$widgetId", font.name)
            .putInt("size_$widgetId", sizeSp)
            .putString("color_$widgetId", color.name)
            .putString("alignment_$widgetId", alignment.name)
            .apply()
    }

    companion object {
        private fun prefs(context: Context) =
            context.getSharedPreferences("widgets", Context.MODE_PRIVATE)

        fun systemPattern(context: Context): String =
            DateFormat.getBestDateTimePattern(
                context.resources.configuration.locales[0], "EEEEMMMMd"
            )

        fun load(context: Context, widgetId: Int): WidgetSettings {
            val prefs = prefs(context)
            val defaults = WidgetSettings(context.getString(R.string.default_pattern))
            val font = prefs.getString("font_$widgetId", null)
            val color = prefs.getString("color_$widgetId", null)
            val alignment = prefs.getString("alignment_$widgetId", null)
            return WidgetSettings(
                pattern = prefs.getString("pattern_$widgetId", null) ?: defaults.pattern,
                font = WidgetFont.entries.find { it.name == font } ?: defaults.font,
                sizeSp = prefs.getInt("size_$widgetId", defaults.sizeSp),
                color = WidgetColor.entries.find { it.name == color } ?: defaults.color,
                alignment = Alignment.entries.find { it.name == alignment } ?: defaults.alignment,
            )
        }

        fun delete(context: Context, widgetId: Int) {
            prefs(context).edit()
                .remove("pattern_$widgetId")
                .remove("font_$widgetId")
                .remove("size_$widgetId")
                .remove("color_$widgetId")
                .remove("alignment_$widgetId")
                .apply()
        }
    }
}
