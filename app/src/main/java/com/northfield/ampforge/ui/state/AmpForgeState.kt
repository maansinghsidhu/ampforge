package com.northfield.ampforge.ui.state

import androidx.lifecycle.SavedStateHandle
import com.northfield.ampforge.data.ai.PanelExtractionResult
import com.northfield.ampforge.data.billing.AppTier
import com.northfield.ampforge.data.billing.BillingStatus
import com.northfield.ampforge.data.billing.ProSkuOption
import com.northfield.ampforge.data.local.ThemeMode
import com.northfield.ampforge.data.local.UserPreferences
import com.northfield.ampforge.data.remote.CloudAccountState
import com.northfield.ampforge.domain.engine.NecCalculator
import com.northfield.ampforge.domain.model.ConductorBundleItem
import com.northfield.ampforge.domain.model.ConductorMaterial
import com.northfield.ampforge.domain.model.ConduitFillResult
import com.northfield.ampforge.domain.model.CustomWirePreset
import com.northfield.ampforge.domain.model.InsulationType
import com.northfield.ampforge.domain.model.NecEdition
import com.northfield.ampforge.domain.model.PhaseSystem
import com.northfield.ampforge.domain.model.RacewayType
import com.northfield.ampforge.domain.model.SavedConduitJob
import com.northfield.ampforge.domain.model.SavedFeederRun
import com.northfield.ampforge.domain.model.TradeSize
import com.northfield.ampforge.domain.model.VoltageDropInput
import com.northfield.ampforge.domain.model.VoltageDropResult
import com.northfield.ampforge.domain.model.WireGauge
import java.io.File
import java.util.UUID

sealed interface ConduitAction {
    data class UpdateJobMeta(val name: String, val location: String) : ConduitAction
    data class SelectRaceway(val type: RacewayType) : ConduitAction
    data class SelectTradeSize(val size: TradeSize) : ConduitAction
    data class AdjustConductor(val itemId: String, val delta: Int) : ConduitAction
    data object OpenAddConductor : ConduitAction
    data class ChangeAmbientTemp(val tempC: Int) : ConduitAction
    data class ToggleNipple(val isNipple: Boolean) : ConduitAction
    data object SaveJob : ConduitAction
    data object ShareTakeoff : ConduitAction
    data object ExportCsv : ConduitAction
    data object ExportPdf : ConduitAction
}

sealed interface VoltageDropAction {
    data class SelectPhase(val phase: PhaseSystem) : VoltageDropAction
    data class SelectVoltage(val volts: Double) : VoltageDropAction
    data class ChangeLoadAmps(val amps: Double) : VoltageDropAction
    data class ChangePowerFactor(val pf: Double) : VoltageDropAction
    data class SelectConductor(val material: ConductorMaterial, val gauge: WireGauge) : VoltageDropAction
    data class SelectParallelSets(val sets: Int) : VoltageDropAction
    data object SaveRun : VoltageDropAction
}

sealed interface SettingsAction {
    data class SetThemeMode(val mode: ThemeMode) : SettingsAction
    data class SetDynamicColor(val enabled: Boolean) : SettingsAction
    data class SetNecEdition(val edition: NecEdition) : SettingsAction
    data object SignInGoogle : SettingsAction
    data object SignOutCloud : SettingsAction
    data object SyncNow : SettingsAction
    data object DeleteCloudAccount : SettingsAction
    data object ExportJsonBackup : SettingsAction
    data class ImportJsonBackup(val rawJson: String) : SettingsAction
    data object OpenPaywall : SettingsAction
}

enum class WorkbenchTab(val label: String) {
    CONDUIT_FILL("Conduit Fill"),
    VOLTAGE_DROP("Voltage Drop"),
    CLIPBOARD("Clipboard"),
}

enum class ActiveModalSheet {
    NONE,
    ADD_CONDUCTOR,
    CUSTOM_PRESET,
    AI_SCAN,
    PAYWALL,
    SETTINGS,
}

data class AmpForgeUiState(
    val activeTab: WorkbenchTab = WorkbenchTab.CONDUIT_FILL,
    val activeModal: ActiveModalSheet = ActiveModalSheet.NONE,
    val jobName: String = "MDP-1 Feeder Run",
    val locationTag: String = "Electrical Room B",
    val racewayType: RacewayType = RacewayType.EMT,
    val tradeSize: TradeSize = TradeSize.SIZE_1,
    val ambientTempC: Int = 30,
    val isNipple: Boolean = false,
    val bundle: List<ConductorBundleItem> = defaultBundle(),
    val fillResult: ConduitFillResult = NecCalculator.calculateConduitFill(
        racewayType = RacewayType.EMT,
        tradeSize = TradeSize.SIZE_1,
        bundle = defaultBundle(),
    ),
    val voltageDropInput: VoltageDropInput = VoltageDropInput(),
    val voltageDropResult: VoltageDropResult = NecCalculator.calculateVoltageDrop(VoltageDropInput()),
    val savedJobs: List<SavedConduitJob> = emptyList(),
    val savedRuns: List<SavedFeederRun> = emptyList(),
    val customPresets: List<CustomWirePreset> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val tier: AppTier = AppTier.FREE,
    val billingStatus: BillingStatus = BillingStatus.Idle,
    val proCatalog: List<ProSkuOption> = emptyList(),
    val cloudState: CloudAccountState = CloudAccountState(),
    val aiLoading: Boolean = false,
    val aiResult: PanelExtractionResult? = null,
    val lastGeneratedPdf: File? = null,
    val pendingShareText: String? = null,
    val pendingCsvExport: String? = null,
    val pendingBackupJson: String? = null,
    val snackbarMessage: String? = null,
) {
    companion object {
        fun defaultBundle(): List<ConductorBundleItem> = listOf(
            ConductorBundleItem(
                id = "seed-phase",
                gauge = WireGauge.AWG_4,
                insulation = InsulationType.THHN,
                material = ConductorMaterial.COPPER,
                count = 3,
            ),
            ConductorBundleItem(
                id = "seed-egc",
                gauge = WireGauge.AWG_8,
                insulation = InsulationType.THHN,
                material = ConductorMaterial.COPPER,
                count = 1,
            ),
        )
    }
}

internal object WorkbenchReducers {

    fun reduceConduit(current: AmpForgeUiState, action: ConduitAction): AmpForgeUiState =
        when (action) {
            is ConduitAction.UpdateJobMeta ->
                current.copy(jobName = action.name, locationTag = action.location)
            is ConduitAction.SelectRaceway -> {
                val nextVd = current.voltageDropInput.copy(racewayType = action.type)
                recalcConduit(
                    current.copy(
                        racewayType = action.type,
                        voltageDropInput = nextVd,
                        voltageDropResult = NecCalculator.calculateVoltageDrop(nextVd),
                    ),
                )
            }
            is ConduitAction.SelectTradeSize -> recalcConduit(current.copy(tradeSize = action.size))
            is ConduitAction.ChangeAmbientTemp ->
                recalcConduit(current.copy(ambientTempC = action.tempC.coerceIn(10, 60)))
            is ConduitAction.ToggleNipple -> recalcConduit(current.copy(isNipple = action.isNipple))
            is ConduitAction.AdjustConductor -> {
                val updated = current.bundle.mapNotNull { item ->
                    if (item.id != action.itemId) {
                        item
                    } else {
                        val next = item.count + action.delta
                        if (next <= 0) null else item.copy(count = next.coerceAtMost(96))
                    }
                }
                recalcConduit(current.copy(bundle = updated))
            }
            ConduitAction.OpenAddConductor -> current.copy(activeModal = ActiveModalSheet.ADD_CONDUCTOR)
            else -> current
        }

    fun reduceVoltage(current: AmpForgeUiState, action: VoltageDropAction): AmpForgeUiState {
        val nextInput = when (action) {
            is VoltageDropAction.SelectPhase -> current.voltageDropInput.copy(phaseSystem = action.phase)
            is VoltageDropAction.SelectVoltage ->
                current.voltageDropInput.copy(systemVoltage = action.volts.coerceIn(12.0, 1000.0))
            is VoltageDropAction.ChangeLoadAmps ->
                current.voltageDropInput.copy(loadAmps = action.amps.coerceIn(1.0, 2000.0))
            is VoltageDropAction.ChangePowerFactor ->
                current.voltageDropInput.copy(powerFactor = action.pf.coerceIn(0.5, 1.0))
            is VoltageDropAction.SelectConductor ->
                current.voltageDropInput.copy(material = action.material, gauge = action.gauge)
            is VoltageDropAction.SelectParallelSets ->
                current.voltageDropInput.copy(parallelSets = action.sets.coerceIn(1, 6))
            VoltageDropAction.SaveRun -> current.voltageDropInput
        }
        return current.copy(
            voltageDropInput = nextInput,
            voltageDropResult = NecCalculator.calculateVoltageDrop(nextInput),
        )
    }

    fun addConductor(
        current: AmpForgeUiState,
        gauge: WireGauge,
        insulation: InsulationType,
        material: ConductorMaterial,
        count: Int,
        customDiameterIn: Double? = null,
        customLabel: String? = null,
    ): AmpForgeUiState {
        val safeCount = count.coerceIn(1, 50)
        val idx = current.bundle.indexOfFirst {
            it.gauge == gauge &&
                it.insulation == insulation &&
                it.material == material &&
                it.customDiameterIn == customDiameterIn
        }
        val updated = if (idx >= 0) {
            current.bundle.mapIndexed { i, item ->
                if (i == idx) item.copy(count = (item.count + safeCount).coerceAtMost(96)) else item
            }
        } else {
            current.bundle + ConductorBundleItem(
                id = UUID.randomUUID().toString(),
                gauge = gauge,
                insulation = insulation,
                material = material,
                count = safeCount,
                customDiameterIn = customDiameterIn,
                customLabel = customLabel,
            )
        }
        return recalcConduit(current.copy(activeModal = ActiveModalSheet.NONE, bundle = updated))
    }

    fun recalcConduit(current: AmpForgeUiState): AmpForgeUiState =
        current.copy(
            fillResult = NecCalculator.calculateConduitFill(
                racewayType = current.racewayType,
                tradeSize = current.tradeSize,
                bundle = current.bundle,
                ambientTempC = current.ambientTempC,
                isNipple = current.isNipple,
                necEdition = current.preferences.necEdition,
            ),
        )

    fun restoreState(handle: SavedStateHandle?): AmpForgeUiState {
        if (handle == null) return AmpForgeUiState()
        val base = AmpForgeUiState()
        val tab = handle.get<String>("active_tab")
            ?.let { runCatching { WorkbenchTab.valueOf(it) }.getOrNull() }
            ?: base.activeTab
        val raceway = handle.get<String>("raceway")
            ?.let { runCatching { RacewayType.valueOf(it) }.getOrNull() }
            ?: base.racewayType
        val size = handle.get<String>("trade_size")
            ?.let { runCatching { TradeSize.valueOf(it) }.getOrNull() }
            ?: base.tradeSize
        val restored = base.copy(
            activeTab = tab,
            jobName = handle.get<String>("job_name") ?: base.jobName,
            locationTag = handle.get<String>("location_tag") ?: base.locationTag,
            racewayType = raceway,
            tradeSize = size,
            ambientTempC = handle.get<Int>("ambient_c") ?: base.ambientTempC,
            isNipple = handle.get<Boolean>("is_nipple") ?: base.isNipple,
        )
        return recalcConduit(restored)
    }

    fun persistState(handle: SavedStateHandle?, state: AmpForgeUiState) {
        if (handle == null) return
        handle["active_tab"] = state.activeTab.name
        handle["job_name"] = state.jobName
        handle["location_tag"] = state.locationTag
        handle["raceway"] = state.racewayType.name
        handle["trade_size"] = state.tradeSize.name
        handle["ambient_c"] = state.ambientTempC
        handle["is_nipple"] = state.isNipple
    }
}
