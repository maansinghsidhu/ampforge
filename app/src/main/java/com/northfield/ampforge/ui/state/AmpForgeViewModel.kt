package com.northfield.ampforge.ui.state

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.northfield.ampforge.data.ai.FirebaseAiPanelAnalyzer
import com.northfield.ampforge.data.ai.PanelExtractionResult
import com.northfield.ampforge.data.billing.AppTier
import com.northfield.ampforge.data.billing.BillingStatus
import com.northfield.ampforge.data.billing.EntitlementRepository
import com.northfield.ampforge.data.billing.ProSkuOption
import com.northfield.ampforge.data.export.PdfSubmittalGenerator
import com.northfield.ampforge.data.local.AppPreferencesDataStore
import com.northfield.ampforge.data.local.ThemeMode
import com.northfield.ampforge.data.local.UserPreferences
import com.northfield.ampforge.data.remote.CloudAccountState
import com.northfield.ampforge.data.remote.CloudSyncRepository
import com.northfield.ampforge.data.repository.AmpForgeRepository
import com.northfield.ampforge.domain.engine.NecCalculator
import com.northfield.ampforge.domain.engine.NecTables
import com.northfield.ampforge.domain.export.SubmittalExporter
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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

class AmpForgeViewModel(
    private val repository: AmpForgeRepository,
    private val prefs: AppPreferencesDataStore,
    private val entitlementRepository: EntitlementRepository,
    private val aiAnalyzer: FirebaseAiPanelAnalyzer,
    private val cloudSyncRepository: CloudSyncRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AmpForgeUiState())
    val uiState: StateFlow<AmpForgeUiState> = _uiState.asStateFlow()

    init {
        entitlementRepository.start()
        observeStreams()
    }

    private fun observeStreams() {
        viewModelScope.launch {
            combine(
                repository.conduitJobs,
                repository.feederRuns,
                repository.customPresets,
                prefs.preferencesFlow,
            ) { jobs, runs, presets, userPrefs ->
                Quadruple(jobs, runs, presets, userPrefs)
            }.collect { (jobs, runs, presets, userPrefs) ->
                _uiState.update { current ->
                    val updatedFill = NecCalculator.calculateConduitFill(
                        racewayType = current.racewayType,
                        tradeSize = current.tradeSize,
                        bundle = current.bundle,
                        ambientTempC = current.ambientTempC,
                        isNipple = current.isNipple,
                        necEdition = userPrefs.necEdition,
                    )
                    current.copy(
                        savedJobs = jobs,
                        savedRuns = runs,
                        customPresets = presets,
                        preferences = userPrefs,
                        fillResult = updatedFill,
                    )
                }
            }
        }

        viewModelScope.launch {
            combine(
                entitlementRepository.tier,
                entitlementRepository.billingStatus,
                entitlementRepository.catalog,
                cloudSyncRepository.state,
            ) { tier, status, catalog, cloud ->
                Quadruple(tier, status, catalog, cloud)
            }.collect { (tier, status, catalog, cloud) ->
                _uiState.update {
                    it.copy(
                        tier = tier,
                        billingStatus = status,
                        proCatalog = catalog,
                        cloudState = cloud,
                    )
                }
            }
        }
    }

    fun selectTab(tab: WorkbenchTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openModal(modal: ActiveModalSheet) {
        _uiState.update { it.copy(activeModal = modal) }
    }

    fun closeModal() {
        _uiState.update { it.copy(activeModal = ActiveModalSheet.NONE) }
    }

    fun updateJobMeta(name: String, location: String) {
        _uiState.update { it.copy(jobName = name, locationTag = location) }
    }

    fun setRacewayType(type: RacewayType) {
        _uiState.update { current ->
            val fill = NecCalculator.calculateConduitFill(
                racewayType = type,
                tradeSize = current.tradeSize,
                bundle = current.bundle,
                ambientTempC = current.ambientTempC,
                isNipple = current.isNipple,
                necEdition = current.preferences.necEdition,
            )
            val vdInput = current.voltageDropInput.copy(racewayType = type)
            current.copy(
                racewayType = type,
                fillResult = fill,
                voltageDropInput = vdInput,
                voltageDropResult = NecCalculator.calculateVoltageDrop(vdInput),
            )
        }
    }

    fun setTradeSize(size: TradeSize) {
        _uiState.update { current ->
            val fill = NecCalculator.calculateConduitFill(
                racewayType = current.racewayType,
                tradeSize = size,
                bundle = current.bundle,
                ambientTempC = current.ambientTempC,
                isNipple = current.isNipple,
                necEdition = current.preferences.necEdition,
            )
            current.copy(tradeSize = size, fillResult = fill)
        }
    }

    fun setAmbientTempC(tempC: Int) {
        _uiState.update { current ->
            val clamped = tempC.coerceIn(10, 60)
            val fill = NecCalculator.calculateConduitFill(
                racewayType = current.racewayType,
                tradeSize = current.tradeSize,
                bundle = current.bundle,
                ambientTempC = clamped,
                isNipple = current.isNipple,
                necEdition = current.preferences.necEdition,
            )
            current.copy(ambientTempC = clamped, fillResult = fill)
        }
    }

    fun setNippleMode(isNipple: Boolean) {
        _uiState.update { current ->
            val fill = NecCalculator.calculateConduitFill(
                racewayType = current.racewayType,
                tradeSize = current.tradeSize,
                bundle = current.bundle,
                ambientTempC = current.ambientTempC,
                isNipple = isNipple,
                necEdition = current.preferences.necEdition,
            )
            current.copy(isNipple = isNipple, fillResult = fill)
        }
    }

    fun adjustConductorCount(itemId: String, delta: Int) {
        _uiState.update { current ->
            val updated = current.bundle.mapNotNull { item ->
                if (item.id != itemId) {
                    item
                } else {
                    val nextCount = item.count + delta
                    if (nextCount <= 0) null else item.copy(count = nextCount.coerceAtMost(96))
                }
            }
            recalcBundleState(current, updated)
        }
    }

    fun addConductorItem(
        gauge: WireGauge,
        insulation: InsulationType,
        material: ConductorMaterial,
        count: Int,
        customDiameterIn: Double? = null,
        customLabel: String? = null,
    ) {
        _uiState.update { current ->
            val safeCount = count.coerceIn(1, 50)
            val existingIdx = current.bundle.indexOfFirst {
                it.gauge == gauge &&
                    it.insulation == insulation &&
                    it.material == material &&
                    it.customDiameterIn == customDiameterIn
            }
            val updated = if (existingIdx >= 0) {
                current.bundle.mapIndexed { idx, item ->
                    if (idx == existingIdx) item.copy(count = (item.count + safeCount).coerceAtMost(96)) else item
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
            recalcBundleState(current.copy(activeModal = ActiveModalSheet.NONE), updated)
        }
    }

    fun clearBundleAndLoadDemo() {
        _uiState.update { current ->
            val fresh = AmpForgeUiState.defaultBundle()
            recalcBundleState(current, fresh)
        }
    }

    private fun recalcBundleState(
        current: AmpForgeUiState,
        bundle: List<ConductorBundleItem>,
    ): AmpForgeUiState {
        val fill = NecCalculator.calculateConduitFill(
            racewayType = current.racewayType,
            tradeSize = current.tradeSize,
            bundle = bundle,
            ambientTempC = current.ambientTempC,
            isNipple = current.isNipple,
            necEdition = current.preferences.necEdition,
        )
        return current.copy(bundle = bundle, fillResult = fill)
    }

    fun updateVoltageDrop(transform: (VoltageDropInput) -> VoltageDropInput) {
        _uiState.update { current ->
            val nextInput = transform(current.voltageDropInput)
            current.copy(
                voltageDropInput = nextInput,
                voltageDropResult = NecCalculator.calculateVoltageDrop(nextInput),
            )
        }
    }

    fun setVoltagePhase(phase: PhaseSystem) {
        updateVoltageDrop { it.copy(phaseSystem = phase) }
    }

    fun setSystemVoltage(volts: Double) {
        updateVoltageDrop { it.copy(systemVoltage = volts.coerceIn(12.0, 1000.0)) }
    }

    fun setLoadAmps(amps: Double) {
        updateVoltageDrop { it.copy(loadAmps = amps.coerceIn(1.0, 2000.0)) }
    }

    fun setFeederLength(feet: Double) {
        updateVoltageDrop { it.copy(lengthFeet = feet.coerceIn(10.0, 1500.0)) }
    }

    fun setPowerFactor(pf: Double) {
        updateVoltageDrop { it.copy(powerFactor = pf.coerceIn(0.5, 1.0)) }
    }

    fun setVoltageConductor(material: ConductorMaterial, gauge: WireGauge) {
        updateVoltageDrop { it.copy(material = material, gauge = gauge) }
    }

    fun setParallelSets(sets: Int) {
        updateVoltageDrop { it.copy(parallelSets = sets.coerceIn(1, 6)) }
    }

    fun saveCurrentJobToClipboard(pinToWidget: Boolean = false) {
        val state = _uiState.value
        val existingJobs = state.savedJobs
        val isFreeLimitReached = state.tier == AppTier.FREE && existingJobs.size >= 1
        if (isFreeLimitReached) {
            _uiState.update {
                it.copy(
                    activeModal = ActiveModalSheet.PAYWALL,
                    snackbarMessage = "Free tier holds 1 active clipboard job. Upgrade to Pro for unlimited archive.",
                )
            }
            return
        }
        viewModelScope.launch {
            val job = SavedConduitJob(
                id = UUID.randomUUID().toString(),
                name = state.jobName.ifBlank { "Untitled Conduit Run" },
                locationTag = state.locationTag.ifBlank { "Field Panel" },
                racewayType = state.racewayType,
                tradeSize = state.tradeSize,
                ambientTempC = state.ambientTempC,
                isNipple = state.isNipple,
                bundle = state.bundle,
                fillPercent = state.fillResult.fillPercentage,
                totalConductors = state.fillResult.totalConductors,
                isOverfilled = state.fillResult.isOverfilled,
                jamRatio = state.fillResult.jamRatio,
                updatedAtEpochMs = System.currentTimeMillis(),
                isPinnedWidget = pinToWidget,
            )
            repository.saveConduitJob(job, pinToWidget = pinToWidget)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (pinToWidget) {
                        "Saved & pinned '${job.name}' to Home Widget."
                    } else {
                        "Saved '${job.name}' to Field Clipboard."
                    },
                )
            }
        }
    }

    fun saveCurrentFeederRun() {
        val state = _uiState.value
        if (state.tier == AppTier.FREE && state.savedRuns.size >= 1) {
            _uiState.update {
                it.copy(
                    activeModal = ActiveModalSheet.PAYWALL,
                    snackbarMessage = "Pro unlocks unlimited saved feeder voltage-drop runs.",
                )
            }
            return
        }
        viewModelScope.launch {
            val inp = state.voltageDropInput
            val res = state.voltageDropResult
            val run = SavedFeederRun(
                id = UUID.randomUUID().toString(),
                name = "${state.jobName.ifBlank { "Feeder" }} (${inp.gauge.label} ${inp.material.symbol})",
                phaseSystem = inp.phaseSystem,
                systemVoltage = inp.systemVoltage,
                loadAmps = inp.loadAmps,
                lengthFeet = inp.lengthFeet,
                powerFactor = inp.powerFactor,
                material = inp.material,
                gauge = inp.gauge,
                racewayType = inp.racewayType,
                parallelSets = inp.parallelSets,
                voltageDropVolts = res.voltageDropVolts,
                voltageDropPercent = res.voltageDropPercent,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            repository.saveFeederRun(run)
            _uiState.update { it.copy(snackbarMessage = "Saved feeder run '${run.name}'.") }
        }
    }

    fun loadConduitJob(job: SavedConduitJob) {
        _uiState.update { current ->
            val fill = NecCalculator.calculateConduitFill(
                racewayType = job.racewayType,
                tradeSize = job.tradeSize,
                bundle = job.bundle,
                ambientTempC = job.ambientTempC,
                isNipple = job.isNipple,
                necEdition = current.preferences.necEdition,
            )
            current.copy(
                activeTab = WorkbenchTab.CONDUIT_FILL,
                jobName = job.name,
                locationTag = job.locationTag,
                racewayType = job.racewayType,
                tradeSize = job.tradeSize,
                ambientTempC = job.ambientTempC,
                isNipple = job.isNipple,
                bundle = job.bundle,
                fillResult = fill,
                snackbarMessage = "Loaded '${job.name}'.",
            )
        }
    }

    fun loadFeederRun(run: SavedFeederRun) {
        val nextInput = VoltageDropInput(
            phaseSystem = run.phaseSystem,
            systemVoltage = run.systemVoltage,
            loadAmps = run.loadAmps,
            lengthFeet = run.lengthFeet,
            powerFactor = run.powerFactor,
            material = run.material,
            gauge = run.gauge,
            racewayType = run.racewayType,
            parallelSets = run.parallelSets,
        )
        _uiState.update {
            it.copy(
                activeTab = WorkbenchTab.VOLTAGE_DROP,
                voltageDropInput = nextInput,
                voltageDropResult = NecCalculator.calculateVoltageDrop(nextInput),
                snackbarMessage = "Loaded feeder '${run.name}'.",
            )
        }
    }

    fun pinJobToWidget(job: SavedConduitJob) {
        viewModelScope.launch {
            repository.pinJobToWidget(job)
            _uiState.update { it.copy(snackbarMessage = "Pinned '${job.name}' to Home Widget.") }
        }
    }

    fun deleteConduitJob(id: String) {
        viewModelScope.launch { repository.deleteConduitJob(id) }
    }

    fun deleteFeederRun(id: String) {
        viewModelScope.launch { repository.deleteFeederRun(id) }
    }

    fun saveCustomWirePreset(
        label: String,
        gauge: WireGauge,
        insulation: InsulationType,
        material: ConductorMaterial,
        diameterIn: Double,
    ) {
        if (_uiState.value.tier == AppTier.FREE) {
            _uiState.update { it.copy(activeModal = ActiveModalSheet.PAYWALL) }
            return
        }
        viewModelScope.launch {
            val safeDia = diameterIn.coerceIn(0.05, 2.5)
            val area = kotlin.math.PI * (safeDia / 2.0) * (safeDia / 2.0)
            val preset = CustomWirePreset(
                id = UUID.randomUUID().toString(),
                label = label.ifBlank { "${gauge.label} Vendor Spec" },
                gauge = gauge,
                insulation = insulation,
                material = material,
                diameterIn = safeDia,
                areaSqIn = area,
            )
            repository.saveCustomPreset(preset)
            _uiState.update {
                it.copy(
                    activeModal = ActiveModalSheet.NONE,
                    snackbarMessage = "Saved custom preset '${preset.label}'.",
                )
            }
        }
    }

    fun applyCustomPresetToBundle(preset: CustomWirePreset) {
        addConductorItem(
            gauge = preset.gauge,
            insulation = preset.insulation,
            material = preset.material,
            count = 3,
            customDiameterIn = preset.diameterIn,
            customLabel = preset.label,
        )
        _uiState.update {
            it.copy(
                activeTab = WorkbenchTab.CONDUIT_FILL,
                snackbarMessage = "Added 3x ${preset.label} to bundle.",
            )
        }
    }

    fun deleteCustomPreset(id: String) {
        viewModelScope.launch { repository.deleteCustomPreset(id) }
    }

    fun prepareTakeoffShareText() {
        val state = _uiState.value
        val text = SubmittalExporter.buildSupplyHouseTakeoffText(
            jobName = state.jobName,
            bundle = state.bundle,
            fillResult = state.fillResult,
            voltageDropResult = state.voltageDropResult,
        )
        _uiState.update {
            it.copy(
                pendingShareText = text,
                snackbarMessage = "Prepared supply-house take-off.",
            )
        }
    }

    fun prepareCsvExport() {
        val state = _uiState.value
        val csv = SubmittalExporter.buildCsvExport(
            jobName = state.jobName,
            bundle = state.bundle,
            fillResult = state.fillResult,
            voltageDropResult = state.voltageDropResult,
        )
        _uiState.update {
            it.copy(
                pendingCsvExport = csv,
                snackbarMessage = "CSV take-off ready to share.",
            )
        }
    }

    fun exportSubmittalPdf(context: Context) {
        val state = _uiState.value
        if (state.tier == AppTier.FREE) {
            _uiState.update {
                it.copy(
                    activeModal = ActiveModalSheet.PAYWALL,
                    snackbarMessage = "Branded inspector PDF submittals require AmpForge Pro.",
                )
            }
            return
        }
        viewModelScope.launch {
            val result = PdfSubmittalGenerator.generateSubmittalPdf(
                context = context,
                jobName = state.jobName,
                locationTag = state.locationTag,
                bundle = state.bundle,
                fillResult = state.fillResult,
                voltageDropResult = state.voltageDropResult,
            )
            result.onSuccess { file ->
                _uiState.update {
                    it.copy(
                        lastGeneratedPdf = file,
                        snackbarMessage = "Generated PDF: ${file.name}",
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(snackbarMessage = err.message ?: "PDF export failed.") }
            }
        }
    }

    fun clearPendingExports() {
        _uiState.update {
            it.copy(
                pendingShareText = null,
                pendingCsvExport = null,
                lastGeneratedPdf = null,
                pendingBackupJson = null,
            )
        }
    }

    fun runAiScheduleExtraction(notes: String, bitmap: Bitmap?) {
        if (_uiState.value.tier == AppTier.FREE) {
            _uiState.update { it.copy(activeModal = ActiveModalSheet.PAYWALL) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(aiLoading = true, aiResult = null) }
            val result = aiAnalyzer.analyzeSchedule(notes, bitmap)
            _uiState.update { it.copy(aiLoading = false, aiResult = result) }
        }
    }

    fun applyAiExtractionToWorkbench(result: PanelExtractionResult) {
        _uiState.update { current ->
            val fill = NecCalculator.calculateConduitFill(
                racewayType = result.racewayType,
                tradeSize = result.tradeSize,
                bundle = result.bundle,
                ambientTempC = current.ambientTempC,
                isNipple = current.isNipple,
                necEdition = current.preferences.necEdition,
            )
            val primary = result.bundle.firstOrNull()
            val vdInput = current.voltageDropInput.copy(
                systemVoltage = result.systemVoltage,
                loadAmps = result.loadAmps,
                lengthFeet = result.feederLengthFt,
                racewayType = result.racewayType,
                gauge = primary?.gauge ?: current.voltageDropInput.gauge,
                material = primary?.material ?: current.voltageDropInput.material,
            )
            current.copy(
                activeModal = ActiveModalSheet.NONE,
                activeTab = WorkbenchTab.CONDUIT_FILL,
                jobName = result.jobTitle,
                racewayType = result.racewayType,
                tradeSize = result.tradeSize,
                bundle = result.bundle,
                fillResult = fill,
                voltageDropInput = vdInput,
                voltageDropResult = NecCalculator.calculateVoltageDrop(vdInput),
                snackbarMessage = "Applied AI extraction (${result.bundle.sumOf { it.count }} wires).",
            )
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefs.setUseDynamicColor(enabled) }
    }

    fun setNecEdition(edition: NecEdition) {
        viewModelScope.launch { prefs.setNecEdition(edition) }
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch {
            entitlementRepository.setProPreviewEnabled(enabled)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (enabled) {
                        "Pro Preview enabled — all Pro tools unlocked."
                    } else {
                        "Switched back to Free tier."
                    },
                )
            }
        }
    }

    fun purchasePro(activity: Activity, productId: String) {
        entitlementRepository.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        entitlementRepository.restorePurchases()
    }

    fun signInForCloudSync(activityContext: Context) {
        viewModelScope.launch {
            cloudSyncRepository.signInWithGoogle(activityContext)
        }
    }

    fun signOutCloud() {
        cloudSyncRepository.signOut()
    }

    fun syncToCloud() {
        val state = _uiState.value
        if (state.tier == AppTier.FREE) {
            _uiState.update { it.copy(activeModal = ActiveModalSheet.PAYWALL) }
            return
        }
        viewModelScope.launch {
            val res = cloudSyncRepository.syncJobsAndPresets(
                jobs = state.savedJobs,
                runs = state.savedRuns,
                presets = state.customPresets,
            )
            res.onSuccess { count ->
                prefs.setLastSyncEpochMs(System.currentTimeMillis())
                _uiState.update { it.copy(snackbarMessage = "Synced $count records to cloud.") }
            }.onFailure { err ->
                _uiState.update { it.copy(snackbarMessage = err.message ?: "Sync failed.") }
            }
        }
    }

    fun exportBackupJson() {
        viewModelScope.launch {
            val payload = repository.exportAllBackupJson()
            _uiState.update {
                it.copy(
                    pendingBackupJson = payload,
                    snackbarMessage = "JSON backup ready.",
                )
            }
        }
    }

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val res = repository.importBackupJson(rawJson)
            res.onSuccess { count ->
                _uiState.update { it.copy(snackbarMessage = "Imported $count items from backup.") }
            }.onFailure { err ->
                _uiState.update { it.copy(snackbarMessage = err.message ?: "Invalid backup JSON.") }
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun defaultDimFor(gauge: WireGauge, insulation: InsulationType): Double =
        NecTables.conductorDimension(gauge, insulation).diameterIn
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
)

class AmpForgeViewModelFactory(
    private val context: Context,
    private val entitlementRepository: EntitlementRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val appContext = context.applicationContext
        val prefs = AppPreferencesDataStore(appContext)
        val db = com.northfield.ampforge.data.local.AmpForgeDatabase.getInstance(appContext)
        val repo = AmpForgeRepository(appContext, db, prefs)
        val ai = FirebaseAiPanelAnalyzer(appContext)
        val cloud = CloudSyncRepository(appContext)
        return AmpForgeViewModel(repo, prefs, entitlementRepository, ai, cloud) as T
    }
}
