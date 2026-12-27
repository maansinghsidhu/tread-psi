package com.northfield.treadpsi

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class TreadPsiUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun pressureWorkbenchUnitToggleAndTabsRenderCleanly() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("text_front_psi").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("canvas_contact_patch").assertIsDisplayed()
        composeRule.onNodeWithTag("text_front_psi").assertTextContains("PSI", substring = true)

        composeRule.onNodeWithTag("btn_unit_toggle").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("text_front_psi").assertTextContains("BAR", substring = true)
                true
            }.getOrDefault(false)
        }

        // Switch to Drivetrain matrix tab
        composeRule.onNodeWithTag("tab_drivetrain").performClick()
        composeRule.onNodeWithTag("drivetrain_matrix_list").assertIsDisplayed()
        composeRule.onNodeWithTag("slider_cadence").assertIsDisplayed()

        // Switch to Wax & Log tab and log quick ride
        composeRule.onNodeWithTag("tab_wax").performClick()
        composeRule.onNodeWithTag("text_wax_remaining").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_quick_ride_30").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_mark_rewaxed").performScrollTo().performClick()
    }

    @Test
    fun aiScannerSamplePresetAppliesCleanly() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_ai_scanner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_ai_scanner").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_sample_gravel").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_sample_gravel").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_apply_ai_scan").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_apply_ai_scan").performSemanticsAction(SemanticsActions.OnClick)
    }
}
