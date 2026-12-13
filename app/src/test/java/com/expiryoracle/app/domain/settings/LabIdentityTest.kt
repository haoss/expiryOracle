package com.expiryoracle.app.domain.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class LabIdentityTest {

    @Test
    fun cleanTurnsLineBreaksIntoSpacesAndCutsOverflow() {
        assertEquals("Lab of  Things  ", LabIdentity.clean("Lab\nof  Things \t"))
        assertEquals(LabIdentity.MAX_LENGTH, LabIdentity.clean("x".repeat(50)).length)
    }

    @Test
    fun blankValueFallsBackToDefault() {
        assertEquals("Chief Oracle", "   ".orDefault("Chief Oracle"))
        assertEquals("Kettle Warden", "  Kettle Warden ".orDefault("Chief Oracle"))
    }
}
