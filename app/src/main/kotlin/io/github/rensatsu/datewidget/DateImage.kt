package io.github.rensatsu.datewidget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.TypedValue
import kotlin.math.ceil

/** Draws one line of text in a bundled font. */
class DateImage(context: Context, text: CharSequence, fontRes: Int, sizeSp: Int) {
    private val metrics = context.resources.displayMetrics
    private val paint = TextPaint(TextPaint.ANTI_ALIAS_FLAG or TextPaint.SUBPIXEL_TEXT_FLAG).apply {
        typeface = context.resources.getFont(fontRes)
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp.toFloat(), metrics)
    }

    // Widgets have a bitmap memory limit, so a long custom pattern must not grow without bounds.
    private val line = TextUtils.ellipsize(
        text, paint, maxOf(metrics.widthPixels, metrics.heightPixels).toFloat(), TextUtils.TruncateAt.END
    )
    private val layout = StaticLayout.Builder
        .obtain(line, 0, line.length, paint, ceil(Layout.getDesiredWidth(line, paint)).toInt())
        .setMaxLines(1)
        .build()

    /** White, to be tinted by the launcher. */
    fun text(): Bitmap = draw(0f) { color = Color.WHITE }

    /** Matches the shadow in the WidgetDate.Shadow style. */
    fun shadow(): Bitmap = draw(SHADOW_DY) {
        color = SHADOW_COLOR
        maskFilter = BlurMaskFilter(SHADOW_RADIUS, BlurMaskFilter.Blur.NORMAL)
    }

    private fun draw(dy: Float, style: TextPaint.() -> Unit): Bitmap {
        val bitmap = Bitmap.createBitmap(
            metrics,
            layout.width + 2 * PADDING,
            layout.height + 2 * PADDING,
            Bitmap.Config.ARGB_8888,
        )
        paint.maskFilter = null
        paint.style()
        Canvas(bitmap).apply {
            translate(PADDING.toFloat(), PADDING + dy)
            layout.draw(this)
        }
        return bitmap
    }

    private companion object {
        const val SHADOW_COLOR = 0x99000000.toInt()
        const val SHADOW_RADIUS = 6f
        const val SHADOW_DY = 2f

        /** Room for the shadow, in pixels like the shadow itself. */
        const val PADDING = 8
    }
}
