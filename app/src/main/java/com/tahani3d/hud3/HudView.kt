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
    private val cyan = 0xFF43D9F5.toInt()
    private val white = 0xFFF3F7FA.toInt()
    private val muted = 0xFF7890A5.toInt()
    private val green = 0xFF53E0B1.toInt()
    private val orange = 0xFFFFB45C.toInt()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (overlayMode) {
            canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
        } else {
            canvas.drawColor(0xFF050A10.toInt())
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
        val compact = min(w, h)
        if (overlayMode) {
            paint.style = Paint.Style.FILL
            paint.color = 0xD9050A10.toInt()
            canvas.drawRoundRect(RectF(8f, 8f, w - 8f, h - 8f), 22f, 22f, paint)
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = 0xFF1B3446.toInt()
        canvas.drawRoundRect(RectF(12f, 12f, w - 12f, h - 12f), 22f, 22f, paint)
        drawText(canvas, "HUD3", 30f, 42f, 16f, cyan, true)
        drawText(canvas, NavState.source, 30f, 64f, 10f, muted, true)
        drawCompass(canvas, w - 76f, 66f, 34f)
        val speed = NavState.speedKmh.coerceAtLeast(0f)
        if (overlayMode) {
            drawText(canvas, String.format(Locale.US, "%.0f", speed), w * 0.22f, h * 0.48f, compact * 0.18f, white, true, Paint.Align.CENTER)
            drawText(canvas, "km/h", w * 0.22f, h * 0.48f + compact * 0.10f, compact * 0.035f, cyan, true, Paint.Align.CENTER)
            val centerX = w * 0.52f
            val centerY = h * 0.56f
            drawTurnArrow(canvas, centerX, centerY, compact * 0.17f, NavState.turn)
            drawText(canvas, NavState.distance, centerX, h * 0.82f, compact * 0.04f, orange, true, Paint.Align.CENTER)
            drawText(canvas, NavState.street, w * 0.76f, h * 0.48f, compact * 0.045f, white, true, Paint.Align.CENTER)
            drawText(canvas, NavState.instruction, w * 0.76f, h * 0.62f, compact * 0.032f, muted, false, Paint.Align.CENTER)
        } else {
            drawText(canvas, String.format(Locale.US, "%.0f", speed), w * 0.5f, h * 0.39f, compact * 0.19f, white, true, Paint.Align.CENTER)
            drawText(canvas, "km/h", w * 0.5f, h * 0.39f + compact * 0.10f, compact * 0.035f, cyan, true, Paint.Align.CENTER)
            val centerX = w * 0.5f
            val centerY = h * 0.69f
            drawTurnArrow(canvas, centerX, centerY - 12f, compact * 0.22f, NavState.turn)
            drawText(canvas, NavState.distance, centerX, centerY + compact * 0.20f, compact * 0.045f, orange, true, Paint.Align.CENTER)
            drawText(canvas, NavState.street, w * 0.5f, h - 58f, compact * 0.045f, white, true, Paint.Align.CENTER)
            drawText(canvas, NavState.instruction, w * 0.5f, h - 30f, compact * 0.032f, muted, false, Paint.Align.CENTER)
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = if (NavState.hasNavigation) green else muted
        canvas.drawCircle(30f, h - 30f, 6f, paint)
        drawText(canvas, if (NavState.hasNavigation) "NAV ACTIVE" else "WAITING FOR MAP", 46f, h - 26f, 10f, muted, true)
    }

    private fun drawCompass(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = 0xFF27465B.toInt()
        canvas.drawCircle(cx, cy, radius, paint)
        val angle = Math.toRadians(NavState.bearing.toDouble() - 90.0)
        val tipX = cx + kotlin.math.cos(angle).toFloat() * radius * 0.72f
        val tipY = cy + kotlin.math.sin(angle).toFloat() * radius * 0.72f
        paint.color = cyan
        paint.strokeWidth = 4f
        canvas.drawLine(cx, cy, tipX, tipY, paint)
        paint.style = Paint.Style.FILL
        canvas.drawCircle(cx, cy, 3f, paint)
        drawText(canvas, "N", cx, cy - radius - 8f, 10f, white, true, Paint.Align.CENTER)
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
        paint.strokeWidth = size * 0.13f
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.color = cyan
        if (direction == 0f) {
            path.moveTo(cx, cy + size * 0.58f)
            path.lineTo(cx, cy - size * 0.45f)
            path.moveTo(cx - size * 0.35f, cy - size * 0.10f)
            path.lineTo(cx, cy - size * 0.48f)
            path.lineTo(cx + size * 0.35f, cy - size * 0.10f)
        } else if (direction == -1f || direction == 1f) {
            val sign = direction
            path.moveTo(cx - sign * size * 0.42f, cy + size * 0.48f)
            path.lineTo(cx - sign * size * 0.42f, cy - size * 0.05f)
            path.lineTo(cx + sign * size * 0.18f, cy - size * 0.05f)
            path.moveTo(cx - sign * size * 0.12f, cy - size * 0.35f)
            path.lineTo(cx + sign * size * 0.22f, cy - size * 0.05f)
            path.lineTo(cx - sign * size * 0.12f, cy + size * 0.25f)
        } else {
            val rect = RectF(cx - size * 0.45f, cy - size * 0.45f, cx + size * 0.45f, cy + size * 0.45f)
            path.addArc(rect, 210f, if (direction == 2f) 290f else 260f)
            path.moveTo(cx + size * 0.18f, cy - size * 0.45f)
            path.lineTo(cx + size * 0.45f, cy - size * 0.48f)
            path.lineTo(cx + size * 0.40f, cy - size * 0.18f)
        }
        canvas.drawPath(path, paint)
    }

    private fun drawText(canvas: Canvas, text: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean, align: Paint.Align = Paint.Align.LEFT) {
        val displayText = text.take(90)
        if (displayText.isEmpty()) return
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
        textPaint.color = color
        textPaint.textSize = size.coerceAtLeast(10f)
        textPaint.typeface = if (bold) android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD) else android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        val widthRatio = if (align == Paint.Align.CENTER && (x < width * 0.32f || x > width * 0.68f)) 0.38f else 0.82f
        val maxWidth = (width * widthRatio).toInt().coerceAtLeast(1)
        val layout = StaticLayout.Builder.obtain(displayText, 0, displayText.length, textPaint, maxWidth)
            .setAlignment(if (align == Paint.Align.CENTER) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL)
            .setIncludePad(false)
            .build()
        val drawX = if (align == Paint.Align.CENTER) x - maxWidth / 2f else x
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
