package com.portfolio.llmgateway.cache

interface EmbeddingProvider {
    fun embed(text: String): List<Double>
}
