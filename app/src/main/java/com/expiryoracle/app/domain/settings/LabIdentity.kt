package com.expiryoracle.app.domain.settings

/** User-chosen laboratory shown on Premium cards. Both fields may be blank. */
data class LabIdentity(
    val name: String = "",
    val operatorTitle: String = ""
) {
    companion object {
        const val MAX_LENGTH = 30

        /** Keeps what the user types (spaces included); line breaks become spaces, overflow is cut. */
        fun clean(input: String): String =
            input.map { if (it.isISOControl()) ' ' else it }.joinToString("").take(MAX_LENGTH)
    }
}

/** Text for a card: the trimmed custom value, or [default] when it is blank. */
fun String.orDefault(default: String): String = trim().ifEmpty { default }
