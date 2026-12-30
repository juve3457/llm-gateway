package com.portfolio.llmgateway.dto

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.math.BigDecimal

data class CreateTenantRequest(
    @field:NotBlank
    @field:Size(max = 120)
    val name: String,

    @field:Min(1)
    val rpmLimit: Int? = null,

    @field:DecimalMin("0.01")
    val dailyBudgetUsd: BigDecimal? = null,
)
