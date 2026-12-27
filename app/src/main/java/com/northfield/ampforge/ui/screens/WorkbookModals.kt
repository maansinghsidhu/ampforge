package com.northfield.ampforge.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.ampforge.R
import com.northfield.ampforge.data.ai.PanelExtractionResult
import com.northfield.ampforge.domain.model.ConductorMaterial
import com.northfield.ampforge.domain.model.InsulationType
import com.northfield.ampforge.domain.model.WireGauge
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun AddConductorSheet(
    onDismiss: () -> Unit,
    onConfirm: (WireGauge, InsulationType, ConductorMaterial, Int) -> Unit,
) {
    var selectedGauge by rememberSaveable { mutableStateOf(WireGauge.AWG_12) }
    var selectedInsulation by rememberSaveable { mutableStateOf(InsulationType.THHN) }
    var selectedMaterial by rememberSaveable { mutableStateOf(ConductorMaterial.COPPER) }
    var count by rememberSaveable { mutableIntStateOf(3) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.modal_add_conductor_title), style = MaterialTheme.typography.headlineSmall)

            Text(stringResource(R.string.label_wire_gauge), style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(WireGauge.entries) { gauge ->
                    FilterChip(
                        selected = gauge == selectedGauge,
                        onClick = { selectedGauge = gauge },
                        label = { Text(gauge.label) },
                        modifier = Modifier.testTag("pick_gauge_${gauge.name}"),
                    )
                }
            }

            Text(stringResource(R.string.label_insulation_nec), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                InsulationType.entries.forEach { ins ->
                    FilterChip(
                        selected = ins == selectedInsulation,
                        onClick = { selectedInsulation = ins },
                        label = { Text(ins.shortName) },
                        modifier = Modifier.testTag("pick_insulation_${ins.name}"),
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ConductorMaterial.entries.forEach { mat ->
                    FilterChip(
                        selected = mat == selectedMaterial,
                        onClick = { selectedMaterial = mat },
                        label = { Text(mat.fullName) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.label_conductor_count), style = MaterialTheme.typography.titleSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { count = (count - 1).coerceAtLeast(1) },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease count")
                    }
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                    IconButton(
                        onClick = { count = (count + 1).coerceAtMost(50) },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase count")
                    }
                }
            }

            Button(
                onClick = { onConfirm(selectedGauge, selectedInsulation, selectedMaterial, count) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_confirm_add_conductor"),
            ) {
                Text("Add $count x ${selectedGauge.label} ${selectedInsulation.shortName}")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun CustomPresetSheet(
    defaultDiameterFor: (WireGauge, InsulationType) -> Double,
    onDismiss: () -> Unit,
    onSave: (String, WireGauge, InsulationType, ConductorMaterial, Double) -> Unit,
) {
    var label by rememberSaveable { mutableStateOf("Southwire Simpull #2") }
    var gauge by rememberSaveable { mutableStateOf(WireGauge.AWG_2) }
    var insulation by rememberSaveable { mutableStateOf(InsulationType.XHHW_2) }
    var material by rememberSaveable { mutableStateOf(ConductorMaterial.ALUMINUM) }
    var diameterText by rememberSaveable {
        mutableStateOf(String.format(Locale.US, "%.3f", defaultDiameterFor(gauge, insulation)))
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.modal_custom_preset_title), style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text(stringResource(R.string.label_vendor_spec)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(WireGauge.entries) { g ->
                    FilterChip(
                        selected = g == gauge,
                        onClick = {
                            gauge = g
                            diameterText = String.format(Locale.US, "%.3f", defaultDiameterFor(g, insulation))
                        },
                        label = { Text(g.label) },
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                InsulationType.entries.forEach { ins ->
                    FilterChip(
                        selected = ins == insulation,
                        onClick = {
                            insulation = ins
                            diameterText = String.format(Locale.US, "%.3f", defaultDiameterFor(gauge, ins))
                        },
                        label = { Text(ins.shortName) },
                    )
                }
            }
            OutlinedTextField(
                value = diameterText,
                onValueChange = { diameterText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(stringResource(R.string.label_outside_diameter)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    val dia = diameterText.toDoubleOrNull() ?: defaultDiameterFor(gauge, insulation)
                    onSave(label, gauge, insulation, material, dia)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_save_preset))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AiPanelScanSheet(
    isLoading: Boolean,
    aiResult: PanelExtractionResult?,
    onDismiss: () -> Unit,
    onRunExtraction: (String, Bitmap?) -> Unit,
    onApplyResult: (PanelExtractionResult) -> Unit,
) {
    val context = LocalContext.current
    var notes by rememberSaveable {
        mutableStateOf("Subpanel B Feeder: 1-1/2\" EMT, 4x 3 AWG XHHW-2 Al, 1x 8 AWG Cu, 185 ft @ 100A 208V")
    }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            selectedBitmap = decodeBitmapFromUri(context, uri)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.modal_ai_extractor_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = stringResource(R.string.modal_ai_extractor_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedButton(
                onClick = {
                    pickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    stringResource(
                        if (selectedBitmap != null) R.string.action_photo_replace else R.string.action_attach_photo,
                    ),
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.label_ai_notes)) },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_ai_notes"),
            )

            Button(
                onClick = { onRunExtraction(notes, selectedBitmap) },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_run_ai_extract"),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(if (isLoading) R.string.action_analyzing_nec else R.string.action_extract_nec))
            }

            aiResult?.let { res ->
                AiExtractionPreviewCard(res = res, onApply = { onApplyResult(res) })
            }
        }
    }
}

@Composable
private fun AiExtractionPreviewCard(
    res: PanelExtractionResult,
    onApply: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "${res.jobTitle} (${if (res.usedLiveGemini) "Gemini 2.5 Flash" else "Offline Parser"})",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = "${res.tradeSize.label} ${res.racewayType.shortName} · ${res.loadAmps.toInt()}A @ " +
                    "${res.feederLengthFt.toInt()}ft (${res.systemVoltage.toInt()}V)",
                style = MaterialTheme.typography.labelMedium,
            )
            res.necComplianceNotes.forEach { note ->
                Text(
                    text = "• $note",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onApply,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_apply_ai_result"),
            ) {
                Text(stringResource(R.string.action_apply_workbench))
            }
        }
    }
}

private fun decodeBitmapFromUri(context: android.content.Context, uri: Uri): Bitmap? = runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val maxDim = 1024
            val scale = maxOf(info.size.width, info.size.height) / maxDim.toFloat()
            if (scale > 1f) {
                decoder.setTargetSize((info.size.width / scale).toInt(), (info.size.height / scale).toInt())
            }
        }
    } else {
        @Suppress("DEPRECATION")
        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
    }
}.getOrNull()
