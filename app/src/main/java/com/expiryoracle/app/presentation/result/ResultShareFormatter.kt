package com.expiryoracle.app.presentation.result

/**
 * Formats a fictional scan result for sharing.
 * Designed as a dedicated component so future versions can also render
 * shareable PNG cards without changing ResultScreen logic.
 *
 * Privacy guarantee: never includes camera frames, crops, or frame metrics.
 */
object ResultShareFormatter {

    fun formatShareText(
        appName: String,
        yearsText: String,
        indexText: String,
        conclusion: String,
        entertainmentDisclaimer: String
    ): String {
        return buildString {
            appendLine(appName)
            appendLine(yearsText)
            appendLine(indexText)
            appendLine(conclusion)
            append(entertainmentDisclaimer)
        }
    }
}
