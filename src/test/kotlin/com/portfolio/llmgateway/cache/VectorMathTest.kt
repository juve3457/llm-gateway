package com.portfolio.llmgateway.cache

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VectorMathTest {
    @Test
    fun identicalVectorsYieldOne() {
        assertEquals(1.0, VectorMath.cosineSimilarity(listOf(1.0, 2.0), listOf(1.0, 2.0)))
    }

    @Test
    fun orthogonalAndZeroVectorsYieldZero() {
        assertEquals(0.0, VectorMath.cosineSimilarity(listOf(1.0, 0.0), listOf(0.0, 1.0)))
        assertEquals(0.0, VectorMath.cosineSimilarity(listOf(0.0, 0.0), listOf(1.0, 1.0)))
    }

    @Test
    fun mismatchedDimensionsYieldZero() {
        assertEquals(0.0, VectorMath.cosineSimilarity(listOf(1.0), listOf(1.0, 0.0)))
    }
}
