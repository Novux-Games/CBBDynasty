package dev.novux.dynasty.cbb.core.legal

import java.time.DateTimeException
import java.time.LocalDate
import java.time.Period

/**
 * Neutral age screen rules — Google Play Families Policy.
 * Copy and UI must not preset a passing birth date or state a minimum age to continue.
 */
object NeutralAgeScreenPolicy {
    const val MEGA_ID: String = "MEGA-LEGAL-001"

    /** Adult threshold for mixed-audience gating (network / non–child-approved SDKs). */
    const val ADULT_AGE_YEARS: Int = 18

    const val MIN_BIRTH_YEAR: Int = 1900

    sealed class BirthDateParseResult {
        data class Ok(val date: LocalDate) : BirthDateParseResult()

        data object EmptyField : BirthDateParseResult()

        data object InvalidDate : BirthDateParseResult()

        data object FutureDate : BirthDateParseResult()

        data object YearOutOfRange : BirthDateParseResult()
    }

    fun parseBirthDate(month: Int?, day: Int?, year: Int?): BirthDateParseResult {
        if (month == null || day == null || year == null) return BirthDateParseResult.EmptyField
        if (year < MIN_BIRTH_YEAR) return BirthDateParseResult.YearOutOfRange
        val date =
            try {
                LocalDate.of(year, month, day)
            } catch (_: DateTimeException) {
                return BirthDateParseResult.InvalidDate
            }
        val today = LocalDate.now()
        if (date.isAfter(today)) return BirthDateParseResult.FutureDate
        return BirthDateParseResult.Ok(date)
    }

    fun experienceBand(birthDate: LocalDate, today: LocalDate = LocalDate.now()): AgeExperienceBand {
        val ageYears = Period.between(birthDate, today).years
        return if (ageYears >= ADULT_AGE_YEARS) AgeExperienceBand.Adult else AgeExperienceBand.Child
    }

    fun experienceBandFromParts(
        month: Int?,
        day: Int?,
        year: Int?,
        today: LocalDate = LocalDate.now(),
    ): Pair<BirthDateParseResult, AgeExperienceBand?> {
        return when (val parsed = parseBirthDate(month, day, year)) {
            is BirthDateParseResult.Ok -> parsed to experienceBand(parsed.date, today)
            else -> parsed to null
        }
    }
}