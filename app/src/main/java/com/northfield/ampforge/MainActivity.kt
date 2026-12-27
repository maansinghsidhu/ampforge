package com.northfield.ampforge

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.northfield.ampforge.data.billing.EntitlementRepository
import com.northfield.ampforge.data.billing.PlayEntitlementRepository
import com.northfield.ampforge.data.local.AppPreferencesDataStore
import com.northfield.ampforge.ui.AmpForgeApp
import com.northfield.ampforge.ui.state.ActiveModalSheet
import com.northfield.ampforge.ui.state.AmpForgeViewModel
import com.northfield.ampforge.ui.state.AmpForgeViewModelFactory
import com.northfield.ampforge.ui.state.WorkbenchTab

class MainActivity : ComponentActivity() {

    private lateinit var entitlementRepository: EntitlementRepository
    private lateinit var viewModel: AmpForgeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = AppPreferencesDataStore(applicationContext)
        entitlementRepository = PlayEntitlementRepository.getInstance(applicationContext, prefs)
        viewModel = ViewModelProvider(
            this,
            AmpForgeViewModelFactory(applicationContext, entitlementRepository),
        )[AmpForgeViewModel::class.java]

        handleLaunchIntent(intent)

        setContent {
            AmpForgeApp(viewModel = viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        entitlementRepository.refreshPurchasesOnResume()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        when (intent?.action) {
            ACTION_OPEN_CONDUIT -> viewModel.selectTab(WorkbenchTab.CONDUIT_FILL)
            ACTION_OPEN_VOLTAGE_DROP -> viewModel.selectTab(WorkbenchTab.VOLTAGE_DROP)
            ACTION_OPEN_AI_SCAN -> viewModel.setModal(ActiveModalSheet.AI_SCAN)
            else -> Unit
        }
    }

    companion object {
        const val ACTION_OPEN_CONDUIT = "com.northfield.ampforge.OPEN_CONDUIT"
        const val ACTION_OPEN_VOLTAGE_DROP = "com.northfield.ampforge.OPEN_VOLTAGE_DROP"
        const val ACTION_OPEN_AI_SCAN = "com.northfield.ampforge.OPEN_AI_SCAN"
    }
}
