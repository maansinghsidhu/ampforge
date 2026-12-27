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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.ampforge.R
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
import com.northfield.ampforge.ui.state.SettingsAction
import com.northfield.ampforge.ui.state.WorkbenchTab
import com.northfield.ampforge.ui.theme.AmpForgeTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
            viewModel.clearTransientEvents(snackbar = true)
        }
    }

    LaunchedEffect(state.pendingShareText, state.pendingCsvExport, state.lastGeneratedPdf, state.pendingBackupJson) {
        val hasExport = state.lastGeneratedPdf != null ||
            state.pendingCsvExport != null ||
            state.pendingShareText != null ||
            state.pendingBackupJson != null
        if (hasExport) {
            handlePendingExports(context, state)
            viewModel.clearTransientEvents(exports = true)
        }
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
                    onOpenAiScan = { viewModel.setModal(ActiveModalSheet.AI_SCAN) },
                    onOpenPaywall = { viewModel.setModal(ActiveModalSheet.PAYWALL) },
                    onOpenSettings = { viewModel.setModal(ActiveModalSheet.SETTINGS) },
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
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.brand_wordmark), style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = stringResource(R.string.tagline_field),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                AssistChip(
                    onClick = onOpenPaywall,
                    label = {
                        Text(
                            stringResource(if (tier == AppTier.PRO) R.string.tier_pro else R.string.tier_free),
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.WorkspacePremium,
                            contentDescription = stringResource(R.string.cd_pro_status),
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
                    Icon(Icons.Default.AutoAwesome, contentDescription = stringResource(R.string.cd_ai_panel_scan))
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_open_settings"),
                ) {
                    Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.cd_settings_sync))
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
            val tabLabel = stringResource(
                when (tab) {
                    WorkbenchTab.CONDUIT_FILL -> R.string.tab_conduit_fill
                    WorkbenchTab.VOLTAGE_DROP -> R.string.tab_voltage_drop
                    WorkbenchTab.CLIPBOARD -> R.string.tab_clipboard
                },
            )
            SegmentedButton(
                selected = tab == activeTab,
                onClick = { onSelectTab(tab) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = WorkbenchTab.entries.size),
                modifier = Modifier.testTag("tab_${tab.name.lowercase()}"),
            ) {
                Text(
                    text = tabLabel,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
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
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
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
            onAction = { viewModel.onConduitAction(it, context) },
        )
        WorkbenchTab.VOLTAGE_DROP -> VoltageDropPane(
            state = state,
            onAction = viewModel::onVoltageAction,
        )
        WorkbenchTab.CLIPBOARD -> ClipboardArchivePane(
            state = state,
            onSaveAndPinCurrent = { viewModel.saveCurrentJobToClipboard(pinToWidget = true) },
            onLoadJob = { viewModel.loadClipboardItem(job = it) },
            onPinJob = { viewModel.pinOrDeleteItem(jobToPin = it) },
            onDeleteJob = { viewModel.pinOrDeleteItem(deleteJobId = it) },
            onLoadRun = { viewModel.loadClipboardItem(run = it) },
            onDeleteRun = { viewModel.pinOrDeleteItem(deleteRunId = it) },
            onOpenNewPreset = { viewModel.setModal(ActiveModalSheet.CUSTOM_PRESET) },
            onApplyPreset = { viewModel.loadClipboardItem(preset = it) },
            onDeletePreset = { viewModel.pinOrDeleteItem(deletePresetId = it) },
        )
    }
}

@Composable
private fun AmpForgeModals(
    state: AmpForgeUiState,
    viewModel: AmpForgeViewModel,
    context: Context,
) {
    val dismiss = { viewModel.setModal(ActiveModalSheet.NONE) }
    when (state.activeModal) {
        ActiveModalSheet.ADD_CONDUCTOR -> AddConductorSheet(
            onDismiss = dismiss,
            onConfirm = { g, ins, mat, count -> viewModel.addConductorItem(g, ins, mat, count) },
        )
        ActiveModalSheet.CUSTOM_PRESET -> CustomPresetSheet(
            defaultDiameterFor = viewModel::defaultDimFor,
            onDismiss = dismiss,
            onSave = viewModel::saveCustomWirePreset,
        )
        ActiveModalSheet.AI_SCAN -> AiPanelScanSheet(
            isLoading = state.aiLoading,
            aiResult = state.aiResult,
            onDismiss = dismiss,
            onRunExtraction = viewModel::runAiScheduleExtraction,
            onApplyResult = viewModel::applyAiExtractionToWorkbench,
        )
        ActiveModalSheet.PAYWALL -> ProPaywallSheet(
            state = state,
            onDismiss = dismiss,
            onPurchase = { act, id -> viewModel.handleBilling(activity = act, productId = id) },
            onRestorePurchases = { viewModel.handleBilling(restore = true) },
            onToggleProPreview = viewModel::setProPreviewEnabled,
        )
        ActiveModalSheet.SETTINGS -> SettingsSyncSheet(
            state = state,
            onDismiss = dismiss,
            onAction = { action ->
                when (action) {
                    is SettingsAction.SetThemeMode -> viewModel.updatePreference(themeMode = action.mode)
                    is SettingsAction.SetDynamicColor -> viewModel.updatePreference(dynamicColor = action.enabled)
                    is SettingsAction.SetNecEdition -> viewModel.updatePreference(necEdition = action.edition)
                    SettingsAction.SignInGoogle -> viewModel.handleCloudSync(signInContext = context)
                    SettingsAction.SignOutCloud -> viewModel.handleCloudSync(signOut = true)
                    SettingsAction.SyncNow -> viewModel.handleCloudSync(syncNow = true)
                    SettingsAction.DeleteCloudAccount -> viewModel.handleCloudSync(deleteAccount = true)
                    SettingsAction.ExportJsonBackup -> viewModel.handleBackupJson(export = true)
                    is SettingsAction.ImportJsonBackup -> viewModel.handleBackupJson(importRaw = action.rawJson)
                    SettingsAction.OpenPaywall -> viewModel.setModal(ActiveModalSheet.PAYWALL)
                }
            },
        )
        ActiveModalSheet.NONE -> Unit
    }
}

private suspend fun handlePendingExports(
    context: Context,
    state: AmpForgeUiState,
) {
    val pdf = state.lastGeneratedPdf
    val csv = state.pendingCsvExport
    val text = state.pendingShareText
    val backup = state.pendingBackupJson

    when {
        pdf != null -> shareFile(context, pdf, "application/pdf", "Share NEC PDF Submittal")
        csv != null -> {
            val out = withContext(Dispatchers.IO) {
                File(context.cacheDir, "ampforge_takeoff.csv").apply { writeText(csv) }
            }
            shareFile(context, out, "text/csv", "Share Take-Off CSV")
        }
        backup != null -> {
            val out = withContext(Dispatchers.IO) {
                File(context.cacheDir, "ampforge_backup.json").apply { writeText(backup) }
            }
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
