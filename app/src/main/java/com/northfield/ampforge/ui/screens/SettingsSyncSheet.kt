package com.northfield.ampforge.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.ampforge.R
import com.northfield.ampforge.data.local.ThemeMode
import com.northfield.ampforge.domain.model.NecEdition
import com.northfield.ampforge.ui.state.AmpForgeUiState
import com.northfield.ampforge.ui.state.SettingsAction

private const val PRIVACY_POLICY_URL =
    "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ampforge"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsSyncSheet(
    state: AmpForgeUiState,
    onDismiss: () -> Unit,
    onAction: (SettingsAction) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
            AppearanceSection(
                themeMode = state.preferences.themeMode,
                useDynamicColor = state.preferences.useDynamicColor,
                necEdition = state.preferences.necEdition,
                onThemeModeChange = { onAction(SettingsAction.SetThemeMode(it)) },
                onDynamicColorChange = { onAction(SettingsAction.SetDynamicColor(it)) },
                onNecEditionChange = { onAction(SettingsAction.SetNecEdition(it)) },
            )
            HorizontalDivider()
            CloudSyncCard(
                state = state,
                onSignInGoogle = { onAction(SettingsAction.SignInGoogle) },
                onSignOutCloud = { onAction(SettingsAction.SignOutCloud) },
                onSyncNow = { onAction(SettingsAction.SyncNow) },
                onDeleteCloudAccount = { onAction(SettingsAction.DeleteCloudAccount) },
            )
            HorizontalDivider()
            BackupJsonSection(
                onExportJsonBackup = { onAction(SettingsAction.ExportJsonBackup) },
                onImportJsonBackup = { onAction(SettingsAction.ImportJsonBackup(it)) },
                onOpenPaywall = { onAction(SettingsAction.OpenPaywall) },
            )
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_privacy_policy"),
            ) {
                Text(stringResource(R.string.privacy_policy_label))
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSection(
    themeMode: ThemeMode,
    useDynamicColor: Boolean,
    necEdition: NecEdition,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onNecEditionChange: (NecEdition) -> Unit,
) {
    Text(stringResource(R.string.settings_appearance), style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ThemeMode.entries.forEach { mode ->
            FilterChip(
                selected = themeMode == mode,
                onClick = { onThemeModeChange(mode) },
                label = { Text(mode.label) },
            )
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.settings_dynamic_color),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = useDynamicColor,
            onCheckedChange = onDynamicColorChange,
        )
    }
    Text(stringResource(R.string.settings_nec_edition), style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NecEdition.entries.forEach { edition ->
            FilterChip(
                selected = necEdition == edition,
                onClick = { onNecEditionChange(edition) },
                label = { Text(edition.label) },
            )
        }
    }
}

@Composable
private fun BackupJsonSection(
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: (String) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    var importJsonText by rememberSaveable { mutableStateOf("") }
    Text(stringResource(R.string.settings_local_backup), style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onExportJsonBackup, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.action_export_json))
        }
        OutlinedButton(onClick = onOpenPaywall, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.action_manage_pro))
        }
    }
    OutlinedTextField(
        value = importJsonText,
        onValueChange = { importJsonText = it },
        label = { Text(stringResource(R.string.label_paste_backup_json)) },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth(),
    )
    if (importJsonText.isNotBlank()) {
        Button(
            onClick = {
                onImportJsonBackup(importJsonText)
                importJsonText = ""
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.action_import_backup))
        }
    }
}

@Composable
private fun CloudSyncCard(
    state: AmpForgeUiState,
    onSignInGoogle: () -> Unit,
    onSignOutCloud: () -> Unit,
    onSyncNow: () -> Unit,
    onDeleteCloudAccount: () -> Unit,
) {
    var confirmDelete by remember { mutableStateOf(false) }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.settings_cloud_sync_title), style = MaterialTheme.typography.titleSmall)
            Text(
                text = when {
                    !state.cloudState.isFirebaseConfigured ->
                        stringResource(R.string.settings_cloud_unconfigured)
                    state.cloudState.signedInUid != null ->
                        "Signed in as ${state.cloudState.email ?: state.cloudState.signedInUid}"
                    else -> stringResource(R.string.settings_cloud_offline)
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.cloudState.statusMessage?.let { msg ->
                Text(msg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state.cloudState.signedInUid == null) {
                    OutlinedButton(
                        onClick = onSignInGoogle,
                        enabled = state.cloudState.isFirebaseConfigured,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.action_sign_in_google))
                    }
                } else {
                    OutlinedButton(onClick = onSignOutCloud, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.action_sign_out))
                    }
                    Button(
                        onClick = onSyncNow,
                        enabled = !state.cloudState.isSyncing,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            stringResource(
                                if (state.cloudState.isSyncing) R.string.action_syncing else R.string.action_sync_now,
                            ),
                        )
                    }
                }
            }
            if (state.cloudState.signedInUid != null) {
                TextButton(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(R.string.action_delete_cloud_account))
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.dialog_delete_cloud_title)) },
            text = {
                Text(stringResource(R.string.dialog_delete_cloud_body))
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDeleteCloudAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(R.string.action_delete_account))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}
