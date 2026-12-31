package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Scientifically accurate skeletal / VSEPR / resonance chemical structure renderer using Canvas.
 * Supports pinch-to-zoom when interactiveZoom = true.
 */
@Composable
fun ChemStructureCanvas(
    visualKey: String,
    accentColor: Color,
    inkColor: Color,
    modifier: Modifier = Modifier,
    interactiveZoom: Boolean = false
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val gestureMod = if (interactiveZoom) {
        Modifier.pointerInput(Unit) {
            detectTransformGestures { _, pan, zoom, _ ->
                scale = (scale * zoom).coerceIn(1f, 3.2f)
                if (scale > 1.05f) {
                    offsetX = (offsetX + pan.x).coerceIn(-250f, 250f)
                    offsetY = (offsetY + pan.y).coerceIn(-250f, 250f)
                } else {
                    offsetX = 0f
                    offsetY = 0f
                }
            }
        }
    } else Modifier

    Box(modifier = modifier.then(gestureMod)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY
                )
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = minOf(size.width, size.height) * 0.30f

            when (visualKey) {
                "chem_benzene" -> drawBenzene(cx, cy, r, accentColor, inkColor, showOh = false)
                "chem_phenol" -> drawBenzene(cx, cy, r, accentColor, inkColor, showOh = true)
                "chem_cyclohexane" -> drawCyclohexaneChair(cx, cy, r, accentColor, inkColor)
                "chem_tetrahedral" -> drawTetrahedral(cx, cy, r, accentColor, inkColor)
                "chem_octahedral" -> drawOctahedral(cx, cy, r, accentColor, inkColor)
                "chem_carbonate" -> drawCarbonateResonance(cx, cy, r, accentColor, inkColor)
                else -> drawBenzene(cx, cy, r, accentColor, inkColor, showOh = false)
            }
        }
    }
}

private fun DrawScope.drawAtomLabel(text: String, x: Float, y: Float, color: Color, textSizePx: Float) {
    val paint = android.graphics.Paint().apply {
        this.color = android.graphics.Color.argb(
            (color.alpha * 255).toInt(),
            (color.red * 255).toInt(),
            (color.green * 255).toInt(),
            (color.blue * 255).toInt()
        )
        textSize = textSizePx
        textAlign = android.graphics.Paint.Align.CENTER
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
        isAntiAlias = true
    }
    drawContext.canvas.nativeCanvas.drawText(text, x, y + textSizePx * 0.35f, paint)
}

private fun DrawScope.drawBenzene(
    cx: Float,
    cy: Float,
    r: Float,
    accent: Color,
    ink: Color,
    showOh: Boolean
) {
    val shiftY = if (showOh) cy + r * 0.22f else cy
    val pts = (0..5).map { i ->
        val angle = (-90.0 + i * 60.0) * PI / 180.0
        Offset(cx + (r * cos(angle)).toFloat(), shiftY + (r * sin(angle)).toFloat())
    }
    val bondW = (r * 0.06f).coerceIn(2.5f, 6f)
    for (i in 0..5) {
        drawLine(ink, pts[i], pts[(i + 1) % 6], strokeWidth = bondW, cap = StrokeCap.Round)
    }
    // Delocalized aromatic sextet circle
    drawCircle(
        color = accent,
        radius = r * 0.62f,
        center = Offset(cx, shiftY),
        style = Stroke(width = bondW * 0.85f)
    )
    if (showOh) {
        val top = pts[0]
        val oPos = Offset(top.x, top.y - r * 0.62f)
        drawLine(ink, top, Offset(oPos.x, oPos.y + r * 0.22f), strokeWidth = bondW, cap = StrokeCap.Round)
        drawAtomLabel("OH", oPos.x + r * 0.14f, oPos.y, accent, r * 0.34f)
        drawAtomLabel("120°", cx, shiftY + r * 1.18f, ink.copy(alpha = 0.65f), r * 0.22f)
    } else {
        drawAtomLabel("sp² • 139 pm", cx, shiftY + r * 1.25f, ink.copy(alpha = 0.65f), r * 0.22f)
    }
}

private fun DrawScope.drawCyclohexaneChair(
    cx: Float,
    cy: Float,
    r: Float,
    accent: Color,
    ink: Color
) {
    val p1 = Offset(cx - r * 1.15f, cy + r * 0.25f)
    val p2 = Offset(cx - r * 0.45f, cy - r * 0.25f)
    val p3 = Offset(cx + r * 0.45f, cy + r * 0.15f)
    val p4 = Offset(cx + r * 1.15f, cy - r * 0.30f)
    val p5 = Offset(cx + r * 0.45f, cy - r * 0.72f)
    val p6 = Offset(cx - r * 0.45f, cy - r * 0.68f)
    val ring = listOf(p1, p2, p3, p4, p5, p6)
    val bondW = (r * 0.06f).coerceIn(2.5f, 5.5f)
    // Back edges slightly lighter, front edges bold
    drawLine(ink.copy(alpha = 0.55f), p6, p5, strokeWidth = bondW * 0.85f, cap = StrokeCap.Round)
    drawLine(ink.copy(alpha = 0.55f), p5, p4, strokeWidth = bondW * 0.85f, cap = StrokeCap.Round)
    drawLine(ink.copy(alpha = 0.55f), p6, p1, strokeWidth = bondW * 0.85f, cap = StrokeCap.Round)
    drawLine(ink, p1, p2, strokeWidth = bondW * 1.2f, cap = StrokeCap.Round)
    drawLine(ink, p2, p3, strokeWidth = bondW * 1.2f, cap = StrokeCap.Round)
    drawLine(ink, p3, p4, strokeWidth = bondW * 1.2f, cap = StrokeCap.Round)
    // Axial vs Equatorial highlights at C1 and C4
    drawLine(accent, p4, Offset(p4.x, p4.y - r * 0.68f), strokeWidth = bondW, cap = StrokeCap.Round)
    drawAtomLabel("ax", p4.x, p4.y - r * 0.85f, accent, r * 0.22f)
    drawLine(accent.copy(alpha = 0.7f), p4, Offset(p4.x + r * 0.55f, p4.y - r * 0.08f), strokeWidth = bondW, cap = StrokeCap.Round)
    drawAtomLabel("eq", p4.x + r * 0.68f, p4.y + r * 0.04f, accent, r * 0.22f)
    ring.forEach { drawCircle(ink, radius = bondW * 0.65f, center = it) }
    drawAtomLabel("Chair Conformer • 109.5°", cx, cy + r * 0.85f, ink.copy(alpha = 0.7f), r * 0.22f)
}

private fun DrawScope.drawTetrahedral(
    cx: Float,
    cy: Float,
    r: Float,
    accent: Color,
    ink: Color
) {
    val bondW = (r * 0.06f).coerceIn(2.5f, 5.5f)
    val c = Offset(cx, cy + r * 0.1f)
    val top = Offset(cx, cy - r * 0.95f)
    val left = Offset(cx - r * 0.92f, cy + r * 0.52f)
    val frontRight = Offset(cx + r * 0.75f, cy + r * 0.72f)
    val backRight = Offset(cx + r * 0.88f, cy - r * 0.12f)

    // Dashed bond (away from viewer)
    drawLine(
        ink.copy(alpha = 0.65f), c, backRight,
        strokeWidth = bondW,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
    )
    // Solid planar bonds
    drawLine(ink, c, top, strokeWidth = bondW, cap = StrokeCap.Round)
    drawLine(ink, c, left, strokeWidth = bondW, cap = StrokeCap.Round)
    // Bold wedge bond (toward viewer)
    drawLine(accent, c, frontRight, strokeWidth = bondW * 2.1f, cap = StrokeCap.Round)

    drawCircle(accent.copy(alpha = 0.18f), radius = r * 0.25f, center = c)
    drawAtomLabel("C", c.x, c.y, accent, r * 0.34f)
    drawAtomLabel("H", top.x, top.y - r * 0.18f, ink, r * 0.28f)
    drawAtomLabel("H", left.x - r * 0.20f, left.y + r * 0.08f, ink, r * 0.28f)
    drawAtomLabel("H", frontRight.x + r * 0.18f, frontRight.y + r * 0.12f, accent, r * 0.28f)
    drawAtomLabel("H", backRight.x + r * 0.18f, backRight.y, ink.copy(alpha = 0.7f), r * 0.28f)
    drawAtomLabel("109.5°", cx - r * 0.48f, cy - r * 0.28f, accent, r * 0.21f)
}

private fun DrawScope.drawOctahedral(
    cx: Float,
    cy: Float,
    r: Float,
    accent: Color,
    ink: Color
) {
    val bondW = (r * 0.055f).coerceIn(2f, 5f)
    val c = Offset(cx, cy)
    val top = Offset(cx, cy - r * 1.0f)
    val bottom = Offset(cx, cy + r * 1.0f)
    val eq1 = Offset(cx - r * 1.0f, cy + r * 0.22f)
    val eq2 = Offset(cx + r * 0.50f, cy + r * 0.34f)
    val eq3 = Offset(cx + r * 1.0f, cy - r * 0.20f)
    val eq4 = Offset(cx - r * 0.50f, cy - r * 0.32f)

    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
    // Square equatorial plane outline
    drawLine(accent.copy(alpha = 0.4f), eq1, eq2, strokeWidth = bondW * 0.7f, pathEffect = dash)
    drawLine(accent.copy(alpha = 0.4f), eq2, eq3, strokeWidth = bondW * 0.7f, pathEffect = dash)
    drawLine(accent.copy(alpha = 0.4f), eq3, eq4, strokeWidth = bondW * 0.7f, pathEffect = dash)
    drawLine(accent.copy(alpha = 0.4f), eq4, eq1, strokeWidth = bondW * 0.7f, pathEffect = dash)

    listOf(top, bottom, eq1, eq2, eq3, eq4).forEach {
        drawLine(ink, c, it, strokeWidth = bondW, cap = StrokeCap.Round)
        drawCircle(ink, radius = r * 0.07f, center = it)
        drawAtomLabel("F", it.x, it.y - r * 0.16f, ink, r * 0.22f)
    }
    drawCircle(accent.copy(alpha = 0.22f), radius = r * 0.22f, center = c)
    drawAtomLabel("S", c.x, c.y, accent, r * 0.30f)
}

private fun DrawScope.drawCarbonateResonance(
    cx: Float,
    cy: Float,
    r: Float,
    accent: Color,
    ink: Color
) {
    val bondW = (r * 0.055f).coerceIn(2.5f, 5.5f)
    val c = Offset(cx, cy)
    val oAngles = listOf(-90.0, 30.0, 150.0)
    val oPts = oAngles.map { deg ->
        val rad = deg * PI / 180.0
        Offset(cx + (r * 0.96f * cos(rad)).toFloat(), cy + (r * 0.96f * sin(rad)).toFloat())
    }
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
    oPts.forEach { oPt ->
        drawLine(ink, c, oPt, strokeWidth = bondW, cap = StrokeCap.Round)
        // Delocalized partial π bond
        val dx = -(oPt.y - c.y) / r * 9f
        val dy = (oPt.x - c.x) / r * 9f
        drawLine(
            accent,
            Offset(c.x + dx, c.y + dy),
            Offset(oPt.x + dx, oPt.y + dy),
            strokeWidth = bondW * 0.75f,
            pathEffect = dash
        )
        drawCircle(ink.copy(alpha = 0.08f), radius = r * 0.18f, center = oPt)
        drawAtomLabel("O", oPt.x, oPt.y, ink, r * 0.27f)
    }
    drawAtomLabel("C", c.x, c.y, accent, r * 0.30f)
    drawAtomLabel("BO = 4/3 • 2−", cx, cy + r * 1.15f, accent, r * 0.22f)
}
