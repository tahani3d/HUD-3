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
import kotlin.math.min

class HudView(context: Context, private val overlayMode: Boolean = false) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val cyan = 0xFF18DFFF.toInt()
    private val white = 0xFFFFFFFF.toInt()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (overlayMode) canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
        else canvas.drawColor(0xFF02060B.toInt())
        if (NavState.mirror) canvas.save().also { canvas.scale(-1f, 1f, width / 2f, height / 2f) }
        drawDashboard(canvas)
        if (NavState.mirror) canvas.restore()
    }

    private fun drawDashboard(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val unit = min(w, h)
        if (overlayMode) {
            paint.style = Paint.Style.FILL
            paint.color = 0xE802060B.toInt()
            canvas.drawRoundRect(RectF(4f, 4f, w - 4f, h - 4f), 18f, 18f, paint)
        }
        val compact = h < w
        val streetSize = (unit * if (overlayMode) 0.105f else 0.13f).coerceAtLeast(26f)
        val streetY = if (compact) h * 0.16f else h * 0.12f
        drawPersianStreet(canvas, NavState.street, w * 0.5f, streetY, streetSize, w * 0.94f)

        val arrowCenterY = if (compact) h * 0.59f else h * 0.56f
        val arrowWidth = min(w * 0.94f, h * if (overlayMode) 0.82f else 0.88f)
        val arrowHeight = min(h * if (overlayMode) 0.72f else 0.76f, arrowWidth * 1.25f)
        drawTurnArrow(canvas, w * 0.5f, arrowCenterY, arrowWidth, arrowHeight, NavState.turn)
    }

    private fun drawTurnArrow(canvas: Canvas, cx: Float, cy: Float, width: Float, height: Float, turn: String) {
        val path = Path()
        val left = cx - width * 0.43f
        val right = cx + width * 0.43f
        val top = cy - height * 0.43f
        val bottom = cy + height * 0.43f
        val shaft = width * 0.22f
        val head = width * 0.42f
        when (turn) {
            "LEFT" -> {
                path.moveTo(right - shaft * 0.5f, bottom)
                path.lineTo(right - shaft * 0.5f, cy)
                path.quadTo(right - shaft * 0.5f, top, cx - head * 0.45f, top)
                path.lineTo(left + head * 0.55f, top)
                path.lineTo(left + head * 0.55f, top - height * 0.02f)
                path.lineTo(left, top + height * 0.18f)
                path.lineTo(left + head * 0.55f, top + height * 0.38f)
                path.lineTo(left + head * 0.55f, top + height * 0.24f)
                path.lineTo(cx - head * 0.35f, top + height * 0.24f)
            }
            "RIGHT" -> {
                path.moveTo(left + shaft * 0.5f, bottom)
                path.lineTo(left + shaft * 0.5f, cy)
                path.quadTo(left + shaft * 0.5f, top, cx + head * 0.45f, top)
                path.lineTo(right - head * 0.55f, top)
                path.lineTo(right - head * 0.55f, top - height * 0.02f)
                path.lineTo(right, top + height * 0.18f)
                path.lineTo(right - head * 0.55f, top + height * 0.38f)
                path.lineTo(right - head * 0.55f, top + height * 0.24f)
                path.lineTo(cx + head * 0.35f, top + height * 0.24f)
            }
            "UTURN", "ROUNDABOUT" -> {
                val bounds = RectF(cx - width * 0.36f, cy - height * 0.40f, cx + width * 0.36f, cy + height * 0.40f)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = width * 0.20f
                paint.strokeCap = Paint.Cap.ROUND
                paint.color = cyan
                paint.setShadowLayer(width * 0.12f, 0f, 0f, cyan)
                canvas.drawArc(bounds, 35f, 290f, false, paint)
                paint.clearShadowLayer()
                return
            }
            else -> {
                path.moveTo(cx, bottom)
                path.lineTo(cx, top + height * 0.27f)
                path.lineTo(cx - width * 0.34f, top + height * 0.58f)
                path.moveTo(cx, top + height * 0.27f)
                path.lineTo(cx + width * 0.34f, top + height * 0.58f)
            }
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = (width * 0.22f).coerceAtLeast(24f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.color = cyan
        paint.setShadowLayer((width * 0.15f).coerceAtLeast(22f), 0f, 0f, cyan)
        canvas.drawPath(path, paint)
        paint.clearShadowLayer()
        paint.strokeWidth = (width * 0.055f).coerceAtLeast(7f)
        paint.color = 0xFFBDF8FF.toInt()
        canvas.drawPath(path, paint)
    }

    private fun drawPersianStreet(canvas: Canvas, text: String, x: Float, y: Float, size: Float, maxWidth: Float) {
        val value = text.filter { it in '\u0600'..'\u06FF' || it == ' ' || it == '‌' }
            .trim().take(55)
        if (value.isEmpty()) return
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG)
        tp.color = white
        tp.textSize = size
        tp.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        tp.setShadowLayer(7f, 0f, 0f, cyan)
        val widthPx = maxWidth.toInt().coerceAtLeast(1)
        val layout = StaticLayout.Builder.obtain(value, 0, value.length, tp, widthPx)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x - widthPx / 2f, y - layout.getLineBaseline(0))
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
