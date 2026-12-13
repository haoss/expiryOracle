package com.expiryoracle.app.presentation.result

import kotlin.random.Random
import org.junit.Assert.assertTrue
import org.junit.Test

class CertificateNumberTest {

    @Test
    fun numberHasPrefixAndSixUnambiguousCharacters() {
        val random = Random(7)
        repeat(200) {
            val number = newCertificateNumber(random)
            assertTrue(number, Regex("EO-[A-HJ-NP-Z2-9]{6}").matches(number))
        }
    }
}
