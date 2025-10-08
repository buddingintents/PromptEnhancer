package com.buddingintents.promptgen.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.buddingintents.promptgen.data.ProviderCredential
import com.buddingintents.promptgen.databinding.ItemProviderConfigBinding

class ProviderAdapter(
    private val onProviderClick: (ProviderCredential) -> Unit,
    private val onSetActiveClick: (ProviderCredential) -> Unit,
    private val onDeleteClick: (ProviderCredential) -> Unit
) : ListAdapter<ProviderCredential, ProviderAdapter.ProviderViewHolder>(ProviderDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProviderViewHolder {
        val binding = ItemProviderConfigBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProviderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProviderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProviderViewHolder(
        private val binding: ItemProviderConfigBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(credential: ProviderCredential) {
            binding.apply {
                tvProviderName.text = credential.getDisplayName()
                tvProviderStatus.text = if (credential.isConfigured()) {
                    if (credential.isActive) "Active ✓" else "Configured"
                } else {
                    "Not configured"
                }

                tvApiKeyPreview.text = if (credential.apiKey.isNotBlank()) {
                    "API Key: ${credential.apiKey.take(8)}..."
                } else {
                    "API Key: Not set"
                }

                root.setOnClickListener { onProviderClick(credential) }
                btnSetActive.setOnClickListener { onSetActiveClick(credential) }
                btnDelete.setOnClickListener { onDeleteClick(credential) }

                btnSetActive.isEnabled = credential.isConfigured() && !credential.isActive
            }
        }
    }

    class ProviderDiffCallback : DiffUtil.ItemCallback<ProviderCredential>() {
        override fun areItemsTheSame(oldItem: ProviderCredential, newItem: ProviderCredential): Boolean {
            return oldItem.providerId == newItem.providerId
        }

        override fun areContentsTheSame(oldItem: ProviderCredential, newItem: ProviderCredential): Boolean {
            return oldItem == newItem
        }
    }
}