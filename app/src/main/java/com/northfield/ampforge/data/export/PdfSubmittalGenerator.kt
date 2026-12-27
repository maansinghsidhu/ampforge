package com.northfield.ampforge.data.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.ampforge.domain.model.ConductorBundleItem
import com.northfield.ampforge.domain.model.ConduitFillResult
import com.northfield.ampforge.domain.model.VoltageDropResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates an inspector-ready 1-page PDF submittal with a vector conduit cross-section
 * diagram, conductor schedule, NEC derating audit, and voltage-drop Cu vs. Al matrix.
 */
object PdfSubmittalGenerator {

    private const val PAGE_WIDTH = 612
    private const val PAGE_HEIGHT = 792
    private const val MARGIN = 40f

    suspend fun generateSubmittalPdf(
        context: Context,
        jobName: String,
        locationTag: String,
        bundle: List<ConductorBundleItem>,
        fillResult: ConduitFillResult,
        voltageDropResult: VoltageDropResult?,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "submittals").apply { mkdirs() }
            val safeName = jobName.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32).ifBlank { "job" }
            val outFile = File(exportDir, "AmpForge_${safeName}_Submittal.pdf")

            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            drawSubmittalPage(page.canvas, jobName, locationTag, bundle, fillResult, voltageDropResult)
            document.finishPage(page)

            FileOutputStream(outFile).use { stream ->
                document.writeTo(stream)
            }
            document.close()
            outFile
        }.onFailure { if (it is CancellationException) throw it }
    }

    private fun drawSubmittalPage(
        canvas: Canvas,
        jobName: String,
        locationTag: String,
        bundle: List<ConductorBundleItem>,
        fillResult: ConduitFillResult,
        voltageDropResult: VoltageDropResult?,
    ) {
        val bgPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

        val headerPaint = Paint().apply { color = Color.rgb(15, 20, 25) }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 76f, headerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 138, 61)
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        canvas.drawText("AMPFORGE — NEC SUBMITTAL REPORT", MARGIN, 34f, titlePaint)
        canvas.drawText("JOB: $jobName | $locationTag | $dateStr", MARGIN, 56f, subtitlePaint)

        drawCrossSectionDiagram(canvas, fillResult, cx = 130f, cy = 190f, outerRadius = 72f)
        drawConduitMetricsColumn(canvas, fillResult, startX = 235f, startY = 126f)
        val tableY = drawConductorSchedule(canvas, bundle, startY = 296f)
        drawVoltageDropSection(canvas, voltageDropResult, startY = tableY + 26f)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(90, 102, 118)
            textSize = 9f
        }
        canvas.drawText(
            "Prepared by AmpForge (Northfield Software LTD) — NEC 2023/2026 Ch. 9 & Art. 310.15/310.16",
            MARGIN,
            PAGE_HEIGHT - 24f,
            footerPaint,
        )
    }

    private fun drawCrossSectionDiagram(
        canvas: Canvas,
        fillResult: ConduitFillResult,
        cx: Float,
        cy: Float,
        outerRadius: Float,
    ) {
        val innerRadius = outerRadius * (1f - fillResult.racewayType.wallThicknessRatio)
        val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(69, 80, 94)
            style = Paint.Style.FILL
        }
        val borePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(246, 247, 249)
            style = Paint.Style.FILL
        }
        val ringStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(17, 22, 28)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }

        canvas.drawCircle(cx, cy, outerRadius, wallPaint)
        canvas.drawCircle(cx, cy, innerRadius, borePaint)
        canvas.drawCircle(cx, cy, outerRadius, ringStroke)
        canvas.drawCircle(cx, cy, innerRadius, ringStroke)

        fillResult.packedCircles.forEach { circle ->
            val wirePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = circle.colorHex.toInt()
                style = Paint.Style.FILL
            }
            val wireStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(17, 22, 28)
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            val px = cx + circle.nx * innerRadius
            val py = cy + circle.ny * innerRadius
            val pr = (circle.nRadius * innerRadius).coerceAtLeast(3f)
            canvas.drawCircle(px, py, pr, wirePaint)
            canvas.drawCircle(px, py, pr, wireStroke)
        }
    }

    private fun drawConduitMetricsColumn(
        canvas: Canvas,
        fillResult: ConduitFillResult,
        startX: Float,
        startY: Float,
    ) {
        val heading = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(17, 22, 28)
            textSize = 14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(45, 55, 68)
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val statusColor = if (fillResult.isOverfilled) Color.rgb(183, 28, 28) else Color.rgb(20, 108, 59)
        val badge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = statusColor
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        canvas.drawText(
            "RACEWAY: ${fillResult.tradeSize.label} ${fillResult.racewayType.fullName}",
            startX,
            startY,
            heading,
        )
        canvas.drawText(
            String.format(
                Locale.US,
                "Fill: %.1f%% (Max %.0f%%) | Conductors: %d",
                fillResult.fillPercentage,
                fillResult.allowableFillPercentage,
                fillResult.totalConductors,
            ),
            startX,
            startY + 22f,
            body,
        )
        canvas.drawText(
            String.format(
                Locale.US,
                "Area: %.3f in² / %.3f in² | ID: %.3f in",
                fillResult.occupiedAreaSqIn,
                fillResult.totalAreaSqIn,
                fillResult.innerDiameterIn,
            ),
            startX,
            startY + 40f,
            body,
        )
        val jamText = fillResult.jamRatio?.let {
            String.format(
                Locale.US,
                "Jam Ratio (D/d): %.2f %s",
                it,
                if (fillResult.isJamRatioHazard) "[HAZARD 2.8-3.2]" else "[OK]",
            )
        } ?: "Jam Ratio: N/A (mixed or != 3 equal wires)"
        canvas.drawText(jamText, startX, startY + 58f, body)
        canvas.drawText(
            if (fillResult.isOverfilled) "STATUS: OVERFILLED — UPSIZE RECOMMENDED" else "STATUS: NEC COMPLIANT",
            startX,
            startY + 80f,
            badge,
        )
        canvas.drawText(
            fillResult.deratingResult.necNote,
            startX,
            startY + 100f,
            body.apply { textSize = 9.5f },
        )
    }

    private fun drawConductorSchedule(
        canvas: Canvas,
        bundle: List<ConductorBundleItem>,
        startY: Float,
    ): Float {
        val header = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(184, 59, 0)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(17, 22, 28)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        canvas.drawText("CONDUCTOR BUNDLE SCHEDULE", MARGIN, startY, header)
        var y = startY + 20f
        bundle.filter { it.count > 0 }.take(12).forEach { item ->
            val desc = item.customLabel
                ?: "${item.gauge.label} | ${item.insulation.shortName} | ${item.material.fullName}"
            canvas.drawText("${item.count}x   $desc", MARGIN + 8f, y, rowPaint)
            y += 16f
        }
        return y
    }

    private fun drawVoltageDropSection(
        canvas: Canvas,
        vd: VoltageDropResult?,
        startY: Float,
    ) {
        if (vd == null) return
        val header = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(18, 97, 176)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(17, 22, 28)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val inp = vd.input
        canvas.drawText("FEEDER VOLTAGE DROP & CU vs. AL MATRIX (CH. 9 TABLE 9)", MARGIN, startY, header)
        canvas.drawText(
            String.format(
                Locale.US,
                "Circuit: %s %.0fV | %.0fA @ %.0fft (PF %.2f) | %dx %s %s",
                inp.phaseSystem.label,
                inp.systemVoltage,
                inp.loadAmps,
                inp.lengthFeet,
                inp.powerFactor,
                inp.parallelSets,
                inp.gauge.label,
                inp.material.symbol,
            ),
            MARGIN + 8f,
            startY + 20f,
            rowPaint,
        )
        canvas.drawText(
            String.format(
                Locale.US,
                "Result: %.2fV drop (%.2f%%) -> Load %.1fV | Z_eff=%.4f ohm/kft",
                vd.voltageDropVolts,
                vd.voltageDropPercent,
                vd.loadVoltage,
                vd.effectiveImpedanceOhmPerKft,
            ),
            MARGIN + 8f,
            startY + 38f,
            rowPaint,
        )
        var y = startY + 60f
        vd.cuVsAlComparison.forEach { row ->
            canvas.drawText(
                String.format(
                    Locale.US,
                    "%-8s %-9s  75C=%3dA  VD=%.2f%% (%.2fV)  CostIdx=%d  %s",
                    row.material.fullName.take(8),
                    row.gauge.label,
                    row.ampacity75C,
                    row.voltageDropPercent,
                    row.voltageDropVolts,
                    row.relativeCostIndex,
                    if (row.meetsBranch3Pct) "[<=3% OK]" else "[>3%]",
                ),
                MARGIN + 8f,
                y,
                rowPaint,
            )
            y += 16f
        }
    }
}
