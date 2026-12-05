package com.semesthaabdufathi.mahasigma.presentation.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.semesthaabdufathi.mahasigma.R
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Lencana avatar berbentuk lingkaran bergerigi (scalloped badge) yang digambar
 * menggunakan persamaan gelombang pada Canvas Path, berisi inisial teks di tengahnya.
 */
class ScallopedAvatarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var initials: String = "MS"

    private val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.accent_mint)
    }

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = resources.displayMetrics.density * 1.5f
        color = ContextCompat.getColor(context, R.color.dark_primary)
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.dark_primary)
        textAlign = Paint.Align.CENTER
        typeface = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_extrabold)
            ?: Typeface.DEFAULT_BOLD
    }

    private val scallopedPath = Path()

    /** Mengatur teks inisial secara langsung (maksimal 2 karakter). */
    fun setInitials(value: String) {
        initials = value.trim().take(2).uppercase().ifEmpty { "MS" }
        invalidate()
    }

    /** Mengambil inisial otomatis dari nama lengkap (mis. "Semestha Abdu" -> "SA"). */
    fun setName(fullName: String) {
        val parts = fullName.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
        val extracted = when {
            parts.isEmpty() -> "MS"
            parts.size == 1 -> parts[0].take(2)
            else -> "${parts[0].first()}${parts[1].first()}"
        }
        setInitials(extracted)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val cx = w / 2f
        val cy = h / 2f
        val outerRadius = (min(w, h) / 2f) - borderPaint.strokeWidth
        val waveAmplitude = outerRadius * 0.085f
        val baseRadius = outerRadius - waveAmplitude
        val lobeCount = 12
        val steps = 180

        scallopedPath.reset()
        for (i in 0..steps) {
            val theta = (2.0 * Math.PI * i) / steps
            val radius = baseRadius + waveAmplitude * cos(lobeCount * theta).toFloat()
            val x = cx + radius * cos(theta).toFloat()
            val y = cy + radius * sin(theta).toFloat()
            if (i == 0) {
                scallopedPath.moveTo(x, y)
            } else {
                scallopedPath.lineTo(x, y)
            }
        }
        scallopedPath.close()

        canvas.drawPath(scallopedPath, badgePaint)
        canvas.drawPath(scallopedPath, borderPaint)

        textPaint.textSize = outerRadius * 0.72f
        val textY = cy - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText(initials, cx, textY, textPaint)
    }
}