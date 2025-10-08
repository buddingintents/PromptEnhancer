package com.buddingintents.promptgen.models

data class PromptRecord(
    val input: String,
    val output: String,
    val timestamp: Long,
    val theme: String
)