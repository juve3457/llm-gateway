package com.portfolio.llmgateway.dto

import com.portfolio.llmgateway.domain.CacheStatus
import java.math.BigDecimal
import java.time.Instant

data class ChatCompletionResponse(
    val requestId: Long,
    val answer: String,
    val modelRequested: String,
    val modelUsed: String,
    val cacheStatus: CacheStatus,
    val similarityScore: Double?,
    val fallbackUsed: Boolean,
    val promptTokens: Int,
    val completionTokens: Int,
    val estimatedCostUsd: BigDecimal,
    val savedCostUsd: BigDecimal,
    val latencyMs: Long,
    val createdAt: Instant,
)
