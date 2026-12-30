package com.portfolio.llmgateway.provider

import org.springframework.stereotype.Component
import java.math.BigDecimal
import kotlin.math.abs

@Component
class SimulatedFallbackLlmProvider : LlmProvider {
    override val modelName = "fallback-gemini-flash"
    override val costPer1kPromptTokens = BigDecimal("0.0005")
    override val costPer1kCompletionTokens = BigDecimal("0.0015")

    override fun generate(prompt: String): LlmResponse {
        Thread.sleep(60 + abs(prompt.hashCode().toLong()) % 31)
        val response = "[fallback] Deterministic answer for: ${prompt.trim()}"
        return LlmResponse(
            text = response,
            modelUsed = modelName,
            promptTokens = prompt.split(Regex("\\s+")).count { it.isNotBlank() },
            completionTokens = response.split(Regex("\\s+")).count { it.isNotBlank() },
        )
    }
}
