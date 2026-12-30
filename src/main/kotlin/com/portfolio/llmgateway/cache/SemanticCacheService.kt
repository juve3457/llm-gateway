package com.portfolio.llmgateway.cache

import com.portfolio.llmgateway.domain.SemanticCacheEntry
import com.portfolio.llmgateway.repository.SemanticCacheEntryRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.time.temporal.ChronoUnit

@Service
class SemanticCacheService(
    private val cacheEntryRepository: SemanticCacheEntryRepository,
    private val embeddingProvider: EmbeddingProvider,
    private val objectMapper: ObjectMapper,
    @Value("\${app.gateway.cache.similarity-threshold:0.85}")
    private val similarityThreshold: Double,
    @Value("\${app.gateway.cache.ttl-hours:24}")
    private val ttlHours: Long,
) {
    @Transactional
    fun lookup(prompt: String): CacheLookupResult? {
        val queryVector = embeddingProvider.embed(prompt)
        val entries = cacheEntryRepository.findAllByExpiresAtAfter(Instant.now())
        var bestResult: CacheLookupResult? = null

        entries.forEach { entry ->
            val entryVector = objectMapper.readValue(
                entry.embeddingJson,
                object : TypeReference<List<Double>>() {},
            )
            val score = VectorMath.cosineSimilarity(queryVector, entryVector)
            val currentBest = bestResult
            if (currentBest == null || score > currentBest.similarityScore) {
                bestResult = CacheLookupResult(entry, score)
            }
        }

        val result = bestResult ?: return null
        if (result.similarityScore < similarityThreshold) {
            return null
        }
        result.entry.hitCount += 1
        cacheEntryRepository.save(result.entry)
        return result
    }

    @Transactional
    fun store(
        prompt: String,
        responseText: String,
        modelUsed: String,
        promptTokens: Int,
        completionTokens: Int,
    ): SemanticCacheEntry {
        val embeddingJson = objectMapper.writeValueAsString(embeddingProvider.embed(prompt))
        val entry = SemanticCacheEntry(
            promptText = prompt,
            embeddingJson = embeddingJson,
            responseText = responseText,
            modelUsed = modelUsed,
            promptTokens = promptTokens,
            completionTokens = completionTokens,
            expiresAt = Instant.now().plus(ttlHours, ChronoUnit.HOURS),
        )
        return cacheEntryRepository.save(entry)
    }
}
