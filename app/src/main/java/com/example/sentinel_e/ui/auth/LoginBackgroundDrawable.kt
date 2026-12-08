package com.example.sentinel_e.ui.auth

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Shader
import android.graphics.drawable.Drawable

/** Figma's four-stop navy-to-white background gradient. */
class LoginBackgroundDrawable : Drawable() {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gradientColors = intArrayOf(
        Color.rgb(22, 59, 114),   // #163B72
        Color.rgb(30, 90, 168),   // #1E5AA8
        Color.rgb(79, 163, 227),  // #4FA3E3
        Color.rgb(247, 249, 252)  // #F7F9FC
    )
    private val gradientStops = floatArrayOf(0f, 0.22f, 0.68f, 1f)

    override fun onBoundsChange(bounds: android.graphics.Rect) {
        paint.shader = LinearGradient(
            0f,
            bounds.top.toFloat(),
            0f,
            bounds.top + bounds.height() * 0.52f,
            gradientColors,
            gradientStops,
            Shader.TileMode.CLAMP
        )
    }

    override fun draw(canvas: Canvas) {
        canvas.drawColor(gradientColors.last())
        canvas.drawRect(bounds, paint)
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) {
        paint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Android")
    override fun getOpacity(): Int = PixelFormat.OPAQUE
}
