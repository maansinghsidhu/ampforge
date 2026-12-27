package com.northfield.ampforge.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.ampforge.domain.model.ConduitFillResult
import com.northfield.ampforge.ui.theme.BlueprintGridDark
import com.northfield.ampforge.ui.theme.BlueprintGridLight
import com.northfield.ampforge.ui.theme.BlueprintOrangeGraphic
import com.northfield.ampforge.ui.theme.TabularReadoutLarge
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConduitPackingViewport(
    fillResult: ConduitFillResult,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val gridColor = if (isDark) BlueprintGridDark else BlueprintGridLight
    val animatedFill by animateFloatAsState(
        targetValue = fillResult.fillPercentage.toFloat().coerceIn(0f, 100f),
        animationSpec = tween(durationMillis = 320),
        label = "fillPctAnim",
    )
    val statusColor by animateColorAsState(
        targetValue = when {
            fillResult.isOverfilled -> MaterialTheme.colorScheme.error
            fillResult.isJamRatioHazard -> BlueprintOrangeGraphic
            else -> MaterialTheme.colorScheme.tertiary
        },
        label = "statusColorAnim",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ConduitCrossSectionCanvas(
                    fillResult = fillResult,
                    animatedFill = animatedFill,
                    statusColor = statusColor,
                    gridColor = gridColor,
                    modifier = Modifier
                        .size(144.dp)
                        .testTag("canvas_conduit_packing"),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${fillResult.tradeSize.label} ${fillResult.racewayType.shortName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format(Locale.US, "%.1f%%", fillResult.fillPercentage),
                            style = TabularReadoutLarge,
                            color = statusColor,
                            modifier = Modifier.testTag("text_fill_percent"),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "/ ${String.format(Locale.US, "%.0f%%", fillResult.allowableFillPercentage)} max",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    Text(
                        text = String.format(
                            Locale.US,
                            "%.3f / %.3f in² · %d wires",
                            fillResult.occupiedAreaSqIn,
                            fillResult.totalAreaSqIn,
                            fillResult.totalConductors,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    StatusPill(fillResult = fillResult, statusColor = statusColor)
                }
            }

            if (fillResult.isJamRatioHazard && fillResult.jamRatio != null) {
                Spacer(modifier = Modifier.height(10.dp))
                JamHazardBanner(jamRatio = fillResult.jamRatio)
            }

            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MetricChip(
                    label = "ID ${String.format(Locale.US, "%.3f", fillResult.innerDiameterIn)}\"",
                )
                MetricChip(
                    label = "Derated ${fillResult.deratingResult.finalAllowableAmpacity}A",
                )
                fillResult.recommendedTradeSize?.let { rec ->
                    if (fillResult.isOverfilled) {
                        MetricChip(label = "Min Size: ${rec.label}")
                    }
                }
            }
        }
    }
}

@Composable
private fun ConduitCrossSectionCanvas(
    fillResult: ConduitFillResult,
    animatedFill: Float,
    statusColor: Color,
    gridColor: Color,
    modifier: Modifier = Modifier,
) {
    val wallColor = MaterialTheme.colorScheme.outline
    val boreBg = MaterialTheme.colorScheme.surfaceContainer
    val inkColor = MaterialTheme.colorScheme.onSurface

    Canvas(modifier = modifier) {
        val step = size.minDimension / 6f
        for (i in 1..5) {
            val pos = step * i
            drawLine(gridColor.copy(alpha = 0.45f), Offset(pos, 0f), Offset(pos, size.height), 1f)
            drawLine(gridColor.copy(alpha = 0.45f), Offset(0f, pos), Offset(size.width, pos), 1f)
        }

        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension * 0.44f
        val innerR = outerR * (1f - fillResult.racewayType.wallThicknessRatio)

        // Raceway wall & inner bore
        drawCircle(color = wallColor.copy(alpha = 0.35f), radius = outerR, center = Offset(cx, cy))
        drawCircle(color = boreBg, radius = innerR, center = Offset(cx, cy))
        drawCircle(
            color = wallColor,
            radius = outerR,
            center = Offset(cx, cy),
            style = Stroke(width = 2.5f),
        )
        drawCircle(
            color = inkColor.copy(alpha = 0.65f),
            radius = innerR,
            center = Offset(cx, cy),
            style = Stroke(width = 2f),
        )

        // Perimeter fill arc gauge
        val gaugeR = outerR + 7f
        val arcTopLeft = Offset(cx - gaugeR, cy - gaugeR)
        val arcSize = Size(gaugeR * 2f, gaugeR * 2f)
        drawArc(
            color = gridColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = 5f),
        )
        val fillFraction = (animatedFill / fillResult.allowableFillPercentage.toFloat().coerceAtLeast(1f))
            .coerceIn(0f, 1.35f)
        drawArc(
            color = statusColor,
            startAngle = -90f,
            sweepAngle = (fillFraction * 360f).coerceAtMost(360f),
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = 5f, cap = StrokeCap.Round),
        )

        // Jam-ratio hazard halo when D/d is in [2.8, 3.2]
        if (fillResult.isJamRatioHazard) {
            drawCircle(
                color = BlueprintOrangeGraphic.copy(alpha = 0.25f),
                radius = innerR,
                center = Offset(cx, cy),
                style = Stroke(width = 6f),
            )
        }

        // Packed circular conductors
        fillResult.packedCircles.forEach { circle ->
            val px = cx + circle.nx * innerR
            val py = cy + circle.ny * innerR
            val pr = (circle.nRadius * innerR).coerceAtLeast(3.5f)
            val wireColor = Color(circle.colorHex)
            drawCircle(color = wireColor, radius = pr, center = Offset(px, py))
            drawCircle(
                color = Color.White.copy(alpha = 0.4f),
                radius = pr * 0.55f,
                center = Offset(px - pr * 0.22f, py - pr * 0.22f),
            )
            drawCircle(
                color = inkColor.copy(alpha = 0.7f),
                radius = pr,
                center = Offset(px, py),
                style = Stroke(width = 1.4f),
            )
        }
    }
}

@Composable
private fun StatusPill(
    fillResult: ConduitFillResult,
    statusColor: Color,
) {
    val label = when {
        fillResult.totalConductors == 0 -> "ADD WIRES"
        fillResult.isOverfilled -> "OVERFILLED"
        else -> "NEC COMPLIANT"
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(statusColor.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = if (fillResult.isOverfilled) Icons.Default.Warning else Icons.Default.CheckCircle,
            contentDescription = label,
            tint = statusColor,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = statusColor,
        )
    }
}

@Composable
private fun JamHazardBanner(jamRatio: Double) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("banner_jam_hazard"),
    ) {
        Text(
            text = String.format(
                Locale.US,
                "JAM HAZARD: D/d = %.2f (2.80–3.20 band). 3 equal wires may wedge in bends.",
                jamRatio,
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

@Composable
private fun MetricChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
