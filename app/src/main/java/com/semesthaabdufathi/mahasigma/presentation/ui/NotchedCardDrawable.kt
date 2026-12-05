package com.semesthaabdufathi.mahasigma.presentation.ui

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable

/**
 * Custom Drawable berbentuk kartu persegi panjang dengan sudut membulat (20dp)
 * dan potongan cekung (notch cutout) di sudut kanan atas sebagai tempat bersarangnya
 * tombol aksi bulat 40dp. Dirancang flat total (tanpa bayangan).
 */
class NotchedCardDrawable(
    initialColor: Int,
    private val cornerRadiusPx: Float,
    private val notchRadiusPx: Float
) : Drawable() {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = initialColor
    }

    private val cardPath = Path()

    /** Mengubah warna isi kartu secara dinamis (dipakai untuk selang-seling warna di Adapter). */
    fun setCardColor(color: Int) {
        if (paint.color != color) {
            paint.color = color
            invalidateSelf()
        }
    }

    override fun draw(canvas: Canvas) {
        val w = bounds.width().toFloat()
        val h = bounds.height().toFloat()
        if (w <= 0f || h <= 0f) return

        val r = cornerRadiusPx.coerceAtMost(minOf(w, h) / 2f)
        val notch = notchRadiusPx.coerceAtMost(minOf(w - r, h - r))

        cardPath.reset()
        // Mulai dari sisi kiri tepat di bawah lengkungan sudut kiri atas
        cardPath.moveTo(0f, r)
        // Sudut kiri atas
        cardPath.arcTo(0f, 0f, r * 2f, r * 2f, 180f, 90f, false)
        // Garis atas menuju awal potongan notch kanan atas
        cardPath.lineTo(w - notch, 0f)
        // Potongan cekung seperempat lingkaran di sudut kanan atas
        cardPath.arcTo(
            w - notch,
            -notch,
            w + notch,
            notch,
            180f,
            -90f,
            false
        )
        // Garis kanan menuju sudut kanan bawah
        cardPath.lineTo(w, h - r)
        // Sudut kanan bawah
        cardPath.arcTo(w - r * 2f, h - r * 2f, w, h, 0f, 90f, false)
        // Garis bawah menuju sudut kiri bawah
        cardPath.lineTo(r, h)
        // Sudut kiri bawah
        cardPath.arcTo(0f, h - r * 2f, r * 2f, h, 90f, 90f, false)
        cardPath.close()

        canvas.drawPath(cardPath, paint)
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}