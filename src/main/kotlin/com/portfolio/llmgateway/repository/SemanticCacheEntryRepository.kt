package com.portfolio.llmgateway.repository

import com.portfolio.llmgateway.domain.SemanticCacheEntry
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant

interface SemanticCacheEntryRepository : JpaRepository<SemanticCacheEntry, Long> {
    fun findAllByExpiresAtAfter(now: Instant): List<SemanticCacheEntry>
}
