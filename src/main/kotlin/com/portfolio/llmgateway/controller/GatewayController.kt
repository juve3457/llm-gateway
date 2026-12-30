package com.portfolio.llmgateway.controller

import com.portfolio.llmgateway.dto.ChatCompletionRequest
import com.portfolio.llmgateway.dto.ChatCompletionResponse
import com.portfolio.llmgateway.service.GatewayService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/chat")
class GatewayController(
    private val gatewayService: GatewayService,
) {
    @PostMapping("/completions")
    @Operation(
        summary = "Generate a chat completion",
        security = [SecurityRequirement(name = "X-API-Key")],
    )
    fun createCompletion(
        @RequestHeader("X-API-Key") apiKey: String,
        @Valid @RequestBody request: ChatCompletionRequest,
    ): ResponseEntity<ChatCompletionResponse> =
        ResponseEntity.ok(gatewayService.handleCompletion(apiKey, request))
}
