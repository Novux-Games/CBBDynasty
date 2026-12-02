package dev.novux.dynasty.cbb.core.legal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import dev.novux.dynasty.cbb.core.shell.LaunchAgeGateOrderPolicy

class NeutralAgeScreenPolicyTest {
    @Test
    fun parseBirthDate_rejectsEmptyFields() {
        assertEquals(
            NeutralAgeScreenPolicy.BirthDateParseResult.EmptyField,
            NeutralAgeScreenPolicy.parseBirthDate(null, 1, 2000),
        )
    }

    @Test
    fun parseBirthDate_rejectsInvalidCalendarDate() {
        assertEquals(
            NeutralAgeScreenPolicy.BirthDateParseResult.InvalidDate,
            NeutralAgeScreenPolicy.parseBirthDate(2, 30, 2000),
        )
    }

    @Test
    fun parseBirthDate_rejectsFutureDate() {
        val future = LocalDate.now().plusDays(1)
        assertEquals(
            NeutralAgeScreenPolicy.BirthDateParseResult.FutureDate,
            NeutralAgeScreenPolicy.parseBirthDate(
                future.monthValue,
                future.dayOfMonth,
                future.year,
            ),
        )
    }

    @Test
    fun experienceBand_adultAtThreshold() {
        val today = LocalDate.of(2026, 6, 15)
        val birth = LocalDate.of(2008, 6, 15)
        assertEquals(
            AgeExperienceBand.Adult,
            NeutralAgeScreenPolicy.experienceBand(birth, today),
        )
    }

    @Test
    fun experienceBand_childBelowThreshold() {
        val today = LocalDate.of(2026, 6, 15)
        val birth = LocalDate.of(2015, 1, 1)
        assertEquals(
            AgeExperienceBand.Child,
            NeutralAgeScreenPolicy.experienceBand(birth, today),
        )
    }

    @Test
    fun familiesGate_blocksPackImportForChild() {
        assertTrue(!FamiliesSdkGatePolicy.allowsHttpsPackImport(AgeExperienceBand.Child))
        assertTrue(FamiliesSdkGatePolicy.allowsHttpsPackImport(AgeExperienceBand.Adult))
    }

    @Test
    fun launchOrder_requiresGateWhenUnspecified() {
        assertTrue(LaunchAgeGateOrderPolicy.requiresAgeGateScreen(AgeExperienceBand.Unspecified))
        assertTrue(!LaunchAgeGateOrderPolicy.requiresAgeGateScreen(AgeExperienceBand.Adult))
    }

    @Test
    fun experienceBandFromParts_returnsNullBandOnParseFailure() {
        val (parsed, band) = NeutralAgeScreenPolicy.experienceBandFromParts(1, 15, 1990)
        assertTrue(parsed is NeutralAgeScreenPolicy.BirthDateParseResult.Ok)
        assertEquals(AgeExperienceBand.Adult, band)
        val (bad, badBand) = NeutralAgeScreenPolicy.experienceBandFromParts(2, 30, 2000)
        assertEquals(NeutralAgeScreenPolicy.BirthDateParseResult.InvalidDate, bad)
        assertNull(badBand)
    }
}