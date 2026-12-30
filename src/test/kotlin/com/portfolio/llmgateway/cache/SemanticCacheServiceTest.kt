package com.portfolio.llmgateway.cache

import com.portfolio.llmgateway.domain.SemanticCacheEntry
import com.portfolio.llmgateway.repository.SemanticCacheEntryRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.kotlin.any
import tools.jackson.databind.ObjectMapper
import java.time.Instant

class SemanticCacheServiceTest {
    private val repository = Mockito.mock(SemanticCacheEntryRepository::class.java)
    private val embeddingProvider = Mockito.mock(EmbeddingProvider::class.java)
    private val objectMapper = ObjectMapper()

    @Test
    fun returnsCachedEntryAtOrAboveThresholdAndIncrementsHitCount() {
        val entry = SemanticCacheEntry(
            promptText = "cached",
            embeddingJson = "[1.0,0.0]",
            responseText = "answer",
            modelUsed = "primary-gpt-4o",
            expiresAt = Instant.now().plusSeconds(60),
        )
        Mockito.`when`(embeddingProvider.embed("query")).thenReturn(listOf(1.0, 0.0))
        Mockito.`when`(repository.findAllByExpiresAtAfter(any<Instant>()))
            .thenReturn(listOf(entry))
        val service = SemanticCacheService(repository, embeddingProvider, objectMapper, 0.85, 24)

        val result = service.lookup("query")

        assertEquals(1.0, result?.similarityScore)
        assertEquals(1, entry.hitCount)
        Mockito.verify(repository).save(entry)
    }

    @Test
    fun returnsNullBelowThreshold() {
        val entry = SemanticCacheEntry(
            promptText = "cached",
            embeddingJson = "[0.0,1.0]",
            responseText = "answer",
            modelUsed = "primary-gpt-4o",
            expiresAt = Instant.now().plusSeconds(60),
        )
        Mockito.`when`(embeddingProvider.embed("query")).thenReturn(listOf(1.0, 0.0))
        Mockito.`when`(repository.findAllByExpiresAtAfter(any<Instant>()))
            .thenReturn(listOf(entry))
        val service = SemanticCacheService(repository, embeddingProvider, objectMapper, 0.85, 24)

        assertNull(service.lookup("query"))
        assertEquals(0, entry.hitCount)
        Mockito.verify(repository, Mockito.never()).save(entry)
    }
}
