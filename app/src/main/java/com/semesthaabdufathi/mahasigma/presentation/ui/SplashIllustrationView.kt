package com.semesthaabdufathi.mahasigma.presentation.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.CornerPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import androidx.core.content.ContextCompat
import com.semesthaabdufathi.mahasigma.R
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Animasi Splash Screen yang memecah komponen utama logo MahaSigma:
 * 1. Latar squircle gelap (#0D1F1D)
 * 2. Huruf Sigma kapital tebal (#40FFDD)
 * 3. Topi toga mahasiswa putih (#FFFFFF) yang mendarat di atas Sigma
 * 4. Kancing & rumbai toga (#40FFDD) yang berayun seperti bandul
 */
class SplashIllustrationView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val darkColor = ContextCompat.getColor(context, R.color.dark_primary)
    private val mintColor = ContextCompat.getColor(context, R.color.accent_mint)
    private val pastelColor = ContextCompat.getColor(context, R.color.pastel_mint_splash)
    private val tealColor = ContextCompat.getColor(context, R.color.accent_teal)
    private val whiteColor = ContextCompat.getColor(context, R.color.white)

    private val squirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = darkColor
    }

    private val sigmaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = mintColor
    }

    private val togaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = whiteColor
    }

    private val togaCutoutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        color = darkColor
    }

    private val tasselButtonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = mintColor
    }

    private val tasselCordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = mintColor
    }

    private val dotMintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = mintColor
    }

    private val dotTealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = tealColor
    }

    private val dotPastelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = pastelColor
    }

    private val squircleRect = RectF()
    private val sigmaPath = Path()
    private val crownPath = Path()
    private val boardPath = Path()
    private val tasselCordPath = Path()
    private val tasselBellPath = Path()

    // Progres animasi masuk (0f -> 1f)
    private var badgeScale = 0.78f
    private var sigmaEnterProgress = 0f
    private var togaEnterProgress = 0f

    // Fase animasi gerak berkelanjutan (0 -> 2*PI)
    private var idlePhase = 0f

    private val badgeAnimator = ValueAnimator.ofFloat(0.78f, 1f).apply {
        duration = 550L
        interpolator = OvershootInterpolator(1.2f)
        addUpdateListener {
            badgeScale = it.animatedValue as Float
            invalidate()
        }
    }

    private val sigmaAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
        startDelay = 140L
        duration = 620L
        interpolator = DecelerateInterpolator(1.6f)
        addUpdateListener {
            sigmaEnterProgress = it.animatedValue as Float
            invalidate()
        }
    }

    private val togaAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
        startDelay = 340L
        duration = 700L
        interpolator = OvershootInterpolator(1.35f)
        addUpdateListener {
            togaEnterProgress = it.animatedValue as Float
            invalidate()
        }
    }

    private val idleLoopAnimator = ValueAnimator.ofFloat(0f, (2.0 * Math.PI).toFloat()).apply {
        duration = 2200L
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.RESTART
        interpolator = LinearInterpolator()
        addUpdateListener {
            idlePhase = it.animatedValue as Float
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val unit = min(w, h)
        val cx = w / 2f
        val cy = h / 2f

        // 0. Titik partikel aksen kecil di luar squircle
        val floatA = unit * 0.015f * sin(idlePhase)
        val floatB = unit * 0.015f * cos(idlePhase)
        canvas.drawCircle(cx - unit * 0.43f, cy - unit * 0.30f + floatA, unit * 0.018f, dotMintPaint)
        canvas.drawCircle(cx + unit * 0.44f, cy - unit * 0.14f - floatB, unit * 0.015f, dotTealPaint)
        canvas.drawCircle(cx - unit * 0.41f, cy + unit * 0.28f + floatB, unit * 0.020f, dotPastelPaint)

        // 1. Latar Squircle Gelap (#0D1F1D)
        val badgeHalf = unit * 0.37f
        val badgeCorner = unit * 0.19f
        canvas.save()
        canvas.scale(badgeScale, badgeScale, cx, cy)
        squircleRect.set(cx - badgeHalf, cy - badgeHalf, cx + badgeHalf, cy + badgeHalf)
        canvas.drawRoundRect(squircleRect, badgeCorner, badgeCorner, squirclePaint)

        // 2. Huruf Sigma Kapital Tebal (#40FFDD)
        val sigmaAlpha = (sigmaEnterProgress * 255f).toInt().coerceIn(0, 255)
        sigmaPaint.alpha = sigmaAlpha
        sigmaPaint.pathEffect = CornerPathEffect(unit * 0.024f)

        val sigmaSlideY = (1f - sigmaEnterProgress) * (unit * 0.14f)
        val sigmaFloatY = if (sigmaEnterProgress >= 0.98f) unit * 0.008f * sin(idlePhase) else 0f

        canvas.save()
        canvas.translate(cx - unit * 0.02f, cy + unit * 0.06f + sigmaSlideY + sigmaFloatY)
        buildSigmaPath(unit)
        canvas.drawPath(sigmaPath, sigmaPaint)
        canvas.restore()

        // 3. Topi Toga Putih (#FFFFFF) + Garis Pemisah Gelap
        val togaAlpha = (togaEnterProgress.coerceIn(0f, 1f) * 255f).toInt()
        togaPaint.alpha = togaAlpha
        togaPaint.pathEffect = CornerPathEffect(unit * 0.016f)
        togaCutoutPaint.alpha = togaAlpha
        togaCutoutPaint.strokeWidth = unit * 0.013f
        togaCutoutPaint.pathEffect = CornerPathEffect(unit * 0.016f)

        val togaDropY = (1f - togaEnterProgress) * (-unit * 0.22f)
        val togaTilt = -4f + 3.5f * sin(idlePhase)
        val togaAnchorX = cx - unit * 0.01f
        val togaAnchorY = cy - unit * 0.155f + togaDropY + sigmaFloatY

        canvas.save()
        canvas.translate(togaAnchorX, togaAnchorY)
        canvas.rotate(togaTilt)

        // Bagian mahkota bawah topi toga (skullcap)
        buildTogaCrownPath(unit)
        canvas.drawPath(crownPath, togaPaint)
        canvas.drawPath(crownPath, togaCutoutPaint)

        // Bagian papan berlian atas topi toga (mortarboard)
        buildTogaBoardPath(unit)
        canvas.drawPath(boardPath, togaPaint)
        canvas.drawPath(boardPath, togaCutoutPaint)

        // 4. Kancing & Rumbai Toga (#40FFDD) yang berayun lembut
        tasselButtonPaint.alpha = togaAlpha
        tasselCordPaint.alpha = togaAlpha
        tasselCordPaint.strokeWidth = unit * 0.018f
        tasselBellPath.reset()

        val swayAngle = 8f * sin(idlePhase * 1.5f)
        val buttonX = unit * 0.012f
        val buttonY = -unit * 0.042f

        // Titik kancing tengah papan toga
        canvas.drawCircle(buttonX, buttonY, unit * 0.021f, tasselButtonPaint)

        // Tali & bandul rumbai berayun dari poros kancing toga
        canvas.save()
        canvas.translate(buttonX, buttonY)
        canvas.rotate(swayAngle)

        val elbowX = unit * 0.145f
        val elbowY = unit * 0.036f
        val cordEndX = unit * 0.168f
        val cordEndY = unit * 0.145f

        tasselCordPath.reset()
        tasselCordPath.moveTo(0f, 0f)
        tasselCordPath.quadTo(elbowX * 0.85f, elbowY * 0.55f, elbowX, elbowY)
        tasselCordPath.lineTo(cordEndX, cordEndY)
        canvas.drawPath(tasselCordPath, tasselCordPaint)

        // Ujung rumbai (tassel bob) berbentuk lonceng membulat
        val bellTopY = cordEndY - unit * 0.005f
        val bellBotY = cordEndY + unit * 0.072f
        tasselBellPath.moveTo(cordEndX - unit * 0.016f, bellTopY)
        tasselBellPath.lineTo(cordEndX + unit * 0.016f, bellTopY)
        tasselBellPath.lineTo(cordEndX + unit * 0.030f, bellBotY)
        tasselBellPath.lineTo(cordEndX - unit * 0.026f, bellBotY)
        tasselBellPath.close()
        canvas.drawPath(tasselBellPath, tasselButtonPaint)

        canvas.restore()
        canvas.restore()
        canvas.restore()
    }

    /** Membentuk siluet huruf Sigma kapital tebal dengan proporsi mengikuti logo MahaSigma. */
    private fun buildSigmaPath(unit: Float) {
        val left = -unit * 0.165f
        val right = unit * 0.175f
        val top = -unit * 0.175f
        val bottom = unit * 0.185f
        val barThickness = unit * 0.068f
        val serifDip = unit * 0.026f
        val innerLeft = left + unit * 0.095f
        val centerApexX = unit * 0.045f
        val centerInnerApexX = -unit * 0.038f

        sigmaPath.reset()
        // Mulai dari sudut kiri atas
        sigmaPath.moveTo(left, top)
        // Batang atas menuju ujung kanan dengan sedikit lekukan serif bawah
        sigmaPath.lineTo(right, top)
        sigmaPath.lineTo(right, top + barThickness + serifDip)
        sigmaPath.lineTo(right - unit * 0.052f, top + barThickness + serifDip)
        sigmaPath.lineTo(right - unit * 0.052f, top + barThickness)
        // Sisi dalam atas menuju lekuk tengah dalam
        sigmaPath.lineTo(innerLeft, top + barThickness)
        sigmaPath.lineTo(centerApexX, 0f)
        // Sisi dalam bawah menuju batang bawah
        sigmaPath.lineTo(innerLeft, bottom - barThickness)
        sigmaPath.lineTo(right - unit * 0.052f, bottom - barThickness)
        sigmaPath.lineTo(right - unit * 0.052f, bottom - barThickness - serifDip)
        sigmaPath.lineTo(right, bottom - barThickness - serifDip)
        // Sudut kanan bawah & batang bawah
        sigmaPath.lineTo(right, bottom)
        sigmaPath.lineTo(left, bottom)
        sigmaPath.lineTo(left, bottom - barThickness * 0.85f)
        // Lekuk tengah luar kembali ke sudut kiri atas
        sigmaPath.lineTo(centerInnerApexX, 0f)
        sigmaPath.lineTo(left, top + barThickness * 0.85f)
        sigmaPath.close()
    }

    /** Membentuk bagian mahkota bawah topi toga (skullcap). */
    private fun buildTogaCrownPath(unit: Float) {
        val halfW = unit * 0.118f
        val topY = -unit * 0.025f
        val botY = unit * 0.052f

        crownPath.reset()
        crownPath.moveTo(-halfW, topY)
        crownPath.lineTo(halfW, topY)
        crownPath.lineTo(halfW * 0.94f, botY)
        crownPath.quadTo(0f, botY + unit * 0.032f, -halfW * 0.94f, botY)
        crownPath.close()
    }

    /** Membentuk papan berlian atas topi toga (mortarboard). */
    private fun buildTogaBoardPath(unit: Float) {
        val halfW = unit * 0.195f
        val topY = -unit * 0.105f
        val midY = -unit * 0.038f
        val botY = unit * 0.022f

        boardPath.reset()
        boardPath.moveTo(0f, topY)
        boardPath.lineTo(halfW, midY)
        boardPath.lineTo(0f, botY)
        boardPath.lineTo(-halfW, midY)
        boardPath.close()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!badgeAnimator.isStarted) badgeAnimator.start()
        if (!sigmaAnimator.isStarted) sigmaAnimator.start()
        if (!togaAnimator.isStarted) togaAnimator.start()
        if (!idleLoopAnimator.isStarted) idleLoopAnimator.start()
    }

    override fun onDetachedFromWindow() {
        badgeAnimator.cancel()
        sigmaAnimator.cancel()
        togaAnimator.cancel()
        idleLoopAnimator.cancel()
        super.onDetachedFromWindow()
    }
}