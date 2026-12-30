package com.portfolio.llmgateway.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "tenants")
class Tenant(
    @Column(nullable = false, length = 120, unique = true)
    var name: String = "",

    @Column(name = "api_key", nullable = false, length = 128, unique = true)
    var apiKey: String = "",

    @Column(name = "rpm_limit", nullable = false)
    var rpmLimit: Int = 0,

    @Column(name = "daily_budget_usd", nullable = false, precision = 10, scale = 4)
    var dailyBudgetUsd: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false)
    var active: Boolean = true,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
