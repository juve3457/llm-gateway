package com.portfolio.llmgateway.service

import com.portfolio.llmgateway.cache.SemanticCacheService
import com.portfolio.llmgateway.domain.CacheStatus
import com.portfolio.llmgateway.domain.GatewayRequest
import com.portfolio.llmgateway.dto.ChatCompletionRequest
import com.portfolio.llmgateway.dto.ChatCompletionResponse
import com.portfolio.llmgateway.provider.LlmProviderException
import com.portfolio.llmgateway.provider.LlmResponse
import com.portfolio.llmgateway.provider.SimulatedFallbackLlmProvider
import com.portfolio.llmgateway.provider.SimulatedPrimaryLlmProvider
import com.portfolio.llmgateway.repository.GatewayRequestRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.util.concurrent.TimeUnit

@Service
class GatewayService(
    private val tenantService: TenantService,
    private val semanticCacheService: SemanticCacheService,
    private val gatewayRequestRepository: GatewayRequestRepository,
    private val primaryProvider: SimulatedPrimaryLlmProvider,
    private val fallbackProvider: SimulatedFallbackLlmProvider,
) {
    @Transactional
    fun handleCompletion(apiKey: String, request: ChatCompletionRequest): ChatCompletionResponse {
        val start = System.nanoTime()
        val tenant = tenantService.authenticateAndCheckLimits(apiKey)
        val modelRequested = request.model?.trim()?.takeIf { it.isNotEmpty() }
            ?: primaryProvider.modelName

        if (!request.bypassCache) {
            val cacheResult = semanticCacheService.lookup(request.prompt)
            if (cacheResult != null) {
                val entry = cacheResult.entry
                val savedCost = calculateCost(
                    entry.promptTokens,
                    entry.completionTokens,
                    primaryProvider.costPer1kPromptTokens,
                    primaryProvider.costPer1kCompletionTokens,
                )
                val latencyMs = elapsedMillis(start)
                val createdAt = Instant.now()
                val gatewayRequest = gatewayRequestRepository.save(
                    GatewayRequest(
                        tenant = tenant,
                        promptText = request.prompt,
                        modelRequested = modelRequested,
                        modelUsed = entry.modelUsed,
                        cacheStatus = CacheStatus.HIT,
                        similarityScore = cacheResult.similarityScore,
                        fallbackUsed = false,
                        promptTokens = entry.promptTokens,
                        completionTokens = entry.completionTokens,
                        estimatedCostUsd = BigDecimal.ZERO.setScale(6),
                        savedCostUsd = savedCost,
                        latencyMs = latencyMs,
                        createdAt = createdAt,
                    ),
                )
                return response(
                    request = gatewayRequest,
                    answer = entry.responseText,
                )
            }
        }

        var fallbackUsed = false
        val providerResponse = try {
            primaryProvider.generate(request.prompt)
        } catch (exception: LlmProviderException) {
            fallbackUsed = true
            fallbackProvider.generate(request.prompt)
        }
        val provider = if (fallbackUsed) fallbackProvider else primaryProvider
        val estimatedCost = calculateCost(
            providerResponse.promptTokens,
            providerResponse.completionTokens,
            provider.costPer1kPromptTokens,
            provider.costPer1kCompletionTokens,
        )
        val savedCost = if (fallbackUsed) {
            val primaryCost = calculateCost(
                providerResponse.promptTokens,
                providerResponse.completionTokens,
                primaryProvider.costPer1kPromptTokens,
                primaryProvider.costPer1kCompletionTokens,
            )
            (primaryCost - estimatedCost).max(BigDecimal.ZERO).setScale(6, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO.setScale(6)
        }

        semanticCacheService.store(
            prompt = request.prompt,
            responseText = providerResponse.text,
            modelUsed = providerResponse.modelUsed,
            promptTokens = providerResponse.promptTokens,
            completionTokens = providerResponse.completionTokens,
        )
        val latencyMs = elapsedMillis(start)
        val createdAt = Instant.now()
        val gatewayRequest = gatewayRequestRepository.save(
            GatewayRequest(
                tenant = tenant,
                promptText = request.prompt,
                modelRequested = modelRequested,
                modelUsed = providerResponse.modelUsed,
                cacheStatus = CacheStatus.MISS,
                similarityScore = null,
                fallbackUsed = fallbackUsed,
                promptTokens = providerResponse.promptTokens,
                completionTokens = providerResponse.completionTokens,
                estimatedCostUsd = estimatedCost,
                savedCostUsd = savedCost,
                latencyMs = latencyMs,
                createdAt = createdAt,
            ),
        )
        return response(
            request = gatewayRequest,
            answer = providerResponse.text,
        )
    }

    private fun calculateCost(
        promptTokens: Int,
        completionTokens: Int,
        promptRate: BigDecimal,
        completionRate: BigDecimal,
    ): BigDecimal {
        val promptCost = BigDecimal(promptTokens)
            .divide(BigDecimal("1000"), 6, RoundingMode.HALF_UP)
            .multiply(promptRate)
        val completionCost = BigDecimal(completionTokens)
            .divide(BigDecimal("1000"), 6, RoundingMode.HALF_UP)
            .multiply(completionRate)
        return (promptCost + completionCost).setScale(6, RoundingMode.HALF_UP)
    }

    private fun elapsedMillis(start: Long): Long =
        TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)

    private fun response(
        request: GatewayRequest,
        answer: String,
    ): ChatCompletionResponse =
        ChatCompletionResponse(
            requestId = request.id ?: error("Saved gateway request is missing an id"),
            answer = answer,
            modelRequested = request.modelRequested,
            modelUsed = request.modelUsed,
            cacheStatus = request.cacheStatus,
            similarityScore = request.similarityScore,
            fallbackUsed = request.fallbackUsed,
            promptTokens = request.promptTokens,
            completionTokens = request.completionTokens,
            estimatedCostUsd = request.estimatedCostUsd,
            savedCostUsd = request.savedCostUsd,
            latencyMs = request.latencyMs,
            createdAt = request.createdAt,
        )
}
