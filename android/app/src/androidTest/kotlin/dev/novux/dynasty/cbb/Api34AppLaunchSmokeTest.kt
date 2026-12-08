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
 * API 34 emulator smoke — cold launch, Families age gate when shown, through home ([MEGA-QA-119]).
 */
@RunWith(AndroidJUnit4::class)
class Api34AppLaunchSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStart_showsHomeOrIntroContent() {
        composeRule.waitForIdle()
        waitForShellEntry()

        if (isAgeGateVisible()) {
            composeRule.onNodeWithTag("age_gate_month").performTextInput("01")
            composeRule.onNodeWithTag("age_gate_day").performTextInput("15")
            composeRule.onNodeWithTag("age_gate_year").performTextInput("1990")
            composeRule.onNodeWithText("Continue", ignoreCase = true).performClick()
            waitForStudioOrSplash()
        }

        if (isStudioVisible()) {
            composeRule.waitUntil(timeoutMillis = 20_000) {
                runCatching {
                    composeRule
                        .onNodeWithText("Tap to continue", ignoreCase = true)
                        .assertIsDisplayed()
                }.isSuccess
            }
            composeRule.onNodeWithText("Tap to continue", ignoreCase = true).performClick()
        }

        if (!isTapToPlayVisible()) {
            composeRule.waitUntil(timeoutMillis = 60_000) {
                isTapToPlayVisible()
            }
        }

        composeRule.onNodeWithText("Tap to Play", ignoreCase = true).performClick()
        composeRule.waitUntil(timeoutMillis = 30_000) {
            runCatching {
                composeRule.onNodeWithText("New", ignoreCase = true).assertIsDisplayed()
            }.isSuccess
        }
    }

    private fun waitForShellEntry() {
        composeRule.waitUntil(timeoutMillis = 90_000) {
            isAgeGateVisible() || isTapToPlayVisible() || isStudioVisible()
        }
    }

    private fun waitForStudioOrSplash() {
        composeRule.waitUntil(timeoutMillis = 90_000) {
            isTapToPlayVisible() || isStudioVisible()
        }
    }

    private fun isAgeGateVisible(): Boolean =
        runCatching {
            composeRule
                .onNodeWithText("Enter your date of birth", ignoreCase = true)
                .assertIsDisplayed()
        }.isSuccess

    private fun isTapToPlayVisible(): Boolean =
        runCatching {
            composeRule.onNodeWithText("Tap to Play", ignoreCase = true).assertIsDisplayed()
        }.isSuccess

    private fun isStudioVisible(): Boolean =
        runCatching {
            composeRule.onNodeWithText("Novux Games", ignoreCase = true).assertIsDisplayed()
        }.isSuccess
}