package com.portfolio.llmgateway.dto

import java.math.BigDecimal
import java.time.Instant

data class TenantResponse(
    val id: Long,
    val name: String,
    val apiKey: String,
    val rpmLimit: Int,
    val dailyBudgetUsd: BigDecimal,
    val active: Boolean,
    val createdAt: Instant,
)
