package com.portfolio.llmgateway.controller

import com.portfolio.llmgateway.dto.GatewayMetricsResponse
import com.portfolio.llmgateway.service.MetricsService
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/metrics")
class MetricsController(
    private val metricsService: MetricsService,
) {
    @GetMapping
    @Operation(summary = "Get gateway analytics")
    fun getMetrics(): ResponseEntity<GatewayMetricsResponse> =
        ResponseEntity.ok(metricsService.getMetrics())
}
