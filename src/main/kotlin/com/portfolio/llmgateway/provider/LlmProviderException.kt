package com.portfolio.llmgateway.provider

class LlmProviderException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
