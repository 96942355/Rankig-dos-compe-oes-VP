package com.aistudio.santrirank.mcdfbx.ai

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateItemWeightFactorTest {
    @Test
    fun highComplexityItemsAreCappedAtTwentyPercent() {
        val factor = calculateItemWeightFactor(
            items = listOf(item(complexity = 5, confidence = 0.9)),
            itemCount = 1
        )

        assertEquals(1.2, factor, 0.0)
    }

    @Test
    fun lowConfidenceAndUnclassifiedItemsKeepNeutralWeight() {
        val factor = calculateItemWeightFactor(
            items = listOf(item(complexity = 5, confidence = 0.64)),
            itemCount = 2
        )

        assertEquals(1.0, factor, 0.0)
    }

    @Test
    fun confidentItemsAreAveragedWithUnclassifiedItems() {
        val factor = calculateItemWeightFactor(
            items = listOf(
                item(complexity = 5, confidence = 0.9),
                item(complexity = 1, confidence = 0.9)
            ),
            itemCount = 4
        )

        assertEquals(1.0, factor, 0.0001)
    }

    private fun item(complexity: Int, confidence: Double) = DetectedNoteItem(
        description = "Produto",
        quantity = 1.0,
        unit = "un",
        category = "Madeira",
        complexity = complexity,
        confidence = confidence,
        reason = "Exemplo"
    )
}
