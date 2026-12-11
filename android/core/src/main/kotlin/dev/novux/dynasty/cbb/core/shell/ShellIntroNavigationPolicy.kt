package dev.novux.dynasty.cbb.core.shell

/**
 * Intro stack navigation — age gate, studio, splash ([MEGA-SHELL-087]).
 *
 * [navStartDestinationAtLaunch] must be captured once per process: if it changes when the age
 * gate persists a band, Navigation Compose can reset the graph and crash cold-start review flows.
 */
object ShellIntroNavigationPolicy {
    const val MEGA_ID: String = "MEGA-SHELL-087"

    const val ROUTE_AGE_GATE: String = "age_gate"

    const val ROUTE_SPLASH: String = "splash"

    fun navStartDestinationAtLaunch(requiresAgeGateScreen: Boolean, shellEntryRoute: String): String =
        if (requiresAgeGateScreen) ROUTE_AGE_GATE else shellEntryRoute

    /**
     * Inclusive [popUpTo] target when leaving splash for home — the studio/splash entry route
     * captured at launch (not the age-gate route).
     */
    fun splashToHomePopUpInclusive(shellEntryRouteAtLaunch: String): String = shellEntryRouteAtLaunch
}