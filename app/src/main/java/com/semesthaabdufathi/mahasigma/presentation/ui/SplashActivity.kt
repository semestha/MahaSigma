package com.semesthaabdufathi.mahasigma.presentation.ui

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.view.animation.DecelerateInterpolator
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.semesthaabdufathi.mahasigma.MainActivity
import com.semesthaabdufathi.mahasigma.R
import com.semesthaabdufathi.mahasigma.databinding.ActivitySplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val basePadding = resources.getDimensionPixelSize(R.dimen.spacing_screen)
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootSplash) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                basePadding + systemBars.left,
                basePadding + systemBars.top,
                basePadding + systemBars.right,
                basePadding + systemBars.bottom
            )
            insets
        }

        val enterAnim = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
        binding.tvWordmark.startAnimation(enterAnim)
        binding.tvSplashSubtitle.startAnimation(enterAnim)

        val splashDurationMs = 2400L

        ObjectAnimator.ofInt(binding.progressSplash, "progress", 0, 100).apply {
            duration = splashDurationMs - 150L
            interpolator = DecelerateInterpolator()
            start()
        }

        lifecycleScope.launch {
            delay(splashDurationMs)
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            finish()
        }
    }
}