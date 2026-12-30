package com.portfolio.llmgateway.repository

import com.portfolio.llmgateway.domain.Tenant
import org.springframework.data.jpa.repository.JpaRepository

interface TenantRepository : JpaRepository<Tenant, Long> {
    fun findByApiKey(apiKey: String): Tenant?

    fun existsByName(name: String): Boolean
}
