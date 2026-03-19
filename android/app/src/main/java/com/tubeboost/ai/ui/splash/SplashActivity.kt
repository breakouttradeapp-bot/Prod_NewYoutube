package com.tubeboost.ai.ui.splash

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.tubeboost.ai.R
import com.tubeboost.ai.ads.AdManager
import com.tubeboost.ai.databinding.ActivitySplashBinding
import com.tubeboost.ai.ui.home.HomeActivity
import kotlinx.coroutines.*

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val splashDurationMs = 2500L

    // ✅ Coroutine scope tied to lifecycle (prevents crash)
    private val splashScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            binding = ActivitySplashBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupAnimations()
            preloadAds()
            navigateToHome()

        } catch (e: Exception) {
            e.printStackTrace()
            goToHomeSafe()
        }
    }

    private fun setupAnimations() {
        try {
            val pulseAnim = AnimationUtils.loadAnimation(this, R.anim.pulse)
            binding.ivLogo.startAnimation(pulseAnim)

            val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
            binding.tvAppName.startAnimation(fadeIn)

            binding.tvTagline.alpha = 0f
            binding.tvTagline.animate()
                .alpha(1f)
                .setStartDelay(600)
                .setDuration(800)
                .start()

            animateLoadingDots()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun animateLoadingDots() {
        try {
            val dots = listOf(binding.dot1, binding.dot2, binding.dot3)
            dots.forEachIndexed { index, dot ->
                dot.animate()
                    .alpha(1f)
                    .setStartDelay((index * 300 + 800).toLong())
                    .setDuration(400)
                    .withEndAction {
                        dot.animate()
                            .alpha(0.3f)
                            .setDuration(400)
                            .withEndAction { animateDotRepeat(dot) }
                            .start()
                    }
                    .start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun animateDotRepeat(dot: View) {
        try {
            dot.animate()
                .alpha(1f)
                .setDuration(400)
                .withEndAction {
                    dot.animate()
                        .alpha(0.3f)
                        .setDuration(400)
                        .withEndAction { animateDotRepeat(dot) }
                        .start()
                }.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun preloadAds() {
        try {
            // ✅ Safe Ad loading (prevents crash)
            AdManager.loadInterstitialAd(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun navigateToHome() {
        splashScope.launch {
            try {
                delay(splashDurationMs)
                goToHomeSafe()
            } catch (e: Exception) {
                e.printStackTrace()
                goToHomeSafe()
            }
        }
    }

    // ✅ Safe navigation (prevents crash)
    private fun goToHomeSafe() {
        try {
            val intent = Intent(this@SplashActivity, HomeActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            finish()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ✅ Prevent memory leak / crash
    override fun onDestroy() {
        super.onDestroy()
        splashScope.cancel()
    }
}
