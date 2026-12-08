package dev.novux.dynasty.cbb.core.shell

import dev.novux.dynasty.cbb.core.legal.AgeExperienceBand

/**
 * After age-gate persistence, navigate on a later frame once [experienceBand] is no longer
 * [AgeExperienceBand.Unspecified] — avoids NavHost + Compose slot corruption when DataStore
 * and navigation run in the same callback ([MEGA-SHELL-088]).
 */
object AgeGatePersistNavigationPolicy {
    const val MEGA_ID: String = "MEGA-SHELL-088"

    fun shouldNavigateToShell(
        awaitingNavigation: Boolean,
        experienceBand: AgeExperienceBand,
    ): Boolean =
        awaitingNavigation && experienceBand != AgeExperienceBand.Unspecified
}