package com.expiryoracle.app.domain.result

import com.expiryoracle.app.domain.analysis.FrameMetrics
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Fictional humorous scan outcome.
 * Entertainment-only logic: does not display or predict a lifespan in years.
 */
data class ScanResult(
    val oracleConfidenceIndex: Int,
    val lifePotentialIndex: Int,
    val jokeVariantIndex: Int,
    val objectPack: ObjectPack = ObjectPack.NONE,
    /** Replaces the conclusion when set. Does not change the indexes. */
    val rareVerdict: RareVerdict? = null
)

/**
 * Deterministic entertainment-only result generator.
 * Uses technical frame metrics and target circle diameter in CU to produce
 * reproducible, bounded, purely fictional humorous outputs.
 *
 * IMPORTANT: Contains zero medical models, zero health inference, and zero
 * biometric evaluation.
 */
object JokeResultGenerator {

    const val MIN_CONFIDENCE = 42
    const val MAX_CONFIDENCE = 99
    const val MIN_INDEX = 42
    const val MAX_INDEX = 99

    /** About one scan in [RARE_ODDS] turns up a rare verdict. */
    const val RARE_ODDS = 20L

    fun generate(
        metrics: FrameMetrics,
        variantCount: Int,
        sessionSalt: Int = 0
    ): ScanResult {
        require(variantCount > 0) { "variantCount must be positive" }

        // Entertainment-only deterministic pseudo-formula
        val brightnessComponent = (metrics.meanBrightness * 100f).roundToInt()
        val contrastComponent = (metrics.contrast * 100f).roundToInt()
        val sharpnessComponent = (metrics.sharpness * 1000f).roundToInt()
        val areaComponent = (metrics.circleAreaRatio * 100f).roundToInt()

        val rawSeed = abs(
            metrics.circleDiameterCu.toLong() * 31L +
                brightnessComponent.toLong() * 17L +
                contrastComponent.toLong() * 13L +
                sharpnessComponent.toLong() * 7L +
                areaComponent.toLong() * 11L +
                metrics.qualityIndex.toLong() * 5L +
                sessionSalt.toLong() * 19L
        )

        val confidenceSpan = (MAX_CONFIDENCE - MIN_CONFIDENCE + 1).toLong()
        val oracleConfidenceIndex = (MIN_CONFIDENCE + (rawSeed % confidenceSpan)).toInt()

        val indexSpan = (MAX_INDEX - MIN_INDEX + 1).toLong()
        val lifePotentialIndex = (MIN_INDEX + ((rawSeed / 3L + metrics.circleDiameterCu.toLong()) % indexSpan)).toInt()

        val jokeVariantIndex = ((rawSeed / 7L + metrics.circleDiameterCu.toLong()) % variantCount.toLong()).toInt()

        val rareVerdict = if ((rawSeed / 11L) % RARE_ODDS == 0L) {
            RareVerdict.entries[((rawSeed / 23L) % RareVerdict.entries.size.toLong()).toInt()]
        } else {
            null
        }

        return ScanResult(
            oracleConfidenceIndex = oracleConfidenceIndex,
            lifePotentialIndex = lifePotentialIndex,
            jokeVariantIndex = jokeVariantIndex,
            rareVerdict = rareVerdict
        )
    }
}
