package com.expiryoracle.app.presentation.result

import org.junit.Assert.assertTrue
import org.junit.Test

class ResultShareFormatterTest {

    @Test
    fun formatShareTextIncludesRequiredFieldsAndDisclaimer() {
        val text = ResultShareFormatter.formatShareText(
            appName = "Expiry Oracle",
            yearsText = "73 years",
            indexText = "Life Potential Index: 81",
            conclusion = "Cosmic paperwork suggests you are not done yet.",
            entertainmentDisclaimer = "For entertainment only. Not a medical prediction."
        )

        assertTrue(text.contains("Expiry Oracle"))
        assertTrue(text.contains("73 years"))
        assertTrue(text.contains("Life Potential Index: 81"))
        assertTrue(text.contains("Cosmic paperwork suggests you are not done yet."))
        assertTrue(text.contains("For entertainment only. Not a medical prediction."))
    }
}
