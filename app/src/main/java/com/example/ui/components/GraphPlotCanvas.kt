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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sin

/**
 * Clean, labeled physics/chemistry/mathematics graph renderer built with native Compose Canvas
 * and smooth PathMeasure drawing entrance animations.
 */
@Composable
fun GraphPlotCanvas(
    visualKey: String,
    accentColor: Color,
    secondaryColor: Color,
    axisColor: Color,
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    var started by remember(visualKey, animate) { mutableStateOf(!animate) }
    LaunchedEffect(visualKey, animate) {
        if (animate) started = true
    }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
        label = "graph_draw_progress"
    )

    Canvas(modifier = modifier) {
        val pad = 38f
        val left = pad
        val right = size.width - pad * 0.7f
        val top = pad * 0.65f
        val bottom = size.height - pad
        val w = (right - left).coerceAtLeast(10f)
        val h = (bottom - top).coerceAtLeast(10f)

        // Subtle engineering grid
        val gridColor = axisColor.copy(alpha = 0.12f)
        for (i in 1..4) {
            val gx = left + w * i / 4f
            val gy = top + h * i / 4f
            drawLine(gridColor, Offset(gx, top), Offset(gx, bottom), strokeWidth = 1f)
            drawLine(gridColor, Offset(left, gy), Offset(right, gy), strokeWidth = 1f)
        }

        when (visualKey) {
            "graph_projectile" -> drawProjectileGraph(left, top, right, bottom, w, h, accentColor, axisColor, progress)
            "graph_shm" -> drawShmGraph(left, top, right, bottom, w, h, accentColor, secondaryColor, axisColor, progress)
            "graph_efield_sphere" -> drawEFieldSphereGraph(left, top, right, bottom, w, h, accentColor, axisColor, progress)
            "graph_photoelectric" -> drawPhotoelectricGraph(left, top, right, bottom, w, h, accentColor, secondaryColor, axisColor, progress)
            "graph_maxwell_boltzmann" -> drawMaxwellGraph(left, top, right, bottom, w, h, accentColor, secondaryColor, axisColor, progress)
            "graph_sincos" -> drawSinCosGraph(left, top, right, bottom, w, h, accentColor, secondaryColor, axisColor, progress)
            "graph_conic_ellipse" -> drawEllipseGraph(left, top, right, bottom, w, h, accentColor, secondaryColor, axisColor, progress)
            "graph_exp_log" -> drawExpLogGraph(left, top, right, bottom, w, h, accentColor, secondaryColor, axisColor, progress)
            else -> drawSinCosGraph(left, top, right, bottom, w, h, accentColor, secondaryColor, axisColor, progress)
        }
    }
}

private fun DrawScope.drawPartialPath(
    path: Path,
    color: Color,
    progress: Float,
    stroke: Stroke
) {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0.01f) return
    if (p >= 0.99f) {
        drawPath(path, color, style = stroke)
        return
    }
    val pm = PathMeasure()
    pm.setPath(path, false)
    val segment = Path()
    pm.getSegment(0f, pm.length * p, segment, true)
    drawPath(segment, color, style = stroke)
}

private fun DrawScope.drawLabel(text: String, x: Float, y: Float, color: Color, sizePx: Float = 22f) {
    if (color.alpha <= 0.02f) return
    val paint = android.graphics.Paint().apply {
        this.color = android.graphics.Color.argb(
            (color.alpha * 255).toInt(),
            (color.red * 255).toInt(),
            (color.green * 255).toInt(),
            (color.blue * 255).toInt()
        )
        textSize = sizePx
        isAntiAlias = true
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
    }
    drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
}

private fun DrawScope.drawAxesFirstQuad(left: Float, top: Float, right: Float, bottom: Float, axis: Color, xLabel: String, yLabel: String) {
    drawLine(axis, Offset(left, bottom), Offset(right, bottom), strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawLine(axis, Offset(left, bottom), Offset(left, top), strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawLabel(xLabel, right - 26f, bottom + 26f, axis.copy(alpha = 0.85f), 20f)
    drawLabel(yLabel, left + 10f, top + 18f, axis.copy(alpha = 0.85f), 20f)
}

private fun DrawScope.drawProjectileGraph(l: Float, t: Float, r: Float, b: Float, w: Float, h: Float, accent: Color, axis: Color, p: Float) {
    drawAxesFirstQuad(l, t, r, b, axis, "x", "y")
    val path = Path()
    for (i in 0..64) {
        val u = i / 64f
        val x = l + u * w * 0.92f
        val y = b - (4f * u * (1f - u)) * h * 0.80f
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPartialPath(path, accent, p, Stroke(width = 5.5f, cap = StrokeCap.Round))
    val peakX = l + 0.5f * w * 0.92f
    val peakY = b - h * 0.80f
    val fade = ((p - 0.45f) / 0.55f).coerceIn(0f, 1f)
    if (fade > 0.05f) {
        drawLine(
            accent.copy(alpha = 0.55f * fade),
            Offset(peakX, b), Offset(peakX, peakY),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
        )
        drawCircle(accent.copy(alpha = fade), radius = 6.5f * fade, center = Offset(peakX, peakY))
        drawLabel("H max", peakX + 10f, peakY + 4f, accent.copy(alpha = fade), 20f)
        drawLabel("R/2", peakX - 14f, b + 24f, accent.copy(alpha = fade), 18f)
    }
}

private fun DrawScope.drawShmGraph(l: Float, t: Float, r: Float, b: Float, w: Float, h: Float, accent: Color, sec: Color, axis: Color, p: Float) {
    val midY = (t + b) / 2f
    drawLine(axis, Offset(l, midY), Offset(r, midY), strokeWidth = 2.2f)
    drawLine(axis, Offset(l, t), Offset(l, b), strokeWidth = 2.2f)
    val xPath = Path()
    val vPath = Path()
    for (i in 0..80) {
        val u = i / 80f
        val angle = u * 2.0 * PI
        val px = l + u * w
        val pyX = midY - (sin(angle) * h * 0.36f).toFloat()
        val pyV = midY - (cos(angle) * h * 0.36f).toFloat()
        if (i == 0) {
            xPath.moveTo(px, pyX)
            vPath.moveTo(px, pyV)
        } else {
            xPath.lineTo(px, pyX)
            vPath.lineTo(px, pyV)
        }
    }
    drawPartialPath(xPath, accent, p, Stroke(width = 5f, cap = StrokeCap.Round))
    drawPartialPath(vPath, sec, ((p - 0.15f) / 0.85f).coerceIn(0f, 1f), Stroke(width = 3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f))))
    val fade = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)
    drawLabel("x(t)", r - 52f, midY - h * 0.25f, accent.copy(alpha = fade), 20f)
    drawLabel("v(t) leads 90°", l + 12f, t + 22f, sec.copy(alpha = fade), 18f)
}

private fun DrawScope.drawEFieldSphereGraph(l: Float, t: Float, r: Float, b: Float, w: Float, h: Float, accent: Color, axis: Color, p: Float) {
    drawAxesFirstQuad(l, t, r, b, axis, "r", "E")
    val rx = l + w * 0.34f
    val peakY = t + h * 0.14f
    val seg1 = (p / 0.35f).coerceIn(0f, 1f)
    drawLine(accent, Offset(l, b), Offset(l + (rx - l) * seg1, b), strokeWidth = 5.5f, cap = StrokeCap.Round)
    val curve = Path()
    for (i in 0..50) {
        val u = i / 50f
        val dist = 1f + u * 2.1f
        val px = rx + u * (r - rx) * 0.96f
        val py = b - (1f / (dist * dist)) * (b - peakY)
        if (i == 0) curve.moveTo(px, py) else curve.lineTo(px, py)
    }
    val seg2 = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
    if (seg2 > 0f) {
        drawLine(
            accent.copy(alpha = 0.5f * seg2), Offset(rx, b), Offset(rx, peakY),
            strokeWidth = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
        )
        drawPartialPath(curve, accent, seg2, Stroke(width = 5.5f, cap = StrokeCap.Round))
        drawCircle(accent.copy(alpha = seg2), radius = 6.5f * seg2, center = Offset(rx, peakY))
    }
    drawLabel("E = 0", l + w * 0.08f, b - 12f, accent.copy(alpha = seg1), 19f)
    drawLabel("r = R", rx - 20f, b + 24f, accent.copy(alpha = seg2), 18f)
    drawLabel("∝ 1/r²", rx + w * 0.25f, peakY + h * 0.22f, accent.copy(alpha = seg2), 19f)
}

private fun DrawScope.drawPhotoelectricGraph(l: Float, t: Float, r: Float, b: Float, w: Float, h: Float, accent: Color, sec: Color, axis: Color, p: Float) {
    val axisY = b - h * 0.25f
    drawLine(axis, Offset(l, axisY), Offset(r, axisY), strokeWidth = 2.2f)
    drawLine(axis, Offset(l, t), Offset(l, b), strokeWidth = 2.2f)
    val v0a = l + w * 0.22f
    val v0b = l + w * 0.44f
    val p1 = Path().apply { moveTo(v0a, axisY); lineTo(r - w * 0.1f, t + h * 0.08f) }
    val p2 = Path().apply { moveTo(v0b, axisY); lineTo(r, t + h * 0.24f) }
    drawPartialPath(p1, accent, p, Stroke(width = 5f, cap = StrokeCap.Round))
    drawPartialPath(p2, sec, ((p - 0.2f) / 0.8f).coerceIn(0f, 1f), Stroke(width = 4.5f, cap = StrokeCap.Round))
    val fade = ((p - 0.45f) / 0.55f).coerceIn(0f, 1f)
    drawLabel("K max", l + 8f, t + 18f, axis, 18f)
    drawLabel("ν", r - 18f, axisY + 24f, axis, 20f)
    drawLabel("ν₀", v0a - 10f, axisY + 24f, accent.copy(alpha = fade), 18f)
    drawLabel("Slope = h", l + w * 0.40f, t + h * 0.20f, accent.copy(alpha = fade), 19f)
}

private fun DrawScope.drawMaxwellGraph(l: Float, t: Float, r: Float, b: Float, w: Float, h: Float, accent: Color, sec: Color, axis: Color, p: Float) {
    drawAxesFirstQuad(l, t, r, b, axis, "v", "f(v)")
    val pLow = Path()
    val pHigh = Path()
    for (i in 0..70) {
        val u = i / 70f
        val x = u * 3.0
        val f1 = x * x * exp(-x * x * 1.1) * 1.55
        val f2 = x * x * exp(-x * x * 0.62) * 0.85
        val px = l + u * w
        val py1 = b - (f1.toFloat() * h * 1.05f)
        val py2 = b - (f2.toFloat() * h * 1.05f)
        if (i == 0) {
            pLow.moveTo(px, py1)
            pHigh.moveTo(px, py2)
        } else {
            pLow.lineTo(px, py1)
            pHigh.lineTo(px, py2)
        }
    }
    drawPartialPath(pLow, accent, p, Stroke(width = 5f, cap = StrokeCap.Round))
    drawPartialPath(pHigh, sec, ((p - 0.18f) / 0.82f).coerceIn(0f, 1f), Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))))
    val fade = ((p - 0.45f) / 0.55f).coerceIn(0f, 1f)
    drawLabel("T₁ (lower)", l + w * 0.18f, t + h * 0.16f, accent.copy(alpha = fade), 19f)
    drawLabel("T₂ > T₁", l + w * 0.52f, t + h * 0.46f, sec.copy(alpha = fade), 19f)
}

private fun DrawScope.drawSinCosGraph(l: Float, t: Float, r: Float, b: Float, w: Float, h: Float, accent: Color, sec: Color, axis: Color, p: Float) {
    val midY = (t + b) / 2f
    drawLine(axis, Offset(l, midY), Offset(r, midY), strokeWidth = 2.2f)
    drawLine(axis, Offset(l, t), Offset(l, b), strokeWidth = 2.2f)
    val sPath = Path()
    val cPath = Path()
    for (i in 0..80) {
        val u = i / 80f
        val angle = u * 2.0 * PI
        val px = l + u * w
        val pys = midY - (sin(angle) * h * 0.36f).toFloat()
        val pyc = midY - (cos(angle) * h * 0.36f).toFloat()
        if (i == 0) {
            sPath.moveTo(px, pys)
            cPath.moveTo(px, pyc)
        } else {
            sPath.lineTo(px, pys)
            cPath.lineTo(px, pyc)
        }
    }
    drawPartialPath(sPath, accent, p, Stroke(width = 5f, cap = StrokeCap.Round))
    drawPartialPath(cPath, sec, ((p - 0.15f) / 0.85f).coerceIn(0f, 1f), Stroke(width = 3.8f, cap = StrokeCap.Round))
    val fade = ((p - 0.45f) / 0.55f).coerceIn(0f, 1f)
    drawLabel("sin x", l + w * 0.20f, t + h * 0.20f, accent.copy(alpha = fade), 19f)
    drawLabel("cos x", r - 56f, t + h * 0.24f, sec.copy(alpha = fade), 19f)
}

private fun DrawScope.drawEllipseGraph(l: Float, t: Float, r: Float, b: Float, w: Float, h: Float, accent: Color, sec: Color, axis: Color, p: Float) {
    val cx = (l + r) / 2f
    val cy = (t + b) / 2f
    drawLine(axis, Offset(l, cy), Offset(r, cy), strokeWidth = 2.2f)
    drawLine(axis, Offset(cx, t), Offset(cx, b), strokeWidth = 2.2f)
    val a = w * 0.42f
    val bAxis = h * 0.34f
    val path = Path()
    for (i in 0..72) {
        val ang = i / 72.0 * 2.0 * PI
        val px = cx + (a * cos(ang)).toFloat()
        val py = cy + (bAxis * sin(ang)).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPartialPath(path, accent, p, Stroke(width = 5f, cap = StrokeCap.Round))
    val fade = ((p - 0.4f) / 0.6f).coerceIn(0f, 1f)
    val cFocus = kotlin.math.sqrt((a * a - bAxis * bAxis).coerceAtLeast(1f))
    drawCircle(sec.copy(alpha = fade), radius = 6.5f * fade, center = Offset(cx - cFocus, cy))
    drawCircle(sec.copy(alpha = fade), radius = 6.5f * fade, center = Offset(cx + cFocus, cy))
    drawLabel("F₁", cx - cFocus - 8f, cy + 26f, sec.copy(alpha = fade), 18f)
    drawLabel("F₂", cx + cFocus - 8f, cy + 26f, sec.copy(alpha = fade), 18f)
    drawLabel("a", cx + a * 0.5f, cy - 10f, accent.copy(alpha = fade), 18f)
}

private fun DrawScope.drawExpLogGraph(l: Float, t: Float, r: Float, b: Float, w: Float, h: Float, accent: Color, sec: Color, axis: Color, p: Float) {
    val cx = l + w * 0.42f
    val cy = t + h * 0.58f
    drawLine(axis, Offset(l, cy), Offset(r, cy), strokeWidth = 2.2f)
    drawLine(axis, Offset(cx, t), Offset(cx, b), strokeWidth = 2.2f)
    drawLine(
        axis.copy(alpha = 0.4f),
        Offset(l + w * 0.1f, b), Offset(r - w * 0.12f, t + h * 0.06f),
        strokeWidth = 2f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
    )
    val scale = minOf(w, h) * 0.17f
    val expPath = Path()
    for (i in 0..60) {
        val x = -2.0 + i / 60.0 * 3.6
        val y = exp(x)
        val px = cx + (x * scale).toFloat()
        val py = cy - (y * scale).toFloat()
        if (py in t..b && px in l..r) {
            if (expPath.isEmpty) expPath.moveTo(px, py) else expPath.lineTo(px, py)
        }
    }
    val logPath = Path()
    for (i in 1..60) {
        val x = i / 60.0 * 3.5
        val y = ln(x)
        val px = cx + (x * scale).toFloat()
        val py = cy - (y * scale).toFloat()
        if (py in t..b && px in l..r) {
            if (logPath.isEmpty) logPath.moveTo(px, py) else logPath.lineTo(px, py)
        }
    }
    drawPartialPath(expPath, accent, p, Stroke(width = 5f, cap = StrokeCap.Round))
    drawPartialPath(logPath, sec, ((p - 0.18f) / 0.82f).coerceIn(0f, 1f), Stroke(width = 4.5f, cap = StrokeCap.Round))
    val fade = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)
    drawLabel("eˣ", cx + scale * 0.6f, t + 26f, accent.copy(alpha = fade), 19f)
    drawLabel("ln x", r - 52f, cy - scale * 0.8f, sec.copy(alpha = fade), 19f)
}

