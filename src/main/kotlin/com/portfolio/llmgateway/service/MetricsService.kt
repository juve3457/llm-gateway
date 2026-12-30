package com.portfolio.llmgateway.service

import com.portfolio.llmgateway.dto.GatewayMetricsResponse
import com.portfolio.llmgateway.repository.GatewayRequestRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode

@Service
class MetricsService(
    private val gatewayRequestRepository: GatewayRequestRepository,
) {
    @Transactional(readOnly = true)
    fun getMetrics(): GatewayMetricsResponse {
        val row = gatewayRequestRepository.calculateMetrics().firstOrNull()
            ?: return emptyMetrics()
        val totalRequests = number(row[0]).toLong()
        val cacheHits = number(row[1]).toLong()
        val cacheMisses = number(row[2]).toLong()
        val fallbackCount = number(row[3]).toLong()
        val estimatedCost = decimal(row[4]).setScale(6, RoundingMode.HALF_UP)
        val savedCost = decimal(row[5]).setScale(6, RoundingMode.HALF_UP)
        val hitRate = if (totalRequests == 0L) {
            0.0
        } else {
            cacheHits.toDouble() / totalRequests.toDouble()
        }
        return GatewayMetricsResponse(
            totalRequests = totalRequests,
            cacheHits = cacheHits,
            cacheMisses = cacheMisses,
            cacheHitRate = rounded(hitRate, 4),
            fallbackCount = fallbackCount,
            totalEstimatedCostUsd = estimatedCost,
            totalSavedCostUsd = savedCost,
            avgLatencyHitMs = rounded(number(row[6]).toDouble(), 2),
            avgLatencyMissMs = rounded(number(row[7]).toDouble(), 2),
        )
    }

    private fun number(value: Any?): Number =
        value as? Number ?: 0

    private fun decimal(value: Any?): BigDecimal =
        when (value) {
            is BigDecimal -> value
            is Number -> BigDecimal.valueOf(value.toDouble())
            else -> BigDecimal.ZERO
        }

    private fun rounded(value: Double, places: Int): Double =
        BigDecimal.valueOf(value)
            .setScale(places, RoundingMode.HALF_UP)
            .toDouble()

    private fun emptyMetrics(): GatewayMetricsResponse =
        GatewayMetricsResponse(
            totalRequests = 0,
            cacheHits = 0,
            cacheMisses = 0,
            cacheHitRate = 0.0,
            fallbackCount = 0,
            totalEstimatedCostUsd = BigDecimal.ZERO.setScale(6),
            totalSavedCostUsd = BigDecimal.ZERO.setScale(6),
            avgLatencyHitMs = 0.0,
            avgLatencyMissMs = 0.0,
        )
}
