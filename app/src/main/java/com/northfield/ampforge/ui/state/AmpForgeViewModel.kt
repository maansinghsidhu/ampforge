package com.northfield.ampforge.ui.state

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.northfield.ampforge.data.ai.FirebaseAiPanelAnalyzer
import com.northfield.ampforge.data.ai.PanelExtractionResult
import com.northfield.ampforge.data.billing.AppTier
import com.northfield.ampforge.data.billing.BillingStatus
import com.northfield.ampforge.data.billing.EntitlementRepository
import com.northfield.ampforge.data.billing.ProSkuOption
import com.northfield.ampforge.data.export.PdfSubmittalGenerator
import com.northfield.ampforge.data.local.AmpForgeDatabase
import com.northfield.ampforge.data.local.AppPreferencesDataStore
import com.northfield.ampforge.data.local.ThemeMode
import com.northfield.ampforge.data.local.UserPreferences
import com.northfield.ampforge.data.remote.CloudAccountState
import com.northfield.ampforge.data.remote.CloudSyncRepository
import com.northfield.ampforge.data.repository.AmpForgeRepository
import com.northfield.ampforge.domain.engine.NecCalculator
import com.northfield.ampforge.domain.engine.NecTables
import com.northfield.ampforge.domain.export.SubmittalExporter
import com.northfield.ampforge.domain.model.ConductorMaterial
import com.northfield.ampforge.domain.model.CustomWirePreset
import com.northfield.ampforge.domain.model.InsulationType
import com.northfield.ampforge.domain.model.NecEdition
import com.northfield.ampforge.domain.model.RacewayType
import com.northfield.ampforge.domain.model.SavedConduitJob
import com.northfield.ampforge.domain.model.SavedFeederRun
import com.northfield.ampforge.domain.model.TradeSize
import com.northfield.ampforge.domain.model.VoltageDropInput
import com.northfield.ampforge.domain.model.WireGauge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private data class LocalDataSnapshot(
    val jobs: List<SavedConduitJob>,
    val runs: List<SavedFeederRun>,
    val presets: List<CustomWirePreset>,
    val prefs: UserPreferences,
)

private data class BillingCloudSnapshot(
    val tier: AppTier,
    val status: BillingStatus,
    val catalog: List<ProSkuOption>,
    val cloud: CloudAccountState,
)

class AmpForgeViewModel(
    private val repository: AmpForgeRepository,
    private val prefs: AppPreferencesDataStore,
    private val entitlementRepository: EntitlementRepository,
    private val aiAnalyzer: FirebaseAiPanelAnalyzer,
    private val cloudSyncRepository: CloudSyncRepository,
    private val savedStateHandle: SavedStateHandle? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(restoreInitialState())
    val uiState: StateFlow<AmpForgeUiState> = _uiState.asStateFlow()

    init {
        entitlementRepository.start()
        observeStreams()
    }

    private fun restoreInitialState(): AmpForgeUiState {
        val handle = savedStateHandle ?: return AmpForgeUiState()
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
        return WorkbenchReducers.recalcConduit(restored)
    }

    private fun persistWorkbenchState(state: AmpForgeUiState) {
        val handle = savedStateHandle ?: return
        handle["active_tab"] = state.activeTab.name
        handle["job_name"] = state.jobName
        handle["location_tag"] = state.locationTag
        handle["raceway"] = state.racewayType.name
        handle["trade_size"] = state.tradeSize.name
        handle["ambient_c"] = state.ambientTempC
        handle["is_nipple"] = state.isNipple
    }

    private fun observeStreams() {
        viewModelScope.launch {
            combine(
                repository.conduitJobs,
                repository.feederRuns,
                repository.customPresets,
                prefs.preferencesFlow,
            ) { jobs, runs, presets, userPrefs ->
                LocalDataSnapshot(jobs, runs, presets, userPrefs)
            }.collect { snap ->
                _uiState.update { current ->
                    WorkbenchReducers.recalcConduit(
                        current.copy(
                            savedJobs = snap.jobs,
                            savedRuns = snap.runs,
                            customPresets = snap.presets,
                            preferences = snap.prefs,
                        ),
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
                BillingCloudSnapshot(tier, status, catalog, cloud)
            }.collect { snap ->
                _uiState.update {
                    it.copy(
                        tier = snap.tier,
                        billingStatus = snap.status,
                        proCatalog = snap.catalog,
                        cloudState = snap.cloud,
                    )
                }
            }
        }
    }

    fun selectTab(tab: WorkbenchTab) {
        _uiState.update { it.copy(activeTab = tab).also(::persistWorkbenchState) }
    }

    fun setModal(modal: ActiveModalSheet) = _uiState.update { it.copy(activeModal = modal) }

    fun onConduitAction(action: ConduitAction, context: Context) {
        when (action) {
            ConduitAction.SaveJob -> saveCurrentJobToClipboard(pinToWidget = false)
            ConduitAction.ShareTakeoff -> prepareShareOrCsv(isCsv = false)
            ConduitAction.ExportCsv -> prepareShareOrCsv(isCsv = true)
            ConduitAction.ExportPdf -> exportSubmittalPdf(context)
            else -> _uiState.update { WorkbenchReducers.reduceConduit(it, action).also(::persistWorkbenchState) }
        }
    }

    fun onVoltageAction(action: VoltageDropAction) {
        if (action == VoltageDropAction.SaveRun) {
            saveCurrentFeederRun()
        } else {
            _uiState.update { WorkbenchReducers.reduceVoltage(it, action) }
        }
    }

    fun setFeederLength(feet: Double) {
        _uiState.update { current ->
            val nextInput = current.voltageDropInput.copy(lengthFeet = feet.coerceIn(10.0, 1500.0))
            current.copy(
                voltageDropInput = nextInput,
                voltageDropResult = NecCalculator.calculateVoltageDrop(nextInput),
            )
        }
    }

    fun addConductorItem(
        gauge: WireGauge,
        insulation: InsulationType,
        material: ConductorMaterial,
        count: Int,
    ) {
        _uiState.update {
            WorkbenchReducers.addConductor(it, gauge, insulation, material, count)
        }
    }

    fun saveCurrentJobToClipboard(pinToWidget: Boolean = false) {
        val state = _uiState.value
        if (state.tier == AppTier.FREE && state.savedJobs.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    activeModal = ActiveModalSheet.PAYWALL,
                    snackbarMessage = "Free tier holds 1 active job. Upgrade to Pro for unlimited archive.",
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

    private fun saveCurrentFeederRun() {
        val state = _uiState.value
        if (state.tier == AppTier.FREE && state.savedRuns.isNotEmpty()) {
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

    fun loadClipboardItem(
        job: SavedConduitJob? = null,
        run: SavedFeederRun? = null,
        preset: CustomWirePreset? = null,
    ) {
        job?.let {
            _uiState.update { current ->
                WorkbenchReducers.recalcConduit(
                    current.copy(
                        activeTab = WorkbenchTab.CONDUIT_FILL,
                        jobName = it.name,
                        locationTag = it.locationTag,
                        racewayType = it.racewayType,
                        tradeSize = it.tradeSize,
                        ambientTempC = it.ambientTempC,
                        isNipple = it.isNipple,
                        bundle = it.bundle,
                        snackbarMessage = "Loaded '${it.name}'.",
                    ),
                )
            }
        }
        run?.let {
            val nextInput = VoltageDropInput(
                phaseSystem = it.phaseSystem,
                systemVoltage = it.systemVoltage,
                loadAmps = it.loadAmps,
                lengthFeet = it.lengthFeet,
                powerFactor = it.powerFactor,
                material = it.material,
                gauge = it.gauge,
                racewayType = it.racewayType,
                parallelSets = it.parallelSets,
            )
            _uiState.update { s ->
                s.copy(
                    activeTab = WorkbenchTab.VOLTAGE_DROP,
                    voltageDropInput = nextInput,
                    voltageDropResult = NecCalculator.calculateVoltageDrop(nextInput),
                    snackbarMessage = "Loaded feeder '${it.name}'.",
                )
            }
        }
        preset?.let {
            _uiState.update { current ->
                WorkbenchReducers.addConductor(
                    current = current.copy(
                        activeTab = WorkbenchTab.CONDUIT_FILL,
                        snackbarMessage = "Added 3x ${it.label} to bundle.",
                    ),
                    gauge = it.gauge,
                    insulation = it.insulation,
                    material = it.material,
                    count = 3,
                    customDiameterIn = it.diameterIn,
                    customLabel = it.label,
                )
            }
        }
    }

    fun pinOrDeleteItem(
        jobToPin: SavedConduitJob? = null,
        deleteJobId: String? = null,
        deleteRunId: String? = null,
        deletePresetId: String? = null,
    ) {
        viewModelScope.launch {
            jobToPin?.let {
                repository.pinJobToWidget(it)
                _uiState.update { s -> s.copy(snackbarMessage = "Pinned '${it.name}' to Home Widget.") }
            }
            deleteJobId?.let { repository.deleteConduitJob(it) }
            deleteRunId?.let { repository.deleteFeederRun(it) }
            deletePresetId?.let { repository.deleteCustomPreset(it) }
        }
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

    private fun prepareShareOrCsv(isCsv: Boolean) {
        val state = _uiState.value
        if (isCsv) {
            val csv = SubmittalExporter.buildCsvExport(
                state.jobName,
                state.bundle,
                state.fillResult,
                state.voltageDropResult,
            )
            _uiState.update { it.copy(pendingCsvExport = csv, snackbarMessage = "CSV take-off ready to share.") }
        } else {
            val text = SubmittalExporter.buildSupplyHouseTakeoffText(
                state.jobName,
                state.bundle,
                state.fillResult,
                state.voltageDropResult,
            )
            _uiState.update { it.copy(pendingShareText = text, snackbarMessage = "Prepared supply-house take-off.") }
        }
    }

    private fun exportSubmittalPdf(context: Context) {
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
            PdfSubmittalGenerator.generateSubmittalPdf(
                context = context,
                jobName = state.jobName,
                locationTag = state.locationTag,
                bundle = state.bundle,
                fillResult = state.fillResult,
                voltageDropResult = state.voltageDropResult,
            ).onSuccess { file ->
                _uiState.update { it.copy(lastGeneratedPdf = file, snackbarMessage = "Generated PDF: ${file.name}") }
            }.onFailure { err ->
                _uiState.update { it.copy(snackbarMessage = err.message ?: "PDF export failed.") }
            }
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
            val primary = result.bundle.firstOrNull()
            val vdInput = current.voltageDropInput.copy(
                systemVoltage = result.systemVoltage,
                loadAmps = result.loadAmps,
                lengthFeet = result.feederLengthFt,
                racewayType = result.racewayType,
                gauge = primary?.gauge ?: current.voltageDropInput.gauge,
                material = primary?.material ?: current.voltageDropInput.material,
            )
            WorkbenchReducers.recalcConduit(
                current.copy(
                    activeModal = ActiveModalSheet.NONE,
                    activeTab = WorkbenchTab.CONDUIT_FILL,
                    jobName = result.jobTitle,
                    racewayType = result.racewayType,
                    tradeSize = result.tradeSize,
                    bundle = result.bundle,
                    voltageDropInput = vdInput,
                    voltageDropResult = NecCalculator.calculateVoltageDrop(vdInput),
                    snackbarMessage = "Applied AI extraction (${result.bundle.sumOf { it.count }} wires).",
                ),
            )
        }
    }

    fun updatePreference(
        themeMode: ThemeMode? = null,
        dynamicColor: Boolean? = null,
        necEdition: NecEdition? = null,
    ) {
        viewModelScope.launch {
            themeMode?.let { prefs.setThemeMode(it) }
            dynamicColor?.let { prefs.setUseDynamicColor(it) }
            necEdition?.let { prefs.setNecEdition(it) }
        }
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

    fun handleBilling(
        activity: Activity? = null,
        productId: String? = null,
        restore: Boolean = false,
    ) {
        if (restore) {
            entitlementRepository.restorePurchases()
        } else if (activity != null && productId != null) {
            entitlementRepository.launchPurchase(activity, productId)
        }
    }

    fun handleCloudSync(
        signInContext: Context? = null,
        signOut: Boolean = false,
        syncNow: Boolean = false,
        deleteAccount: Boolean = false,
    ) {
        when {
            deleteAccount -> viewModelScope.launch {
                cloudSyncRepository.deleteAccountAndData()
                    .onSuccess { _uiState.update { it.copy(snackbarMessage = "Cloud account deleted.") } }
                    .onFailure { err ->
                        _uiState.update { it.copy(snackbarMessage = err.message ?: "Account deletion failed.") }
                    }
            }
            signOut -> cloudSyncRepository.signOut()
            signInContext != null -> viewModelScope.launch { cloudSyncRepository.signInWithGoogle(signInContext) }
            syncNow -> triggerCloudSync()
        }
    }

    private fun triggerCloudSync() {
        val state = _uiState.value
        if (state.tier == AppTier.FREE) {
            _uiState.update { it.copy(activeModal = ActiveModalSheet.PAYWALL) }
            return
        }
        viewModelScope.launch {
            cloudSyncRepository.syncJobsAndPresets(state.savedJobs, state.savedRuns, state.customPresets)
                .onSuccess { count ->
                    prefs.setLastSyncEpochMs(System.currentTimeMillis())
                    _uiState.update { it.copy(snackbarMessage = "Synced $count records to cloud.") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Sync failed.") }
                }
        }
    }

    fun handleBackupJson(export: Boolean = false, importRaw: String? = null) {
        viewModelScope.launch {
            if (export) {
                val payload = repository.exportAllBackupJson()
                _uiState.update { it.copy(pendingBackupJson = payload, snackbarMessage = "JSON backup ready.") }
            } else if (importRaw != null) {
                repository.importBackupJson(importRaw)
                    .onSuccess { count ->
                        _uiState.update { it.copy(snackbarMessage = "Imported $count items from backup.") }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(snackbarMessage = err.message ?: "Invalid backup JSON.") }
                    }
            }
        }
    }

    fun clearTransientEvents(snackbar: Boolean = false, exports: Boolean = false) {
        _uiState.update { current ->
            current.copy(
                snackbarMessage = if (snackbar) null else current.snackbarMessage,
                pendingShareText = if (exports) null else current.pendingShareText,
                pendingCsvExport = if (exports) null else current.pendingCsvExport,
                lastGeneratedPdf = if (exports) null else current.lastGeneratedPdf,
                pendingBackupJson = if (exports) null else current.pendingBackupJson,
            )
        }
    }

    fun defaultDimFor(gauge: WireGauge, insulation: InsulationType): Double =
        NecTables.conductorDimension(gauge, insulation).diameterIn
}

class AmpForgeViewModelFactory(
    private val context: Context,
    private val entitlementRepository: EntitlementRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val appContext = context.applicationContext
        val prefs = AppPreferencesDataStore(appContext)
        val db = AmpForgeDatabase.getInstance(appContext)
        val repo = AmpForgeRepository(appContext, db, prefs)
        val ai = FirebaseAiPanelAnalyzer(appContext)
        val cloud = CloudSyncRepository(appContext)
        val savedStateHandle = extras.createSavedStateHandle()
        return AmpForgeViewModel(repo, prefs, entitlementRepository, ai, cloud, savedStateHandle) as T
    }
}
