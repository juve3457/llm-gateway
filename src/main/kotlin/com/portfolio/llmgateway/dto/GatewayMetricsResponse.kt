package com.portfolio.llmgateway.dto

import java.math.BigDecimal

data class GatewayMetricsResponse(
    val totalRequests: Long,
    val cacheHits: Long,
    val cacheMisses: Long,
    val cacheHitRate: Double,
    val fallbackCount: Long,
    val totalEstimatedCostUsd: BigDecimal,
    val totalSavedCostUsd: BigDecimal,
    val avgLatencyHitMs: Double,
    val avgLatencyMissMs: Double,
)
