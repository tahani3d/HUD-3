package com.tahani3d.hud3

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.view.MotionEvent
import android.view.View
import java.util.Locale
import kotlin.math.min

class HudView(context: Context, private val overlayMode: Boolean = false) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val cyan = 0xFF18DFFF.toInt()
    private val white = 0xFFFFFFFF.toInt()
    private val muted = 0xFF9AB4C8.toInt()
    private val green = 0xFF53F0B8.toInt()
    private val orange = 0xFFFFC45C.toInt()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (overlayMode) {
            canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
        } else {
            canvas.drawColor(0xFF02060B.toInt())
        }
        if (NavState.mirror) {
            canvas.save()
            canvas.scale(-1f, 1f, width / 2f, height / 2f)
        }
        drawDashboard(canvas)
        if (NavState.mirror) canvas.restore()
    }

    private fun drawDashboard(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val unit = min(w, h)
        if (w <= 0f || h <= 0f) return

        if (overlayMode) {
            paint.style = Paint.Style.FILL
            paint.color = 0xE802060B.toInt()
            canvas.drawRoundRect(RectF(5f, 5f, w - 5f, h - 5f), 18f, 18f, paint)
        }

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = 0xFF16445A.toInt()
        canvas.drawRoundRect(RectF(7f, 7f, w - 7f, h - 7f), 18f, 18f, paint)

        val compact = h < w
        val topY = if (compact) h * 0.18f else h * 0.13f
        val streetSize = (unit * if (overlayMode) 0.075f else 0.105f).coerceAtLeast(22f)
        drawText(canvas, NavState.street, w * 0.5f, topY, streetSize, white, true, Paint.Align.CENTER, w * 0.90f)

        val arrowCenterY = if (compact) h * 0.57f else h * 0.55f
        val arrowSize = min(w * 0.78f, h * if (overlayMode) 0.52f else 0.53f)
        drawTurnArrow(canvas, w * 0.5f, arrowCenterY, arrowSize, NavState.turn)

        val speed = String.format(Locale.US, "%.0f", NavState.speedKmh.coerceAtLeast(0f))
        val bottomY = h * 0.91f
        val footerSize = (unit * if (overlayMode) 0.055f else 0.075f).coerceAtLeast(17f)
        drawText(canvas, NavState.instruction, w * 0.5f, bottomY, footerSize, white, true, Paint.Align.CENTER, w * 0.90f)
        drawText(canvas, speed + " km/h", w * 0.08f, h * 0.94f, (unit * 0.052f).coerceAtLeast(15f), cyan, true)
        drawText(canvas, NavState.distance, w * 0.92f, h * 0.94f, (unit * 0.052f).coerceAtLeast(15f), orange, true, Paint.Align.RIGHT)
        paint.style = Paint.Style.FILL
        paint.color = if (NavState.hasNavigation) green else muted
        canvas.drawCircle(w - 18f, 18f, 5f, paint)
    }

    private fun drawTurnArrow(canvas: Canvas, cx: Float, cy: Float, size: Float, turn: String) {
        val path = Path()
        val direction = when (turn) {
            "LEFT" -> -1f
            "RIGHT" -> 1f
            "UTURN" -> 2f
            "ROUNDABOUT" -> 3f
            else -> 0f
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = (size * 0.105f).coerceAtLeast(9f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.color = cyan
        paint.setShadowLayer((size * 0.075f).coerceAtLeast(12f), 0f, 0f, cyan)
        if (direction == 0f) {
            path.moveTo(cx, cy + size * 0.43f)
            path.lineTo(cx, cy - size * 0.40f)
            path.moveTo(cx - size * 0.30f, cy - size * 0.10f)
            path.lineTo(cx, cy - size * 0.43f)
            path.lineTo(cx + size * 0.30f, cy - size * 0.10f)
        } else if (direction == -1f || direction == 1f) {
            val sign = direction
            path.moveTo(cx - sign * size * 0.38f, cy + size * 0.42f)
            path.lineTo(cx - sign * size * 0.38f, cy - size * 0.02f)
            path.lineTo(cx + sign * size * 0.18f, cy - size * 0.02f)
            path.moveTo(cx - sign * size * 0.12f, cy - size * 0.32f)
            path.lineTo(cx + sign * size * 0.22f, cy - size * 0.02f)
            path.lineTo(cx - sign * size * 0.12f, cy + size * 0.25f)
        } else {
            val rect = RectF(cx - size * 0.42f, cy - size * 0.42f, cx + size * 0.42f, cy + size * 0.42f)
            path.addArc(rect, 210f, if (direction == 2f) 290f else 260f)
            path.moveTo(cx + size * 0.18f, cy - size * 0.42f)
            path.lineTo(cx + size * 0.44f, cy - size * 0.45f)
            path.lineTo(cx + size * 0.39f, cy - size * 0.16f)
        }
        canvas.drawPath(path, paint)
        paint.clearShadowLayer()
        paint.strokeWidth = (size * 0.045f).coerceAtLeast(4f)
        paint.color = 0xFFBDF8FF.toInt()
        canvas.drawPath(path, paint)
    }

    private fun drawText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        bold: Boolean,
        align: Paint.Align = Paint.Align.LEFT,
        requestedWidth: Float = width * 0.82f
    ) {
        val displayText = text.take(90)
        if (displayText.isEmpty()) return
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
        textPaint.color = color
        textPaint.textSize = size.coerceAtLeast(12f)
        textPaint.typeface = if (bold) android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD) else android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        textPaint.setShadowLayer(5f, 0f, 0f, color)
        val maxWidth = requestedWidth.toInt().coerceAtLeast(1)
        val layout = StaticLayout.Builder.obtain(displayText, 0, displayText.length, textPaint, maxWidth)
            .setAlignment(if (align == Paint.Align.CENTER) Layout.Alignment.ALIGN_CENTER else if (align == Paint.Align.RIGHT) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL)
            .setIncludePad(false)
            .build()
        val drawX = when (align) {
            Paint.Align.CENTER -> x - maxWidth / 2f
            Paint.Align.RIGHT -> x - maxWidth
            else -> x
        }
        canvas.save()
        canvas.translate(drawX, y - layout.getLineBaseline(0))
        layout.draw(canvas)
        canvas.restore()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP && event.x < 90f && event.y < 90f) {
            NavState.mirror = !NavState.mirror
            invalidate()
        }
        return true
    }
}
