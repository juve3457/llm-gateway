package com.portfolio.llmgateway.exception

class InvalidApiKeyException(message: String = "Invalid or inactive API key") :
    RuntimeException(message)
