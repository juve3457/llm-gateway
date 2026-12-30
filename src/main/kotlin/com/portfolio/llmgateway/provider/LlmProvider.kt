package com.portfolio.llmgateway.provider

import java.math.BigDecimal

interface LlmProvider {
    val modelName: String
    val costPer1kPromptTokens: BigDecimal
    val costPer1kCompletionTokens: BigDecimal

    fun generate(prompt: String): LlmResponse
}
