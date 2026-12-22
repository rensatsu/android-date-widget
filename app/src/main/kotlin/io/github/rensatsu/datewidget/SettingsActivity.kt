package io.github.rensatsu.datewidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateFormat
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import java.util.Date

class SettingsActivity : Activity() {

    private val format by lazy { findViewById<Spinner>(R.id.format) }
    private val customPattern by lazy { findViewById<EditText>(R.id.custom_pattern) }
    private val font by lazy { findViewById<Spinner>(R.id.font) }
    private val size by lazy { findViewById<SeekBar>(R.id.size) }
    private val color by lazy { findViewById<Spinner>(R.id.color) }
    private val alignment by lazy { findViewById<Spinner>(R.id.alignment) }

    /** Presets, with "" for the system default. The spinner has one extra "custom" row at the end. */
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
        val today = Date()
        format.setItems(patterns.map { pattern ->
            if (pattern.isEmpty()) {
                val example = DateFormat.format(WidgetSettings.systemPattern(this), today)
                getString(R.string.format_system, example)
            } else {
                DateFormat.format(pattern, today).toString()
            }
        } + getString(R.string.format_custom))
        font.setItems(WidgetFont.entries.map { getString(it.label) })
        color.setItems(WidgetColor.entries.map { getString(it.label) })
        alignment.setItems(Alignment.entries.map { getString(it.label) })

        // After a rotation the views restore their own state, which overrides this.
        val saved = WidgetSettings.load(this, widgetId)
        val preset = patterns.indexOf(saved.pattern)
        format.setSelection(if (preset >= 0) preset else patterns.size)
        customPattern.setText(saved.pattern.ifEmpty { patterns.first() })
        font.setSelection(saved.font.ordinal)
        size.progress = saved.sizeSp
        color.setSelection(saved.color.ordinal)
        alignment.setSelection(saved.alignment.ordinal)

        val onSelect = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) = refresh()
            override fun onNothingSelected(p: AdapterView<*>?) = Unit
        }
        listOf(format, font, color, alignment).forEach { it.onItemSelectedListener = onSelect }
        size.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) = refresh()
            override fun onStartTrackingTouch(bar: SeekBar?) = Unit
            override fun onStopTrackingTouch(bar: SeekBar?) = Unit
        })
        customPattern.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: Editable?) = refresh()
        })

        findViewById<Button>(R.id.save).setOnClickListener {
            current().save(this, widgetId)
            DateWidgetProvider().onUpdate(
                this, AppWidgetManager.getInstance(this), intArrayOf(widgetId)
            )
            setResult(RESULT_OK, result)
            finish()
        }
        refresh()
    }

    private fun current() = WidgetSettings(
        pattern = patterns.getOrNull(format.selectedItemPosition)
            ?: customPattern.text.toString().trim().ifEmpty { patterns.first() },
        font = WidgetFont.entries[font.selectedItemPosition],
        sizeSp = size.progress,
        color = WidgetColor.entries[color.selectedItemPosition],
        alignment = Alignment.entries[alignment.selectedItemPosition],
    )

    private fun refresh() {
        val isCustom = format.selectedItemPosition == patterns.size
        customPattern.visibility = if (isCustom) View.VISIBLE else View.GONE
        findViewById<TextView>(R.id.size_label).text = getString(R.string.text_size, size.progress)

        val preview = findViewById<FrameLayout>(R.id.preview)
        preview.removeAllViews()
        preview.addView(
            DateWidgetProvider.buildViews(this, current(), clickable = false).apply(this, preview)
        )
    }

    private fun Spinner.setItems(items: List<String>) {
        adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, items).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }
}
