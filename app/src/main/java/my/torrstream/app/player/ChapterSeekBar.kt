package my.torrstream.app.player

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatSeekBar

/** Draws chapter ticks on the seek bar itself; it never participates in layout or focus. */
class ChapterSeekBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : AppCompatSeekBar(context, attrs) {
    private val density = resources.displayMetrics.density
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 2f * density
    }
    private var positionsMs: List<Long> = emptyList()
    private var durationMs = 0L
    private var markerColor = HudStyle.DEFAULT_FOCUS_COLOR

    fun setMarkers(positions: List<Long>, duration: Long, color: Int) {
        if (positionsMs == positions && durationMs == duration && markerColor == color) return
        positionsMs = positions.distinct().sorted()
        durationMs = duration
        markerColor = color
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (durationMs <= 0L || positionsMs.isEmpty()) return
        val bounds = progressDrawable?.bounds ?: return
        val trackWidth = bounds.width().toFloat()
        if (trackWidth <= 0f) return
        markerPaint.color = markerColor
        markerPaint.alpha = 220
        val centerY = bounds.exactCenterY()
        val halfHeight = 4f * density
        positionsMs.forEach { position ->
            if (position <= 0L || position >= durationMs) return@forEach
            val x = bounds.left + trackWidth * (position.toDouble() / durationMs).toFloat()
            canvas.drawLine(x, centerY - halfHeight, x, centerY + halfHeight, markerPaint)
        }
    }
}
