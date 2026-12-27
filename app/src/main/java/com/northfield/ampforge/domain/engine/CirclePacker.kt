package com.northfield.ampforge.domain.engine

import com.northfield.ampforge.domain.model.PackedCircle
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class RawWireCircle(
    val radiusIn: Double,
    val colorHex: Long,
    val gaugeLabel: String,
)

/**
 * Deterministic physics-inspired circle packer placing scaled conductor discs
 * inside a unit-normalized circular raceway bore.
 */
object CirclePacker {

    private data class MutableNode(
        var x: Double,
        var y: Double,
        val r: Double,
        val colorHex: Long,
        val label: String,
    )

    private const val MAX_RENDERED_WIRES = 96
    private const val GOLDEN_ANGLE_RAD = 2.399963229728653
    private const val RELAXATION_PASSES = 48

    fun pack(
        conduitInnerRadiusIn: Double,
        wires: List<RawWireCircle>,
    ): List<PackedCircle> {
        if (wires.isEmpty() || conduitInnerRadiusIn <= 0.0) return emptyList()
        val capped = wires.take(MAX_RENDERED_WIRES).sortedByDescending { it.radiusIn }
        val nodes = seedInitialPositions(conduitInnerRadiusIn, capped)
        relaxNodes(conduitInnerRadiusIn, nodes)

        return nodes.map { node ->
            PackedCircle(
                nx = (node.x / conduitInnerRadiusIn).toFloat(),
                ny = (node.y / conduitInnerRadiusIn).toFloat(),
                nRadius = (node.r / conduitInnerRadiusIn).toFloat(),
                colorHex = node.colorHex,
                gaugeLabel = node.gaugeLabel,
            )
        }
    }

    private fun seedInitialPositions(
        conduitR: Double,
        wires: List<RawWireCircle>,
    ): MutableList<MutableNode> {
        if (wires.size == 1) {
            val first = wires.first()
            return mutableListOf(
                MutableNode(0.0, 0.0, first.radiusIn, first.colorHex, first.gaugeLabel),
            )
        }
        val nodes = ArrayList<MutableNode>(wires.size)
        val firstR = wires.first().radiusIn
        val baseStep = (conduitR - firstR).coerceAtLeast(firstR * 0.6)
        wires.forEachIndexed { index, wire ->
            val angle = index * GOLDEN_ANGLE_RAD
            val frac = if (wires.size <= 3) 0.55 else kotlin.math.sqrt((index + 0.5) / wires.size)
            val dist = (baseStep * frac).coerceAtMost((conduitR - wire.radiusIn).coerceAtLeast(0.0))
            nodes.add(
                MutableNode(
                    x = dist * cos(angle),
                    y = dist * sin(angle),
                    r = wire.radiusIn,
                    colorHex = wire.colorHex,
                    label = wire.gaugeLabel,
                ),
            )
        }
        return nodes
    }

    private fun relaxNodes(conduitR: Double, nodes: MutableList<MutableNode>) {
        repeat(RELAXATION_PASSES) {
            resolveOverlaps(nodes)
            applyGravityAndWallClamp(conduitR, nodes)
        }
    }

    private fun resolveOverlaps(nodes: MutableList<MutableNode>) {
        val count = nodes.size
        for (i in 0 until count) {
            for (j in i + 1 until count) {
                val a = nodes[i]
                val b = nodes[j]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val dist = hypot(dx, dy)
                val minDist = a.r + b.r
                if (dist < minDist) {
                    val nx = if (dist > 1e-6) dx / dist else cos((i + 1) * 0.7)
                    val ny = if (dist > 1e-6) dy / dist else sin((j + 1) * 0.7)
                    val push = (minDist - dist) * 0.52
                    a.x -= nx * push
                    a.y -= ny * push
                    b.x += nx * push
                    b.y += ny * push
                }
            }
        }
    }

    private fun applyGravityAndWallClamp(conduitR: Double, nodes: MutableList<MutableNode>) {
        for (node in nodes) {
            // Pull gently toward bottom-center like real cable gravity
            node.y += (conduitR - node.r - node.y) * 0.04
            node.x *= 0.985

            val maxDist = (conduitR - node.r).coerceAtLeast(0.0)
            val dist = hypot(node.x, node.y)
            if (dist > maxDist && dist > 1e-6) {
                val angle = atan2(node.y, node.x)
                node.x = maxDist * cos(angle)
                node.y = maxDist * sin(angle)
            }
        }
    }
}
