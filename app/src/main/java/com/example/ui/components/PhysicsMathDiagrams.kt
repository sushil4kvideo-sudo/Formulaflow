package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Clean, animated physics & mathematics conceptual vector diagrams for Formula Reels & Detail Sheet.
 */
@Composable
fun PhysicsMathDiagramCanvas(
    diagramKey: String,
    accentColor: Color,
    secondaryColor: Color,
    inkColor: Color,
    modifier: Modifier = Modifier
) {
    var started by remember(diagramKey) { mutableStateOf(false) }
    LaunchedEffect(diagramKey) { started = true }
    val p by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "diagram_anim"
    )

    Canvas(modifier = modifier) {
        when (diagramKey) {
            "diagram_rotational_analog" -> drawRotationalAnalog(accentColor, secondaryColor, inkColor, p)
            "diagram_fbd_incline" -> drawFbdIncline(accentColor, secondaryColor, inkColor, p)
            "diagram_lens_ray" -> drawLensRay(accentColor, secondaryColor, inkColor, p)
            "diagram_magnetic_loop" -> drawMagneticLoop(accentColor, secondaryColor, inkColor, p)
            "diagram_integration_area" -> drawIntegrationArea(accentColor, secondaryColor, inkColor, p)
            "diagram_unit_circle" -> drawUnitCircle(accentColor, secondaryColor, inkColor, p)
            "diagram_vector_cross" -> drawVectorCross(accentColor, secondaryColor, inkColor, p)
            "diagram_carnot_pv" -> drawCarnotPv(accentColor, secondaryColor, inkColor, p)
            else -> drawRotationalAnalog(accentColor, secondaryColor, inkColor, p)
        }
    }
}

private fun DrawScope.dText(text: String, x: Float, y: Float, color: Color, sizePx: Float = 20f, bold: Boolean = true) {
    val paint = android.graphics.Paint().apply {
        this.color = android.graphics.Color.argb(
            (color.alpha * 255).toInt(),
            (color.red * 255).toInt(),
            (color.green * 255).toInt(),
            (color.blue * 255).toInt()
        )
        textSize = sizePx
        textAlign = android.graphics.Paint.Align.CENTER
        isAntiAlias = true
        typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.SANS_SERIF,
            if (bold) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
        )
    }
    drawContext.canvas.nativeCanvas.drawText(text, x, y + sizePx * 0.32f, paint)
}

private fun DrawScope.arrowLine(color: Color, start: Offset, end: Offset, width: Float = 4f) {
    drawLine(color, start, end, strokeWidth = width, cap = StrokeCap.Round)
    val ang = kotlin.math.atan2(end.y - start.y, end.x - start.x)
    val head = 12f
    val path = Path().apply {
        moveTo(end.x - head * cos(ang - 0.45f), end.y - head * sin(ang - 0.45f))
        lineTo(end.x, end.y)
        lineTo(end.x - head * cos(ang + 0.45f), end.y - head * sin(ang + 0.45f))
    }
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawRotationalAnalog(accent: Color, sec: Color, ink: Color, p: Float) {
    val w = size.width
    val h = size.height
    val cy = h * 0.50f
    // Left wheel linear block
    drawCircle(accent.copy(alpha = 0.14f), radius = h * 0.28f, center = Offset(w * 0.26f, cy))
    drawCircle(accent, radius = h * 0.28f, center = Offset(w * 0.26f, cy), style = Stroke(4f))
    rotate(degrees = 120f * p, pivot = Offset(w * 0.26f, cy)) {
        drawLine(accent, Offset(w * 0.26f, cy - h * 0.25f), Offset(w * 0.26f, cy + h * 0.25f), 3f)
        drawLine(accent, Offset(w * 0.26f - h * 0.25f, cy), Offset(w * 0.26f + h * 0.25f, cy), 3f)
    }
    arrowLine(sec, Offset(w * 0.26f, cy - h * 0.34f), Offset(w * 0.38f, cy - h * 0.34f), 3.5f)
    dText("ω", w * 0.39f, cy - h * 0.34f - 18f, sec, 20f)
    dText("I, ω, τ, L", w * 0.26f, h * 0.88f, accent, 20f)

    // Right table mapping
    val pairs = listOf("m  →  I", "v  →  ω", "F  →  τ", "½mv² → ½Iω²")
    pairs.forEachIndexed { idx, txt ->
        dText(txt, w * 0.72f, h * (0.24f + idx * 0.18f), if (idx == 3) accent else ink.copy(alpha = 0.3f + 0.7f * p), 22f)
    }
    arrowLine(ink.copy(alpha = 0.45f), Offset(w * 0.46f, cy), Offset(w * 0.54f, cy), 2.5f)
}

private fun DrawScope.drawFbdIncline(accent: Color, sec: Color, ink: Color, p: Float) {
    val w = size.width
    val h = size.height
    val baseY = h * 0.82f
    val left = w * 0.14f
    val right = w * 0.86f
    val top = Offset(right, h * 0.24f)
    val wedge = Path().apply { moveTo(left, baseY); lineTo(right, baseY); lineTo(top.x, top.y); close() }
    drawPath(wedge, ink.copy(alpha = 0.08f))
    drawPath(wedge, ink.copy(alpha = 0.70f), style = Stroke(3f, join = StrokeJoin.Round))

    val ang = -kotlin.math.atan2(baseY - top.y, right - left)
    val cx = (left + right) / 2f + 10f
    val cy = (baseY + top.y) / 2f - 26f
    rotate(degrees = (ang * 180.0 / PI).toFloat(), pivot = Offset(cx, cy)) {
        drawRoundRect(accent.copy(alpha = 0.20f), Offset(cx - 34f, cy - 22f), androidx.compose.ui.geometry.Size(68f, 44f), androidx.compose.ui.geometry.CornerRadius(6f, 6f))
        drawRoundRect(accent, Offset(cx - 34f, cy - 22f), androidx.compose.ui.geometry.Size(68f, 44f), androidx.compose.ui.geometry.CornerRadius(6f, 6f), style = Stroke(3f))
    }
    // Weight straight down
    val mgEnd = Offset(cx, cy + 88f * p)
    arrowLine(sec, Offset(cx, cy), mgEnd, 4f)
    dText("mg", mgEnd.x + 26f, mgEnd.y, sec, 20f)
    // Normal
    val nEnd = Offset(cx - sin(ang) * 76f * p, cy - cos(ang) * 76f * p)
    arrowLine(accent, Offset(cx, cy), nEnd, 4f)
    dText("N = mg cosθ", nEnd.x - 16f, nEnd.y - 22f, accent, 18f)
    // Slide component down slope
    val sEnd = Offset(cx - cos(ang) * 86f * p, cy + sin(-ang) * 86f * p)
    arrowLine(Color(0xFF0A8F69), Offset(cx, cy), sEnd, 4f)
    dText("mg sinθ", sEnd.x - 36f, sEnd.y + 18f, Color(0xFF0A8F69), 18f)
    dText("θ", left + 56f, baseY - 16f, ink, 20f)
}

private fun DrawScope.drawLensRay(accent: Color, sec: Color, ink: Color, p: Float) {
    val w = size.width
    val h = size.height
    val midY = h * 0.52f
    val lx = w * 0.50f
    // Principal axis
    drawLine(ink.copy(alpha = 0.5f), Offset(w * 0.06f, midY), Offset(w * 0.94f, midY), 2f)
    // Biconvex lens
    val lens = Path().apply {
        moveTo(lx, h * 0.14f)
        quadraticTo(lx + 34f, midY, lx, h * 0.90f)
        quadraticTo(lx - 34f, midY, lx, h * 0.14f)
    }
    drawPath(lens, accent.copy(alpha = 0.18f))
    drawPath(lens, accent, style = Stroke(3.5f))

    val objX = w * 0.16f
    val objTop = midY - h * 0.28f
    val fX = lx + w * 0.18f
    val imgX = w * 0.84f
    val imgBot = midY + h * 0.28f

    arrowLine(ink, Offset(objX, midY), Offset(objX, objTop), 4f)
    // Parallel ray → F → image
    drawLine(sec, Offset(objX, objTop), Offset(lx, objTop), 3f)
    drawLine(sec, Offset(lx, objTop), Offset(lx + (imgX - lx) * p, objTop + (imgBot - objTop) * p), 3f)
    // Optical center ray
    drawLine(accent, Offset(objX, objTop), Offset(objX + (imgX - objX) * p, objTop + (imgBot - objTop) * p), 3f)

    if (p > 0.7f) {
        arrowLine(sec, Offset(imgX, midY), Offset(imgX, imgBot), 4f)
    }
    drawCircle(accent, 5f, Offset(lx - w * 0.18f, midY))
    drawCircle(accent, 5f, Offset(fX, midY))
    dText("F", lx - w * 0.18f, midY + 24f, accent, 18f)
    dText("F", fX, midY + 24f, accent, 18f)
    dText("Object", objX, midY + 24f, ink, 16f, false)
    dText("Image", imgX, midY - 18f, sec, 16f, false)
}

private fun DrawScope.drawMagneticLoop(accent: Color, sec: Color, ink: Color, p: Float) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.54f
    val rx = size.width * 0.28f
    val ry = size.height * 0.16f
    // Loop ellipse
    drawOval(accent, Offset(cx - rx, cy - ry), androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f), style = Stroke(5.5f))
    // Field lines looping vertically through center
    val dash = PathEffect.dashPathEffect(floatArrayOf(9f, 6f))
    drawLine(sec, Offset(cx, cy + size.height * 0.30f), Offset(cx, cy - size.height * 0.36f * p), 4f, pathEffect = dash)
    arrowLine(sec, Offset(cx, cy - size.height * 0.10f), Offset(cx, cy - size.height * 0.38f * p), 4.5f)
    drawOval(sec.copy(alpha = 0.55f * p), Offset(cx - rx * 0.6f, cy - size.height * 0.28f), androidx.compose.ui.geometry.Size(rx * 0.55f, size.height * 0.56f), style = Stroke(2.5f))
    drawOval(sec.copy(alpha = 0.55f * p), Offset(cx + rx * 0.05f, cy - size.height * 0.28f), androidx.compose.ui.geometry.Size(rx * 0.55f, size.height * 0.56f), style = Stroke(2.5f))
    dText("B = μ₀I / 2R", cx, size.height * 0.90f, accent, 21f)
    dText("B⃗", cx + 24f, cy - size.height * 0.32f, sec, 22f)
    dText("I", cx + rx + 20f, cy, accent, 21f)
}

private fun DrawScope.drawIntegrationArea(accent: Color, sec: Color, ink: Color, p: Float) {
    val l = size.width * 0.12f
    val r = size.width * 0.88f
    val b = size.height * 0.78f
    val t = size.height * 0.16f
    drawLine(ink, Offset(l, b), Offset(r, b), 2.5f)
    drawLine(ink, Offset(l, b), Offset(l, t), 2.5f)

    val aX = l + (r - l) * 0.22f
    val bX = l + (r - l) * 0.76f
    val curve = Path()
    val fill = Path()
    val steps = 50
    for (i in 0..steps) {
        val u = i / steps.toFloat()
        val x = l + u * (r - l) * 0.92f
        val y = b - (0.35f + 0.42f * sin(u * PI * 1.15).toFloat()) * (b - t)
        if (i == 0) curve.moveTo(x, y) else curve.lineTo(x, y)
        val clampedEnd = aX + (bX - aX) * p
        if (x in aX..clampedEnd) {
            if (fill.isEmpty) { fill.moveTo(x, b); fill.lineTo(x, y) } else fill.lineTo(x, y)
        }
    }
    if (!fill.isEmpty) {
        fill.lineTo(aX + (bX - aX) * p, b)
        fill.close()
        drawPath(fill, accent.copy(alpha = 0.22f))
    }
    drawPath(curve, accent, style = Stroke(5f, cap = StrokeCap.Round))
    dText("∫ f(x)dx = Area", (aX + bX) / 2f, b - (b - t) * 0.24f, accent, 20f)
    dText("a", aX, b + 24f, sec, 19f)
    dText("b", bX, b + 24f, sec, 19f)
}

private fun DrawScope.drawUnitCircle(accent: Color, sec: Color, ink: Color, p: Float) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.50f
    val r = minOf(size.width, size.height) * 0.34f
    drawLine(ink.copy(alpha = 0.45f), Offset(cx - r * 1.3f, cy), Offset(cx + r * 1.3f, cy), 2f)
    drawLine(ink.copy(alpha = 0.45f), Offset(cx, cy - r * 1.3f), Offset(cx, cy + r * 1.3f), 2f)
    drawCircle(accent, r, Offset(cx, cy), style = Stroke(3.5f))

    val ang = (-42.0 * p) * PI / 180.0
    val px = cx + (r * cos(ang)).toFloat()
    val py = cy + (r * sin(ang)).toFloat()
    drawLine(accent, Offset(cx, cy), Offset(px, py), 4f)
    drawLine(sec, Offset(px, cy), Offset(px, py), 3.5f)
    drawLine(Color(0xFF0A8F69), Offset(cx, cy), Offset(px, cy), 3.5f)
    drawCircle(accent, 7f, Offset(px, py))

    dText("A (All +)", cx + r * 0.52f, cy - r * 0.55f, accent, 14f)
    dText("S (sin +)", cx - r * 0.52f, cy - r * 0.55f, ink.copy(alpha = 0.7f), 14f)
    dText("T (tan +)", cx - r * 0.52f, cy + r * 0.58f, ink.copy(alpha = 0.7f), 14f)
    dText("C (cos +)", cx + r * 0.52f, cy + r * 0.58f, ink.copy(alpha = 0.7f), 14f)
}

private fun DrawScope.drawVectorCross(accent: Color, sec: Color, ink: Color, p: Float) {
    val o = Offset(size.width * 0.34f, size.height * 0.74f)
    val a = Offset(size.width * 0.72f, size.height * 0.70f)
    val b = Offset(size.width * 0.50f, size.height * 0.50f)
    val c = Offset(a.x + (b.x - o.x), a.y + (b.y - o.y))
    val area = Path().apply { moveTo(o.x, o.y); lineTo(a.x, a.y); lineTo(c.x, c.y); lineTo(b.x, b.y); close() }
    drawPath(area, accent.copy(alpha = 0.16f * p))
    arrowLine(accent, o, a, 4.5f)
    arrowLine(Color(0xFF0A8F69), o, b, 4.5f)
    val nEnd = Offset(o.x, o.y - size.height * 0.52f * p)
    arrowLine(sec, o, nEnd, 5f)
    dText("a⃗", a.x + 18f, a.y, accent, 22f)
    dText("b⃗", b.x - 18f, b.y - 8f, Color(0xFF0A8F69), 22f)
    dText("a⃗ × b⃗  (Area)", o.x + 56f, nEnd.y + 6f, sec, 20f)
}

private fun DrawScope.drawCarnotPv(accent: Color, sec: Color, ink: Color, p: Float) {
    val l = size.width * 0.14f
    val r = size.width * 0.88f
    val t = size.height * 0.14f
    val b = size.height * 0.82f
    drawLine(ink, Offset(l, b), Offset(r, b), 2.5f)
    drawLine(ink, Offset(l, b), Offset(l, t), 2.5f)

    val p1 = Offset(l + (r - l) * 0.18f, t + (b - t) * 0.16f)
    val p2 = Offset(l + (r - l) * 0.54f, t + (b - t) * 0.38f)
    val p3 = Offset(l + (r - l) * 0.78f, t + (b - t) * 0.78f)
    val p4 = Offset(l + (r - l) * 0.34f, t + (b - t) * 0.62f)
    val cycle = Path().apply {
        moveTo(p1.x, p1.y)
        quadraticTo(l + (r - l) * 0.36f, t + (b - t) * 0.24f, p2.x, p2.y)
        quadraticTo(l + (r - l) * 0.64f, t + (b - t) * 0.62f, p3.x, p3.y)
        quadraticTo(l + (r - l) * 0.54f, t + (b - t) * 0.72f, p4.x, p4.y)
        quadraticTo(l + (r - l) * 0.24f, t + (b - t) * 0.42f, p1.x, p1.y)
        close()
    }
    drawPath(cycle, accent.copy(alpha = 0.20f * p))
    drawPath(cycle, accent, style = Stroke(4.5f, cap = StrokeCap.Round))
    dText("W_net = Area", (p1.x + p3.x) / 2f, (p1.y + p3.y) / 2f, accent, 18f)
    dText("T_H (hot)", p2.x + 12f, p2.y - 20f, sec, 17f)
    dText("T_C (cold)", p3.x - 16f, p3.y + 22f, ink.copy(alpha = 0.7f), 17f)
    dText("P", l - 16f, t + 10f, ink, 19f)
    dText("V", r - 12f, b + 24f, ink, 19f)
}
