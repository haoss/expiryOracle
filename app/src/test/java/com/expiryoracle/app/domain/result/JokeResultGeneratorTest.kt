package com.expiryoracle.app.domain.result

import com.expiryoracle.app.domain.analysis.FrameMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JokeResultGeneratorTest {

    private val sampleMetrics = FrameMetrics(
        frameWidth = 1080,
        frameHeight = 1920,
        circleDiameterCu = 42,
        circleAreaRatio = 0.22f,
        meanBrightness = 0.51f,
        contrast = 0.18f,
        sharpness = 0.015f,
        qualityIndex = 78
    )

    @Test
    fun generateIsDeterministicForSameInputs() {
        val first = JokeResultGenerator.generate(sampleMetrics, variantCount = 16, sessionSalt = 7)
        val second = JokeResultGenerator.generate(sampleMetrics, variantCount = 16, sessionSalt = 7)
        assertEquals(first, second)
    }

    @Test
    fun generateProducesValuesWithinSafeHumorousBounds() {
        for (diameter in 10..100 step 5) {
            val result = JokeResultGenerator.generate(
                metrics = sampleMetrics.copy(circleDiameterCu = diameter),
                variantCount = 16,
                sessionSalt = diameter
            )
            assertTrue(result.oracleConfidenceIndex in JokeResultGenerator.MIN_CONFIDENCE..JokeResultGenerator.MAX_CONFIDENCE)
            assertTrue(result.lifePotentialIndex in JokeResultGenerator.MIN_INDEX..JokeResultGenerator.MAX_INDEX)
            assertTrue(result.jokeVariantIndex in 0 until 16)
        }
    }

    @Test
    fun generateHandlesExtremeNegativeSaltWithoutOverflow() {
        val result = JokeResultGenerator.generate(
            metrics = sampleMetrics,
            variantCount = 16,
            sessionSalt = Int.MIN_VALUE
        )
        assertTrue(result.oracleConfidenceIndex in JokeResultGenerator.MIN_CONFIDENCE..JokeResultGenerator.MAX_CONFIDENCE)
        assertTrue(result.lifePotentialIndex in JokeResultGenerator.MIN_INDEX..JokeResultGenerator.MAX_INDEX)
        assertTrue(result.jokeVariantIndex in 0 until 16)
    }

    @Test
    fun rareVerdictsAreRareButAllReachable() {
        val results = (0 until 4000).map { salt ->
            JokeResultGenerator.generate(sampleMetrics, variantCount = 16, sessionSalt = salt)
        }
        val rare = results.mapNotNull { it.rareVerdict }
        // About one scan in twenty.
        assertTrue("rare count ${rare.size}", rare.size in 120..320)
        assertEquals(RareVerdict.entries.toSet(), rare.toSet())
    }

    @Test
    fun rareVerdictIdsAreUnique() {
        val ids = RareVerdict.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        RareVerdict.entries.forEach { assertEquals(it, RareVerdict.fromId(it.id)) }
    }
}
