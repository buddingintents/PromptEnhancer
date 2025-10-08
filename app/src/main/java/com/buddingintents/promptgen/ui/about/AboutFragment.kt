package com.buddingintents.promptgen.fragments

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.buddingintents.promptgen.BuildConfig
import com.buddingintents.promptgen.R
import com.buddingintents.promptgen.databinding.FragmentAboutBinding
import com.buddingintents.promptgen.models.AppInfo

class AboutFragment : Fragment() {

    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupAppInfo()
        setupClickListeners()
    }

    private fun setupAppInfo() {
        val appInfo = getAppInfo()

        binding.tvAppName.text = appInfo.appName
        binding.tvVersion.text = "Version ${appInfo.versionName} (${appInfo.versionCode})"
        binding.tvDeveloper.text = "Developed by ${appInfo.developer}"

        val aboutText = """
            PromptGen is an AI-powered prompt generator designed to help you create better, more effective prompts for various AI language models.
            
            KEY FEATURES:
            • Multi-provider support (OpenAI, Google Gemini, Cohere, HuggingFace, etc.)
            • Intelligent theme detection
            • Prompt history and management
            • Offline prompt optimization
            • Easy sharing and copying
            
            SUPPORTED PROVIDERS:
            • OpenAI GPT Models
            • Google Gemini
            • Cohere Command
            • HuggingFace Models
            • OpenRouter
            • Local Ollama
            • Custom API endpoints
            
            PRIVACY & SECURITY:
            • All API keys stored locally and encrypted
            • No data transmitted to our servers
            • Open source architecture
            • Transparent data handling
            
            The app helps you transform rough ideas into well-structured, effective prompts that get better results from AI language models.
        """.trimIndent()

        binding.tvAboutContent.text = aboutText

        binding.tvBuildDate.text = "Built on: ${java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date())}"
    }

    private fun setupClickListeners() {
        binding.btnGitHub.setOnClickListener {
            openUrl("https://github.com/buddingintents/PromptGen")
        }

        binding.btnFeedback.setOnClickListener {
            sendFeedback()
        }

        binding.btnRateApp.setOnClickListener {
            rateApp()
        }
    }

    private fun getAppInfo(): AppInfo {
        return try {
            val packageInfo = requireContext().packageManager.getPackageInfo(requireContext().packageName, 0)
            AppInfo(
                appName = getString(R.string.app_name),
                versionName = packageInfo.versionName,
                versionCode = packageInfo.longVersionCode.toString(),
                developer = "BuddingIntents",
                packageName = requireContext().packageName
            )
        } catch (e: PackageManager.NameNotFoundException) {
            AppInfo(
                appName = getString(R.string.app_name),
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE.toString(),
                developer = "BuddingIntents",
                packageName = requireContext().packageName
            )
        }
    }

    private fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: Exception) {
            // Handle case where no browser is available
        }
    }

    private fun sendFeedback() {
        val appInfo = getAppInfo()
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf("support@buddingintents.com"))
            putExtra(Intent.EXTRA_SUBJECT, "PromptGen Feedback - v${appInfo.versionName}")
            putExtra(Intent.EXTRA_TEXT, """
                App Version: ${appInfo.versionName} (${appInfo.versionCode})
                Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}
                Android: ${android.os.Build.VERSION.RELEASE}
                
                Your feedback:
                
            """.trimIndent())
        }

        try {
            startActivity(Intent.createChooser(emailIntent, "Send Feedback"))
        } catch (e: Exception) {
            // Handle case where no email app is available
        }
    }

    private fun rateApp() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${requireContext().packageName}"))
            startActivity(intent)
        } catch (e: Exception) {
            // If Play Store app is not available, open in browser
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${requireContext().packageName}"))
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}