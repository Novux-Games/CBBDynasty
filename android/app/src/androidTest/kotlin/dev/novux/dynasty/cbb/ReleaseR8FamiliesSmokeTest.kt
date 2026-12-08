package dev.novux.dynasty.cbb

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Release (R8/minify) emulator smoke — same Families cold-start path as debug ([MEGA-QA-134]).
 */
@RunWith(AndroidJUnit4::class)
class ReleaseR8FamiliesSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun releaseColdStart_familiesPath_reachesHomeMenu() {
        FamiliesColdStartSmoke.runThroughHomeMenu(composeRule)
    }
}