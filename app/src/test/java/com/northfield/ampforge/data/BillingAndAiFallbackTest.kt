package com.northfield.ampforge.data

import android.app.Activity
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.northfield.ampforge.data.ai.FirebaseAiPanelAnalyzer
import com.northfield.ampforge.data.billing.AmpForgeProducts
import com.northfield.ampforge.data.billing.AppTier
import com.northfield.ampforge.data.billing.BillingStatus
import com.northfield.ampforge.data.billing.EntitlementRepository
import com.northfield.ampforge.data.billing.ProSkuOption
import com.northfield.ampforge.data.local.AmpForgeDatabase
import com.northfield.ampforge.data.local.AppPreferencesDataStore
import com.northfield.ampforge.data.remote.CloudSyncRepository
import com.northfield.ampforge.data.repository.AmpForgeRepository
import com.northfield.ampforge.domain.model.RacewayType
import com.northfield.ampforge.domain.model.TradeSize
import com.northfield.ampforge.ui.state.AmpForgeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

class FakeEntitlementRepository : EntitlementRepository {
    private val _tier = MutableStateFlow(AppTier.FREE)
    private val _proPreviewEnabled = MutableStateFlow(false)
    private val _billingStatus = MutableStateFlow<BillingStatus>(BillingStatus.Idle)
    private val _catalog = MutableStateFlow(
        listOf(
            ProSkuOption(AmpForgeProducts.PRO_MONTHLY, "Monthly", "$4.99", "$4.99", "/mo", true, false),
            ProSkuOption(AmpForgeProducts.PRO_YEARLY, "Annual", "$34.99", "$34.99", "/yr", true, true),
            ProSkuOption(AmpForgeProducts.PRO_LIFETIME, "Lifetime", "$69.99", "$69.99", "once", false, false),
        ),
    )
    private val _isPlayBillingConnected = MutableStateFlow(false)

    override val tier: StateFlow<AppTier> = _tier
    override val proPreviewEnabled: StateFlow<Boolean> = _proPreviewEnabled
    override val billingStatus: StateFlow<BillingStatus> = _billingStatus
    override val catalog: StateFlow<List<ProSkuOption>> = _catalog
    override val isPlayBillingConnected: StateFlow<Boolean> = _isPlayBillingConnected

    var resumeRefreshCount = 0

    override fun start() = Unit
    override fun refreshPurchasesOnResume() {
        resumeRefreshCount++
    }
    override fun restorePurchases() {
        _billingStatus.value = BillingStatus.Restored(_tier.value == AppTier.PRO)
    }
    override fun launchPurchase(activity: Activity, productId: String) = Unit
    override suspend fun setProPreviewEnabled(enabled: Boolean) {
        _proPreviewEnabled.value = enabled
        _tier.value = if (enabled) AppTier.PRO else AppTier.FREE
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class BillingAndAiFallbackTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var context: Context

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun offlineAiParserExtractsRacewaySizeAndConductorsWithoutFirebase() = runTest {
        val analyzer = FirebaseAiPanelAnalyzer(context)
        val res = analyzer.analyzeSchedule(
            scheduleNotes = "Roof RTU-2: 1-1/2\" PVC 80, 4x 2 AWG XHHW-2 Al, 1x 8 AWG Cu, 220 ft @ 95A 480V",
            photoBitmap = null,
        )

        assertFalse(res.usedLiveGemini)
        assertEquals(RacewayType.PVC_80, res.racewayType)
        assertEquals(TradeSize.SIZE_1_1_2, res.tradeSize)
        assertEquals(220.0, res.feederLengthFt, 0.01)
        assertEquals(95.0, res.loadAmps, 0.01)
        assertEquals(480.0, res.systemVoltage, 0.01)
        assertTrue(res.bundle.sumOf { it.count } >= 5)
    }

    @Test
    fun viewModelUpdatesProPreviewAndReconcilesCloudGracefullyWhenUnconfigured() = runTest {
        val prefs = AppPreferencesDataStore(context)
        val db = AmpForgeDatabase.getInstance(context)
        val repo = AmpForgeRepository(context, db, prefs)
        val fakeBilling = FakeEntitlementRepository()
        val vm = AmpForgeViewModel(
            repository = repo,
            prefs = prefs,
            entitlementRepository = fakeBilling,
            aiAnalyzer = FirebaseAiPanelAnalyzer(context),
            cloudSyncRepository = CloudSyncRepository(context),
        )

        assertEquals(AppTier.FREE, vm.uiState.value.tier)
        vm.setProPreviewEnabled(true)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(AppTier.PRO, vm.uiState.value.tier)

        vm.setProPreviewEnabled(false)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(AppTier.FREE, vm.uiState.value.tier)
    }
}
