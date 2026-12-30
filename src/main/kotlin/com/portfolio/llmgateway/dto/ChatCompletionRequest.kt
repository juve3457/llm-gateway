package com.portfolio.llmgateway.dto

import jakarta.validation.constraints.NotBlank

data class ChatCompletionRequest(
    @field:NotBlank
    val prompt: String,

    val model: String? = null,

    val bypassCache: Boolean = false,
)
