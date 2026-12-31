package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.seed.ReactionEdge
import com.example.data.seed.ReactionFlowchart
import com.example.data.seed.ReactionNode
import com.example.ui.theme.NeuTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Draws crisp skeletal molecular formulas for organic functional groups & aromatic compounds.
 */
@Composable
fun OrganicMoleculeCanvas(
    molKey: String,
    accentColor: Color,
    inkColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawOrganicMolecule(
            molKey = molKey,
            cx = size.width / 2f,
            cy = size.height / 2f,
            r = minOf(size.width, size.height) * 0.31f,
            accent = accentColor,
            ink = inkColor
        )
    }
}

private fun DrawScope.chemText(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    sizePx: Float,
    bold: Boolean = true,
    align: android.graphics.Paint.Align = android.graphics.Paint.Align.CENTER
) {
    val paint = android.graphics.Paint().apply {
        this.color = android.graphics.Color.argb(
            (color.alpha * 255).toInt(),
            (color.red * 255).toInt(),
            (color.green * 255).toInt(),
            (color.blue * 255).toInt()
        )
        textSize = sizePx
        textAlign = align
        isAntiAlias = true
        typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.SANS_SERIF,
            if (bold) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
        )
    }
    drawContext.canvas.nativeCanvas.drawText(text, x, y + sizePx * 0.34f, paint)
}

private fun DrawScope.drawAromaticRing(
    cx: Float,
    cy: Float,
    r: Float,
    accent: Color,
    ink: Color,
    substituent: String? = null
) {
    val shiftY = if (substituent != null) cy + r * 0.22f else cy
    val pts = (0..5).map { i ->
        val angle = (-90.0 + i * 60.0) * PI / 180.0
        Offset(cx + (r * cos(angle)).toFloat(), shiftY + (r * sin(angle)).toFloat())
    }
    val w = (r * 0.09f).coerceIn(2.2f, 5f)
    for (i in 0..5) {
        drawLine(ink, pts[i], pts[(i + 1) % 6], strokeWidth = w, cap = StrokeCap.Round)
    }
    drawCircle(
        color = accent,
        radius = r * 0.56f,
        center = Offset(cx, shiftY),
        style = Stroke(width = w * 0.85f)
    )
    if (substituent != null) {
        val top = pts[0]
        val end = Offset(top.x, top.y - r * 0.65f)
        drawLine(ink, top, Offset(end.x, end.y + r * 0.20f), strokeWidth = w, cap = StrokeCap.Round)
        chemText(substituent, end.x, end.y - r * 0.05f, accent, (r * 0.48f).coerceIn(13f, 34f))
    }
}

private fun DrawScope.drawOrganicMolecule(
    molKey: String,
    cx: Float,
    cy: Float,
    r: Float,
    accent: Color,
    ink: Color
) {
    val w = (r * 0.10f).coerceIn(2.4f, 5.2f)
    val labelSize = (r * 0.48f).coerceIn(13f, 34f)
    when (molKey.lowercase()) {
        "benzene" -> drawAromaticRing(cx, cy, r, accent, ink, null)
        "phenol" -> drawAromaticRing(cx, cy, r * 0.92f, accent, ink, "OH")
        "chlorobenzene" -> drawAromaticRing(cx, cy, r * 0.92f, accent, ink, "Cl")
        "nitro" -> drawAromaticRing(cx, cy, r * 0.90f, accent, ink, "NO₂")
        "amine" -> drawAromaticRing(cx, cy, r * 0.90f, accent, ink, "NH₂")
        "alcohol" -> {
            val p1 = Offset(cx - r * 0.95f, cy + r * 0.35f)
            val p2 = Offset(cx - r * 0.25f, cy - r * 0.15f)
            val p3 = Offset(cx + r * 0.42f, cy + r * 0.28f)
            drawLine(ink, p1, p2, w, cap = StrokeCap.Round)
            drawLine(ink, p2, p3, w, cap = StrokeCap.Round)
            chemText("R", p1.x - r * 0.25f, p1.y + r * 0.05f, ink, labelSize)
            chemText("OH", p3.x + r * 0.36f, p3.y - r * 0.06f, accent, labelSize)
        }
        "aldehyde" -> {
            val rPt = Offset(cx - r * 0.85f, cy + r * 0.35f)
            val cPt = Offset(cx - r * 0.05f, cy + r * 0.05f)
            val oTop = Offset(cx - r * 0.05f, cy - r * 0.72f)
            val hPt = Offset(cx + r * 0.70f, cy + r * 0.35f)
            drawLine(ink, rPt, cPt, w, cap = StrokeCap.Round)
            drawLine(accent, Offset(cPt.x - w * 1.1f, cPt.y), Offset(oTop.x - w * 1.1f, oTop.y + r * 0.22f), w, cap = StrokeCap.Round)
            drawLine(accent, Offset(cPt.x + w * 1.1f, cPt.y), Offset(oTop.x + w * 1.1f, oTop.y + r * 0.22f), w, cap = StrokeCap.Round)
            drawLine(ink, cPt, hPt, w, cap = StrokeCap.Round)
            chemText("R", rPt.x - r * 0.24f, rPt.y, ink, labelSize)
            chemText("O", oTop.x, oTop.y, accent, labelSize)
            chemText("H", hPt.x + r * 0.24f, hPt.y, ink, labelSize)
        }
        "ketone" -> {
            val lPt = Offset(cx - r * 0.82f, cy + r * 0.38f)
            val cPt = Offset(cx, cy + r * 0.04f)
            val oTop = Offset(cx, cy - r * 0.75f)
            val rPt = Offset(cx + r * 0.82f, cy + r * 0.38f)
            drawLine(ink, lPt, cPt, w, cap = StrokeCap.Round)
            drawLine(accent, Offset(cPt.x - w * 1.1f, cPt.y), Offset(oTop.x - w * 1.1f, oTop.y + r * 0.22f), w, cap = StrokeCap.Round)
            drawLine(accent, Offset(cPt.x + w * 1.1f, cPt.y), Offset(oTop.x + w * 1.1f, oTop.y + r * 0.22f), w, cap = StrokeCap.Round)
            drawLine(ink, cPt, rPt, w, cap = StrokeCap.Round)
            chemText("R", lPt.x - r * 0.22f, lPt.y, ink, labelSize)
            chemText("O", oTop.x, oTop.y, accent, labelSize)
            chemText("R'", rPt.x + r * 0.24f, rPt.y, ink, labelSize)
        }
        "acid" -> {
            val lPt = Offset(cx - r * 0.85f, cy + r * 0.35f)
            val cPt = Offset(cx - r * 0.10f, cy + r * 0.05f)
            val oTop = Offset(cx - r * 0.10f, cy - r * 0.72f)
            val ohPt = Offset(cx + r * 0.62f, cy + r * 0.35f)
            drawLine(ink, lPt, cPt, w, cap = StrokeCap.Round)
            drawLine(accent, Offset(cPt.x - w * 1.1f, cPt.y), Offset(oTop.x - w * 1.1f, oTop.y + r * 0.22f), w, cap = StrokeCap.Round)
            drawLine(accent, Offset(cPt.x + w * 1.1f, cPt.y), Offset(oTop.x + w * 1.1f, oTop.y + r * 0.22f), w, cap = StrokeCap.Round)
            drawLine(accent, cPt, ohPt, w, cap = StrokeCap.Round)
            chemText("R", lPt.x - r * 0.22f, lPt.y, ink, labelSize)
            chemText("O", oTop.x, oTop.y, accent, labelSize)
            chemText("OH", ohPt.x + r * 0.36f, ohPt.y, accent, labelSize)
        }
        "ester" -> {
            val lPt = Offset(cx - r * 0.88f, cy + r * 0.35f)
            val cPt = Offset(cx - r * 0.15f, cy + r * 0.05f)
            val oTop = Offset(cx - r * 0.15f, cy - r * 0.70f)
            val oRight = Offset(cx + r * 0.45f, cy + r * 0.32f)
            drawLine(ink, lPt, cPt, w, cap = StrokeCap.Round)
            drawLine(accent, Offset(cPt.x - w * 1.1f, cPt.y), Offset(oTop.x - w * 1.1f, oTop.y + r * 0.20f), w, cap = StrokeCap.Round)
            drawLine(accent, Offset(cPt.x + w * 1.1f, cPt.y), Offset(oTop.x + w * 1.1f, oTop.y + r * 0.20f), w, cap = StrokeCap.Round)
            drawLine(accent, cPt, oRight, w, cap = StrokeCap.Round)
            chemText("R", lPt.x - r * 0.20f, lPt.y, ink, labelSize)
            chemText("O", oTop.x, oTop.y, accent, labelSize)
            chemText("OR'", oRight.x + r * 0.40f, oRight.y, accent, labelSize * 0.92f)
        }
        "amide" -> {
            val lPt = Offset(cx - r * 0.85f, cy + r * 0.35f)
            val cPt = Offset(cx - r * 0.12f, cy + r * 0.05f)
            val oTop = Offset(cx - r * 0.12f, cy - r * 0.70f)
            val nRight = Offset(cx + r * 0.48f, cy + r * 0.32f)
            drawLine(ink, lPt, cPt, w, cap = StrokeCap.Round)
            drawLine(accent, Offset(cPt.x - w * 1.1f, cPt.y), Offset(oTop.x - w * 1.1f, oTop.y + r * 0.20f), w, cap = StrokeCap.Round)
            drawLine(accent, Offset(cPt.x + w * 1.1f, cPt.y), Offset(oTop.x + w * 1.1f, oTop.y + r * 0.20f), w, cap = StrokeCap.Round)
            drawLine(accent, cPt, nRight, w, cap = StrokeCap.Round)
            chemText("R", lPt.x - r * 0.20f, lPt.y, ink, labelSize)
            chemText("O", oTop.x, oTop.y, accent, labelSize)
            chemText("NH₂", nRight.x + r * 0.44f, nRight.y, accent, labelSize * 0.92f)
        }
        "haloalkane" -> {
            val p1 = Offset(cx - r * 0.90f, cy + r * 0.32f)
            val p2 = Offset(cx - r * 0.18f, cy - r * 0.18f)
            val p3 = Offset(cx + r * 0.48f, cy + r * 0.22f)
            drawLine(ink, p1, p2, w, cap = StrokeCap.Round)
            drawLine(accent, p2, p3, w, cap = StrokeCap.Round)
            chemText("R", p1.x - r * 0.22f, p1.y, ink, labelSize)
            chemText("X", p3.x + r * 0.28f, p3.y, accent, labelSize * 1.1f)
        }
        "alkene" -> {
            val lPt = Offset(cx - r * 0.90f, cy + r * 0.30f)
            val c1 = Offset(cx - r * 0.30f, cy - r * 0.08f)
            val c2 = Offset(cx + r * 0.50f, cy - r * 0.08f)
            val rPt = Offset(cx + r * 0.95f, cy + r * 0.32f)
            drawLine(ink, lPt, c1, w, cap = StrokeCap.Round)
            drawLine(accent, Offset(c1.x, c1.y - w * 1.25f), Offset(c2.x, c2.y - w * 1.25f), w, cap = StrokeCap.Round)
            drawLine(accent, Offset(c1.x, c1.y + w * 1.25f), Offset(c2.x, c2.y + w * 1.25f), w, cap = StrokeCap.Round)
            drawLine(ink, c2, rPt, w, cap = StrokeCap.Round)
            chemText("R", lPt.x - r * 0.22f, lPt.y, ink, labelSize)
            chemText("π", (c1.x + c2.x) / 2f, c1.y - r * 0.46f, accent, labelSize * 0.88f)
        }
        else -> drawAromaticRing(cx, cy, r, accent, ink, null)
    }
}

/**
 * Editorial reaction equation banner showing Reactant → Reagent/Conditions → Product
 * with sequential animated arrow entrance.
 */
@Composable
fun ReactionEquationBanner(
    reactantMol: String,
    reactantLabel: String,
    reagent: String,
    conditions: String,
    productMol: String,
    productLabel: String,
    accentColor: Color,
    inkColor: Color,
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    var started by remember(reactantMol, reagent, productMol, animate) { mutableStateOf(!animate) }
    LaunchedEffect(reactantMol, reagent, productMol, animate) {
        if (animate) started = true
    }
    val arrowProgress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "rxn_arrow_progress"
    )

    val neu = NeuTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(neu.insetWell.copy(alpha = if (neu.isDark) 0.72f else 0.78f))
            .border(0.8.dp, accentColor.copy(alpha = 0.20f), RoundedCornerShape(18.dp))
            .padding(horizontal = 10.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Reactant
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OrganicMoleculeCanvas(
                molKey = reactantMol,
                accentColor = accentColor,
                inkColor = inkColor,
                modifier = Modifier.size(width = 86.dp, height = 66.dp)
            )
            Text(
                text = reactantLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = inkColor.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Animated Reaction Arrow + Reagent & Conditions
        Column(
            modifier = Modifier.width(104.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = reagent,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    lineHeight = 12.sp
                ),
                color = accentColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
                val y = size.height / 2f
                val startX = 6f
                val endX = startX + (size.width - 12f) * arrowProgress
                drawLine(accentColor, Offset(startX, y), Offset(endX, y), strokeWidth = 3.5f, cap = StrokeCap.Round)
                if (arrowProgress > 0.72f) {
                    val head = 9f * ((arrowProgress - 0.72f) / 0.28f)
                    val p = Path().apply {
                        moveTo(endX - head, y - head * 0.7f)
                        lineTo(endX, y)
                        lineTo(endX - head, y + head * 0.7f)
                    }
                    drawPath(p, accentColor, style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
            if (conditions.isNotBlank()) {
                Text(
                    text = conditions,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = neu.textMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Product
        Column(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer {
                    alpha = 0.25f + 0.75f * arrowProgress
                    scaleX = 0.92f + 0.08f * arrowProgress
                    scaleY = 0.92f + 0.08f * arrowProgress
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OrganicMoleculeCanvas(
                molKey = productMol,
                accentColor = neu.rememberAccent,
                inkColor = inkColor,
                modifier = Modifier.size(width = 86.dp, height = 66.dp)
            )
            Text(
                text = productLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = inkColor,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Interactive zoomable & pannable Organic Reaction Flowchart map.
 * Tap any molecular node or reagent arrow badge to inspect details, conditions & JEE mistakes.
 */
@Composable
fun InteractiveFlowchartCanvas(
    flowchart: ReactionFlowchart,
    accentColor: Color,
    isHindi: Boolean,
    selectedNodeId: String?,
    selectedEdge: ReactionEdge?,
    onNodeTap: (ReactionNode) -> Unit,
    onEdgeTap: (ReactionEdge) -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = NeuTheme.colors
    var scale by remember(flowchart.id) { mutableFloatStateOf(1f) }
    var panX by remember(flowchart.id) { mutableFloatStateOf(0f) }
    var panY by remember(flowchart.id) { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(neu.surface)
            .border(1.dp, neu.divider, RoundedCornerShape(22.dp))
            .pointerInput(flowchart.id) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(0.85f, 2.5f)
                    scale = newScale
                    panX = (panX + pan.x).coerceIn(-420f, 420f)
                    panY = (panY + pan.y).coerceIn(-360f, 360f)
                }
            }
    ) {
        val density = LocalDensity.current
        val boxW = with(density) { maxWidth.toPx() }
        val boxH = with(density) { maxHeight.toPx() }
        val nodeById = remember(flowchart) { flowchart.nodes.associateBy { it.id } }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = panX
                    translationY = panY
                }
        ) {
            // Subtle dot grid + directed arrows
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dotColor = neu.divider.copy(alpha = 0.65f)
                val step = 42f
                var gx = step
                while (gx < size.width) {
                    var gy = step
                    while (gy < size.height) {
                        drawCircle(dotColor, radius = 1.6f, center = Offset(gx, gy))
                        gy += step
                    }
                    gx += step
                }

                flowchart.edges.forEach { edge ->
                    val from = nodeById[edge.fromId] ?: return@forEach
                    val to = nodeById[edge.toId] ?: return@forEach
                    val p1 = Offset(from.nx * size.width, from.ny * size.height)
                    val p2 = Offset(to.nx * size.width, to.ny * size.height)
                    val dx = p2.x - p1.x
                    val dy = p2.y - p1.y
                    val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                    val ux = dx / dist
                    val uy = dy / dist
                    val start = Offset(p1.x + ux * 68f, p1.y + uy * 56f)
                    val end = Offset(p2.x - ux * 68f, p2.y - uy * 56f)
                    val isSelected = selectedEdge == edge
                    val strokeColor = if (isSelected) neu.streakAccent else accentColor.copy(alpha = 0.72f)
                    drawLine(strokeColor, start, end, strokeWidth = if (isSelected) 5.5f else 3.2f, cap = StrokeCap.Round)

                    // Arrowhead
                    val angle = atan2(dy, dx)
                    val len = 14f
                    val a1 = Offset(end.x - len * cos(angle - 0.45f), end.y - len * sin(angle - 0.45f))
                    val a2 = Offset(end.x - len * cos(angle + 0.45f), end.y - len * sin(angle + 0.45f))
                    val arrow = Path().apply { moveTo(a1.x, a1.y); lineTo(end.x, end.y); lineTo(a2.x, a2.y) }
                    drawPath(arrow, strokeColor, style = Stroke(width = if (isSelected) 5.5f else 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }

            // Interactive edge reagent pills
            flowchart.edges.forEach { edge ->
                val from = nodeById[edge.fromId] ?: return@forEach
                val to = nodeById[edge.toId] ?: return@forEach
                val midX = ((from.nx + to.nx) / 2f) * boxW
                val midY = ((from.ny + to.ny) / 2f) * boxH
                val isSelected = selectedEdge == edge
                val pillW = with(density) { 86.dp.toPx() }
                val pillH = with(density) { 26.dp.toPx() }
                Box(
                    modifier = Modifier
                        .offset { IntOffset((midX - pillW / 2f).roundToInt(), (midY - pillH / 2f).roundToInt()) }
                        .width(86.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) neu.streakAccent else neu.base.copy(alpha = 0.94f))
                        .border(
                            width = if (isSelected) 1.5.dp else 0.9.dp,
                            color = if (isSelected) neu.streakAccent else accentColor.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onEdgeTap(edge) }
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = edge.reagent.split(" ").take(2).joinToString(" "),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.8.sp, fontWeight = FontWeight.Bold),
                        color = if (isSelected) Color.White else accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Interactive molecular nodes
            flowchart.nodes.forEach { node ->
                val nodeW = 92.dp
                val nodeH = 78.dp
                val nwPx = with(density) { nodeW.toPx() }
                val nhPx = with(density) { nodeH.toPx() }
                val isSelected = selectedNodeId == node.id
                Column(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (node.nx * boxW - nwPx / 2f).roundToInt(),
                                (node.ny * boxH - nhPx / 2f).roundToInt()
                            )
                        }
                        .size(width = nodeW, height = nodeH)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) accentColor.copy(alpha = 0.14f) else neu.surface)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) accentColor else neu.divider,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onNodeTap(node) }
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    OrganicMoleculeCanvas(
                        molKey = node.molKey,
                        accentColor = accentColor,
                        inkColor = neu.textPrimary,
                        modifier = Modifier.size(width = 64.dp, height = 40.dp)
                    )
                    Text(
                        text = node.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.2.sp, fontWeight = FontWeight.Bold),
                        color = if (isSelected) accentColor else neu.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = node.formula,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.2.sp),
                        color = neu.textMuted,
                        maxLines = 1
                    )
                }
            }
        }

        // Subtle zoom hint + reset button
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (isHindi) "ज़ूम / टैप करें" else "Pinch · Pan · Tap",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = neu.textMuted,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(neu.base.copy(alpha = 0.85f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            if (scale != 1f || panX != 0f || panY != 0f) {
                IconButton(
                    onClick = { scale = 1f; panX = 0f; panY = 0f },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(neu.base.copy(alpha = 0.90f))
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset zoom", tint = accentColor, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

/**
 * Inorganic Chemistry animated scientific canvases: Periodic trends, CFT splitting, Salt flame colors.
 */
@Composable
fun InorganicVisualCanvas(
    canvasKey: String,
    accentColor: Color,
    secondaryColor: Color,
    inkColor: Color,
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    if (canvasKey == "chem_tetrahedral") {
        ChemStructureCanvas(
            visualKey = "chem_tetrahedral",
            accentColor = accentColor,
            inkColor = inkColor,
            modifier = modifier,
            interactiveZoom = true
        )
        return
    }

    var started by remember(canvasKey) { mutableStateOf(false) }
    LaunchedEffect(canvasKey) { started = true }
    val p by animateFloatAsState(if (started) 1f else 0f, tween(680, easing = FastOutSlowInEasing), label = "inorg_anim")

    Canvas(modifier = modifier) {
        when (canvasKey) {
            "chem_lab_periodic" -> drawPeriodicTrends(accentColor, secondaryColor, inkColor, isHindi, p)
            "chem_lab_cft" -> drawCftSplitting(accentColor, secondaryColor, inkColor, p)
            "chem_lab_salt" -> drawSaltFlameChart(inkColor, p)
            else -> drawCftSplitting(accentColor, secondaryColor, inkColor, p)
        }
    }
}

private fun DrawScope.drawPeriodicTrends(accent: Color, secondary: Color, ink: Color, isHindi: Boolean, p: Float) {
    val w = size.width
    val h = size.height
    val cols = 8
    val rows = 4
    val padX = w * 0.14f
    val padTop = h * 0.22f
    val cellW = (w - padX * 1.5f) / cols
    val cellH = (h - padTop * 1.9f) / rows

    // Simplified mini periodic block cells
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            if (r == 0 && c in 1..6) continue
            val isException = (r == 1 && (c == 1 || c == 2 || c == 4 || c == 5)) || (r == 2 && c == 6)
            val fill = when {
                isException -> secondary.copy(alpha = 0.28f * p)
                c <= 1 -> accent.copy(alpha = 0.14f * p)
                else -> ink.copy(alpha = 0.08f * p)
            }
            val x = padX + c * cellW + 3f
            val y = padTop + r * cellH + 3f
            drawRoundRect(fill, Offset(x, y), Size(cellW - 6f, cellH - 6f), CornerRadius(6f, 6f))
            if (isException) {
                drawRoundRect(secondary.copy(alpha = 0.85f * p), Offset(x, y), Size(cellW - 6f, cellH - 6f), CornerRadius(6f, 6f), style = Stroke(2f))
            }
        }
    }
    // Label key exception elements
    chemText("Be", padX + 1.5f * cellW, padTop + 1.5f * cellH, secondary, 18f)
    chemText("B", padX + 2.5f * cellW, padTop + 1.5f * cellH, secondary, 18f)
    chemText("N", padX + 4.5f * cellW, padTop + 1.5f * cellH, secondary, 18f)
    chemText("O", padX + 5.5f * cellW, padTop + 1.5f * cellH, secondary, 18f)
    chemText("Cl", padX + 6.5f * cellW, padTop + 2.5f * cellH, secondary, 18f)

    // Top horizontal arrow: IE, EN, EA increase →
    val arrowEnd = padX + (w - padX * 1.5f) * p
    drawLine(accent, Offset(padX, padTop - 22f), Offset(arrowEnd, padTop - 22f), 4f, StrokeCap.Round)
    chemText(if (isHindi) "IE₁, EN, EA बढ़ते हैं →" else "IE₁, EN, EA increase →", w * 0.54f, padTop - 44f, accent, 20f)

    // Left vertical arrow: Atomic Radius increases ↓
    val vEnd = padTop + (rows * cellH) * p
    drawLine(secondary, Offset(padX - 24f, padTop), Offset(padX - 24f, vEnd), 4f, StrokeCap.Round)
    chemText("R↑", padX - 26f, vEnd + 22f, secondary, 19f)

    // Bottom legend
    chemText("Be > B (IE₁)   •   N > O (IE₁)   •   Cl > F (EA)", w * 0.52f, h - 22f, secondary, 18f)
}

private fun DrawScope.drawCftSplitting(accent: Color, secondary: Color, ink: Color, p: Float) {
    val w = size.width
    val h = size.height
    val midY = h * 0.48f
    val dashed = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))

    // Left side: Octahedral
    val octX = w * 0.28f
    drawLine(ink.copy(alpha = 0.35f), Offset(w * 0.08f, midY), Offset(w * 0.48f, midY), 1.8f, pathEffect = dashed)
    val egY = midY - h * 0.24f * p
    val t2gY = midY + h * 0.16f * p
    // 2 e_g orbitals
    drawLine(secondary, Offset(octX - 58f, egY), Offset(octX - 10f, egY), 5.5f, StrokeCap.Round)
    drawLine(secondary, Offset(octX + 10f, egY), Offset(octX + 58f, egY), 5.5f, StrokeCap.Round)
    // 3 t_2g orbitals
    drawLine(accent, Offset(octX - 78f, t2gY), Offset(octX - 34f, t2gY), 5.5f, StrokeCap.Round)
    drawLine(accent, Offset(octX - 22f, t2gY), Offset(octX + 22f, t2gY), 5.5f, StrokeCap.Round)
    drawLine(accent, Offset(octX + 34f, t2gY), Offset(octX + 78f, t2gY), 5.5f, StrokeCap.Round)
    // Vertical delta arrow
    drawLine(ink.copy(alpha = 0.65f), Offset(w * 0.09f, egY), Offset(w * 0.09f, t2gY), 2.5f)
    chemText("Δ₀", w * 0.09f, midY, ink, 20f)
    chemText("e_g (+0.6Δ₀)", octX, egY - 24f, secondary, 18f)
    chemText("t₂g (−0.4Δ₀)", octX, t2gY + 26f, accent, 18f)
    chemText("Octahedral", octX, h - 24f, ink, 20f)

    // Divider
    drawLine(ink.copy(alpha = 0.20f), Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.86f), 2f)

    // Right side: Tetrahedral (inverted & smaller gap ≈ 4/9 Δ₀)
    val tetX = w * 0.74f
    drawLine(ink.copy(alpha = 0.35f), Offset(w * 0.54f, midY), Offset(w * 0.94f, midY), 1.8f, pathEffect = dashed)
    val t2Y = midY - h * 0.11f * p
    val eY = midY + h * 0.15f * p
    // 3 t_2 orbitals above
    drawLine(secondary, Offset(tetX - 72f, t2Y), Offset(tetX - 30f, t2Y), 5.5f, StrokeCap.Round)
    drawLine(secondary, Offset(tetX - 21f, t2Y), Offset(tetX + 21f, t2Y), 5.5f, StrokeCap.Round)
    drawLine(secondary, Offset(tetX + 30f, t2Y), Offset(tetX + 72f, t2Y), 5.5f, StrokeCap.Round)
    // 2 e orbitals below
    drawLine(accent, Offset(tetX - 50f, eY), Offset(tetX - 8f, eY), 5.5f, StrokeCap.Round)
    drawLine(accent, Offset(tetX + 8f, eY), Offset(tetX + 50f, eY), 5.5f, StrokeCap.Round)
    chemText("t₂ (+0.4Δt)", tetX, t2Y - 24f, secondary, 18f)
    chemText("e (−0.6Δt)", tetX, eY + 26f, accent, 18f)
    chemText("Tetrahedral  (Δt ≈ 4/9 Δ₀)", tetX, h - 24f, ink, 17f)
}

private fun DrawScope.drawSaltFlameChart(ink: Color, p: Float) {
    val swatches = listOf(
        Triple("Na⁺", "Golden", Color(0xFFF59E0B)),
        Triple("K⁺", "Lilac", Color(0xFFA78BFA)),
        Triple("Ca²⁺", "Brick Red", Color(0xFFEA580C)),
        Triple("Sr²⁺", "Crimson", Color(0xFFDC2626)),
        Triple("Ba²⁺", "Apple Grn", Color(0xFF65A30D)),
        Triple("Cu²⁺", "Blue-Grn", Color(0xFF0D9488))
    )
    val cols = 3
    val padX = 24f
    val padY = 26f
    val cellW = (size.width - padX * 2f) / cols
    val cellH = (size.height - padY * 2f) / 2f

    swatches.forEachIndexed { idx, (ion, name, color) ->
        val c = idx % cols
        val r = idx / cols
        val x = padX + c * cellW + 8f
        val y = padY + r * cellH + 8f
        val bw = cellW - 16f
        val bh = cellH - 16f
        drawRoundRect(
            color = color.copy(alpha = 0.22f * p),
            topLeft = Offset(x, y),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(18f, 18f)
        )
        drawCircle(color.copy(alpha = 0.92f * p), radius = minOf(bw, bh) * 0.22f * p, center = Offset(x + bw / 2f, y + bh * 0.36f))
        chemText(ion, x + bw / 2f, y + bh * 0.68f, ink, 22f)
        chemText(name, x + bw / 2f, y + bh * 0.87f, ink.copy(alpha = 0.72f), 16f, bold = false)
    }
}

/**
 * Physical Chemistry animated scientific canvases: Daniell cell (live flowing e⁻!) & kinetics plots.
 */
@Composable
fun PhysicalVisualCanvas(
    canvasKey: String,
    accentColor: Color,
    secondaryColor: Color,
    inkColor: Color,
    modifier: Modifier = Modifier
) {
    when (canvasKey) {
        "graph_maxwell_boltzmann" -> {
            GraphPlotCanvas("graph_maxwell_boltzmann", accentColor, secondaryColor, inkColor, modifier)
            return
        }
        "diagram_carnot_pv" -> {
            PhysicsMathDiagramCanvas("diagram_carnot_pv", accentColor, secondaryColor, inkColor, modifier)
            return
        }
    }

    if (canvasKey == "chem_lab_daniell") {
        val infinite = rememberInfiniteTransition(label = "electron_flow")
        val ePhase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
            label = "e_dot"
        )
        Canvas(modifier = modifier) {
            drawDaniellCell(accentColor, secondaryColor, inkColor, ePhase)
        }
    } else {
        var started by remember(canvasKey) { mutableStateOf(false) }
        LaunchedEffect(canvasKey) { started = true }
        val p by animateFloatAsState(if (started) 1f else 0f, tween(700, easing = FastOutSlowInEasing), label = "kin_p")
        Canvas(modifier = modifier) {
            drawKineticsTriplePlot(accentColor, secondaryColor, inkColor, p)
        }
    }
}

private fun DrawScope.drawDaniellCell(accent: Color, secondary: Color, ink: Color, ePhase: Float) {
    val w = size.width
    val h = size.height
    val beakerTop = h * 0.42f
    val beakerBottom = h * 0.86f
    val bW = w * 0.30f
    val leftB = w * 0.11f
    val rightB = w - w * 0.11f - bW

    // Beaker liquids
    drawRoundRect(accent.copy(alpha = 0.16f), Offset(leftB + 4f, beakerTop + 18f), Size(bW - 8f, beakerBottom - beakerTop - 22f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFF0EA5E9).copy(alpha = 0.22f), Offset(rightB + 4f, beakerTop + 18f), Size(bW - 8f, beakerBottom - beakerTop - 22f), CornerRadius(12f, 12f))

    // Beaker outlines
    drawRoundRect(ink.copy(alpha = 0.70f), Offset(leftB, beakerTop), Size(bW, beakerBottom - beakerTop), CornerRadius(12f, 12f), style = Stroke(3f))
    drawRoundRect(ink.copy(alpha = 0.70f), Offset(rightB, beakerTop), Size(bW, beakerBottom - beakerTop), CornerRadius(12f, 12f), style = Stroke(3f))

    // Electrodes
    val znX = leftB + bW * 0.28f
    val cuX = rightB + bW * 0.72f
    drawRoundRect(Color(0xFF64748B), Offset(znX - 10f, h * 0.28f), Size(20f, beakerBottom - h * 0.34f), CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFFD97706), Offset(cuX - 10f, h * 0.28f), Size(20f, beakerBottom - h * 0.34f), CornerRadius(4f, 4f))

    // Salt bridge (U-tube)
    val bridgePath = Path().apply {
        moveTo(leftB + bW * 0.78f, beakerTop + 56f)
        lineTo(leftB + bW * 0.78f, h * 0.32f)
        lineTo(rightB + bW * 0.22f, h * 0.32f)
        lineTo(rightB + bW * 0.22f, beakerTop + 56f)
    }
    drawPath(bridgePath, secondary.copy(alpha = 0.85f), style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(bridgePath, Color.White.copy(alpha = 0.35f), style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // External wire + Voltmeter
    val wireY = h * 0.14f
    drawLine(ink, Offset(znX, h * 0.28f), Offset(znX, wireY), 3.5f)
    drawLine(ink, Offset(znX, wireY), Offset(cuX, wireY), 3.5f)
    drawLine(ink, Offset(cuX, wireY), Offset(cuX, h * 0.28f), 3.5f)
    drawCircle(ink.copy(alpha = 0.10f), radius = 26f, center = Offset(w / 2f, wireY))
    drawCircle(accent, radius = 26f, center = Offset(w / 2f, wireY), style = Stroke(3f))
    chemText("1.10V", w / 2f, wireY, accent, 15f)

    // Animated flowing electrons along wire (Zn → Cu)
    for (i in 0..2) {
        val f = (ePhase + i / 3f) % 1f
        val ex = znX + (cuX - znX) * f
        drawCircle(secondary, radius = 6f, center = Offset(ex, wireY))
    }
    chemText("e⁻ flow →", w / 2f, wireY - 34f, secondary, 17f)
    chemText("Salt Bridge", w / 2f, h * 0.39f, ink.copy(alpha = 0.72f), 15f, bold = false)
    chemText("Zn (−)", znX, beakerBottom + 24f, ink, 19f)
    chemText("Anode (Ox)", znX, beakerBottom + 46f, secondary, 15f, bold = false)
    chemText("Cu (+)", cuX, beakerBottom + 24f, ink, 19f)
    chemText("Cathode (Red)", cuX, beakerBottom + 46f, accent, 15f, bold = false)
}

private fun DrawScope.drawKineticsTriplePlot(accent: Color, secondary: Color, ink: Color, p: Float) {
    val gap = 18f
    val plotW = (size.width - gap * 4f) / 3f
    val top = size.height * 0.20f
    val bottom = size.height * 0.76f
    val h = bottom - top

    val titles = listOf("0 Order", "1st Order", "2nd Order")
    val yLabels = listOf("[A]", "ln[A]", "1/[A]")
    val slopes = listOf("−k", "−k", "+k")
    val colors = listOf(secondary, accent, Color(0xFF0A8F69))

    for (i in 0..2) {
        val l = gap + i * (plotW + gap)
        val r = l + plotW
        drawLine(ink.copy(alpha = 0.75f), Offset(l, top), Offset(l, bottom), 2.5f)
        drawLine(ink.copy(alpha = 0.75f), Offset(l, bottom), Offset(r, bottom), 2.5f)
        val start = if (i < 2) Offset(l + 6f, top + h * 0.16f) else Offset(l + 6f, bottom - h * 0.18f)
        val endFull = if (i < 2) Offset(r - 8f, bottom - h * 0.18f) else Offset(r - 8f, top + h * 0.16f)
        val end = Offset(start.x + (endFull.x - start.x) * p, start.y + (endFull.y - start.y) * p)
        drawLine(colors[i], start, end, 4.5f, cap = StrokeCap.Round)
        chemText(titles[i], (l + r) / 2f, top - 22f, colors[i], 19f)
        chemText(yLabels[i], l + 24f, top + 14f, ink, 15f)
        chemText("t", r - 10f, bottom + 20f, ink.copy(alpha = 0.7f), 16f)
        chemText("m = ${slopes[i]}", (l + r) / 2f, bottom + 40f, colors[i], 16f)
    }
}
