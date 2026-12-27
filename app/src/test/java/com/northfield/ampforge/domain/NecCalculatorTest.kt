package com.northfield.ampforge.domain

import com.northfield.ampforge.domain.engine.NecCalculator
import com.northfield.ampforge.domain.model.ConductorBundleItem
import com.northfield.ampforge.domain.model.ConductorMaterial
import com.northfield.ampforge.domain.model.InsulationType
import com.northfield.ampforge.domain.model.NecEdition
import com.northfield.ampforge.domain.model.PhaseSystem
import com.northfield.ampforge.domain.model.RacewayType
import com.northfield.ampforge.domain.model.TradeSize
import com.northfield.ampforge.domain.model.VoltageDropInput
import com.northfield.ampforge.domain.model.WireGauge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NecCalculatorTest {

    @Test
    fun singleTwoThreeWireAndNippleAllowablePercentagesMatchNecTable1() {
        assertEquals(53.0, NecCalculator.allowableFillPercent(1, isNipple = false), 0.01)
        assertEquals(31.0, NecCalculator.allowableFillPercent(2, isNipple = false), 0.01)
        assertEquals(40.0, NecCalculator.allowableFillPercent(3, isNipple = false), 0.01)
        assertEquals(40.0, NecCalculator.allowableFillPercent(9, isNipple = false), 0.01)
        assertEquals(60.0, NecCalculator.allowableFillPercent(4, isNipple = true), 0.01)
    }

    @Test
    fun mixedConductorFillFlagsOverfillAndRecommendsUpsize() {
        val bundle = listOf(
            ConductorBundleItem("a", WireGauge.AWG_4, InsulationType.THHN, ConductorMaterial.COPPER, 4),
            ConductorBundleItem("b", WireGauge.AWG_8, InsulationType.THHN, ConductorMaterial.COPPER, 2),
        )
        val result = NecCalculator.calculateConduitFill(
            racewayType = RacewayType.EMT,
            tradeSize = TradeSize.SIZE_1,
            bundle = bundle,
            ambientTempC = 30,
            isNipple = false,
            necEdition = NecEdition.NEC_2026,
        )

        assertTrue(result.fillPercentage > 40.0)
        assertTrue(result.isOverfilled)
        assertNotNull(result.recommendedTradeSize)
        assertTrue(result.recommendedTradeSize!!.inchesNominal > TradeSize.SIZE_1.inchesNominal)
        assertEquals(6, result.packedCircles.size)
    }

    @Test
    fun jamRatioHazardDetectedForThreeEqualConductorsInHazardBand() {
        // 1" EMT ID = 1.049 in. 3x #3 THHN diameter = 0.352 in -> 1.049 / 0.352 = 2.98 (inside 2.8..3.2!)
        val bundle = listOf(
            ConductorBundleItem("j1", WireGauge.AWG_3, InsulationType.THHN, ConductorMaterial.COPPER, 3),
        )
        val result = NecCalculator.calculateConduitFill(
            racewayType = RacewayType.EMT,
            tradeSize = TradeSize.SIZE_1,
            bundle = bundle,
        )

        assertNotNull(result.jamRatio)
        assertTrue(result.jamRatio!! in 2.8..3.2)
        assertTrue(result.isJamRatioHazard)
    }

    @Test
    fun ambientAndBundlingDeratingFollowsTable31015() {
        val bundle = listOf(
            ConductorBundleItem("d1", WireGauge.AWG_10, InsulationType.THHN, ConductorMaterial.COPPER, 6),
        )
        val result = NecCalculator.calculateConduitFill(
            racewayType = RacewayType.EMT,
            tradeSize = TradeSize.SIZE_3_4,
            bundle = bundle,
            ambientTempC = 40,
            isNipple = false,
        )
        // 10 AWG Cu 90C = 40A * 0.91 (40C) * 0.80 (4-6 CCC) = 29A -> < 35A terminal cap
        assertEquals(0.91, result.deratingResult.ambientFactor90C, 0.001)
        assertEquals(0.80, result.deratingResult.bundlingFactor, 0.001)
        assertEquals(29, result.deratingResult.finalAllowableAmpacity)
    }

    @Test
    fun threePhaseAcVoltageDropUsesChapter9Table9ImpedanceAndComparesCuVsAl() {
        val input = VoltageDropInput(
            phaseSystem = PhaseSystem.THREE_PHASE,
            systemVoltage = 208.0,
            loadAmps = 100.0,
            lengthFeet = 200.0,
            powerFactor = 0.85,
            material = ConductorMaterial.COPPER,
            gauge = WireGauge.AWG_2,
            racewayType = RacewayType.EMT,
            parallelSets = 1,
        )
        val vd = NecCalculator.calculateVoltageDrop(input)

        assertTrue(vd.voltageDropVolts > 5.0 && vd.voltageDropVolts < 8.0)
        assertTrue(vd.voltageDropPercent > 2.5 && vd.voltageDropPercent < 4.0)
        assertFalse(vd.meetsBranchLimit)
        assertTrue(vd.meetsFeederLimit)
        assertEquals(2, vd.cuVsAlComparison.size)
        val cuRow = vd.cuVsAlComparison[0]
        val alRow = vd.cuVsAlComparison[1]
        assertTrue(alRow.voltageDropPercent > cuRow.voltageDropPercent)
    }
}
