package com.expiryoracle.app.presentation.result

import androidx.annotation.StringRes
import com.expiryoracle.app.R
import kotlin.random.Random

enum class ResultCardType(@StringRes val labelRes: Int) {
    REPORT(R.string.card_type_report),
    CERTIFICATE(R.string.card_type_certificate)
}

private const val NUMBER_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

/** Fictional certificate number, unrelated to the device, user or frame. */
fun newCertificateNumber(random: Random = Random.Default): String =
    "EO-" + String(CharArray(6) { NUMBER_ALPHABET.random(random) })
