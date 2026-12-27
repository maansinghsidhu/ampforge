package com.northfield.ampforge.domain.engine

import com.northfield.ampforge.domain.model.ConductorMaterial
import com.northfield.ampforge.domain.model.InsulationType
import com.northfield.ampforge.domain.model.RacewayMaterial
import com.northfield.ampforge.domain.model.RacewayType
import com.northfield.ampforge.domain.model.TradeSize
import com.northfield.ampforge.domain.model.WireGauge
import kotlin.math.PI

data class RacewayDimension(
    val innerDiameterIn: Double,
    val totalAreaSqIn: Double,
)

data class ConductorDimension(
    val diameterIn: Double,
    val areaSqIn: Double,
)

data class ImpedanceRow(
    val resistancePVC: Double,
    val resistanceAl: Double,
    val resistanceSteel: Double,
    val reactancePVCOrAl: Double,
    val reactanceSteel: Double,
)

data class AmpacityRow(
    val amp60C: Int,
    val amp75C: Int,
    val amp90C: Int,
)

/**
 * Authoritative NEC 2023 / 2026 Chapter 9 Tables 1, 4, 5, 8, 9 & Article 310.15 / 310.16 lookup data.
 */
object NecTables {

    private val racewayTable4: Map<RacewayType, Map<TradeSize, RacewayDimension>> = mapOf(
        RacewayType.EMT to mapOf(
            TradeSize.SIZE_1_2 to RacewayDimension(0.622, 0.304),
            TradeSize.SIZE_3_4 to RacewayDimension(0.824, 0.533),
            TradeSize.SIZE_1 to RacewayDimension(1.049, 0.864),
            TradeSize.SIZE_1_1_4 to RacewayDimension(1.380, 1.496),
            TradeSize.SIZE_1_1_2 to RacewayDimension(1.610, 2.036),
            TradeSize.SIZE_2 to RacewayDimension(2.067, 3.356),
            TradeSize.SIZE_2_1_2 to RacewayDimension(2.731, 5.858),
            TradeSize.SIZE_3 to RacewayDimension(3.356, 8.846),
            TradeSize.SIZE_3_1_2 to RacewayDimension(3.834, 11.545),
            TradeSize.SIZE_4 to RacewayDimension(4.334, 14.753),
        ),
        RacewayType.PVC_40 to mapOf(
            TradeSize.SIZE_1_2 to RacewayDimension(0.602, 0.285),
            TradeSize.SIZE_3_4 to RacewayDimension(0.804, 0.508),
            TradeSize.SIZE_1 to RacewayDimension(1.029, 0.832),
            TradeSize.SIZE_1_1_4 to RacewayDimension(1.360, 1.453),
            TradeSize.SIZE_1_1_2 to RacewayDimension(1.590, 1.986),
            TradeSize.SIZE_2 to RacewayDimension(2.047, 3.291),
            TradeSize.SIZE_2_1_2 to RacewayDimension(2.445, 4.695),
            TradeSize.SIZE_3 to RacewayDimension(3.042, 7.268),
            TradeSize.SIZE_3_1_2 to RacewayDimension(3.521, 9.737),
            TradeSize.SIZE_4 to RacewayDimension(3.998, 12.554),
        ),
        RacewayType.PVC_80 to mapOf(
            TradeSize.SIZE_1_2 to RacewayDimension(0.526, 0.217),
            TradeSize.SIZE_3_4 to RacewayDimension(0.722, 0.409),
            TradeSize.SIZE_1 to RacewayDimension(0.936, 0.688),
            TradeSize.SIZE_1_1_4 to RacewayDimension(1.255, 1.237),
            TradeSize.SIZE_1_1_2 to RacewayDimension(1.476, 1.711),
            TradeSize.SIZE_2 to RacewayDimension(1.913, 2.874),
            TradeSize.SIZE_2_1_2 to RacewayDimension(2.290, 4.119),
            TradeSize.SIZE_3 to RacewayDimension(2.864, 6.442),
            TradeSize.SIZE_3_1_2 to RacewayDimension(3.326, 8.688),
            TradeSize.SIZE_4 to RacewayDimension(3.786, 11.258),
        ),
        RacewayType.RMC to mapOf(
            TradeSize.SIZE_1_2 to RacewayDimension(0.632, 0.314),
            TradeSize.SIZE_3_4 to RacewayDimension(0.836, 0.549),
            TradeSize.SIZE_1 to RacewayDimension(1.063, 0.887),
            TradeSize.SIZE_1_1_4 to RacewayDimension(1.394, 1.526),
            TradeSize.SIZE_1_1_2 to RacewayDimension(1.624, 2.071),
            TradeSize.SIZE_2 to RacewayDimension(2.083, 3.408),
            TradeSize.SIZE_2_1_2 to RacewayDimension(2.489, 4.866),
            TradeSize.SIZE_3 to RacewayDimension(3.090, 7.499),
            TradeSize.SIZE_3_1_2 to RacewayDimension(3.570, 10.010),
            TradeSize.SIZE_4 to RacewayDimension(4.050, 12.882),
        ),
        RacewayType.IMC to mapOf(
            TradeSize.SIZE_1_2 to RacewayDimension(0.660, 0.342),
            TradeSize.SIZE_3_4 to RacewayDimension(0.864, 0.586),
            TradeSize.SIZE_1 to RacewayDimension(1.105, 0.959),
            TradeSize.SIZE_1_1_4 to RacewayDimension(1.448, 1.647),
            TradeSize.SIZE_1_1_2 to RacewayDimension(1.683, 2.225),
            TradeSize.SIZE_2 to RacewayDimension(2.150, 3.630),
            TradeSize.SIZE_2_1_2 to RacewayDimension(2.557, 5.135),
            TradeSize.SIZE_3 to RacewayDimension(3.176, 7.922),
            TradeSize.SIZE_3_1_2 to RacewayDimension(3.671, 10.584),
            TradeSize.SIZE_4 to RacewayDimension(4.166, 13.631),
        ),
        RacewayType.FMC to mapOf(
            TradeSize.SIZE_1_2 to RacewayDimension(0.625, 0.317),
            TradeSize.SIZE_3_4 to RacewayDimension(0.812, 0.533),
            TradeSize.SIZE_1 to RacewayDimension(1.000, 0.817),
            TradeSize.SIZE_1_1_4 to RacewayDimension(1.250, 1.277),
            TradeSize.SIZE_1_1_2 to RacewayDimension(1.500, 1.827),
            TradeSize.SIZE_2 to RacewayDimension(2.000, 3.269),
            TradeSize.SIZE_2_1_2 to RacewayDimension(2.500, 4.909),
            TradeSize.SIZE_3 to RacewayDimension(3.000, 7.069),
            TradeSize.SIZE_3_1_2 to RacewayDimension(3.500, 9.621),
            TradeSize.SIZE_4 to RacewayDimension(4.000, 12.566),
        ),
        RacewayType.LFMC to mapOf(
            TradeSize.SIZE_1_2 to RacewayDimension(0.632, 0.314),
            TradeSize.SIZE_3_4 to RacewayDimension(0.830, 0.541),
            TradeSize.SIZE_1 to RacewayDimension(1.054, 0.873),
            TradeSize.SIZE_1_1_4 to RacewayDimension(1.395, 1.528),
            TradeSize.SIZE_1_1_2 to RacewayDimension(1.588, 1.981),
            TradeSize.SIZE_2 to RacewayDimension(2.033, 3.246),
            TradeSize.SIZE_2_1_2 to RacewayDimension(2.493, 4.881),
            TradeSize.SIZE_3 to RacewayDimension(3.085, 7.475),
            TradeSize.SIZE_3_1_2 to RacewayDimension(3.520, 9.731),
            TradeSize.SIZE_4 to RacewayDimension(4.020, 12.692),
        ),
    )

    private val thhnDiametersIn: Map<WireGauge, Double> = mapOf(
        WireGauge.AWG_14 to 0.111,
        WireGauge.AWG_12 to 0.130,
        WireGauge.AWG_10 to 0.164,
        WireGauge.AWG_8 to 0.216,
        WireGauge.AWG_6 to 0.254,
        WireGauge.AWG_4 to 0.324,
        WireGauge.AWG_3 to 0.352,
        WireGauge.AWG_2 to 0.384,
        WireGauge.AWG_1 to 0.446,
        WireGauge.AWG_1_0 to 0.486,
        WireGauge.AWG_2_0 to 0.532,
        WireGauge.AWG_3_0 to 0.584,
        WireGauge.AWG_4_0 to 0.642,
        WireGauge.KCMIL_250 to 0.711,
        WireGauge.KCMIL_300 to 0.766,
        WireGauge.KCMIL_350 to 0.817,
        WireGauge.KCMIL_400 to 0.864,
        WireGauge.KCMIL_500 to 0.949,
    )

    private val xhhwDiametersIn: Map<WireGauge, Double> = mapOf(
        WireGauge.AWG_14 to 0.133,
        WireGauge.AWG_12 to 0.152,
        WireGauge.AWG_10 to 0.176,
        WireGauge.AWG_8 to 0.236,
        WireGauge.AWG_6 to 0.274,
        WireGauge.AWG_4 to 0.322,
        WireGauge.AWG_3 to 0.350,
        WireGauge.AWG_2 to 0.382,
        WireGauge.AWG_1 to 0.442,
        WireGauge.AWG_1_0 to 0.482,
        WireGauge.AWG_2_0 to 0.528,
        WireGauge.AWG_3_0 to 0.580,
        WireGauge.AWG_4_0 to 0.638,
        WireGauge.KCMIL_250 to 0.705,
        WireGauge.KCMIL_300 to 0.760,
        WireGauge.KCMIL_350 to 0.811,
        WireGauge.KCMIL_400 to 0.858,
        WireGauge.KCMIL_500 to 0.943,
    )

    private val rhhDiametersIn: Map<WireGauge, Double> = mapOf(
        WireGauge.AWG_14 to 0.193,
        WireGauge.AWG_12 to 0.212,
        WireGauge.AWG_10 to 0.236,
        WireGauge.AWG_8 to 0.326,
        WireGauge.AWG_6 to 0.364,
        WireGauge.AWG_4 to 0.412,
        WireGauge.AWG_3 to 0.440,
        WireGauge.AWG_2 to 0.472,
        WireGauge.AWG_1 to 0.582,
        WireGauge.AWG_1_0 to 0.622,
        WireGauge.AWG_2_0 to 0.668,
        WireGauge.AWG_3_0 to 0.720,
        WireGauge.AWG_4_0 to 0.778,
        WireGauge.KCMIL_250 to 0.895,
        WireGauge.KCMIL_300 to 0.950,
        WireGauge.KCMIL_350 to 1.001,
        WireGauge.KCMIL_400 to 1.048,
        WireGauge.KCMIL_500 to 1.133,
    )

    private val twDiametersIn: Map<WireGauge, Double> = mapOf(
        WireGauge.AWG_14 to 0.133,
        WireGauge.AWG_12 to 0.152,
        WireGauge.AWG_10 to 0.176,
        WireGauge.AWG_8 to 0.236,
        WireGauge.AWG_6 to 0.304,
        WireGauge.AWG_4 to 0.352,
        WireGauge.AWG_3 to 0.380,
        WireGauge.AWG_2 to 0.412,
        WireGauge.AWG_1 to 0.492,
        WireGauge.AWG_1_0 to 0.532,
        WireGauge.AWG_2_0 to 0.578,
        WireGauge.AWG_3_0 to 0.630,
        WireGauge.AWG_4_0 to 0.688,
        WireGauge.KCMIL_250 to 0.765,
        WireGauge.KCMIL_300 to 0.820,
        WireGauge.KCMIL_350 to 0.871,
        WireGauge.KCMIL_400 to 0.918,
        WireGauge.KCMIL_500 to 1.003,
    )

    private val bareDiametersIn: Map<WireGauge, Double> = mapOf(
        WireGauge.AWG_14 to 0.073,
        WireGauge.AWG_12 to 0.092,
        WireGauge.AWG_10 to 0.116,
        WireGauge.AWG_8 to 0.146,
        WireGauge.AWG_6 to 0.184,
        WireGauge.AWG_4 to 0.232,
        WireGauge.AWG_3 to 0.260,
        WireGauge.AWG_2 to 0.292,
        WireGauge.AWG_1 to 0.332,
        WireGauge.AWG_1_0 to 0.373,
        WireGauge.AWG_2_0 to 0.419,
        WireGauge.AWG_3_0 to 0.470,
        WireGauge.AWG_4_0 to 0.528,
        WireGauge.KCMIL_250 to 0.575,
        WireGauge.KCMIL_300 to 0.630,
        WireGauge.KCMIL_350 to 0.681,
        WireGauge.KCMIL_400 to 0.728,
        WireGauge.KCMIL_500 to 0.813,
    )

    private val copperDcOhmsPerKft: Map<WireGauge, Double> = mapOf(
        WireGauge.AWG_14 to 3.07,
        WireGauge.AWG_12 to 1.93,
        WireGauge.AWG_10 to 1.21,
        WireGauge.AWG_8 to 0.764,
        WireGauge.AWG_6 to 0.491,
        WireGauge.AWG_4 to 0.308,
        WireGauge.AWG_3 to 0.245,
        WireGauge.AWG_2 to 0.194,
        WireGauge.AWG_1 to 0.154,
        WireGauge.AWG_1_0 to 0.122,
        WireGauge.AWG_2_0 to 0.0967,
        WireGauge.AWG_3_0 to 0.0766,
        WireGauge.AWG_4_0 to 0.0608,
        WireGauge.KCMIL_250 to 0.0515,
        WireGauge.KCMIL_300 to 0.0429,
        WireGauge.KCMIL_350 to 0.0367,
        WireGauge.KCMIL_400 to 0.0321,
        WireGauge.KCMIL_500 to 0.0258,
    )

    private val aluminumDcOhmsPerKft: Map<WireGauge, Double> = mapOf(
        WireGauge.AWG_14 to 5.06,
        WireGauge.AWG_12 to 3.18,
        WireGauge.AWG_10 to 2.00,
        WireGauge.AWG_8 to 1.26,
        WireGauge.AWG_6 to 0.808,
        WireGauge.AWG_4 to 0.508,
        WireGauge.AWG_3 to 0.403,
        WireGauge.AWG_2 to 0.319,
        WireGauge.AWG_1 to 0.253,
        WireGauge.AWG_1_0 to 0.201,
        WireGauge.AWG_2_0 to 0.159,
        WireGauge.AWG_3_0 to 0.126,
        WireGauge.AWG_4_0 to 0.100,
        WireGauge.KCMIL_250 to 0.0847,
        WireGauge.KCMIL_300 to 0.0707,
        WireGauge.KCMIL_350 to 0.0605,
        WireGauge.KCMIL_400 to 0.0529,
        WireGauge.KCMIL_500 to 0.0424,
    )

    // Chapter 9 Table 9 (75°C, 60Hz, ohms per 1000 ft)
    private val copperTable9: Map<WireGauge, ImpedanceRow> = mapOf(
        WireGauge.AWG_14 to ImpedanceRow(3.1, 3.1, 3.1, 0.058, 0.073),
        WireGauge.AWG_12 to ImpedanceRow(2.0, 2.0, 2.0, 0.054, 0.068),
        WireGauge.AWG_10 to ImpedanceRow(1.2, 1.2, 1.2, 0.050, 0.063),
        WireGauge.AWG_8 to ImpedanceRow(0.78, 0.78, 0.78, 0.052, 0.065),
        WireGauge.AWG_6 to ImpedanceRow(0.49, 0.49, 0.49, 0.051, 0.064),
        WireGauge.AWG_4 to ImpedanceRow(0.31, 0.31, 0.31, 0.048, 0.060),
        WireGauge.AWG_3 to ImpedanceRow(0.25, 0.25, 0.25, 0.047, 0.059),
        WireGauge.AWG_2 to ImpedanceRow(0.19, 0.20, 0.20, 0.045, 0.057),
        WireGauge.AWG_1 to ImpedanceRow(0.15, 0.16, 0.16, 0.046, 0.057),
        WireGauge.AWG_1_0 to ImpedanceRow(0.12, 0.13, 0.12, 0.044, 0.055),
        WireGauge.AWG_2_0 to ImpedanceRow(0.10, 0.10, 0.10, 0.043, 0.054),
        WireGauge.AWG_3_0 to ImpedanceRow(0.077, 0.082, 0.079, 0.042, 0.052),
        WireGauge.AWG_4_0 to ImpedanceRow(0.062, 0.067, 0.063, 0.041, 0.051),
        WireGauge.KCMIL_250 to ImpedanceRow(0.052, 0.057, 0.054, 0.041, 0.052),
        WireGauge.KCMIL_300 to ImpedanceRow(0.044, 0.049, 0.045, 0.041, 0.051),
        WireGauge.KCMIL_350 to ImpedanceRow(0.038, 0.043, 0.039, 0.040, 0.050),
        WireGauge.KCMIL_400 to ImpedanceRow(0.033, 0.038, 0.035, 0.040, 0.049),
        WireGauge.KCMIL_500 to ImpedanceRow(0.027, 0.032, 0.029, 0.039, 0.048),
    )

    private val aluminumTable9: Map<WireGauge, ImpedanceRow> = mapOf(
        WireGauge.AWG_14 to ImpedanceRow(5.1, 5.1, 5.1, 0.058, 0.073),
        WireGauge.AWG_12 to ImpedanceRow(3.2, 3.2, 3.2, 0.054, 0.068),
        WireGauge.AWG_10 to ImpedanceRow(2.0, 2.0, 2.0, 0.050, 0.063),
        WireGauge.AWG_8 to ImpedanceRow(1.3, 1.3, 1.3, 0.052, 0.065),
        WireGauge.AWG_6 to ImpedanceRow(0.81, 0.81, 0.81, 0.051, 0.064),
        WireGauge.AWG_4 to ImpedanceRow(0.51, 0.51, 0.51, 0.048, 0.060),
        WireGauge.AWG_3 to ImpedanceRow(0.40, 0.41, 0.40, 0.047, 0.059),
        WireGauge.AWG_2 to ImpedanceRow(0.32, 0.32, 0.32, 0.045, 0.057),
        WireGauge.AWG_1 to ImpedanceRow(0.25, 0.26, 0.25, 0.046, 0.057),
        WireGauge.AWG_1_0 to ImpedanceRow(0.20, 0.21, 0.20, 0.044, 0.055),
        WireGauge.AWG_2_0 to ImpedanceRow(0.16, 0.16, 0.16, 0.043, 0.054),
        WireGauge.AWG_3_0 to ImpedanceRow(0.13, 0.13, 0.13, 0.042, 0.052),
        WireGauge.AWG_4_0 to ImpedanceRow(0.10, 0.11, 0.10, 0.041, 0.051),
        WireGauge.KCMIL_250 to ImpedanceRow(0.085, 0.090, 0.086, 0.041, 0.052),
        WireGauge.KCMIL_300 to ImpedanceRow(0.071, 0.076, 0.072, 0.041, 0.051),
        WireGauge.KCMIL_350 to ImpedanceRow(0.061, 0.066, 0.063, 0.040, 0.050),
        WireGauge.KCMIL_400 to ImpedanceRow(0.054, 0.059, 0.055, 0.040, 0.049),
        WireGauge.KCMIL_500 to ImpedanceRow(0.043, 0.048, 0.045, 0.039, 0.048),
    )

    // Table 310.16 (Ambient 30°C, not more than 3 current-carrying conductors)
    private val copperAmpacity31016: Map<WireGauge, AmpacityRow> = mapOf(
        WireGauge.AWG_14 to AmpacityRow(15, 20, 25),
        WireGauge.AWG_12 to AmpacityRow(20, 25, 30),
        WireGauge.AWG_10 to AmpacityRow(30, 35, 40),
        WireGauge.AWG_8 to AmpacityRow(40, 50, 55),
        WireGauge.AWG_6 to AmpacityRow(55, 65, 75),
        WireGauge.AWG_4 to AmpacityRow(70, 85, 95),
        WireGauge.AWG_3 to AmpacityRow(85, 100, 115),
        WireGauge.AWG_2 to AmpacityRow(95, 115, 130),
        WireGauge.AWG_1 to AmpacityRow(110, 130, 145),
        WireGauge.AWG_1_0 to AmpacityRow(125, 150, 170),
        WireGauge.AWG_2_0 to AmpacityRow(145, 175, 195),
        WireGauge.AWG_3_0 to AmpacityRow(165, 200, 225),
        WireGauge.AWG_4_0 to AmpacityRow(195, 230, 260),
        WireGauge.KCMIL_250 to AmpacityRow(215, 255, 290),
        WireGauge.KCMIL_300 to AmpacityRow(240, 285, 320),
        WireGauge.KCMIL_350 to AmpacityRow(260, 310, 350),
        WireGauge.KCMIL_400 to AmpacityRow(280, 335, 380),
        WireGauge.KCMIL_500 to AmpacityRow(320, 380, 430),
    )

    private val aluminumAmpacity31016: Map<WireGauge, AmpacityRow> = mapOf(
        WireGauge.AWG_14 to AmpacityRow(0, 0, 0),
        WireGauge.AWG_12 to AmpacityRow(15, 20, 25),
        WireGauge.AWG_10 to AmpacityRow(25, 30, 35),
        WireGauge.AWG_8 to AmpacityRow(35, 40, 45),
        WireGauge.AWG_6 to AmpacityRow(40, 50, 55),
        WireGauge.AWG_4 to AmpacityRow(55, 65, 75),
        WireGauge.AWG_3 to AmpacityRow(65, 75, 85),
        WireGauge.AWG_2 to AmpacityRow(75, 90, 100),
        WireGauge.AWG_1 to AmpacityRow(85, 100, 115),
        WireGauge.AWG_1_0 to AmpacityRow(100, 120, 135),
        WireGauge.AWG_2_0 to AmpacityRow(115, 135, 150),
        WireGauge.AWG_3_0 to AmpacityRow(130, 155, 175),
        WireGauge.AWG_4_0 to AmpacityRow(150, 180, 205),
        WireGauge.KCMIL_250 to AmpacityRow(170, 205, 230),
        WireGauge.KCMIL_300 to AmpacityRow(195, 230, 260),
        WireGauge.KCMIL_350 to AmpacityRow(210, 250, 280),
        WireGauge.KCMIL_400 to AmpacityRow(225, 270, 305),
        WireGauge.KCMIL_500 to AmpacityRow(260, 310, 350),
    )

    fun racewayDimension(type: RacewayType, size: TradeSize): RacewayDimension =
        racewayTable4[type]?.get(size) ?: RacewayDimension(1.049, 0.864)

    fun conductorDimension(
        gauge: WireGauge,
        insulation: InsulationType,
        customDiameterIn: Double? = null,
    ): ConductorDimension {
        val diameter = customDiameterIn?.takeIf { it > 0.0 } ?: when (insulation) {
            InsulationType.THHN -> thhnDiametersIn[gauge]
            InsulationType.XHHW_2 -> xhhwDiametersIn[gauge]
            InsulationType.RHH_RHW_2 -> rhhDiametersIn[gauge]
            InsulationType.TW -> twDiametersIn[gauge]
            InsulationType.BARE_CU -> bareDiametersIn[gauge]
        } ?: 0.130
        val area = PI * (diameter / 2.0) * (diameter / 2.0)
        return ConductorDimension(diameterIn = diameter, areaSqIn = area)
    }

    fun dcResistancePerKft(gauge: WireGauge, material: ConductorMaterial): Double =
        when (material) {
            ConductorMaterial.COPPER -> copperDcOhmsPerKft[gauge] ?: 0.194
            ConductorMaterial.ALUMINUM -> aluminumDcOhmsPerKft[gauge] ?: 0.319
        }

    fun acImpedance(
        gauge: WireGauge,
        material: ConductorMaterial,
        racewayMaterial: RacewayMaterial,
    ): Pair<Double, Double> {
        val row = when (material) {
            ConductorMaterial.COPPER -> copperTable9[gauge]
            ConductorMaterial.ALUMINUM -> aluminumTable9[gauge]
        } ?: ImpedanceRow(0.19, 0.20, 0.20, 0.045, 0.057)

        val resistance = when (racewayMaterial) {
            RacewayMaterial.PVC -> row.resistancePVC
            RacewayMaterial.ALUMINUM -> row.resistanceAl
            RacewayMaterial.STEEL -> row.resistanceSteel
        }
        val reactance = when (racewayMaterial) {
            RacewayMaterial.PVC, RacewayMaterial.ALUMINUM -> row.reactancePVCOrAl
            RacewayMaterial.STEEL -> row.reactanceSteel
        }
        return resistance to reactance
    }

    fun ampacityRow(gauge: WireGauge, material: ConductorMaterial): AmpacityRow =
        when (material) {
            ConductorMaterial.COPPER -> copperAmpacity31016[gauge]
            ConductorMaterial.ALUMINUM -> aluminumAmpacity31016[gauge]
        } ?: AmpacityRow(0, 0, 0)

    /**
     * Table 310.15(B)(1)(1) Ambient Correction Factor for 75°C and 90°C columns.
     */
    fun ambientCorrectionFactor(ambientTempC: Int, tempRatingC: Int): Double {
        return when (tempRatingC) {
            90 -> when {
                ambientTempC <= 10 -> 1.15
                ambientTempC <= 15 -> 1.12
                ambientTempC <= 20 -> 1.08
                ambientTempC <= 25 -> 1.04
                ambientTempC <= 30 -> 1.00
                ambientTempC <= 35 -> 0.96
                ambientTempC <= 40 -> 0.91
                ambientTempC <= 45 -> 0.87
                ambientTempC <= 50 -> 0.82
                ambientTempC <= 55 -> 0.76
                ambientTempC <= 60 -> 0.71
                else -> 0.58
            }
            75 -> when {
                ambientTempC <= 10 -> 1.20
                ambientTempC <= 15 -> 1.15
                ambientTempC <= 20 -> 1.11
                ambientTempC <= 25 -> 1.05
                ambientTempC <= 30 -> 1.00
                ambientTempC <= 35 -> 0.94
                ambientTempC <= 40 -> 0.88
                ambientTempC <= 45 -> 0.82
                ambientTempC <= 50 -> 0.75
                ambientTempC <= 55 -> 0.67
                ambientTempC <= 60 -> 0.58
                else -> 0.41
            }
            else -> when {
                ambientTempC <= 25 -> 1.08
                ambientTempC <= 30 -> 1.00
                ambientTempC <= 35 -> 0.91
                ambientTempC <= 40 -> 0.82
                ambientTempC <= 45 -> 0.71
                ambientTempC <= 50 -> 0.58
                else -> 0.41
            }
        }
    }

    /**
     * Table 310.15(C)(1) Adjustment Factors for More Than Three Current-Carrying Conductors.
     */
    fun bundlingFactor(conductorCount: Int): Double = when {
        conductorCount <= 3 -> 1.00
        conductorCount <= 6 -> 0.80
        conductorCount <= 9 -> 0.70
        conductorCount <= 20 -> 0.50
        conductorCount <= 30 -> 0.45
        conductorCount <= 40 -> 0.40
        else -> 0.35
    }
}
