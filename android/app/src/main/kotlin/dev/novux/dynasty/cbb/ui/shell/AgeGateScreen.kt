package dev.novux.dynasty.cbb.ui.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.novux.dynasty.cbb.R
import dev.novux.dynasty.cbb.core.legal.NeutralAgeScreenPolicy
import dev.novux.dynasty.cbb.core.shell.AgeGatePersistNavigationPolicy
import dev.novux.dynasty.cbb.data.legal.AgeGateRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Neutral age screen — Google Play Families Policy ([NeutralAgeScreenPolicy], [AgeGatePersistNavigationPolicy]). */
@Composable
fun AgeGateScreen(
    ageGateRepository: AgeGateRepository,
    /** Persist finished; parent navigates when [experienceBand] flow updates ([AgeGatePersistNavigationPolicy]). */
    onAgeGatePersisted: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var monthText by remember { mutableStateOf("") }
    var dayText by remember { mutableStateOf("") }
    var yearText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.age_gate_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.age_gate_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = monthText,
            onValueChange = {
                monthText = it.filter { ch -> ch.isDigit() }.take(2)
                errorMessage = null
            },
            label = { Text(stringResource(R.string.age_gate_month_label)) },
            placeholder = { Text(stringResource(R.string.age_gate_month_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("age_gate_month"),
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = dayText,
            onValueChange = {
                dayText = it.filter { ch -> ch.isDigit() }.take(2)
                errorMessage = null
            },
            label = { Text(stringResource(R.string.age_gate_day_label)) },
            placeholder = { Text(stringResource(R.string.age_gate_day_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("age_gate_day"),
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = yearText,
            onValueChange = {
                yearText = it.filter { ch -> ch.isDigit() }.take(4)
                errorMessage = null
            },
            label = { Text(stringResource(R.string.age_gate_year_label)) },
            placeholder = { Text(stringResource(R.string.age_gate_year_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("age_gate_year"),
        )

        errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                val month = monthText.toIntOrNull()
                val day = dayText.toIntOrNull()
                val year = yearText.toIntOrNull()
                val (parsed, _) = NeutralAgeScreenPolicy.experienceBandFromParts(month, day, year)
                when (parsed) {
                    is NeutralAgeScreenPolicy.BirthDateParseResult.Ok -> {
                        scope.launch {
                            withContext(Dispatchers.IO + NonCancellable) {
                                runCatching { ageGateRepository.completeAgeGate(parsed.date) }
                            }
                            onAgeGatePersisted()
                        }
                    }
                    NeutralAgeScreenPolicy.BirthDateParseResult.EmptyField ->
                        errorMessage = context.getString(R.string.age_gate_error_incomplete)
                    NeutralAgeScreenPolicy.BirthDateParseResult.InvalidDate ->
                        errorMessage = context.getString(R.string.age_gate_error_invalid_date)
                    NeutralAgeScreenPolicy.BirthDateParseResult.FutureDate ->
                        errorMessage = context.getString(R.string.age_gate_error_future_date)
                    NeutralAgeScreenPolicy.BirthDateParseResult.YearOutOfRange ->
                        errorMessage = context.getString(R.string.age_gate_error_year)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.age_gate_continue))
        }
    }
}