package dev.novux.dynasty.cbb

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * API 34 emulator smoke — debug build, Families age gate when shown, through home ([MEGA-QA-119]).
 */
@RunWith(AndroidJUnit4::class)
class Api34AppLaunchSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStart_familiesPath_reachesHomeMenu() {
        FamiliesColdStartSmoke.runThroughHomeMenu(composeRule)
    }
}