package com.example.sentimentanalysis

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.sentimentanalysis.databinding.ActivityMainBinding
import com.example.sentimentanalysis.model.SentimentResponse
import com.example.sentimentanalysis.viewmodel.MainViewModel
import com.example.sentimentanalysis.viewmodel.UiState
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        // Analyze on button click
        binding.btnAnalyze.setOnClickListener {
            hideKeyboard()
            viewModel.analyze(binding.etInput.text.toString())
        }

        // Analyze when user presses "Done" on keyboard
        binding.etInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard()
                viewModel.analyze(binding.etInput.text.toString())
                true
            } else false
        }

        // Reset on clear button
        binding.btnClear.setOnClickListener {
            binding.etInput.setText("")
            viewModel.reset()
        }
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(this) { state ->
            when (state) {
                is UiState.Idle -> showIdleState()
                is UiState.Loading -> showLoadingState()
                is UiState.Success -> showSuccessState(state.response)
                is UiState.Error -> showErrorState(state.message)
            }
        }
    }

    // ── State renderers ─────────────────────────────────────────────────────

    private fun showIdleState() {
        binding.progressBar.visibility = View.GONE
        binding.cardResult.visibility = View.GONE
        binding.btnAnalyze.isEnabled = true
        binding.btnAnalyze.text = getString(R.string.btn_analyze)
        resetBackground()
    }

    private fun showLoadingState() {
        binding.progressBar.visibility = View.VISIBLE
        binding.cardResult.visibility = View.GONE
        binding.btnAnalyze.isEnabled = false
        binding.btnAnalyze.text = getString(R.string.btn_analyzing)
        resetBackground()
    }

    private fun showSuccessState(response: SentimentResponse) {
        binding.progressBar.visibility = View.GONE
        binding.btnAnalyze.isEnabled = true
        binding.btnAnalyze.text = getString(R.string.btn_analyze)

        // Determine emoji & colors
        val (emoji, labelText, bgColorRes, cardColorRes) = when (response.label) {
            "POS" -> ResultDisplay("😊", "TÍCH CỰC", R.color.pos_background, R.color.pos_card)
            "NEG" -> ResultDisplay("😞", "TIÊU CỰC", R.color.neg_background, R.color.neg_card)
            else  -> ResultDisplay("😐", "TRUNG TÍNH", R.color.neu_background, R.color.neu_card)
        }

        // Update UI
        binding.tvEmoji.text = emoji
        binding.tvLabel.text = labelText
        binding.tvSegmented.text = "Đã phân đoạn: ${response.segmented_text}"

        // Confidence bars (0–100)
        binding.progressPos.progress = (response.positive * 100).toInt()
        binding.progressNeg.progress = (response.negative * 100).toInt()
        binding.progressNeu.progress = (response.neutral * 100).toInt()

        binding.tvPosScore.text = "%.1f%%".format(response.positive * 100)
        binding.tvNegScore.text = "%.1f%%".format(response.negative * 100)
        binding.tvNeuScore.text = "%.1f%%".format(response.neutral * 100)

        // Apply colors
        binding.rootLayout.setBackgroundColor(ContextCompat.getColor(this, bgColorRes))
        binding.cardResult.setCardBackgroundColor(ContextCompat.getColor(this, cardColorRes))

        // Show card with slide + fade animation
        binding.cardResult.visibility = View.VISIBLE
        binding.cardResult.alpha = 0f
        binding.cardResult.translationY = 80f

        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(binding.cardResult, "alpha", 0f, 1f),
                ObjectAnimator.ofFloat(binding.cardResult, "translationY", 80f, 0f)
            )
            duration = 400
            start()
        }
    }

    private fun showErrorState(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.btnAnalyze.isEnabled = true
        binding.btnAnalyze.text = getString(R.string.btn_analyze)
        resetBackground()

        Snackbar.make(binding.rootLayout, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(ContextCompat.getColor(this, R.color.neg_card))
            .setTextColor(Color.WHITE)
            .show()
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private fun resetBackground() {
        binding.rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.background_default))
    }

    private fun hideKeyboard() {
        val imm = getSystemService(InputMethodManager::class.java)
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    // Simple data holder for result styling
    private data class ResultDisplay(
        val emoji: String,
        val label: String,
        val bgColorRes: Int,
        val cardColorRes: Int
    )
}
