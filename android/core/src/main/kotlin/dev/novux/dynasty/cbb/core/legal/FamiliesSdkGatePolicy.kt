package dev.novux.dynasty.cbb.core.legal

/**
 * Surfaces that require non–child-approved SDKs or network access after the neutral age screen.
 */
object FamiliesSdkGatePolicy {
    const val MEGA_ID: String = "MEGA-LEGAL-002"

    fun allowsHttpsPackImport(band: AgeExperienceBand): Boolean = band == AgeExperienceBand.Adult

    fun allowsAdultOnlySdkInit(band: AgeExperienceBand): Boolean = band == AgeExperienceBand.Adult
}