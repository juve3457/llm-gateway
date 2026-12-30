package com.portfolio.llmgateway.service

import com.portfolio.llmgateway.cache.CacheLookupResult
import com.portfolio.llmgateway.cache.SemanticCacheService
import com.portfolio.llmgateway.domain.CacheStatus
import com.portfolio.llmgateway.domain.GatewayRequest
import com.portfolio.llmgateway.domain.SemanticCacheEntry
import com.portfolio.llmgateway.domain.Tenant
import com.portfolio.llmgateway.dto.ChatCompletionRequest
import com.portfolio.llmgateway.provider.LlmProviderException
import com.portfolio.llmgateway.provider.LlmResponse
import com.portfolio.llmgateway.provider.SimulatedFallbackLlmProvider
import com.portfolio.llmgateway.provider.SimulatedPrimaryLlmProvider
import com.portfolio.llmgateway.repository.GatewayRequestRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import java.math.BigDecimal

class GatewayServiceTest {
    private val tenantService = Mockito.mock(TenantService::class.java)
    private val cacheService = Mockito.mock(SemanticCacheService::class.java)
    private val requestRepository = Mockito.mock(GatewayRequestRepository::class.java)
    private val primaryProvider = Mockito.mock(SimulatedPrimaryLlmProvider::class.java)
    private val fallbackProvider = Mockito.mock(SimulatedFallbackLlmProvider::class.java)
    private val tenant = Tenant(name = "tenant", apiKey = "gw_key").apply { id = 1 }
    private val service = GatewayService(
        tenantService,
        cacheService,
        requestRepository,
        primaryProvider,
        fallbackProvider,
    )

    @Test
    fun cacheHitHasZeroEstimatedCostAndPositiveSavedCost() {
        val entry = SemanticCacheEntry(
            promptText = "query",
            embeddingJson = "[1.0]",
            responseText = "cached answer",
            modelUsed = "primary-gpt-4o",
            promptTokens = 10,
            completionTokens = 20,
        )
        Mockito.`when`(tenantService.authenticateAndCheckLimits("gw_key")).thenReturn(tenant)
        Mockito.`when`(cacheService.lookup("query")).thenReturn(CacheLookupResult(entry, 0.95))
        Mockito.`when`(primaryProvider.modelName).thenReturn("primary-gpt-4o")
        Mockito.`when`(primaryProvider.costPer1kPromptTokens).thenReturn(BigDecimal("0.0050"))
        Mockito.`when`(primaryProvider.costPer1kCompletionTokens).thenReturn(BigDecimal("0.0150"))
        saveWithId()

        val response = service.handleCompletion(
            "gw_key",
            ChatCompletionRequest(prompt = "query"),
        )

        assertEquals(CacheStatus.HIT, response.cacheStatus)
        assertEquals(BigDecimal.ZERO.setScale(6), response.estimatedCostUsd)
        assertTrue(response.savedCostUsd > BigDecimal.ZERO)
    }

    @Test
    fun primaryExceptionTriggersFallback() {
        Mockito.`when`(tenantService.authenticateAndCheckLimits("gw_key")).thenReturn(tenant)
        Mockito.`when`(primaryProvider.modelName).thenReturn("primary-gpt-4o")
        Mockito.`when`(primaryProvider.costPer1kPromptTokens).thenReturn(BigDecimal("0.0050"))
        Mockito.`when`(primaryProvider.costPer1kCompletionTokens).thenReturn(BigDecimal("0.0150"))
        Mockito.`when`(primaryProvider.generate("[simulate-429]")).thenThrow(
            LlmProviderException("Upstream 429 rate limit"),
        )
        Mockito.`when`(fallbackProvider.generate("[simulate-429]")).thenReturn(
            LlmResponse("fallback answer", "fallback-gemini-flash", 3, 4),
        )
        Mockito.`when`(fallbackProvider.modelName).thenReturn("fallback-gemini-flash")
        Mockito.`when`(fallbackProvider.costPer1kPromptTokens).thenReturn(BigDecimal("0.0005"))
        Mockito.`when`(fallbackProvider.costPer1kCompletionTokens).thenReturn(BigDecimal("0.0015"))
        saveWithId()

        val response = service.handleCompletion(
            "gw_key",
            ChatCompletionRequest(prompt = "[simulate-429]", bypassCache = true),
        )

        assertTrue(response.fallbackUsed)
        assertEquals("fallback-gemini-flash", response.modelUsed)
        assertEquals(CacheStatus.MISS, response.cacheStatus)
        Mockito.verify(fallbackProvider).generate("[simulate-429]")
    }

    private fun saveWithId() {
        Mockito.`when`(requestRepository.save(Mockito.any(GatewayRequest::class.java))).thenAnswer {
            it.getArgument<GatewayRequest>(0).apply { id = 42 }
        }
    }
}
