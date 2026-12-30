package com.portfolio.llmgateway.service

import com.portfolio.llmgateway.domain.Tenant
import com.portfolio.llmgateway.dto.CreateTenantRequest
import com.portfolio.llmgateway.dto.TenantResponse
import com.portfolio.llmgateway.exception.BudgetExceededException
import com.portfolio.llmgateway.exception.DuplicateTenantNameException
import com.portfolio.llmgateway.exception.InvalidApiKeyException
import com.portfolio.llmgateway.exception.RateLimitExceededException
import com.portfolio.llmgateway.exception.TenantNotFoundException
import com.portfolio.llmgateway.repository.GatewayRequestRepository
import com.portfolio.llmgateway.repository.TenantRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

@Service
class TenantService(
    private val tenantRepository: TenantRepository,
    private val gatewayRequestRepository: GatewayRequestRepository,
    @Value("\${app.gateway.default-rpm-limit:60}")
    private val defaultRpmLimit: Int,
    @Value("\${app.gateway.default-daily-budget-usd:5.00}")
    private val defaultDailyBudgetUsd: BigDecimal,
) {
    @Transactional
    fun createTenant(request: CreateTenantRequest): TenantResponse {
        val name = request.name.trim()
        if (tenantRepository.existsByName(name)) {
            throw DuplicateTenantNameException(name)
        }

        val tenant = Tenant(
            name = name,
            apiKey = "gw_${UUID.randomUUID().toString().replace("-", "")}",
            rpmLimit = request.rpmLimit ?: defaultRpmLimit,
            dailyBudgetUsd = request.dailyBudgetUsd ?: defaultDailyBudgetUsd,
        )
        return tenantRepository.save(tenant).toResponse()
    }

    @Transactional(readOnly = true)
    fun getTenants(): List<TenantResponse> =
        tenantRepository.findAll().map { it.toResponse() }

    @Transactional(readOnly = true)
    fun getTenant(tenantId: Long): TenantResponse =
        findTenant(tenantId).toResponse()

    @Transactional
    fun updateStatus(tenantId: Long, active: Boolean): TenantResponse {
        val tenant = findTenant(tenantId)
        tenant.active = active
        return tenantRepository.save(tenant).toResponse()
    }

    @Transactional(readOnly = true)
    fun authenticateAndCheckLimits(apiKey: String): Tenant {
        val tenant = tenantRepository.findByApiKey(apiKey)
            ?: throw InvalidApiKeyException()
        if (!tenant.active) {
            throw InvalidApiKeyException()
        }

        val now = Instant.now()
        val rpmCount = gatewayRequestRepository.countByTenantIdAndCreatedAtAfter(
            tenant.id ?: throw TenantNotFoundException("Tenant id is missing"),
            now.minusSeconds(60),
        )
        if (rpmCount >= tenant.rpmLimit) {
            throw RateLimitExceededException("RPM limit of ${tenant.rpmLimit} exceeded")
        }

        val utcStartOfDay = now.atZone(ZoneOffset.UTC)
            .toLocalDate()
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
        val dailySpend = gatewayRequestRepository.sumCostByTenantIdSince(
            tenant.id ?: throw TenantNotFoundException("Tenant id is missing"),
            utcStartOfDay,
        )
        if (dailySpend >= tenant.dailyBudgetUsd) {
            throw BudgetExceededException("Daily budget of ${tenant.dailyBudgetUsd} USD exceeded")
        }

        return tenant
    }

    private fun findTenant(tenantId: Long): Tenant =
        tenantRepository.findById(tenantId).orElseThrow {
            TenantNotFoundException("Tenant with id $tenantId not found")
        }

    private fun Tenant.toResponse(): TenantResponse =
        TenantResponse(
            id = id ?: throw TenantNotFoundException("Tenant id is missing"),
            name = name,
            apiKey = apiKey,
            rpmLimit = rpmLimit,
            dailyBudgetUsd = dailyBudgetUsd,
            active = active,
            createdAt = createdAt,
        )
}
