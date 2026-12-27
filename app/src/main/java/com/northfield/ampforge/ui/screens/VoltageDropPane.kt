package com.northfield.ampforge.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.ampforge.R
import com.northfield.ampforge.domain.model.ConductorMaterial
import com.northfield.ampforge.domain.model.PhaseSystem
import com.northfield.ampforge.domain.model.VoltageDropInput
import com.northfield.ampforge.domain.model.VoltageDropResult
import com.northfield.ampforge.domain.model.WireGauge
import com.northfield.ampforge.ui.state.AmpForgeUiState
import com.northfield.ampforge.ui.state.VoltageDropAction
import java.util.Locale

@Composable
fun VoltageDropPane(
    state: AmpForgeUiState,
    onAction: (VoltageDropAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PhaseVoltageCard(input = state.voltageDropInput, onAction = onAction)
        FeederConductorCard(
            input = state.voltageDropInput,
            result = state.voltageDropResult,
            onAction = onAction,
        )
        CuVsAlMatrixCard(result = state.voltageDropResult)
        OutlinedButton(
            onClick = { onAction(VoltageDropAction.SaveRun) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("btn_save_feeder_run"),
        ) {
            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_save_feeder_run))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhaseVoltageCard(
    input: VoltageDropInput,
    onAction: (VoltageDropAction) -> Unit,
) {
    var ampsText by rememberSaveable { mutableStateOf(input.loadAmps.toInt().toString()) }
    LaunchedEffect(input.loadAmps) {
        val parsed = ampsText.toDoubleOrNull()
        if (parsed == null || kotlin.math.abs(parsed - input.loadAmps) > 0.001) {
            ampsText = if (input.loadAmps % 1.0 == 0.0) {
                input.loadAmps.toInt().toString()
            } else {
                input.loadAmps.toString()
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.section_phase_voltage), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhaseSystem.entries.forEach { phase ->
                    FilterChip(
                        selected = phase == input.phaseSystem,
                        onClick = { onAction(VoltageDropAction.SelectPhase(phase)) },
                        label = { Text(phase.label) },
                        modifier = Modifier.testTag("chip_phase_${phase.name}"),
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(120.0, 208.0, 240.0, 277.0, 480.0).forEach { volts ->
                    FilterChip(
                        selected = input.systemVoltage == volts,
                        onClick = { onAction(VoltageDropAction.SelectVoltage(volts)) },
                        label = { Text("${volts.toInt()}V") },
                        modifier = Modifier.testTag("chip_voltage_${volts.toInt()}"),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = ampsText,
                    onValueChange = { raw ->
                        val filtered = raw.filter { it.isDigit() || it == '.' }
                        ampsText = filtered
                        filtered.toDoubleOrNull()?.let { onAction(VoltageDropAction.ChangeLoadAmps(it)) }
                    },
                    label = { Text(stringResource(R.string.label_load_amps)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_load_amps"),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.label_power_factor), style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(0.80, 0.85, 0.90, 0.95, 1.00)) { pf ->
                            FilterChip(
                                selected = input.powerFactor == pf,
                                onClick = { onAction(VoltageDropAction.ChangePowerFactor(pf)) },
                                label = { Text(String.format(Locale.US, "%.2f", pf)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeederConductorCard(
    input: VoltageDropInput,
    result: VoltageDropResult,
    onAction: (VoltageDropAction) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_feeder_conductor),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                val rec = result.recommendedGaugeFor3Pct
                if (!result.meetsBranchLimit && rec != null && rec != input.gauge) {
                    Button(
                        onClick = { onAction(VoltageDropAction.SelectConductor(input.material, rec)) },
                        modifier = Modifier.testTag("btn_apply_recommended_gauge"),
                    ) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Use ${rec.label}")
                    }
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ConductorMaterial.entries.forEach { mat ->
                    FilterChip(
                        selected = mat == input.material,
                        onClick = { onAction(VoltageDropAction.SelectConductor(mat, input.gauge)) },
                        label = { Text("${mat.fullName} (${mat.symbol})") },
                        modifier = Modifier.testTag("chip_material_${mat.name}"),
                    )
                }
                listOf(1, 2, 3, 4).forEach { sets ->
                    FilterChip(
                        selected = input.parallelSets == sets,
                        onClick = { onAction(VoltageDropAction.SelectParallelSets(sets)) },
                        label = { Text("${sets}x Set") },
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(WireGauge.entries) { gauge ->
                    FilterChip(
                        selected = gauge == input.gauge,
                        onClick = { onAction(VoltageDropAction.SelectConductor(input.material, gauge)) },
                        label = { Text(gauge.label) },
                        modifier = Modifier.testTag("chip_vd_gauge_${gauge.name}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun CuVsAlMatrixCard(result: VoltageDropResult) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.section_cu_al_matrix), style = MaterialTheme.typography.titleSmall)
            result.cuVsAlComparison.forEachIndexed { idx, row ->
                if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "${row.material.fullName} ${row.gauge.label}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Ampacity ${row.ampacity75C}A · Cost Index ${row.relativeCostIndex}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = String.format(
                            Locale.US,
                            "%.2f%% (%.1fV)",
                            row.voltageDropPercent,
                            row.voltageDropVolts,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (row.meetsBranch3Pct) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                    )
                }
            }
        }
    }
}
