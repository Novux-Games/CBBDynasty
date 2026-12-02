package dev.novux.dynasty.cbb.core.legal

/**
 * Experience band chosen after the neutral age screen (Google Play Families Policy).
 * Birth date is not retained — only this coarse band.
 */
enum class AgeExperienceBand {
    /** Age gate not completed yet. */
    Unspecified,

    /** User is treated as under the adult threshold for gated SDK/network surfaces. */
    Child,

    /** User may access adult-only SDK/network surfaces. */
    Adult,
}