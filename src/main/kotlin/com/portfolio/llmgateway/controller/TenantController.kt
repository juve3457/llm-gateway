package com.portfolio.llmgateway.controller

import com.portfolio.llmgateway.dto.CreateTenantRequest
import com.portfolio.llmgateway.dto.TenantResponse
import com.portfolio.llmgateway.dto.UpdateTenantStatusRequest
import com.portfolio.llmgateway.service.TenantService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/api/v1/tenants")
class TenantController(
    private val tenantService: TenantService,
) {
    @PostMapping
    @Operation(summary = "Create a tenant")
    fun createTenant(@Valid @RequestBody request: CreateTenantRequest): ResponseEntity<TenantResponse> {
        val response = tenantService.createTenant(request)
        return ResponseEntity.created(URI.create("/api/v1/tenants/${response.id}")).body(response)
    }

    @GetMapping
    @Operation(summary = "List tenants")
    fun getTenants(): ResponseEntity<List<TenantResponse>> =
        ResponseEntity.ok(tenantService.getTenants())

    @GetMapping("/{tenantId}")
    @Operation(summary = "Get tenant by ID")
    fun getTenant(@PathVariable tenantId: Long): ResponseEntity<TenantResponse> =
        ResponseEntity.ok(tenantService.getTenant(tenantId))

    @PatchMapping("/{tenantId}/status")
    @Operation(summary = "Activate or deactivate a tenant")
    fun updateStatus(
        @PathVariable tenantId: Long,
        @Valid @RequestBody request: UpdateTenantStatusRequest,
    ): ResponseEntity<TenantResponse> =
        ResponseEntity.ok(tenantService.updateStatus(tenantId, request.active))
}
