package com.northfield.ampforge.domain

import com.northfield.ampforge.domain.engine.NecCalculator
import com.northfield.ampforge.domain.export.AmpForgeBackupPayload
import com.northfield.ampforge.domain.export.SubmittalExporter
import com.northfield.ampforge.domain.model.ConductorBundleItem
import com.northfield.ampforge.domain.model.ConductorMaterial
import com.northfield.ampforge.domain.model.InsulationType
import com.northfield.ampforge.domain.model.RacewayType
import com.northfield.ampforge.domain.model.SavedConduitJob
import com.northfield.ampforge.domain.model.TradeSize
import com.northfield.ampforge.domain.model.VoltageDropInput
import com.northfield.ampforge.domain.model.WireGauge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubmittalExporterTest {

    @Test
    fun csvCellSanitizationNeutralizesFormulaPrefixes() {
        assertEquals("'=CMD|'/C calc'!A0", SubmittalExporter.sanitizeCsvCell("=CMD|'/C calc'!A0"))
        assertEquals("'+SUM(A1:A2)", SubmittalExporter.sanitizeCsvCell("+SUM(A1:A2)"))
        assertEquals("'-1+1", SubmittalExporter.sanitizeCsvCell("-1+1"))
        assertEquals("\"'@HYPERLINK(\"\"evil\"\")\"", SubmittalExporter.sanitizeCsvCell("@HYPERLINK(\"evil\")"))
        assertEquals("\"'\t2+2\"", SubmittalExporter.sanitizeCsvCell("\t2+2"))
        assertEquals("\"Panel A, Main\"", SubmittalExporter.sanitizeCsvCell("Panel A, Main"))
    }

    @Test
    fun csvExportAppliesFormulaSanitizationToJobNames() {
        val bundle = listOf(
            ConductorBundleItem("1", WireGauge.AWG_12, InsulationType.THHN, ConductorMaterial.COPPER, 4),
        )
        val fill = NecCalculator.calculateConduitFill(RacewayType.EMT, TradeSize.SIZE_3_4, bundle)
        val vd = NecCalculator.calculateVoltageDrop(VoltageDropInput())
        val csv = SubmittalExporter.buildCsvExport("=IMPORTXML()", bundle, fill, vd)

        assertTrue(csv.contains("'=IMPORTXML()"))
        assertFalse(csv.contains(",=IMPORTXML()"))
    }

    @Test
    fun backupCodecRejectsOversizedPayloadsAndTooManyItems() {
        val oversized = "x".repeat(SubmittalExporter.MAX_IMPORT_BYTES + 16)
        assertTrue(SubmittalExporter.decodeBackup(oversized).isFailure)

        val tooManyJobs = (1..(SubmittalExporter.MAX_COLLECTION_ITEMS + 5)).map { idx ->
            SavedConduitJob(
                id = "job-$idx",
                name = "Job $idx",
                locationTag = "Loc",
                racewayType = RacewayType.EMT,
                tradeSize = TradeSize.SIZE_1,
                ambientTempC = 30,
                isNipple = false,
                bundle = emptyList(),
                fillPercent = 10.0,
                totalConductors = 0,
                isOverfilled = false,
                jamRatio = null,
                updatedAtEpochMs = 1L,
            )
        }
        val encoded = SubmittalExporter.encodeBackup(
            AmpForgeBackupPayload(exportedAtEpochMs = 1L, conduitJobs = tooManyJobs),
        )
        assertTrue(SubmittalExporter.decodeBackup(encoded).isFailure)
    }

    @Test
    fun backupCodecRoundTripsValidPayload() {
        val payload = AmpForgeBackupPayload(
            exportedAtEpochMs = 123456L,
            conduitJobs = listOf(
                SavedConduitJob(
                    id = "j1",
                    name = "Panel C Feeder",
                    locationTag = "Floor 2",
                    racewayType = RacewayType.PVC_40,
                    tradeSize = TradeSize.SIZE_1_1_4,
                    ambientTempC = 35,
                    isNipple = false,
                    bundle = listOf(
                        ConductorBundleItem("c1", WireGauge.AWG_4, InsulationType.XHHW_2, ConductorMaterial.COPPER, 3),
                    ),
                    fillPercent = 18.2,
                    totalConductors = 3,
                    isOverfilled = false,
                    jamRatio = null,
                    updatedAtEpochMs = 123456L,
                ),
            ),
        )
        val raw = SubmittalExporter.encodeBackup(payload)
        val decoded = SubmittalExporter.decodeBackup(raw).getOrThrow()
        assertEquals(1, decoded.conduitJobs.size)
        assertEquals("Panel C Feeder", decoded.conduitJobs.first().name)
    }
}
