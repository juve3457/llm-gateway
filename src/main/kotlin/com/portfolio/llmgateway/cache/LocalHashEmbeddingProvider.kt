package com.portfolio.llmgateway.cache

import org.springframework.stereotype.Component
import kotlin.math.sqrt

@Component
class LocalHashEmbeddingProvider : EmbeddingProvider {
    companion object {
        const val DIMENSION = 64
        private val STOP_WORDS = setOf(
            "a", "an", "and", "are", "as", "at", "be", "by", "for", "from",
            "in", "is", "it", "of", "on", "or", "that", "the", "to", "was",
            "were", "will", "with",
        )
        private val PUNCTUATION = Regex("[^a-z0-9\\s]")
        private val WHITESPACE = Regex("\\s+")
    }

    override fun embed(text: String): List<Double> {
        val normalized = text.lowercase()
            .replace(PUNCTUATION, " ")
            .trim()
        val tokens = WHITESPACE.split(normalized)
            .filter { it.isNotBlank() && it.length > 2 && it !in STOP_WORDS }

        val vector = DoubleArray(DIMENSION)
        tokens.forEach { token ->
            vector[stableHash(token) % DIMENSION] += 1.0
            if (token.length >= 3) {
                token.windowed(3).forEach { gram ->
                    vector[stableHash(gram) % DIMENSION] += 0.35
                }
            }
        }

        val norm = sqrt(vector.sumOf { it * it })
        if (norm == 0.0) {
            return vector.toList()
        }
        return vector.map { it / norm }
    }

    private fun stableHash(value: String): Int {
        var hash = 2166136261L
        value.forEach { character ->
            hash = (hash xor character.code.toLong()) * 16777619L
            hash = hash and 0xffffffffL
        }
        return (hash % DIMENSION.toLong()).toInt()
    }
}
