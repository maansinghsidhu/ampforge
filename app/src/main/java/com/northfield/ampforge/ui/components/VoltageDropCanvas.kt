package com.northfield.ampforge.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.northfield.ampforge.domain.model.VoltageDropResult
import com.northfield.ampforge.ui.theme.TabularReadoutLarge
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoltageDropViewport(
    result: VoltageDropResult,
    onLengthChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val lastDetent = remember { mutableIntStateOf((result.input.lengthFeet / 25.0).roundToInt()) }

    val statusColor = when {
        !result.meetsFeederLimit -> MaterialTheme.colorScheme.error
        !result.meetsBranchLimit -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.tertiary
    }
    val statusText = when {
        !result.meetsFeederLimit -> "EXCEEDS 5% FEEDER"
        !result.meetsBranchLimit -> "3–5% FEEDER ONLY"
        else -> "<= 3% BRANCH OK"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            VoltageDropHeader(result = result, statusColor = statusColor, statusText = statusText)
            Spacer(modifier = Modifier.height(10.dp))
            VoltageDropThresholdBar(
                dropPercent = result.voltageDropPercent,
                statusColor = statusColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .testTag("canvas_voltage_drop"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            LengthScrubControls(
                lengthFeet = result.input.lengthFeet,
                lastDetent = lastDetent.intValue,
                onUpdateDetent = { lastDetent.intValue = it },
                onHapticTick = { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) },
                onLengthChange = onLengthChange,
            )
            VoltageDropFooterMetrics(result = result)
        }
    }
}

@Composable
private fun VoltageDropHeader(
    result: VoltageDropResult,
    statusColor: androidx.compose.ui.graphics.Color,
    statusText: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = String.format(Locale.US, "%.2f%%", result.voltageDropPercent),
                style = TabularReadoutLarge,
                color = statusColor,
                modifier = Modifier.testTag("text_voltage_drop_percent"),
            )
            Text(
                text = String.format(
                    Locale.US,
                    "Drop %.2fV · Load %.1fV",
                    result.voltageDropVolts,
                    result.loadVoltage,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = statusColor,
            )
            Text(
                text = String.format(
                    Locale.US,
                    "Z_eff %.4f Ω/kft",
                    result.effectiveImpedanceOhmPerKft,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LengthScrubControls(
    lengthFeet: Double,
    lastDetent: Int,
    onUpdateDetent: (Int) -> Unit,
    onHapticTick: () -> Unit,
    onLengthChange: (Double) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "One-Way Length: ${lengthFeet.roundToInt()} ft",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .testTag("text_feeder_length"),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilledTonalButton(
                onClick = { onLengthChange((lengthFeet - 25.0).coerceAtLeast(10.0)) },
                modifier = Modifier.testTag("btn_length_minus"),
            ) {
                Text("-25ft")
            }
            FilledTonalButton(
                onClick = { onLengthChange((lengthFeet + 25.0).coerceAtMost(1000.0)) },
                modifier = Modifier.testTag("btn_length_plus"),
            ) {
                Text("+25ft")
            }
        }
    }

    Slider(
        value = lengthFeet.toFloat().coerceIn(10f, 1000f),
        onValueChange = { raw ->
            val snapped = raw.roundToInt().toDouble()
            val detent = (snapped / 25.0).roundToInt()
            if (detent != lastDetent) {
                onUpdateDetent(detent)
                onHapticTick()
            }
            onLengthChange(snapped)
        },
        valueRange = 10f..1000f,
        colors = SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary,
        ),
        modifier = Modifier.testTag("slider_feeder_length"),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoltageDropFooterMetrics(result: VoltageDropResult) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "R: ${String.format(Locale.US, "%.3f", result.resistanceOhmPerKft)} Ω/kft",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "X: ${String.format(Locale.US, "%.3f", result.reactanceOhmPerKft)} Ω/kft",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "75°C Amp: ${result.ampacity75C}A",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun VoltageDropThresholdBar(
    dropPercent: Double,
    statusColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val markerColor = MaterialTheme.colorScheme.onSurface
    Canvas(modifier = modifier) {
        val barH = size.height * 0.48f
        val barTop = (size.height - barH) / 2f
        val maxScale = 8.0f

        drawRect(
            color = trackColor,
            topLeft = Offset(0f, barTop),
            size = Size(size.width, barH),
        )

        val fillWidth = ((dropPercent.toFloat() / maxScale).coerceIn(0f, 1f)) * size.width
        drawRect(
            color = statusColor,
            topLeft = Offset(0f, barTop),
            size = Size(fillWidth, barH),
        )

        // 3% NEC Branch marker and 5% NEC Feeder marker
        val x3 = (3.0f / maxScale) * size.width
        val x5 = (5.0f / maxScale) * size.width
        drawLine(markerColor, Offset(x3, 0f), Offset(x3, size.height), strokeWidth = 3f)
        drawLine(markerColor.copy(alpha = 0.7f), Offset(x5, 0f), Offset(x5, size.height), strokeWidth = 3f)
    }
}
