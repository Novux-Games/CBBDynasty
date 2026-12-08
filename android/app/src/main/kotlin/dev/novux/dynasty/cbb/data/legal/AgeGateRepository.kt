package dev.novux.dynasty.cbb.data.legal

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.novux.dynasty.cbb.core.legal.AgeExperienceBand
import dev.novux.dynasty.cbb.core.legal.NeutralAgeScreenPolicy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.ageGateDataStore: DataStore<Preferences> by preferencesDataStore(name = "age_gate")

class AgeGateRepository(
    private val context: Context,
) {
    val experienceBandFlow: Flow<AgeExperienceBand> =
        context.ageGateDataStore.data
            .map { prefs -> prefs.toExperienceBand() }
            .distinctUntilChanged()

    suspend fun currentExperienceBand(): AgeExperienceBand = experienceBandFlow.first()

    suspend fun completeAgeGate(birthDate: LocalDate) {
        val band = NeutralAgeScreenPolicy.experienceBand(birthDate)
        context.ageGateDataStore.edit { prefs ->
            prefs[Keys.EXPERIENCE_BAND] = band.name
        }
    }

    private fun Preferences.toExperienceBand(): AgeExperienceBand {
        val raw = this[Keys.EXPERIENCE_BAND] ?: return AgeExperienceBand.Unspecified
        return runCatching { AgeExperienceBand.valueOf(raw) }.getOrDefault(AgeExperienceBand.Unspecified)
    }

    private object Keys {
        val EXPERIENCE_BAND = stringPreferencesKey("experience_band")
    }
}