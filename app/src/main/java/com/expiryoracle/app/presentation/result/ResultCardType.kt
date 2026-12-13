package com.expiryoracle.app.presentation.result

import androidx.annotation.StringRes
import com.expiryoracle.app.R
import kotlin.random.Random

enum class ResultCardType(@StringRes val labelRes: Int) {
    REPORT(R.string.card_type_report),
    CERTIFICATE(R.string.card_type_certificate),
    LABEL(R.string.card_type_label)
}

private const val NUMBER_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

/** Which label texts to show; stable for one result thanks to [seed]. */
data class LabelVariant(val composition: Int, val storage: Int, val bestBefore: Int)

fun labelVariantOf(seed: Int, compositions: Int, storages: Int, terms: Int): LabelVariant {
    val random = Random(seed)
    return LabelVariant(
        composition = random.nextInt(compositions),
        storage = random.nextInt(storages),
        bestBefore = random.nextInt(terms)
    )
}

/** Fictional certificate number, unrelated to the device, user or frame. */
fun newCertificateNumber(random: Random = Random.Default): String =
    "EO-" + String(CharArray(6) { NUMBER_ALPHABET.random(random) })
