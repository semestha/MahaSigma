package com.semesthaabdufathi.mahasigma.presentation.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.semesthaabdufathi.mahasigma.R

/**
 * Komponen placeholder Shimmer buatan sendiri menggunakan ValueAnimator dan LinearGradient
 * untuk menggantikan indikator loading standar tanpa memerlukan dependensi library eksternal.
 */
class ShimmerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val baseColor = ContextCompat.getColor(context, R.color.dark_primary)
    private val midGlowColor = ColorUtils.blendARGB(baseColor, Color.WHITE, 0.14f)
    private val highlightColor = ColorUtils.blendARGB(
        baseColor,
        ContextCompat.getColor(context, R.color.accent_mint),
        0.32f
    )
    private val cornerRadius = resources.getDimension(R.dimen.radius_card_list)

    private val shimmerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val clipPath = Path()
    private val boundsRect = RectF()
    private val shaderMatrix = Matrix()
    private var gradientShader: LinearGradient? = null
    private var translateFraction = -1f

    private val shimmerAnimator = ValueAnimator.ofFloat(-1f, 2f).apply {
        duration = 900L
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.RESTART
        interpolator = LinearInterpolator()
        addUpdateListener { animation ->
            translateFraction = animation.animatedValue as Float
            invalidate()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            boundsRect.set(0f, 0f, w.toFloat(), h.toFloat())
            clipPath.reset()
            clipPath.addRoundRect(boundsRect, cornerRadius, cornerRadius, Path.Direction.CW)

            gradientShader = LinearGradient(
                0f,
                0f,
                w * 0.85f,
                h * 0.35f,
                intArrayOf(baseColor, midGlowColor, highlightColor, midGlowColor, baseColor),
                floatArrayOf(0.08f, 0.34f, 0.50f, 0.66f, 0.92f),
                Shader.TileMode.CLAMP
            )
            shimmerPaint.shader = gradientShader
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val shader = gradientShader ?: return
        val w = width.toFloat()
        if (w <= 0f) return

        shaderMatrix.setTranslate(w * translateFraction, 0f)
        shader.setLocalMatrix(shaderMatrix)

        canvas.save()
        canvas.clipPath(clipPath)
        canvas.drawRect(boundsRect, shimmerPaint)
        canvas.restore()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!shimmerAnimator.isRunning) {
            shimmerAnimator.start()
        }
    }

    override fun onDetachedFromWindow() {
        shimmerAnimator.cancel()
        super.onDetachedFromWindow()
    }
}
