package dev.novux.dynasty.cbb

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Families Policy cold start — complete neutral age screen and reach home without crash.
 */
@RunWith(AndroidJUnit4::class)
class AgeGateToHomeSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun firstLaunch_ageGateThenTapToPlay_reachesHomeMenu() {
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 20_000) {
            val hasAgeGate = runCatching {
                composeRule
                    .onNodeWithText("Enter your date of birth", ignoreCase = true)
                    .assertIsDisplayed()
            }.isSuccess
            val hasTapToPlay = runCatching {
                composeRule.onNodeWithText("Tap to Play", ignoreCase = true).assertIsDisplayed()
            }.isSuccess
            val hasStudio = runCatching {
                composeRule.onNodeWithText("Novux Games", ignoreCase = true).assertIsDisplayed()
            }.isSuccess
            hasAgeGate || hasTapToPlay || hasStudio
        }

        val ageGateVisible = runCatching {
            composeRule
                .onNodeWithText("Enter your date of birth", ignoreCase = true)
                .assertIsDisplayed()
        }.isSuccess
        if (ageGateVisible) {
            composeRule.onNodeWithTag("age_gate_month").performTextInput("01")
            composeRule.onNodeWithTag("age_gate_day").performTextInput("15")
            composeRule.onNodeWithTag("age_gate_year").performTextInput("1990")
            composeRule.onNodeWithText("Continue", ignoreCase = true).performClick()
            composeRule.waitUntil(timeoutMillis = 60_000) {
                val hasTapToPlay = runCatching {
                    composeRule.onNodeWithText("Tap to Play", ignoreCase = true).assertIsDisplayed()
                }.isSuccess
                val hasStudio = runCatching {
                    composeRule.onNodeWithText("Novux Games", ignoreCase = true).assertIsDisplayed()
                }.isSuccess
                hasTapToPlay || hasStudio
            }
        }

        val studioVisible = runCatching {
            composeRule.onNodeWithText("Novux Games", ignoreCase = true).assertIsDisplayed()
        }.isSuccess
        if (studioVisible) {
            composeRule.waitUntil(timeoutMillis = 15_000) {
                runCatching {
                    composeRule
                        .onNodeWithText("Tap to continue", ignoreCase = true)
                        .assertIsDisplayed()
                }.isSuccess
            }
            composeRule.onNodeWithText("Tap to continue", ignoreCase = true).performClick()
        }

        composeRule.waitUntil(timeoutMillis = 60_000) {
            runCatching {
                composeRule.onNodeWithText("Tap to Play", ignoreCase = true).assertIsDisplayed()
            }.isSuccess
        }
        composeRule.onNodeWithText("Tap to Play", ignoreCase = true).performClick()

        composeRule.waitUntil(timeoutMillis = 30_000) {
            runCatching {
                composeRule.onNodeWithText("New", ignoreCase = true).assertIsDisplayed()
            }.isSuccess
        }
    }
}