package dev.novux.dynasty.cbb

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Release (R8/minify) Families path — run via [scripts/emulator_release_universal_families_smoke.sh]
 * on the installed universal APK ([MEGA-QA-134]).
 */
@RunWith(AndroidJUnit4::class)
class ReleaseR8FamiliesSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Ignore("Invoked via adb am instrument against release universal APK in CI script")
    @Test
    fun releaseColdStart_familiesPath_reachesHomeMenu() {
        FamiliesColdStartSmoke.runThroughHomeMenu(composeRule)
    }
}