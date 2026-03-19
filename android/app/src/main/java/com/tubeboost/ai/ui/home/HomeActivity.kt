package com.tubeboost.ai.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.tubeboost.ai.R
import com.tubeboost.ai.ads.AdManager
import com.tubeboost.ai.databinding.ActivityHomeBinding
import com.tubeboost.ai.network.model.ApiResult
import com.tubeboost.ai.network.model.GenerateResponse
import com.tubeboost.ai.ui.privacy.PrivacyPolicyActivity
import com.tubeboost.ai.ui.result.ResultActivity
import com.tubeboost.ai.viewmodel.TubeBoostViewModel

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val viewModel: TubeBoostViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupBannerAd()
        setupObservers()
        AdManager.loadInterstitialAd(this)
    }

    private fun setupUI() {
        // Animate header elements
        binding.tvAppTitle.animate().alpha(1f).translationY(0f).setDuration(700).start()
        binding.tvSubtitle.animate().alpha(1f).translationY(0f).setStartDelay(200).setDuration(700).start()
        binding.cardInput.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(400).setDuration(600).start()

        // Generate button click
        binding.btnGenerate.setOnClickListener {
            val topic = binding.etTopic.text.toString().trim()
            if (topic.isEmpty()) {
                binding.tilTopic.error = "Please enter a YouTube topic"
                shakeView(binding.cardInput)
                return@setOnClickListener
            }
            binding.tilTopic.error = null
            hideKeyboard()
            onGenerateClicked(topic)
        }

        // IME action
        binding.etTopic.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_SEARCH) {
                binding.btnGenerate.performClick()
                true
            } else false
        }

        // Clear error on typing
        binding.etTopic.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) binding.tilTopic.error = null
        }
    }

    private fun onGenerateClicked(topic: String) {
        AdManager.showInterstitialAd(this) {
            // After ad closes (or if ad not ready), generate content
            viewModel.generateSEOContent(topic)
        }
    }

    private fun setupBannerAd() {
        val adView = AdView(this)
        adView.adUnitId = AdManager.BANNER_AD_UNIT_ID
        adView.setAdSize(AdSize.BANNER)
        binding.bannerAdContainer.addView(adView)
        adView.loadAd(AdRequest.Builder().build())
    }

    private fun setupObservers() {
        viewModel.generateState.observe(this) { state ->
            when (state) {
                is ApiResult.Loading -> showLoading()
                is ApiResult.Success -> {
                    hideLoading()
                    navigateToResult(state.data)
                    viewModel.clearState()
                }
                is ApiResult.Error -> {
                    hideLoading()
                    showError(state.message)
                }
                null -> { /* initial state */ }
            }
        }
    }

    private fun navigateToResult(data: GenerateResponse) {
        val intent = Intent(this, ResultActivity::class.java).apply {
            putExtra(ResultActivity.EXTRA_TAGS, ArrayList(data.tags))
            putExtra(ResultActivity.EXTRA_HASHTAGS, ArrayList(data.hashtags))
            putExtra(ResultActivity.EXTRA_DESCRIPTION, data.description)
            putExtra(ResultActivity.EXTRA_TOPIC, data.topic ?: binding.etTopic.text.toString())
        }
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    private fun showLoading() {
        binding.btnGenerate.isEnabled = false
        binding.btnGenerate.text = "Generating..."
        binding.progressBar.visibility = View.VISIBLE
        binding.tvLoadingHint.visibility = View.VISIBLE
        binding.cardInput.alpha = 0.7f

        // Pulse animation on progress
        val pulse = AnimationUtils.loadAnimation(this, R.anim.pulse)
        binding.progressBar.startAnimation(pulse)
    }

    private fun hideLoading() {
        binding.btnGenerate.isEnabled = true
        binding.btnGenerate.text = getString(R.string.generate_btn)
        binding.progressBar.clearAnimation()
        binding.progressBar.visibility = View.GONE
        binding.tvLoadingHint.visibility = View.GONE
        binding.cardInput.alpha = 1f
    }

    private fun showError(message: String) {
        binding.layoutError.visibility = View.VISIBLE
        binding.tvErrorMessage.text = message
        binding.btnRetry.setOnClickListener {
            binding.layoutError.visibility = View.GONE
            val topic = binding.etTopic.text.toString().trim()
            if (topic.isNotEmpty()) {
                onGenerateClicked(topic)
            }
        }

        // Shake error card
        shakeView(binding.layoutError)
    }

    private fun shakeView(view: View) {
        val shake = AnimationUtils.loadAnimation(this, R.anim.shake)
        view.startAnimation(shake)
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.home_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_privacy -> {
                startActivity(Intent(this, PrivacyPolicyActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        AdManager.loadInterstitialAd(this) // Preload for next click
    }
}
