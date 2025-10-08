package com.buddingintents.promptgen.fragments

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.buddingintents.promptgen.R
import com.buddingintents.promptgen.adapters.ProviderAdapter
import com.buddingintents.promptgen.data.ProviderConfigStorage
import com.buddingintents.promptgen.data.ProviderCredential
import com.buddingintents.promptgen.data.providers.ProviderFactory
import com.buddingintents.promptgen.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var configStorage: ProviderConfigStorage
    private lateinit var providerAdapter: ProviderAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configStorage = ProviderConfigStorage(requireContext())

        initializeViews()
        setupProviderList()
        setupClickListeners()
        updateActiveProviderDisplay()

        // Load current provider if editing
        val activeProviderId = configStorage.getActiveProviderId()
        loadProviderConfiguration(activeProviderId)
    }

    private fun initializeViews() {
        // Setup spinner with all available providers
        val providers = ProviderFactory.getProviderNames()
        binding.spinnerProvider.adapter = ArrayAdapter(
            requireContext(),
            R.layout.item_spinner_text,
            R.id.tvSpinnerText,
            providers
        ).apply {
            setDropDownViewResource(R.layout.item_spinner_dropdown_text)
        }

        binding.spinnerProvider.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val providerName = providers[position]
                val providerId = ProviderFactory.findProviderIdByName(providerName)
                if (providerId != null) {
                    configureUIForProvider(providerId)
                }
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })
    }

    private fun setupProviderList() {
        providerAdapter = ProviderAdapter(
            onProviderClick = { credential ->
                loadProviderConfiguration(credential.providerId)
            },
            onSetActiveClick = { credential ->
                configStorage.setActiveProvider(credential.providerId)
                updateActiveProviderDisplay()
                providerAdapter.updateData(configStorage.getAllConfiguredProviders())
                Toast.makeText(requireContext(), "${ProviderFactory.getProviderConfig(credential.providerId)?.displayName} is now active", Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { credential ->
                showDeleteConfirmation(credential)
            }
        )

        binding.rvConfiguredProviders.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = providerAdapter
        }

        providerAdapter.updateData(configStorage.getAllConfiguredProviders())
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            saveCurrentConfiguration()
        }

        binding.btnSetActive.setOnClickListener {
            val selectedProviderName = binding.spinnerProvider.selectedItem.toString()
            val providerId = ProviderFactory.findProviderIdByName(selectedProviderName)
            if (providerId != null) {
                configStorage.setActiveProvider(providerId)
                updateActiveProviderDisplay()
                providerAdapter.updateData(configStorage.getAllConfiguredProviders())
                Toast.makeText(requireContext(), "$selectedProviderName is now active", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnDelete.setOnClickListener {
            val selectedProviderName = binding.spinnerProvider.selectedItem.toString()
            val providerId = ProviderFactory.findProviderIdByName(selectedProviderName)
            if (providerId != null) {
                val credential = configStorage.getProviderCredential(providerId)
                if (credential != null) {
                    showDeleteConfirmation(credential)
                }
            }
        }
    }

    private fun loadProviderConfiguration(providerId: String) {
        val config = ProviderFactory.getProviderConfig(providerId) ?: return
        val credential = configStorage.getProviderCredential(providerId)

        // Set spinner selection
        val providerNames = ProviderFactory.getProviderNames()
        val index = providerNames.indexOf(config.displayName)
        if (index >= 0) {
            binding.spinnerProvider.setSelection(index)
        }

        // Load stored values
        if (credential != null) {
            binding.etApiKey.setText(credential.apiKey)
            binding.etEndpoint.setText(credential.customEndpoint.ifBlank { config.baseUrl })
            binding.etCustomModel.setText(credential.customModel.ifBlank { config.defaultModel })
        } else {
            binding.etApiKey.setText("")
            binding.etEndpoint.setText(config.baseUrl)
            binding.etCustomModel.setText(config.defaultModel)
        }

        configureUIForProvider(providerId)
    }

    private fun configureUIForProvider(providerId: String) {
        val config = ProviderFactory.getProviderConfig(providerId) ?: return

        // Configure API key field
        if (config.requiresApiKey) {
            binding.etApiKey.visibility = View.VISIBLE
            binding.etApiKey.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            binding.etApiKey.hint = "Enter your API key"
        } else {
            binding.etApiKey.visibility = View.GONE
        }

        // Always show endpoint and model fields for customization
        binding.etEndpoint.visibility = View.VISIBLE
        binding.etCustomModel.visibility = View.VISIBLE

        // Set provider-specific notes
        binding.tvProviderNotes.text = when (providerId) {
            "gemini" -> "Google Gemini AI - Free tier available via Google AI Studio. Get your API key from aistudio.google.com"
            "cohere" -> "Cohere language models - Free tier available. Get your API key from cohere.ai"
            "huggingface" -> "Hugging Face Inference API - Many community models available. API token optional but recommended."
            "openrouter" -> "OpenRouter - Access to multiple AI models. Some free models available with credits. Get key from openrouter.ai"
            "ollama" -> "Local Ollama instance - No API key needed. Make sure Ollama is running locally on port 11434."
            "openai" -> "OpenAI GPT models - Requires paid API key from platform.openai.com"
            "perplexity" -> "Perplexity AI - Search-enhanced responses. Get API key from perplexity.ai/settings/api"
            "custom" -> "Custom API endpoint - Configure your own OpenAI-compatible API. Adjust endpoint and model as needed."
            else -> "Configure your API settings below"
        }

        // Update button visibility
        val isConfigured = configStorage.isProviderConfigured(providerId)
        binding.btnDelete.visibility = if (isConfigured) View.VISIBLE else View.GONE
    }

    private fun saveCurrentConfiguration() {
        val selectedProviderName = binding.spinnerProvider.selectedItem.toString()
        val providerId = ProviderFactory.findProviderIdByName(selectedProviderName) ?: return
        val config = ProviderFactory.getProviderConfig(providerId) ?: return

        val apiKey = binding.etApiKey.text.toString().trim()
        val endpoint = binding.etEndpoint.text.toString().trim()
        val customModel = binding.etCustomModel.text.toString().trim()

        // Validate required fields
        if (config.requiresApiKey && apiKey.isBlank()) {
            Toast.makeText(requireContext(), "API key is required for ${config.displayName}", Toast.LENGTH_SHORT).show()
            return
        }

        // Create and save credential
        val credential = ProviderCredential(
            providerId = providerId,
            apiKey = apiKey,
            customEndpoint = if (endpoint != config.baseUrl) endpoint else "",
            customModel = if (customModel != config.defaultModel) customModel else "",
            isActive = false
        )

        configStorage.saveProviderCredential(credential)
        providerAdapter.updateData(configStorage.getAllConfiguredProviders())
        Toast.makeText(requireContext(), "Configuration saved for ${config.displayName}", Toast.LENGTH_SHORT).show()
    }

    private fun updateActiveProviderDisplay() {
        val activeProvider = configStorage.getActiveProvider()
        binding.tvActiveProvider.text = "Active Provider: ${activeProvider.config.displayName}"
    }

    private fun showDeleteConfirmation(credential: ProviderCredential) {
        val config = ProviderFactory.getProviderConfig(credential.providerId)
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Configuration")
            .setMessage("Delete saved configuration for ${config?.displayName}?")
            .setPositiveButton("Delete") { _, _ ->
                configStorage.removeProviderConfig(credential.providerId)
                providerAdapter.updateData(configStorage.getAllConfiguredProviders())
                updateActiveProviderDisplay()
                Toast.makeText(requireContext(), "Configuration deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}