package com.buddingintents.promptgen.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.buddingintents.promptgen.R
import com.buddingintents.promptgen.data.ProviderCredential
import com.buddingintents.promptgen.data.providers.ProviderFactory
import com.buddingintents.promptgen.databinding.ItemProviderConfigBinding

class HistoryAdapter(
    private var credentials: List<ProviderCredential>,
    private val onProviderClick: (ProviderCredential) -> Unit,
    private val onSetActiveClick: (ProviderCredential) -> Unit,
    private val onDeleteClick: (ProviderCredential) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.ProviderViewHolder>() {

    inner class ProviderViewHolder(private val binding: ItemProviderConfigBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(credential: ProviderCredential) {
            val config = ProviderFactory.getProviderConfig(credential.providerId)

            binding.tvProviderName.text = config?.displayName ?: credential.providerId.uppercase()
            binding.tvProviderStatus.text = when {
                credential.apiKey.isBlank() -> "No API key configured"
                credential.isActive -> "Active"
                else -> "Configured"
            }

            binding.ivActiveIndicator.visibility = if (credential.isActive) View.VISIBLE else View.GONE
            binding.btnSetActive.isEnabled = !credential.isActive && credential.apiKey.isNotBlank()
            binding.btnSetActive.text = if (credential.isActive) "Active" else "Set Active"

            // Set click listeners
            itemView.setOnClickListener { onProviderClick(credential) }
            binding.btnSetActive.setOnClickListener { onSetActiveClick(credential) }
            binding.btnDelete.setOnClickListener { onDeleteClick(credential) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProviderViewHolder {
        val binding = ItemProviderConfigBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProviderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProviderViewHolder, position: Int) {
        holder.bind(credentials[position])
    }

    override fun getItemCount(): Int = credentials.size

    fun updateCredentials(newCredentials: List<ProviderCredential>) {
        credentials = newCredentials
        notifyDataSetChanged()
    }
}