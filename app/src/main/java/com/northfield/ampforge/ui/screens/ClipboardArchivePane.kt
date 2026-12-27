package com.northfield.ampforge.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.ampforge.R
import com.northfield.ampforge.data.billing.AppTier
import com.northfield.ampforge.domain.model.CustomWirePreset
import com.northfield.ampforge.domain.model.SavedConduitJob
import com.northfield.ampforge.domain.model.SavedFeederRun
import com.northfield.ampforge.ui.state.AmpForgeUiState
import java.util.Locale

@Composable
fun ClipboardArchivePane(
    state: AmpForgeUiState,
    onSaveAndPinCurrent: () -> Unit,
    onLoadJob: (SavedConduitJob) -> Unit,
    onPinJob: (SavedConduitJob) -> Unit,
    onDeleteJob: (String) -> Unit,
    onLoadRun: (SavedFeederRun) -> Unit,
    onDeleteRun: (String) -> Unit,
    onOpenNewPreset: () -> Unit,
    onApplyPreset: (CustomWirePreset) -> Unit,
    onDeletePreset: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = onSaveAndPinCurrent,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("btn_save_pin_widget"),
        ) {
            Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_save_pin_widget))
        }

        Text(
            text = "Saved Conduit Jobs (${state.savedJobs.size})",
            style = MaterialTheme.typography.titleSmall,
        )
        if (state.savedJobs.isEmpty()) {
            EmptyClipboardCard(stringResource(R.string.empty_jobs_hint))
        } else {
            state.savedJobs.forEach { job ->
                SavedJobCard(
                    job = job,
                    onLoad = { onLoadJob(job) },
                    onPin = { onPinJob(job) },
                    onDelete = { onDeleteJob(job.id) },
                )
            }
        }

        Text(
            text = "Saved Feeder Runs (${state.savedRuns.size})",
            style = MaterialTheme.typography.titleSmall,
        )
        if (state.savedRuns.isEmpty()) {
            EmptyClipboardCard(stringResource(R.string.empty_runs_hint))
        } else {
            state.savedRuns.forEach { run ->
                SavedRunCard(
                    run = run,
                    onLoad = { onLoadRun(run) },
                    onDelete = { onDeleteRun(run.id) },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Custom Wire Presets (${if (state.tier == AppTier.PRO) "Pro" else "Pro Lock"})",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = onOpenNewPreset,
                modifier = Modifier.testTag("btn_new_wire_preset"),
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_new_preset))
            }
        }
        if (state.customPresets.isEmpty()) {
            EmptyClipboardCard(stringResource(R.string.empty_presets_hint))
        } else {
            state.customPresets.forEach { preset ->
                PresetCard(
                    preset = preset,
                    onApply = { onApplyPreset(preset) },
                    onDelete = { onDeletePreset(preset.id) },
                )
            }
        }
    }
}

@Composable
private fun EmptyClipboardCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(12.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        )
    }
}

@Composable
private fun SavedJobCard(
    job: SavedConduitJob,
    onLoad: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(job.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = String.format(
                        Locale.US,
                        "%s %s · %.1f%% fill · %d wires",
                        job.tradeSize.label,
                        job.racewayType.shortName,
                        job.fillPercent,
                        job.totalConductors,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onLoad) { Text(stringResource(R.string.action_load)) }
                IconButton(onClick = onPin, modifier = Modifier.size(48.dp)) {
                    Icon(
                        Icons.Default.PushPin,
                        contentDescription = stringResource(R.string.cd_pin_widget),
                        tint = if (job.isPinnedWidget) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.cd_delete_job))
                }
            }
        }
    }
}

@Composable
private fun SavedRunCard(
    run: SavedFeederRun,
    onLoad: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(run.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = String.format(
                        Locale.US,
                        "%s %.0fV · %.0fA @ %.0fft -> %.2f%% (%.2fV)",
                        run.phaseSystem.label,
                        run.systemVoltage,
                        run.loadAmps,
                        run.lengthFeet,
                        run.voltageDropPercent,
                        run.voltageDropVolts,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onLoad) { Text(stringResource(R.string.action_load)) }
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete run")
                }
            }
        }
    }
}

@Composable
private fun PresetCard(
    preset: CustomWirePreset,
    onApply: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(preset.label, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = String.format(
                        Locale.US,
                        "%s %s · OD %.3f\"",
                        preset.gauge.label,
                        preset.insulation.shortName,
                        preset.diameterIn,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onApply) { Text("+3x") }
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete preset")
                }
            }
        }
    }
}
