package com.buddingintents.promptgen.fragments

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.buddingintents.promptgen.R
import com.buddingintents.promptgen.databinding.FragmentHomeBinding
import com.buddingintents.promptgen.models.PromptRecord
import com.buddingintents.promptgen.repository.HistoryRepository
import com.buddingintents.promptgen.repository.LLMRepository
import com.buddingintents.promptgen.utils.Utils
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var llmRepository: LLMRepository
    private lateinit var historyRepository: HistoryRepository

    private val analytics = Firebase.analytics
    private var interstitialAd: InterstitialAd? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeRepositories()
        setupClickListeners()
        loadAds()
        updateProviderStatus()
    }

    private fun initializeRepositories() {
        llmRepository = LLMRepository(requireContext())
        historyRepository = HistoryRepository(requireContext())
    }

    private fun setupClickListeners() {
        binding.btnGenerate.setOnClickListener {
            val text = binding.etInput.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter some text", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            generatePrompt(text)
        }

        binding.btnCopy.setOnClickListener {
            analytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT) {
                param(FirebaseAnalytics.Param.ITEM_ID, "btnCopy")
                param(FirebaseAnalytics.Param.ITEM_NAME, "copy")
                param(FirebaseAnalytics.Param.CONTENT_TYPE, "button")
            }

            val output = binding.tvOutput.text.toString()
            if (output.isNotBlank()) {
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Prompt", output))
                Toast.makeText(requireContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnShare.setOnClickListener {
            analytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT) {
                param(FirebaseAnalytics.Param.ITEM_ID, "btnShare")
                param(FirebaseAnalytics.Param.ITEM_NAME, "btnShare")
                param(FirebaseAnalytics.Param.CONTENT_TYPE, "button")
            }

            val promptText = binding.tvOutput.text.toString()
            if (promptText.isNotBlank()) {
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, promptText)
                    type = "text/plain"
                }
                startActivity(Intent.createChooser(sendIntent, "Share Prompt"))
            } else {
                Toast.makeText(requireContext(), "Nothing to share yet", Toast.LENGTH_SHORT).show()
            }
        }

        binding.etInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                binding.btnGenerate.performClick()
                true
            } else false
        }
    }

    private fun loadAds() {
        MobileAds.initialize(requireContext()) { status ->
            println("AdMob initialized: $status")
        }

        val adRequest = AdRequest.Builder().build()
        binding.adView.loadAd(adRequest)

        loadInterstitialAd()
    }

    private fun loadInterstitialAd() {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            requireContext(),
            "ca-app-pub-2020561089374332/7164290365",
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(loadError: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }

    private fun updateProviderStatus() {
        lifecycleScope.launch {
            val statusText = withContext(Dispatchers.Default) {
                try {
                    val provider = llmRepository.getActiveProvider()
                    val isConfigured = llmRepository.isProviderConfigured()
                    when {
                        isConfigured -> "Provider: ${provider.config.displayName} ✓"
                        else -> "Provider: ${provider.config.displayName} (not configured)"
                    }
                } catch (e: Exception) {
                    "Provider: Error loading"
                }
            }
            binding.tvProviderStatus.text = statusText
        }
    }

    private fun generatePrompt(text: String) {
        binding.tvOutput.text = ""
        binding.tvTheme.text = "Theme: detecting..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val theme = classifyTheme(text)
                binding.tvTheme.text = "Theme: $theme"

                val result = withContext(Dispatchers.IO) {
                    llmRepository.generateRefinedPrompt(text, theme)
                }

                binding.progressBar.visibility = View.GONE

                if (result.isSuccessful) {
                    val cleaned = Utils.ensurePromptOnly(result.text)
                    if (Utils.isValidPrompt(cleaned)) {
                        binding.tvOutput.text = cleaned

                        // Save to history
                        historyRepository.addRecord(
                            PromptRecord(
                                input = binding.etInput.text.toString(),
                                output = cleaned,
                                timestamp = System.currentTimeMillis()
                            )
                        )

                        // Show token usage if available
                        result.usage?.let { usage ->
                            val usageText = "Tokens used: ${usage.totalTokens} (${usage.promptTokens}+${usage.completionTokens})"
                            Toast.makeText(requireContext(), usageText, Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        binding.tvOutput.text = "Generated content blocked (not a prompt). Try rephrasing or change provider in settings."
                    }
                } else {
                    handleError(result.errorMessage)
                }
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                binding.tvOutput.text = "Error: ${e.message}"
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    private fun handleError(errorMessage: String?) {
        val error = errorMessage ?: "Unknown error"
        binding.tvOutput.text = "Error: $error"

        when {
            error.contains("API key") -> {
                Toast.makeText(requireContext(), "Please configure API key in settings", Toast.LENGTH_LONG).show()
            }
            error.contains("401") -> {
                Toast.makeText(requireContext(), "Invalid API key. Check settings.", Toast.LENGTH_LONG).show()
            }
            error.contains("429") -> {
                Toast.makeText(requireContext(), "Rate limit reached. Try again later.", Toast.LENGTH_LONG).show()
            }
            error.contains("Network") -> {
                Toast.makeText(requireContext(), "Network error. Check connection.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun classifyTheme(text: String): String {
        val t = text.lowercase()
        val codeWords = listOf("code", "javascript", "python", "api", "sql", "android", "kotlin", "java")
        val storyWords = listOf("story", "novel", "character", "prose", "fiction", "plot", "scene")
        val marketing = listOf("ad", "advert", "marketing", "copy", "slogan", "headline", "seo", "blog")

        return when {
            codeWords.any { t.contains(it) } -> "code"
            storyWords.any { t.contains(it) } -> "story"
            marketing.any { t.contains(it) } -> "marketing"
            else -> "general"
        }
    }

    override fun onResume() {
        super.onResume()
        updateProviderStatus()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}