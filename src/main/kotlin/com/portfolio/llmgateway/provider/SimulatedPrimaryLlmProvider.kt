package com.portfolio.llmgateway.provider

import org.springframework.stereotype.Component
import java.math.BigDecimal
import kotlin.math.abs

@Component
class SimulatedPrimaryLlmProvider : LlmProvider {
    override val modelName = "primary-gpt-4o"
    override val costPer1kPromptTokens = BigDecimal("0.0050")
    override val costPer1kCompletionTokens = BigDecimal("0.0150")

    override fun generate(prompt: String): LlmResponse {
        if ("[simulate-429]" in prompt || "[fail-primary]" in prompt) {
            throw LlmProviderException("Upstream 429 rate limit from primary-gpt-4o")
        }
        Thread.sleep(delayFor(prompt))
        val response = "[primary] Deterministic answer for: ${prompt.trim()}"
        return LlmResponse(
            text = response,
            modelUsed = modelName,
            promptTokens = prompt.split(Regex("\\s+")).count { it.isNotBlank() },
            completionTokens = response.split(Regex("\\s+")).count { it.isNotBlank() },
        )
    }

    private fun delayFor(prompt: String): Long =
        120 + abs(prompt.hashCode().toLong()) % 61
}
