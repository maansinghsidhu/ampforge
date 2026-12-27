package com.northfield.ampforge.domain.engine

import com.northfield.ampforge.domain.model.ConductorBundleItem
import com.northfield.ampforge.domain.model.ConductorMaterial
import com.northfield.ampforge.domain.model.ConduitFillResult
import com.northfield.ampforge.domain.model.DeratingResult
import com.northfield.ampforge.domain.model.InsulationType
import com.northfield.ampforge.domain.model.MaterialComparisonRow
import com.northfield.ampforge.domain.model.NecEdition
import com.northfield.ampforge.domain.model.PhaseSystem
import com.northfield.ampforge.domain.model.RacewayType
import com.northfield.ampforge.domain.model.TradeSize
import com.northfield.ampforge.domain.model.VoltageDropInput
import com.northfield.ampforge.domain.model.VoltageDropResult
import com.northfield.ampforge.domain.model.WireGauge
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Pure-Kotlin NEC 2023 / 2026 Chapter 9 & Article 310 calculation engine.
 */
object NecCalculator {

    private const val ONE_WIRE_FILL_PCT = 53.0
    private const val TWO_WIRE_FILL_PCT = 31.0
    private const val MULTI_WIRE_FILL_PCT = 40.0
    private const val NIPPLE_FILL_PCT = 60.0
    private const val JAM_RATIO_MIN = 2.8
    private const val JAM_RATIO_MAX = 3.2
    private const val BRANCH_VD_LIMIT_PCT = 3.0
    private const val FEEDER_VD_LIMIT_PCT = 5.0

    fun allowableFillPercent(totalConductors: Int, isNipple: Boolean): Double {
        if (isNipple) return NIPPLE_FILL_PCT
        return when {
            totalConductors <= 0 -> MULTI_WIRE_FILL_PCT
            totalConductors == 1 -> ONE_WIRE_FILL_PCT
            totalConductors == 2 -> TWO_WIRE_FILL_PCT
            else -> MULTI_WIRE_FILL_PCT
        }
    }

    fun calculateConduitFill(
        racewayType: RacewayType,
        tradeSize: TradeSize,
        bundle: List<ConductorBundleItem>,
        ambientTempC: Int = 30,
        isNipple: Boolean = false,
        necEdition: NecEdition = NecEdition.NEC_2026,
    ): ConduitFillResult {
        val activeItems = bundle.filter { it.count > 0 }
        val totalConductors = activeItems.sumOf { it.count }
        val racewayDim = NecTables.racewayDimension(racewayType, tradeSize)

        var occupiedArea = 0.0
        val rawCircles = ArrayList<RawWireCircle>()
        val expandedDiameters = ArrayList<Double>()

        for (item in activeItems) {
            val dim = NecTables.conductorDimension(
                gauge = item.gauge,
                insulation = item.insulation,
                customDiameterIn = item.customDiameterIn,
            )
            occupiedArea += dim.areaSqIn * item.count
            repeat(item.count) {
                expandedDiameters.add(dim.diameterIn)
                rawCircles.add(
                    RawWireCircle(
                        radiusIn = dim.diameterIn / 2.0,
                        colorHex = item.insulation.jacketColorHex,
                        gaugeLabel = item.gauge.label,
                    ),
                )
            }
        }

        val fillPct = if (racewayDim.totalAreaSqIn > 0.0) {
            (occupiedArea / racewayDim.totalAreaSqIn) * 100.0
        } else {
            0.0
        }
        val allowablePct = allowableFillPercent(totalConductors, isNipple)
        val isOverfilled = totalConductors > 0 && fillPct > allowablePct

        val jamRatio = computeJamRatio(racewayDim.innerDiameterIn, expandedDiameters)
        val isJamHazard = jamRatio != null && jamRatio in JAM_RATIO_MIN..JAM_RATIO_MAX

        val recommendedSize = findRecommendedTradeSize(
            racewayType = racewayType,
            occupiedArea = occupiedArea,
            allowablePct = allowablePct,
            totalConductors = totalConductors,
        )

        val derating = computeDerating(
            activeItems = activeItems,
            ambientTempC = ambientTempC,
            isNipple = isNipple,
            necEdition = necEdition,
        )

        val packed = CirclePacker.pack(
            conduitInnerRadiusIn = racewayDim.innerDiameterIn / 2.0,
            wires = rawCircles,
        )

        return ConduitFillResult(
            racewayType = racewayType,
            tradeSize = tradeSize,
            innerDiameterIn = racewayDim.innerDiameterIn,
            totalAreaSqIn = racewayDim.totalAreaSqIn,
            occupiedAreaSqIn = occupiedArea,
            fillPercentage = fillPct,
            allowableFillPercentage = allowablePct,
            totalConductors = totalConductors,
            isOverfilled = isOverfilled,
            jamRatio = jamRatio,
            isJamRatioHazard = isJamHazard,
            recommendedTradeSize = recommendedSize,
            packedCircles = packed,
            deratingResult = derating,
        )
    }

    private fun computeJamRatio(innerDiameterIn: Double, diameters: List<Double>): Double? {
        if (diameters.size != 3) return null
        val d0 = diameters[0]
        if (d0 <= 0.0) return null
        val uniform = diameters.all { kotlin.math.abs(it - d0) < 0.005 }
        return if (uniform) innerDiameterIn / d0 else null
    }

    private fun findRecommendedTradeSize(
        racewayType: RacewayType,
        occupiedArea: Double,
        allowablePct: Double,
        totalConductors: Int,
    ): TradeSize? {
        if (totalConductors <= 0) return TradeSize.SIZE_1_2
        return TradeSize.entries.firstOrNull { size ->
            val dim = NecTables.racewayDimension(racewayType, size)
            val pct = (occupiedArea / dim.totalAreaSqIn) * 100.0
            pct <= allowablePct
        }
    }

    fun computeDerating(
        activeItems: List<ConductorBundleItem>,
        ambientTempC: Int,
        isNipple: Boolean,
        necEdition: NecEdition,
    ): DeratingResult {
        val currentCarrying = activeItems
            .filter { it.insulation != InsulationType.BARE_CU }
            .sumOf { it.count }
        val primary = activeItems.firstOrNull { it.insulation != InsulationType.BARE_CU }
            ?: activeItems.firstOrNull()
        val gauge = primary?.gauge ?: WireGauge.AWG_12
        val material = primary?.material ?: ConductorMaterial.COPPER

        val ampRow = NecTables.ampacityRow(gauge, material)
        val ambient90 = NecTables.ambientCorrectionFactor(ambientTempC, 90)
        val ambient75 = NecTables.ambientCorrectionFactor(ambientTempC, 75)
        val bundling = if (isNipple) 1.0 else NecTables.bundlingFactor(currentCarrying.coerceAtLeast(1))
        val combined = ambient90 * bundling

        val derated90 = (ampRow.amp90C * combined).roundToInt()
        val terminal75 = ampRow.amp75C
        val finalAmp = minOf(derated90, terminal75)

        val note = buildString {
            append("${necEdition.label} T310.15: ")
            if (isNipple) {
                append("Nipple <=24 in. (100% bundling). ")
            } else {
                append("$currentCarrying CCC -> ${(bundling * 100).roundToInt()}% bundle")
                append(" x ${(ambient90 * 100).roundToInt()}% ambient (${ambientTempC}°C). ")
            }
            append("NEC 110.14(C) capped at 75°C terminal (${terminal75}A).")
        }

        return DeratingResult(
            ambientTempC = ambientTempC,
            currentCarryingCount = currentCarrying,
            ambientFactor90C = ambient90,
            ambientFactor75C = ambient75,
            bundlingFactor = bundling,
            combinedFactor = combined,
            base90CAmpacity = ampRow.amp90C,
            base75CTerminalAmpacity = terminal75,
            finalAllowableAmpacity = finalAmp,
            necNote = note,
        )
    }

    fun calculateVoltageDrop(input: VoltageDropInput): VoltageDropResult {
        val safeVoltage = input.systemVoltage.coerceAtLeast(1.0)
        val safeAmps = input.loadAmps.coerceAtLeast(0.0)
        val safeLength = input.lengthFeet.coerceAtLeast(0.0)
        val safeSets = input.parallelSets.coerceAtLeast(1)
        val pf = input.powerFactor.coerceIn(0.1, 1.0)
        val sinTheta = sqrt((1.0 - pf * pf).coerceAtLeast(0.0))

        val (rAc, xAc) = NecTables.acImpedance(
            gauge = input.gauge,
            material = input.material,
            racewayMaterial = input.racewayType.impedanceMaterial,
        )
        val rDc = NecTables.dcResistancePerKft(input.gauge, input.material)

        val effectiveZ = if (input.phaseSystem == PhaseSystem.DC) {
            rDc
        } else {
            (rAc * pf) + (xAc * sinTheta)
        }

        val currentPerSet = safeAmps / safeSets.toDouble()
        val vdVolts = (input.phaseSystem.multiplier * effectiveZ * currentPerSet * safeLength) / 1000.0
        val vdPercent = (vdVolts / safeVoltage) * 100.0
        val loadVoltage = (safeVoltage - vdVolts).coerceAtLeast(0.0)
        val amp75 = NecTables.ampacityRow(input.gauge, input.material).amp75C

        val recommendedGauge = WireGauge.entries.firstOrNull { candidate ->
            val candidateVd = singleCalcVdPercent(input.copy(gauge = candidate))
            val candidateAmp = NecTables.ampacityRow(candidate, input.material).amp75C * safeSets
            candidateVd <= BRANCH_VD_LIMIT_PCT && candidateAmp >= safeAmps
        }

        val comparison = listOf(ConductorMaterial.COPPER, ConductorMaterial.ALUMINUM).map { mat ->
            val rowInput = input.copy(material = mat)
            val rowVdPct = singleCalcVdPercent(rowInput)
            val rowVdVolts = (rowVdPct / 100.0) * safeVoltage
            val rowAmp = NecTables.ampacityRow(input.gauge, mat).amp75C * safeSets
            val costIndex = if (mat == ConductorMaterial.COPPER) 100 else 42
            MaterialComparisonRow(
                material = mat,
                gauge = input.gauge,
                ampacity75C = rowAmp,
                voltageDropPercent = rowVdPct,
                voltageDropVolts = rowVdVolts,
                meetsBranch3Pct = rowVdPct <= BRANCH_VD_LIMIT_PCT,
                relativeCostIndex = costIndex,
            )
        }

        return VoltageDropResult(
            input = input,
            resistanceOhmPerKft = if (input.phaseSystem == PhaseSystem.DC) rDc else rAc,
            reactanceOhmPerKft = if (input.phaseSystem == PhaseSystem.DC) 0.0 else xAc,
            effectiveImpedanceOhmPerKft = effectiveZ,
            voltageDropVolts = vdVolts,
            voltageDropPercent = vdPercent,
            loadVoltage = loadVoltage,
            meetsBranchLimit = vdPercent <= BRANCH_VD_LIMIT_PCT,
            meetsFeederLimit = vdPercent <= FEEDER_VD_LIMIT_PCT,
            ampacity75C = amp75 * safeSets,
            recommendedGaugeFor3Pct = recommendedGauge,
            cuVsAlComparison = comparison,
        )
    }

    private fun singleCalcVdPercent(input: VoltageDropInput): Double {
        val safeVoltage = input.systemVoltage.coerceAtLeast(1.0)
        val safeSets = input.parallelSets.coerceAtLeast(1)
        val pf = input.powerFactor.coerceIn(0.1, 1.0)
        val sinTheta = sqrt((1.0 - pf * pf).coerceAtLeast(0.0))
        val (rAc, xAc) = NecTables.acImpedance(
            gauge = input.gauge,
            material = input.material,
            racewayMaterial = input.racewayType.impedanceMaterial,
        )
        val effectiveZ = if (input.phaseSystem == PhaseSystem.DC) {
            NecTables.dcResistancePerKft(input.gauge, input.material)
        } else {
            (rAc * pf) + (xAc * sinTheta)
        }
        val vdVolts = (
            input.phaseSystem.multiplier *
                effectiveZ *
                (input.loadAmps / safeSets) *
                input.lengthFeet
            ) / 1000.0
        return (vdVolts / safeVoltage) * 100.0
    }
}
