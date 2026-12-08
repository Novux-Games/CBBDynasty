package dev.novux.dynasty.cbb.core.shell

import dev.novux.dynasty.cbb.core.legal.AgeExperienceBand
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgeGatePersistNavigationPolicyTest {
    @Test
    fun shouldNavigate_falseWhileBandUnspecified() {
        assertFalse(
            AgeGatePersistNavigationPolicy.shouldNavigateToShell(
                awaitingNavigation = true,
                experienceBand = AgeExperienceBand.Unspecified,
            ),
        )
    }

    @Test
    fun shouldNavigate_trueAfterBandResolved() {
        assertTrue(
            AgeGatePersistNavigationPolicy.shouldNavigateToShell(
                awaitingNavigation = true,
                experienceBand = AgeExperienceBand.Adult,
            ),
        )
    }
}