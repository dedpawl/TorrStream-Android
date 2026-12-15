package my.torrstream.app.player

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

/** Non-interactive chapter ticks drawn over the built-in seek bar. */
class ChapterMarkersView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {
    private val density = resources.displayMetrics.density
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val markerRect = RectF()
    private var positionsMs: List<Long> = emptyList()
    private var durationMs = 0L
    private var leftPaddingPx = 0
    private var rightPaddingPx = 0
    private var markerColor = HudStyle.DEFAULT_FOCUS_COLOR
    private val trackInsetPx = (3f * density).toInt()
    private val markerWidthPx = 2f * density
    private val markerHeightPx = 9f * density

    fun setSeekBarPadding(left: Int, right: Int) {
        if (leftPaddingPx == left && rightPaddingPx == right) return
        leftPaddingPx = left
        rightPaddingPx = right
        invalidate()
    }

    fun setMarkers(positions: List<Long>, duration: Long, color: Int) {
        if (positionsMs == positions && durationMs == duration && markerColor == color) return
        positionsMs = positions
        durationMs = duration
        markerColor = color
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (durationMs <= 0L || positionsMs.isEmpty()) return
        val left = (leftPaddingPx + trackInsetPx).toFloat()
        val right = (width - rightPaddingPx - trackInsetPx).toFloat()
        val available = right - left
        if (available <= 0f) return
        markerPaint.color = markerColor
        markerPaint.alpha = 220
        val centerY = height / 2f
        val halfWidth = markerWidthPx / 2f
        val halfHeight = markerHeightPx / 2f
        positionsMs.forEach { position ->
            if (position <= 0L || position >= durationMs) return@forEach
            val x = left + available * (position.toDouble() / durationMs).toFloat()
            markerRect.set(x - halfWidth, centerY - halfHeight, x + halfWidth, centerY + halfHeight)
            canvas.drawRoundRect(markerRect, halfWidth, halfWidth, markerPaint)
        }
    }
}
