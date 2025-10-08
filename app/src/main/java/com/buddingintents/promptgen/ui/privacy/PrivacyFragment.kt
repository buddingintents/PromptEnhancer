package com.buddingintents.promptgen.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.buddingintents.promptgen.databinding.FragmentPrivacyBinding

class PrivacyFragment : Fragment() {

    private var _binding: FragmentPrivacyBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPrivacyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupPrivacyContent()
    }

    private fun setupPrivacyContent() {
        val privacyText = """
            Privacy Policy for PromptGen
            
            Last updated: ${java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date())}
            
            1. INFORMATION WE COLLECT
            • API Keys: Stored locally on your device for LLM provider authentication
            • Usage Analytics: Anonymous usage statistics via Firebase Analytics
            • Prompt History: Stored locally on your device for your convenience
            • Crash Reports: Anonymous crash data to improve app stability
            
            2. HOW WE USE YOUR INFORMATION
            • API Keys are never transmitted to our servers
            • Prompt history remains on your device only
            • Analytics help us understand app usage patterns
            • Crash reports help us fix bugs and improve performance
            
            3. DATA SHARING
            • We do not sell, trade, or share your personal information
            • API requests are sent directly to your chosen LLM provider
            • Analytics data is anonymized and aggregated
            
            4. DATA SECURITY
            • API keys are stored in encrypted shared preferences
            • All network communications use HTTPS
            • No sensitive data is stored on our servers
            
            5. YOUR RIGHTS
            • You can clear your prompt history at any time
            • You can delete stored API keys through settings
            • You can disable analytics in your device settings
            
            6. THIRD-PARTY SERVICES
            • Google Firebase (Analytics & Crashlytics)
            • Google AdMob (Advertising)
            • Various LLM providers (OpenAI, Google, etc.)
            
            7. CHILDREN'S PRIVACY
            This app is not intended for children under 13 years of age.
            
            8. CHANGES TO PRIVACY POLICY
            We may update this privacy policy from time to time. Continued use of the app constitutes acceptance of any changes.
            
            9. CONTACT US
            For questions about this privacy policy, please contact us through the app's feedback feature.
        """.trimIndent()

        binding.tvPrivacyContent.text = privacyText
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}