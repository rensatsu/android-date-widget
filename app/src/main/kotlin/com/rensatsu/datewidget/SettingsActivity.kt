package com.rensatsu.datewidget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.text.format.DateFormat
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.slider.Slider
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.Date

class SettingsActivity : AppCompatActivity() {

    private val customPattern by lazy { findViewById<TextInputEditText>(R.id.custom_pattern) }
    private val size by lazy { findViewById<Slider>(R.id.size) }
    private val alignment by lazy { findViewById<MaterialButtonToggleGroup>(R.id.alignment) }

    /** In the order of [Alignment]. */
    private val alignmentButtons = listOf(R.id.align_start, R.id.align_center, R.id.align_end)

    // Selected rows of the dropdowns, which only hold text themselves.
    private var formatIndex = 0
    private var fontIndex = 0
    private var colorIndex = 0

    /** Rows of the font dropdown, which depend on the pattern. */
    private var shownFonts = emptyList<WidgetFont>()

    /** Presets, with "" for the system default. The dropdown has one extra "custom" row at the end. */
    private val patterns by lazy {
        listOf(
            getString(R.string.default_pattern),
            "EEE, MMM d",
            "EEEE, d MMMM",
            "EEE, d MMM",
            "MMMM d, yyyy",
            "d MMMM yyyy",
            "yyyy-MM-dd",
            "",
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        // Backing out while placing the widget must cancel the placement.
        setResult(RESULT_CANCELED, result)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            view.updatePadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        // After a rotation the other views restore their own state, which overrides this.
        val saved = WidgetSettings.load(this, widgetId)
        val preset = patterns.indexOf(saved.pattern)
        formatIndex = savedInstanceState?.getInt(STATE_FORMAT)
            ?: if (preset >= 0) preset else patterns.size
        fontIndex = savedInstanceState?.getInt(STATE_FONT) ?: saved.font.ordinal
        colorIndex = savedInstanceState?.getInt(STATE_COLOR) ?: saved.color.ordinal
        customPattern.setText(saved.pattern.ifEmpty { patterns.first() })
        size.value = saved.sizeSp.toFloat().coerceIn(size.valueFrom, size.valueTo)
        alignment.check(alignmentButtons[saved.alignment.ordinal])

        val today = Date()
        val formats = patterns.map { pattern ->
            if (pattern.isEmpty()) {
                val example = DateFormat.format(WidgetSettings.systemPattern(this), today)
                getString(R.string.format_system, example)
            } else {
                DateFormat.format(pattern, today).toString()
            }
        } + getString(R.string.format_custom)
        setUpDropdown(R.id.format, formats, formatIndex) { formatIndex = it }
        setUpDropdown(R.id.color, WidgetColor.entries.map { getString(it.label) }, colorIndex) {
            colorIndex = it
        }
        customPattern.doAfterTextChanged { refresh() }
        size.addOnChangeListener { _, _, _ -> refresh() }
        alignment.addOnButtonCheckedListener { _, _, isChecked -> if (isChecked) refresh() }

        findViewById<View>(R.id.save).setOnClickListener {
            current().save(this, widgetId)
            DateWidgetProvider().onUpdate(
                this, AppWidgetManager.getInstance(this), intArrayOf(widgetId)
            )
            setResult(RESULT_OK, result)
            finish()
        }
        refresh()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_FORMAT, formatIndex)
        outState.putInt(STATE_FONT, fontIndex)
        outState.putInt(STATE_COLOR, colorIndex)
    }

    private fun current() = WidgetSettings(
        pattern = patterns.getOrNull(formatIndex)
            ?: customPattern.text.toString().trim().ifEmpty { patterns.first() },
        font = WidgetFont.entries[fontIndex],
        sizeSp = size.value.toInt(),
        color = WidgetColor.entries[colorIndex],
        alignment = Alignment.entries[
            alignmentButtons.indexOf(alignment.checkedButtonId).coerceAtLeast(0)
        ],
    )

    private fun refresh() {
        val settings = current()
        findViewById<View>(R.id.custom_pattern_layout).isVisible = formatIndex == patterns.size
        findViewById<TextView>(R.id.size_label).text =
            getString(R.string.text_size, settings.sizeSp)
        refreshFonts(settings)

        val preview = findViewById<FrameLayout>(R.id.preview)
        preview.removeAllViews()
        // Not the activity: AppCompat would swap in its own views, which RemoteViews rejects.
        preview.addView(
            DateWidgetProvider.buildViews(this, settings, clickable = false)
                .apply(applicationContext, preview)
        )
    }

    /**
     * Offers only the fonts that work with the pattern. [fontIndex] keeps the user's choice, so it
     * comes back once the pattern allows it again.
     */
    private fun refreshFonts(settings: WidgetSettings) {
        val fonts = settings.availableFonts
        if (fonts == shownFonts) return
        shownFonts = fonts
        val selected = fonts.indexOf(settings.effectiveFont)
        setUpDropdown(R.id.font, fonts.map { getString(it.label) }, selected) {
            fontIndex = fonts[it].ordinal
        }
        findViewById<TextInputLayout>(R.id.font_layout).helperText =
            if (fonts.size < WidgetFont.entries.size) getString(R.string.font_time_hint) else null
    }

    private fun setUpDropdown(
        id: Int,
        items: List<String>,
        selected: Int,
        onSelect: (Int) -> Unit,
    ) {
        findViewById<MaterialAutoCompleteTextView>(id).apply {
            setSimpleItems(items.toTypedArray())
            setText(items[selected], false)
            setOnItemClickListener { _, _, position, _ ->
                onSelect(position)
                refresh()
            }
        }
    }

    private companion object {
        const val STATE_FORMAT = "format"
        const val STATE_FONT = "font"
        const val STATE_COLOR = "color"
    }
}
