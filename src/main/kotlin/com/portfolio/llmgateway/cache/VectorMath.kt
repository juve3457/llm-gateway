package com.portfolio.llmgateway.cache

import kotlin.math.round
import kotlin.math.sqrt

object VectorMath {
    fun cosineSimilarity(a: List<Double>, b: List<Double>): Double {
        if (a.size != b.size || a.isEmpty()) {
            return 0.0
        }

        var dot = 0.0
        var normA = 0.0
        var normB = 0.0
        for (index in a.indices) {
            dot += a[index] * b[index]
            normA += a[index] * a[index]
            normB += b[index] * b[index]
        }
        if (normA == 0.0 || normB == 0.0) {
            return 0.0
        }

        val similarity = dot / (sqrt(normA) * sqrt(normB))
        val bounded = similarity.coerceIn(0.0, 1.0)
        return round(bounded * 10_000) / 10_000
    }
}
