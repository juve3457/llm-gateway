package com.portfolio.llmgateway.cache

import com.portfolio.llmgateway.domain.SemanticCacheEntry

data class CacheLookupResult(
    val entry: SemanticCacheEntry,
    val similarityScore: Double,
)
