package com.northfield.ampforge.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.ampforge.R
import com.northfield.ampforge.domain.model.ConductorBundleItem
import com.northfield.ampforge.domain.model.RacewayType
import com.northfield.ampforge.domain.model.TradeSize
import com.northfield.ampforge.ui.state.AmpForgeUiState
import com.northfield.ampforge.ui.state.ConduitAction
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConduitFillPane(
    state: AmpForgeUiState,
    onAction: (ConduitAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = state.jobName,
            onValueChange = { onAction(ConduitAction.UpdateJobMeta(it, state.locationTag)) },
            label = { Text(stringResource(R.string.label_job_circuit_name)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_job_name"),
        )

        RacewaySelectorSection(
            selectedRaceway = state.racewayType,
            selectedSize = state.tradeSize,
            recommendedSize = state.fillResult.recommendedTradeSize,
            isOverfilled = state.fillResult.isOverfilled,
            onSelectRaceway = { onAction(ConduitAction.SelectRaceway(it)) },
            onSelectTradeSize = { onAction(ConduitAction.SelectTradeSize(it)) },
        )

        ConductorBundleCard(
            bundle = state.bundle,
            onAdjustCount = { id, delta -> onAction(ConduitAction.AdjustConductor(id, delta)) },
            onOpenAddConductor = { onAction(ConduitAction.OpenAddConductor) },
        )

        DeratingCard(
            ambientTempC = state.ambientTempC,
            isNipple = state.isNipple,
            necNote = state.fillResult.deratingResult.necNote,
            finalAmpacity = state.fillResult.deratingResult.finalAllowableAmpacity,
            onAmbientTempChange = { onAction(ConduitAction.ChangeAmbientTemp(it)) },
            onToggleNipple = { onAction(ConduitAction.ToggleNipple(it)) },
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = { onAction(ConduitAction.SaveJob) },
                modifier = Modifier.testTag("btn_save_conduit_job"),
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_save_job))
            }
            OutlinedButton(
                onClick = { onAction(ConduitAction.ShareTakeoff) },
                modifier = Modifier.testTag("btn_share_takeoff"),
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_takeoff))
            }
            OutlinedButton(
                onClick = { onAction(ConduitAction.ExportCsv) },
                modifier = Modifier.testTag("btn_export_csv"),
            ) {
                Icon(Icons.Default.TableView, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_csv))
            }
            OutlinedButton(
                onClick = { onAction(ConduitAction.ExportPdf) },
                modifier = Modifier.testTag("btn_export_pdf"),
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_pdf_pro))
            }
        }
    }
}

@Composable
private fun RacewaySelectorSection(
    selectedRaceway: RacewayType,
    selectedSize: TradeSize,
    recommendedSize: TradeSize?,
    isOverfilled: Boolean,
    onSelectRaceway: (RacewayType) -> Unit,
    onSelectTradeSize: (TradeSize) -> Unit,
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
                    text = stringResource(R.string.section_raceway_size),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                if (isOverfilled && recommendedSize != null && recommendedSize != selectedSize) {
                    Button(
                        onClick = { onSelectTradeSize(recommendedSize) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("btn_upsize_conduit"),
                    ) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Upsize ${recommendedSize.label}")
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(RacewayType.entries) { type ->
                    FilterChip(
                        selected = type == selectedRaceway,
                        onClick = { onSelectRaceway(type) },
                        label = { Text(type.shortName) },
                        modifier = Modifier.testTag("chip_raceway_${type.name}"),
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(TradeSize.entries) { size ->
                    FilterChip(
                        selected = size == selectedSize,
                        onClick = { onSelectTradeSize(size) },
                        label = { Text(size.label) },
                        modifier = Modifier.testTag("chip_size_${size.name}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ConductorBundleCard(
    bundle: List<ConductorBundleItem>,
    onAdjustCount: (String, Int) -> Unit,
    onOpenAddConductor: () -> Unit,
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
                Text(stringResource(R.string.section_conductor_bundle), style = MaterialTheme.typography.titleSmall)
                Button(
                    onClick = onOpenAddConductor,
                    modifier = Modifier.testTag("btn_add_conductor"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_add_wire))
                }
            }

            if (bundle.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_bundle_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                bundle.forEach { item ->
                    BundleRow(item = item, onAdjustCount = onAdjustCount)
                }
            }
        }
    }
}

@Composable
private fun BundleRow(
    item: ConductorBundleItem,
    onAdjustCount: (String, Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.customLabel ?: "${item.gauge.label} ${item.insulation.shortName}",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = "${item.material.fullName} · Qty ${item.count}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { onAdjustCount(item.id, -1) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_wire_dec_${item.gauge.name}"),
            ) {
                Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.cd_decrease_count))
            }
            Text(
                text = String.format(Locale.US, "%d", item.count),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            IconButton(
                onClick = { onAdjustCount(item.id, +1) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_wire_inc_${item.gauge.name}"),
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_increase_count))
            }
            IconButton(
                onClick = { onAdjustCount(item.id, -item.count) },
                modifier = Modifier.size(48.dp),
            ) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.cd_remove_wire_group))
            }
        }
    }
}

@Composable
private fun DeratingCard(
    ambientTempC: Int,
    isNipple: Boolean,
    necNote: String,
    finalAmpacity: Int,
    onAmbientTempChange: (Int) -> Unit,
    onToggleNipple: (Boolean) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "NEC 310.15 Derating ($ambientTempC°C)",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${finalAmpacity}A Max",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                value = ambientTempC.toFloat(),
                onValueChange = { onAmbientTempChange(it.roundToInt()) },
                valueRange = 10f..60f,
                modifier = Modifier.testTag("slider_ambient_temp"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_nipple_rule),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = isNipple,
                    onCheckedChange = onToggleNipple,
                    modifier = Modifier.testTag("switch_nipple_mode"),
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = necNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
