package com.northfield.ampforge.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.northfield.ampforge.data.FakeEntitlementRepository
import com.northfield.ampforge.data.ai.FirebaseAiPanelAnalyzer
import com.northfield.ampforge.data.local.AmpForgeDatabase
import com.northfield.ampforge.data.local.AppPreferencesDataStore
import com.northfield.ampforge.data.remote.CloudSyncRepository
import com.northfield.ampforge.data.repository.AmpForgeRepository
import com.northfield.ampforge.ui.state.AmpForgeViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AmpForgeUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createViewModel(): AmpForgeViewModel {
        val context: Context = ApplicationProvider.getApplicationContext()
        val prefs = AppPreferencesDataStore(context)
        val db = AmpForgeDatabase.getInstance(context)
        return AmpForgeViewModel(
            repository = AmpForgeRepository(context, db, prefs),
            prefs = prefs,
            entitlementRepository = FakeEntitlementRepository(),
            aiAnalyzer = FirebaseAiPanelAnalyzer(context),
            cloudSyncRepository = CloudSyncRepository(context),
        )
    }

    @Test
    fun conduitFillCanvasUpdatesAndSwitchesToVoltageDropAndPaywall() {
        val vm = createViewModel()
        composeRule.setContent {
            AmpForgeApp(viewModel = vm)
        }

        composeRule.onNodeWithTag("canvas_conduit_packing").assertIsDisplayed()
        composeRule.onNodeWithTag("text_fill_percent").assertIsDisplayed()

        // Switch to Voltage Drop tab and scrub length +25ft
        composeRule.onNodeWithTag("tab_voltage_drop").performClick()
        composeRule.onNodeWithTag("canvas_voltage_drop").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_length_plus").performClick()
        composeRule.onNodeWithTag("text_voltage_drop_percent").assertIsDisplayed()

        // Open Paywall and toggle Pro Preview
        composeRule.onNodeWithTag("btn_pro_badge").performClick()
        composeRule.onNodeWithTag("pro_preview_switch").performScrollTo()
        composeRule.onNodeWithTag("pro_preview_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("pro_preview_switch").performClick()
    }
}
