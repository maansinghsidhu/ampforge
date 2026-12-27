package com.northfield.ampforge.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class NecEdition(val label: String) {
    NEC_2023("NEC 2023"),
    NEC_2026("NEC 2026"),
}

enum class RacewayMaterial(val label: String) {
    STEEL("Steel"),
    PVC("PVC"),
    ALUMINUM("Aluminum"),
}

@Serializable
enum class RacewayType(
    val shortName: String,
    val fullName: String,
    val impedanceMaterial: RacewayMaterial,
    val wallThicknessRatio: Float,
) {
    EMT("EMT", "Electrical Metallic Tubing", RacewayMaterial.STEEL, 0.08f),
    PVC_40("PVC 40", "Rigid PVC Schedule 40", RacewayMaterial.PVC, 0.14f),
    PVC_80("PVC 80", "Rigid PVC Schedule 80", RacewayMaterial.PVC, 0.19f),
    RMC("RMC", "Rigid Metal Conduit", RacewayMaterial.STEEL, 0.13f),
    IMC("IMC", "Intermediate Metal Conduit", RacewayMaterial.STEEL, 0.10f),
    FMC("FMC", "Flexible Metal Conduit", RacewayMaterial.STEEL, 0.11f),
    LFMC("LFMC", "Liquidtight Flexible Metal", RacewayMaterial.STEEL, 0.12f),
}

@Serializable
enum class TradeSize(val label: String, val inchesNominal: Double) {
    SIZE_1_2("1/2\"", 0.5),
    SIZE_3_4("3/4\"", 0.75),
    SIZE_1("1\"", 1.0),
    SIZE_1_1_4("1-1/4\"", 1.25),
    SIZE_1_1_2("1-1/2\"", 1.5),
    SIZE_2("2\"", 2.0),
    SIZE_2_1_2("2-1/2\"", 2.5),
    SIZE_3("3\"", 3.0),
    SIZE_3_1_2("3-1/2\"", 3.5),
    SIZE_4("4\"", 4.0),
}

@Serializable
enum class InsulationType(
    val shortName: String,
    val tempRatingC: Int,
    val jacketColorHex: Long,
) {
    THHN("THHN/THWN-2", 90, 0xFF1E88E5),
    XHHW_2("XHHW-2", 90, 0xFFE65100),
    RHH_RHW_2("RHH/RHW-2", 90, 0xFF2E7D32),
    TW("TW", 60, 0xFF6A1B9A),
    BARE_CU("Bare", 75, 0xFFD87A28),
}

@Serializable
enum class ConductorMaterial(val symbol: String, val fullName: String) {
    COPPER("Cu", "Copper"),
    ALUMINUM("Al", "Aluminum (AA-8000)"),
}

@Serializable
enum class WireGauge(val label: String, val circularMils: Int, val isKcmil: Boolean = false) {
    AWG_14("14 AWG", 4110),
    AWG_12("12 AWG", 6530),
    AWG_10("10 AWG", 10380),
    AWG_8("8 AWG", 16510),
    AWG_6("6 AWG", 26240),
    AWG_4("4 AWG", 41740),
    AWG_3("3 AWG", 52620),
    AWG_2("2 AWG", 66360),
    AWG_1("1 AWG", 83690),
    AWG_1_0("1/0 AWG", 105600),
    AWG_2_0("2/0 AWG", 133100),
    AWG_3_0("3/0 AWG", 167800),
    AWG_4_0("4/0 AWG", 211600),
    KCMIL_250("250 kcmil", 250000, true),
    KCMIL_300("300 kcmil", 300000, true),
    KCMIL_350("350 kcmil", 350000, true),
    KCMIL_400("400 kcmil", 400000, true),
    KCMIL_500("500 kcmil", 500000, true),
}

@Serializable
data class ConductorBundleItem(
    val id: String,
    val gauge: WireGauge,
    val insulation: InsulationType,
    val material: ConductorMaterial = ConductorMaterial.COPPER,
    val count: Int = 1,
    val customDiameterIn: Double? = null,
    val customLabel: String? = null,
)

data class PackedCircle(
    val nx: Float,
    val ny: Float,
    val nRadius: Float,
    val colorHex: Long,
    val gaugeLabel: String,
)

data class DeratingResult(
    val ambientTempC: Int,
    val currentCarryingCount: Int,
    val ambientFactor90C: Double,
    val ambientFactor75C: Double,
    val bundlingFactor: Double,
    val combinedFactor: Double,
    val base90CAmpacity: Int,
    val base75CTerminalAmpacity: Int,
    val finalAllowableAmpacity: Int,
    val necNote: String,
)

data class ConduitFillResult(
    val racewayType: RacewayType,
    val tradeSize: TradeSize,
    val innerDiameterIn: Double,
    val totalAreaSqIn: Double,
    val occupiedAreaSqIn: Double,
    val fillPercentage: Double,
    val allowableFillPercentage: Double,
    val totalConductors: Int,
    val isOverfilled: Boolean,
    val jamRatio: Double?,
    val isJamRatioHazard: Boolean,
    val recommendedTradeSize: TradeSize?,
    val packedCircles: List<PackedCircle>,
    val deratingResult: DeratingResult,
)

@Serializable
enum class PhaseSystem(val label: String, val multiplier: Double) {
    SINGLE_PHASE("1Ø AC", 2.0),
    THREE_PHASE("3Ø AC", 1.7320508),
    DC("DC", 2.0),
}

data class VoltageDropInput(
    val phaseSystem: PhaseSystem = PhaseSystem.THREE_PHASE,
    val systemVoltage: Double = 208.0,
    val loadAmps: Double = 85.0,
    val lengthFeet: Double = 175.0,
    val powerFactor: Double = 0.90,
    val material: ConductorMaterial = ConductorMaterial.COPPER,
    val gauge: WireGauge = WireGauge.AWG_2,
    val racewayType: RacewayType = RacewayType.EMT,
    val parallelSets: Int = 1,
)

data class MaterialComparisonRow(
    val material: ConductorMaterial,
    val gauge: WireGauge,
    val ampacity75C: Int,
    val voltageDropPercent: Double,
    val voltageDropVolts: Double,
    val meetsBranch3Pct: Boolean,
    val relativeCostIndex: Int,
)

data class VoltageDropResult(
    val input: VoltageDropInput,
    val resistanceOhmPerKft: Double,
    val reactanceOhmPerKft: Double,
    val effectiveImpedanceOhmPerKft: Double,
    val voltageDropVolts: Double,
    val voltageDropPercent: Double,
    val loadVoltage: Double,
    val meetsBranchLimit: Boolean,
    val meetsFeederLimit: Boolean,
    val ampacity75C: Int,
    val recommendedGaugeFor3Pct: WireGauge?,
    val cuVsAlComparison: List<MaterialComparisonRow>,
)

@Serializable
data class CustomWirePreset(
    val id: String,
    val label: String,
    val gauge: WireGauge,
    val insulation: InsulationType,
    val material: ConductorMaterial,
    val diameterIn: Double,
    val areaSqIn: Double,
)

@Serializable
data class SavedConduitJob(
    val id: String,
    val name: String,
    val locationTag: String,
    val racewayType: RacewayType,
    val tradeSize: TradeSize,
    val ambientTempC: Int,
    val isNipple: Boolean,
    val bundle: List<ConductorBundleItem>,
    val fillPercent: Double,
    val totalConductors: Int,
    val isOverfilled: Boolean,
    val jamRatio: Double?,
    val updatedAtEpochMs: Long,
    val isPinnedWidget: Boolean = false,
)

@Serializable
data class SavedFeederRun(
    val id: String,
    val name: String,
    val phaseSystem: PhaseSystem,
    val systemVoltage: Double,
    val loadAmps: Double,
    val lengthFeet: Double,
    val powerFactor: Double,
    val material: ConductorMaterial,
    val gauge: WireGauge,
    val racewayType: RacewayType,
    val parallelSets: Int,
    val voltageDropVolts: Double,
    val voltageDropPercent: Double,
    val updatedAtEpochMs: Long,
)
