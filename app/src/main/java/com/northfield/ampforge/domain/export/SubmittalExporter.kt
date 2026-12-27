package com.northfield.ampforge.domain.export

import com.northfield.ampforge.domain.model.ConductorBundleItem
import com.northfield.ampforge.domain.model.ConduitFillResult
import com.northfield.ampforge.domain.model.CustomWirePreset
import com.northfield.ampforge.domain.model.SavedConduitJob
import com.northfield.ampforge.domain.model.SavedFeederRun
import com.northfield.ampforge.domain.model.VoltageDropResult
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

@Serializable
data class AmpForgeBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val conduitJobs: List<SavedConduitJob> = emptyList(),
    val feederRuns: List<SavedFeederRun> = emptyList(),
    val customPresets: List<CustomWirePreset> = emptyList(),
)

/**
 * Pure-Kotlin supply-house take-off, CSV export (with OWASP formula injection protection),
 * and bounded JSON backup codec.
 */
object SubmittalExporter {

    const val MAX_IMPORT_BYTES = 1_048_576
    const val MAX_COLLECTION_ITEMS = 200
    const val MAX_BUNDLE_ITEMS = 50

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    /**
     * Neutralizes Excel/Google Sheets CSV formula injection (=, +, -, @, \t, \r)
     * and applies RFC 4180 quoting safely.
     */
    fun sanitizeCsvCell(raw: String): String {
        val trimmedLeading = raw.trimStart(' ')
        val isDangerous = trimmedLeading.startsWith("=") ||
            trimmedLeading.startsWith("+") ||
            trimmedLeading.startsWith("-") ||
            trimmedLeading.startsWith("@") ||
            raw.startsWith("\t") ||
            raw.startsWith("\r")
        val neutralized = if (isDangerous) "'$raw" else raw
        val escaped = neutralized.replace("\"", "\"\"")
        val needsQuotes = neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.contains('\n') ||
            neutralized.contains('\r')
        return if (needsQuotes) "\"$escaped\"" else escaped
    }

    fun buildSupplyHouseTakeoffText(
        jobName: String,
        bundle: List<ConductorBundleItem>,
        fillResult: ConduitFillResult,
        voltageDropResult: VoltageDropResult?,
    ): String = buildString {
        appendLine("AMPFORGE MATERIAL TAKE-OFF")
        appendLine("Job: $jobName")
        appendLine(
            "Raceway: ${fillResult.tradeSize.label} ${fillResult.racewayType.shortName} " +
                "(${String.format(Locale.US, "%.1f", fillResult.fillPercentage)}% Fill / " +
                "${String.format(Locale.US, "%.0f", fillResult.allowableFillPercentage)}% Max)",
        )
        appendLine("Status: ${if (fillResult.isOverfilled) "OVERFILLED - UPSIZE" else "NEC COMPLIANT"}")
        if (fillResult.isJamRatioHazard && fillResult.jamRatio != null) {
            appendLine(
                "Jam Warning: D/d=${String.format(Locale.US, "%.2f", fillResult.jamRatio)} (2.8-3.2 hazard band)",
            )
        }
        appendLine("--- Conductors ---")
        bundle.filter { it.count > 0 }.forEach { item ->
            val label = item.customLabel ?: "${item.gauge.label} ${item.insulation.shortName} ${item.material.symbol}"
            appendLine("• ${item.count}x $label")
        }
        appendLine("Derating: ${fillResult.deratingResult.necNote}")
        if (voltageDropResult != null) {
            val inp = voltageDropResult.input
            appendLine("--- Feeder Voltage Drop ---")
            appendLine(
                "${inp.phaseSystem.label} ${inp.systemVoltage.toInt()}V | " +
                    "${inp.loadAmps.toInt()}A @ ${inp.lengthFeet.toInt()}ft | " +
                    "${inp.gauge.label} ${inp.material.symbol}",
            )
            appendLine(
                "Drop: ${String.format(Locale.US, "%.2f", voltageDropResult.voltageDropVolts)}V " +
                    "(${String.format(Locale.US, "%.2f", voltageDropResult.voltageDropPercent)}%)",
            )
        }
    }

    fun buildCsvExport(
        jobName: String,
        bundle: List<ConductorBundleItem>,
        fillResult: ConduitFillResult,
        voltageDropResult: VoltageDropResult?,
    ): String = buildString {
        appendLine("Section,Item,Gauge,Insulation,Material,Count,MetricLabel,MetricValue,Compliance")
        bundle.filter { it.count > 0 }.forEach { item ->
            appendLine(
                listOf(
                    "Conductor",
                    jobName,
                    item.gauge.label,
                    item.insulation.shortName,
                    item.material.symbol,
                    item.count.toString(),
                    "Raceway",
                    "${fillResult.tradeSize.label} ${fillResult.racewayType.shortName}",
                    if (fillResult.isOverfilled) "OVERFILLED" else "COMPLIANT",
                ).joinToString(",") { sanitizeCsvCell(it) },
            )
        }
        appendLine(
            listOf(
                "Summary",
                jobName,
                "-",
                "-",
                "-",
                fillResult.totalConductors.toString(),
                "ConduitFillPct",
                String.format(Locale.US, "%.2f%%", fillResult.fillPercentage),
                if (fillResult.isOverfilled) "FAIL" else "PASS",
            ).joinToString(",") { sanitizeCsvCell(it) },
        )
        if (voltageDropResult != null) {
            val inp = voltageDropResult.input
            appendLine(
                listOf(
                    "VoltageDrop",
                    jobName,
                    inp.gauge.label,
                    "-",
                    inp.material.symbol,
                    inp.parallelSets.toString(),
                    "VoltageDropPct",
                    String.format(Locale.US, "%.2f%%", voltageDropResult.voltageDropPercent),
                    if (voltageDropResult.meetsBranchLimit) "BRANCH_3PCT_PASS" else "EXCEEDS_3PCT",
                ).joinToString(",") { sanitizeCsvCell(it) },
            )
        }
    }

    fun encodeBackup(payload: AmpForgeBackupPayload): String = json.encodeToString(payload)

    fun decodeBackup(rawJson: String): Result<AmpForgeBackupPayload> = runCatching {
        require(rawJson.encodeToByteArray().size <= MAX_IMPORT_BYTES) {
            "Backup exceeds 1 MB maximum import size."
        }
        val parsed = json.decodeFromString<AmpForgeBackupPayload>(rawJson)
        require(parsed.conduitJobs.size <= MAX_COLLECTION_ITEMS) {
            "Backup contains too many conduit jobs (max $MAX_COLLECTION_ITEMS)."
        }
        require(parsed.feederRuns.size <= MAX_COLLECTION_ITEMS) {
            "Backup contains too many feeder runs (max $MAX_COLLECTION_ITEMS)."
        }
        require(parsed.customPresets.size <= MAX_COLLECTION_ITEMS) {
            "Backup contains too many presets (max $MAX_COLLECTION_ITEMS)."
        }
        require(parsed.conduitJobs.all { it.bundle.size <= MAX_BUNDLE_ITEMS }) {
            "A conduit job exceeds $MAX_BUNDLE_ITEMS conductor groups."
        }
        parsed
    }
}
