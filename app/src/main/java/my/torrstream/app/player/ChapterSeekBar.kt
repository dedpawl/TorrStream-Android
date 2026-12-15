package my.torrstream.app.player

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatSeekBar

/**
 * Draws chapter ticks on the seek bar's real progress track.
 *
 * AbsSeekBar draws its track in a canvas translated by paddingLeft/paddingTop, while this
 * overlay is drawn in view coordinates. The same padding translation and thumb travel range
 * must be applied here or the ticks float above/left of the track and drift from the thumb.
 */
class ChapterSeekBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : AppCompatSeekBar(context, attrs) {
    private val density = resources.displayMetrics.density
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
        strokeWidth = 2f * density
    }
    private val trackBounds = Rect()
    private var positionsMs: List<Long> = emptyList()
    private var durationMs = 0L
    private var markerColor = HudStyle.DEFAULT_FOCUS_COLOR

    fun setMarkers(positions: List<Long>, duration: Long, color: Int) {
        val normalized = positions.distinct().sorted()
        if (positionsMs == normalized && durationMs == duration && markerColor == color) return
        positionsMs = normalized
        durationMs = duration
        markerColor = color
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (durationMs <= 0L || positionsMs.isEmpty()) return

        val track = progressDrawable ?: return
        track.copyBounds(trackBounds)
        val trackWidth = trackBounds.width().toFloat()
        if (trackWidth <= 0f || max <= 0) return

        // AbsSeekBar.setThumbPos() translates the thumb by paddingLeft - thumbOffset and
        // gives it the full inner width plus the thumb's two half-width overhangs. Its centre
        // therefore travels from paddingLeft to paddingLeft + (width - horizontal padding).
        // Use precisely the same coordinate system as the thumb, including SeekBar's integer
        // progress quantisation, so a chapter marker and the thumb centre coincide pixel-for-pixel.
        val left = paddingLeft + trackBounds.left.toFloat()
        val availableWidth = trackWidth
        val centerY = paddingTop + trackBounds.exactCenterY()
        val halfHeight = 4f * density
        markerPaint.color = markerColor
        markerPaint.alpha = 235

        positionsMs.forEach { position ->
            if (position <= 0L || position >= durationMs) return@forEach
            val progress = (position.toDouble() * max.toDouble() / durationMs)
                .toInt().coerceIn(0, max)
            val fraction = progress.toFloat() / max.toFloat()
            val x = left + availableWidth * fraction
            canvas.drawLine(x, centerY - halfHeight, x, centerY + halfHeight, markerPaint)
        }

        // The markers are intentionally drawn above the track but below the thumb. AbsSeekBar
        // normally draws the thumb inside super.onDraw(), so paint it once more at its exact
        // native coordinates to keep the current-position dot visually uninterrupted.
        thumb?.let { drawable ->
            val thumbOffset = (drawable.intrinsicWidth.takeIf { it > 0 }
                ?: drawable.bounds.width()) / 2
            canvas.save()
            canvas.translate((paddingLeft - thumbOffset).toFloat(), paddingTop.toFloat())
            drawable.draw(canvas)
            canvas.restore()
        }
    }
}
