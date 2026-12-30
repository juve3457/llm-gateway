package com.portfolio.llmgateway.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "gateway_requests")
class GatewayRequest(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    var tenant: Tenant = Tenant(),

    @Column(name = "prompt_text", nullable = false, columnDefinition = "TEXT")
    var promptText: String = "",

    @Column(name = "model_requested", nullable = false, length = 100)
    var modelRequested: String = "",

    @Column(name = "model_used", nullable = false, length = 100)
    var modelUsed: String = "",

    @Enumerated(EnumType.STRING)
    @Column(name = "cache_status", nullable = false, length = 20)
    var cacheStatus: CacheStatus = CacheStatus.MISS,

    @Column(name = "similarity_score")
    var similarityScore: Double? = null,

    @Column(name = "fallback_used", nullable = false)
    var fallbackUsed: Boolean = false,

    @Column(name = "prompt_tokens", nullable = false)
    var promptTokens: Int = 0,

    @Column(name = "completion_tokens", nullable = false)
    var completionTokens: Int = 0,

    @Column(name = "estimated_cost_usd", nullable = false, precision = 10, scale = 6)
    var estimatedCostUsd: BigDecimal = BigDecimal.ZERO,

    @Column(name = "saved_cost_usd", nullable = false, precision = 10, scale = 6)
    var savedCostUsd: BigDecimal = BigDecimal.ZERO,

    @Column(name = "latency_ms", nullable = false)
    var latencyMs: Long = 0,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
