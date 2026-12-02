package dev.novux.dynasty.cbb.core.shell

import dev.novux.dynasty.cbb.core.legal.AgeExperienceBand

/**
 * Cold-start route order — neutral age screen before studio / splash when gate is incomplete.
 */
object LaunchAgeGateOrderPolicy {
    const val MEGA_ID: String = "MEGA-SHELL-086"

    fun requiresAgeGateScreen(band: AgeExperienceBand): Boolean = band == AgeExperienceBand.Unspecified
}