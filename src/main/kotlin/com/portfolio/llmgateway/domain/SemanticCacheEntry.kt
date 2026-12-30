package com.portfolio.llmgateway.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "semantic_cache_entries")
class SemanticCacheEntry(
    @Column(name = "prompt_text", nullable = false, columnDefinition = "TEXT")
    var promptText: String = "",

    @Column(name = "embedding_json", nullable = false, columnDefinition = "TEXT")
    var embeddingJson: String = "",

    @Column(name = "response_text", nullable = false, columnDefinition = "TEXT")
    var responseText: String = "",

    @Column(name = "model_used", nullable = false, length = 100)
    var modelUsed: String = "",

    @Column(name = "prompt_tokens", nullable = false)
    var promptTokens: Int = 0,

    @Column(name = "completion_tokens", nullable = false)
    var completionTokens: Int = 0,

    @Column(name = "hit_count", nullable = false)
    var hitCount: Int = 0,

    @Column(name = "expires_at", nullable = false)
    var expiresAt: Instant = Instant.now(),

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
