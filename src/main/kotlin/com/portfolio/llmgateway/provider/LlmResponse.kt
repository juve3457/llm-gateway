package com.portfolio.llmgateway.provider

data class LlmResponse(
    val text: String,
    val modelUsed: String,
    val promptTokens: Int,
    val completionTokens: Int,
)
