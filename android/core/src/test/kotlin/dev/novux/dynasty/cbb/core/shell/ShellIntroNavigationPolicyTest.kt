package dev.novux.dynasty.cbb.core.shell

import dev.novux.dynasty.cbb.core.legal.AgeExperienceBand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShellIntroNavigationPolicyTest {
    @Test
    fun navStartDestination_ageGateIncomplete_usesAgeGateRoute() {
        val requires =
            LaunchAgeGateOrderPolicy.requiresAgeGateScreen(AgeExperienceBand.Unspecified)
        assertTrue(requires)
        assertEquals(
            ShellIntroNavigationPolicy.ROUTE_AGE_GATE,
            ShellIntroNavigationPolicy.navStartDestinationAtLaunch(
                requiresAgeGateScreen = true,
                shellEntryRoute = ShellIntroNavigationPolicy.ROUTE_SPLASH,
            ),
        )
    }

    @Test
    fun navStartDestination_ageGateComplete_usesShellEntry() {
        val requires =
            LaunchAgeGateOrderPolicy.requiresAgeGateScreen(AgeExperienceBand.Adult)
        assertEquals(
            "studio",
            ShellIntroNavigationPolicy.navStartDestinationAtLaunch(
                requiresAgeGateScreen = requires,
                shellEntryRoute = "studio",
            ),
        )
    }

    @Test
    fun splashToHome_usesShellEntryRouteCapturedAtLaunch() {
        assertEquals(
            "studio",
            ShellIntroNavigationPolicy.splashToHomePopUpInclusive("studio"),
        )
    }
}