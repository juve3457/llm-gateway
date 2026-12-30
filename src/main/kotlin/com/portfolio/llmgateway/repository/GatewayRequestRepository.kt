package com.portfolio.llmgateway.repository

import com.portfolio.llmgateway.domain.GatewayRequest
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.math.BigDecimal
import java.time.Instant

interface GatewayRequestRepository : JpaRepository<GatewayRequest, Long> {
    fun countByTenantIdAndCreatedAtAfter(tenantId: Long, since: Instant): Long

    fun findAllByOrderByCreatedAtDesc(): List<GatewayRequest>

    @Query(
        """
        SELECT COALESCE(SUM(r.estimatedCostUsd), 0)
        FROM GatewayRequest r
        WHERE r.tenant.id = :tenantId
          AND r.createdAt >= :since
        """,
    )
    fun sumCostByTenantIdSince(tenantId: Long, since: Instant): BigDecimal

    @Query(
        """
        SELECT COUNT(r),
               COALESCE(SUM(CASE WHEN r.cacheStatus = com.portfolio.llmgateway.domain.CacheStatus.HIT THEN 1 ELSE 0 END), 0),
               COALESCE(SUM(CASE WHEN r.cacheStatus = com.portfolio.llmgateway.domain.CacheStatus.MISS THEN 1 ELSE 0 END), 0),
               COALESCE(SUM(CASE WHEN r.fallbackUsed = true THEN 1 ELSE 0 END), 0),
               COALESCE(SUM(r.estimatedCostUsd), 0),
               COALESCE(SUM(r.savedCostUsd), 0),
               AVG(CASE WHEN r.cacheStatus = com.portfolio.llmgateway.domain.CacheStatus.HIT THEN r.latencyMs ELSE NULL END),
               AVG(CASE WHEN r.cacheStatus = com.portfolio.llmgateway.domain.CacheStatus.MISS THEN r.latencyMs ELSE NULL END)
        FROM GatewayRequest r
        """,
    )
    fun calculateMetrics(): List<Array<Any?>>
}
