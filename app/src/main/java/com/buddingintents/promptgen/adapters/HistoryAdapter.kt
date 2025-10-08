// In your ProviderAdapter ViewHolder bind method:
fun bind(credential: ProviderCredential) {
    val config = ProviderFactory.getProviderConfig(credential.providerId)
    tvProviderName.text = config?.displayName ?: credential.providerId.uppercase()

    tvProviderStatus.text = when {
        credential.apiKey.isBlank() -> "No API key configured"
        credential.isActive -> "Active"
        else -> "Configured"
    }

    ivActiveIndicator.visibility = if (credential.isActive) View.VISIBLE else View.GONE
    btnSetActive.isEnabled = !credential.isActive && credential.apiKey.isNotBlank()
    btnSetActive.text = if (credential.isActive) "Active" else "Set Active"

    itemView.setOnClickListener { onProviderClick(credential) }
    btnSetActive.setOnClickListener { onSetActiveClick(credential) }
    btnDelete.setOnClickListener { onDeleteClick(credential) }
}
