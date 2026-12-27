package com.northfield.ampforge.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.ampforge.data.billing.AppTier
import com.northfield.ampforge.ui.components.ConduitPackingViewport
import com.northfield.ampforge.ui.components.VoltageDropViewport
import com.northfield.ampforge.ui.screens.AddConductorSheet
import com.northfield.ampforge.ui.screens.AiPanelScanSheet
import com.northfield.ampforge.ui.screens.ClipboardArchivePane
import com.northfield.ampforge.ui.screens.ConduitFillPane
import com.northfield.ampforge.ui.screens.CustomPresetSheet
import com.northfield.ampforge.ui.screens.ProPaywallSheet
import com.northfield.ampforge.ui.screens.SettingsSyncSheet
import com.northfield.ampforge.ui.screens.VoltageDropPane
import com.northfield.ampforge.ui.state.ActiveModalSheet
import com.northfield.ampforge.ui.state.AmpForgeUiState
import com.northfield.ampforge.ui.state.AmpForgeViewModel
import com.northfield.ampforge.ui.state.WorkbenchTab
import com.northfield.ampforge.ui.theme.AmpForgeTheme
import java.io.File

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AmpForgeApp(viewModel: AmpForgeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    LaunchedEffect(state.pendingShareText, state.pendingCsvExport, state.lastGeneratedPdf, state.pendingBackupJson) {
        handlePendingExports(context, state, viewModel::clearPendingExports)
    }

    AmpForgeTheme(
        themeMode = state.preferences.themeMode,
        useDynamicColor = state.preferences.useDynamicColor,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                AmpForgeTopBar(
                    tier = state.tier,
                    onOpenAiScan = { viewModel.openModal(ActiveModalSheet.AI_SCAN) },
                    onOpenPaywall = { viewModel.openModal(ActiveModalSheet.PAYWALL) },
                    onOpenSettings = { viewModel.openModal(ActiveModalSheet.SETTINGS) },
                )

                WorkbenchTabBar(
                    activeTab = state.activeTab,
                    onSelectTab = viewModel::selectTab,
                )

                SplitPaneClipboardShell(
                    state = state,
                    viewModel = viewModel,
                    context = context,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        AmpForgeModals(state = state, viewModel = viewModel, context = context)
    }
}

@Composable
private fun AmpForgeTopBar(
    tier: AppTier,
    onOpenAiScan: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("AMPFORGE", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "NEC 2023/2026 Field Clipboard",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                AssistChip(
                    onClick = onOpenPaywall,
                    label = { Text(if (tier == AppTier.PRO) "PRO" else "FREE") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.WorkspacePremium,
                            contentDescription = "Pro status",
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    modifier = Modifier.testTag("btn_pro_badge"),
                )
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onOpenAiScan,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_open_ai_scan"),
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Panel Scan")
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_open_settings"),
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings and Sync")
                }
            }
        }
    }
}

@Composable
private fun WorkbenchTabBar(
    activeTab: WorkbenchTab,
    onSelectTab: (WorkbenchTab) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .testTag("workbench_tabs"),
    ) {
        WorkbenchTab.entries.forEachIndexed { index, tab ->
            SegmentedButton(
                selected = tab == activeTab,
                onClick = { onSelectTab(tab) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = WorkbenchTab.entries.size),
                modifier = Modifier.testTag("tab_${tab.name.lowercase()}"),
            ) {
                Text(tab.label, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SplitPaneClipboardShell(
    state: AmpForgeUiState,
    viewModel: AmpForgeViewModel,
    context: Context,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        val isWide = maxWidth >= 600.dp
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight(),
                ) {
                    ActiveTelemetryViewport(state = state, viewModel = viewModel)
                }
                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
                ) {
                    ActiveControlPane(state = state, viewModel = viewModel, context = context)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.activeTab != WorkbenchTab.CLIPBOARD) {
                    ActiveTelemetryViewport(state = state, viewModel = viewModel)
                }
                ActiveControlPane(state = state, viewModel = viewModel, context = context)
            }
        }
    }
}

@Composable
private fun ActiveTelemetryViewport(
    state: AmpForgeUiState,
    viewModel: AmpForgeViewModel,
) {
    when (state.activeTab) {
        WorkbenchTab.CONDUIT_FILL, WorkbenchTab.CLIPBOARD -> {
            ConduitPackingViewport(fillResult = state.fillResult)
        }
        WorkbenchTab.VOLTAGE_DROP -> {
            VoltageDropViewport(
                result = state.voltageDropResult,
                onLengthChange = viewModel::setFeederLength,
            )
        }
    }
}

@Composable
private fun ActiveControlPane(
    state: AmpForgeUiState,
    viewModel: AmpForgeViewModel,
    context: Context,
) {
    when (state.activeTab) {
        WorkbenchTab.CONDUIT_FILL -> ConduitFillPane(
            state = state,
            onJobNameChange = viewModel::updateJobMeta,
            onSelectRaceway = viewModel::setRacewayType,
            onSelectTradeSize = viewModel::setTradeSize,
            onAdjustCount = viewModel::adjustConductorCount,
            onOpenAddConductor = { viewModel.openModal(ActiveModalSheet.ADD_CONDUCTOR) },
            onAmbientTempChange = viewModel::setAmbientTempC,
            onToggleNipple = viewModel::setNippleMode,
            onSaveJob = { viewModel.saveCurrentJobToClipboard(pinToWidget = false) },
            onShareText = viewModel::prepareTakeoffShareText,
            onExportCsv = viewModel::prepareCsvExport,
            onExportPdf = { viewModel.exportSubmittalPdf(context) },
        )
        WorkbenchTab.VOLTAGE_DROP -> VoltageDropPane(
            state = state,
            onSelectPhase = viewModel::setVoltagePhase,
            onSelectVoltage = viewModel::setSystemVoltage,
            onLoadAmpsChange = viewModel::setLoadAmps,
            onPowerFactorChange = viewModel::setPowerFactor,
            onSelectConductor = viewModel::setVoltageConductor,
            onSelectParallelSets = viewModel::setParallelSets,
            onSaveFeederRun = viewModel::saveCurrentFeederRun,
        )
        WorkbenchTab.CLIPBOARD -> ClipboardArchivePane(
            state = state,
            onSaveAndPinCurrent = { viewModel.saveCurrentJobToClipboard(pinToWidget = true) },
            onLoadJob = viewModel::loadConduitJob,
            onPinJob = viewModel::pinJobToWidget,
            onDeleteJob = viewModel::deleteConduitJob,
            onLoadRun = viewModel::loadFeederRun,
            onDeleteRun = viewModel::deleteFeederRun,
            onOpenNewPreset = { viewModel.openModal(ActiveModalSheet.CUSTOM_PRESET) },
            onApplyPreset = viewModel::applyCustomPresetToBundle,
            onDeletePreset = viewModel::deleteCustomPreset,
        )
    }
}

@Composable
private fun AmpForgeModals(
    state: AmpForgeUiState,
    viewModel: AmpForgeViewModel,
    context: Context,
) {
    when (state.activeModal) {
        ActiveModalSheet.ADD_CONDUCTOR -> AddConductorSheet(
            onDismiss = viewModel::closeModal,
            onConfirm = { g, ins, mat, count -> viewModel.addConductorItem(g, ins, mat, count) },
        )
        ActiveModalSheet.CUSTOM_PRESET -> CustomPresetSheet(
            defaultDiameterFor = viewModel::defaultDimFor,
            onDismiss = viewModel::closeModal,
            onSave = viewModel::saveCustomWirePreset,
        )
        ActiveModalSheet.AI_SCAN -> AiPanelScanSheet(
            isLoading = state.aiLoading,
            aiResult = state.aiResult,
            onDismiss = viewModel::closeModal,
            onRunExtraction = viewModel::runAiScheduleExtraction,
            onApplyResult = viewModel::applyAiExtractionToWorkbench,
        )
        ActiveModalSheet.PAYWALL -> ProPaywallSheet(
            state = state,
            onDismiss = viewModel::closeModal,
            onPurchase = viewModel::purchasePro,
            onRestorePurchases = viewModel::restorePurchases,
            onToggleProPreview = viewModel::setProPreviewEnabled,
        )
        ActiveModalSheet.SETTINGS -> SettingsSyncSheet(
            state = state,
            onDismiss = viewModel::closeModal,
            onThemeModeChange = viewModel::setThemeMode,
            onDynamicColorChange = viewModel::setDynamicColor,
            onNecEditionChange = viewModel::setNecEdition,
            onSignInGoogle = { viewModel.signInForCloudSync(context) },
            onSignOutCloud = viewModel::signOutCloud,
            onSyncNow = viewModel::syncToCloud,
            onExportJsonBackup = viewModel::exportBackupJson,
            onImportJsonBackup = viewModel::importBackupJson,
            onOpenPaywall = { viewModel.openModal(ActiveModalSheet.PAYWALL) },
        )
        ActiveModalSheet.NONE -> Unit
    }
}

private fun handlePendingExports(
    context: Context,
    state: AmpForgeUiState,
    onConsumed: () -> Unit,
) {
    val pdf = state.lastGeneratedPdf
    val csv = state.pendingCsvExport
    val text = state.pendingShareText
    val backup = state.pendingBackupJson

    if (pdf == null && csv == null && text == null && backup == null) return

    when {
        pdf != null -> shareFile(context, pdf, "application/pdf", "Share NEC PDF Submittal")
        csv != null -> {
            val out = File(context.cacheDir, "ampforge_takeoff.csv").apply { writeText(csv) }
            shareFile(context, out, "text/csv", "Share Take-Off CSV")
        }
        backup != null -> {
            val out = File(context.cacheDir, "ampforge_backup.json").apply { writeText(backup) }
            shareFile(context, out, "application/json", "Share AmpForge Backup")
        }
        text != null -> {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            runCatching { context.startActivity(Intent.createChooser(intent, "Share Material Take-Off")) }
        }
    }
    onConsumed()
}

private fun shareFile(
    context: Context,
    file: File,
    mimeType: String,
    chooserTitle: String,
) {
    runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
