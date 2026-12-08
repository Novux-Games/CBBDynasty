package dev.novux.dynasty.cbb

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.rules.ActivityScenarioRule

/**
 * Shared Families Policy cold-start path for emulator smoke ([MEGA-QA-119]).
 */
object FamiliesColdStartSmoke {
    fun runThroughHomeMenu(
        composeRule: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>,
    ) {
        composeRule.waitForIdle()
        waitForShellEntry(composeRule)

        if (isAgeGateVisible(composeRule)) {
            composeRule.onNodeWithTag("age_gate_month").performTextInput("01")
            composeRule.onNodeWithTag("age_gate_day").performTextInput("15")
            composeRule.onNodeWithTag("age_gate_year").performTextInput("1990")
            composeRule.onNodeWithText("Continue", ignoreCase = true).performClick()
            waitForStudioOrSplash(composeRule)
        }

        if (isStudioVisible(composeRule)) {
            composeRule.waitUntil(timeoutMillis = 30_000) {
                runCatching {
                    composeRule
                        .onNodeWithText("Tap to continue", ignoreCase = true)
                        .assertIsDisplayed()
                }.isSuccess
            }
            composeRule.onNodeWithText("Tap to continue", ignoreCase = true).performClick()
        }

        if (!isTapToPlayVisible(composeRule)) {
            composeRule.waitUntil(timeoutMillis = 90_000) {
                isTapToPlayVisible(composeRule)
            }
        }

        composeRule.onNodeWithText("Tap to Play", ignoreCase = true).performClick()
        composeRule.waitUntil(timeoutMillis = 60_000) {
            runCatching {
                composeRule.onNodeWithText("New", ignoreCase = true).assertIsDisplayed()
            }.isSuccess
        }
    }

    private fun waitForShellEntry(
        composeRule: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>,
    ) {
        composeRule.waitUntil(timeoutMillis = 120_000) {
            isAgeGateVisible(composeRule) || isTapToPlayVisible(composeRule) || isStudioVisible(composeRule)
        }
    }

    private fun waitForStudioOrSplash(
        composeRule: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>,
    ) {
        composeRule.waitUntil(timeoutMillis = 120_000) {
            isTapToPlayVisible(composeRule) || isStudioVisible(composeRule)
        }
    }

    private fun isAgeGateVisible(
        composeRule: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>,
    ): Boolean =
        runCatching {
            composeRule
                .onNodeWithText("Enter your date of birth", ignoreCase = true)
                .assertIsDisplayed()
        }.isSuccess

    private fun isTapToPlayVisible(
        composeRule: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>,
    ): Boolean =
        runCatching {
            composeRule.onNodeWithText("Tap to Play", ignoreCase = true).assertIsDisplayed()
        }.isSuccess

    private fun isStudioVisible(
        composeRule: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>,
    ): Boolean =
        runCatching {
            composeRule.onNodeWithText("Novux Games", ignoreCase = true).assertIsDisplayed()
        }.isSuccess
}