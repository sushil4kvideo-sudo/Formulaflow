package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeuTheme

/**
 * Draws silky, hardware-accelerated dual-direction neumorphic outer shadows
 * (top-left bright highlight + bottom-right soft shadow) using multi-pass soft falloff.
 * Reliable across all Android versions and smooth at 60fps inside VerticalPager.
 */
fun Modifier.neuRaised(
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 5.dp,
    lightColor: Color,
    shadowColor: Color,
    surfaceColor: Color,
    borderColor: Color = lightColor.copy(alpha = 0.35f),
): Modifier = this
    .drawBehind {
        val radiusPx = cornerRadius.toPx()
        val elevPx = elevation.toPx()
        val passes = 3
        for (i in passes downTo 1) {
            val fraction = i.toFloat() / passes
            val spread = elevPx * 0.42f * fraction
            val shift = elevPx * 0.72f * fraction
            val shadowAlpha = (0.20f * (1f - fraction * 0.58f))
            val lightAlpha = (0.24f * (1f - fraction * 0.62f))

            // Subtle bottom-right contact shadow
            drawRoundRect(
                color = shadowColor.copy(alpha = shadowAlpha),
                topLeft = Offset(shift - spread * 0.2f, shift * 1.1f - spread * 0.2f),
                size = Size(size.width + spread * 0.4f, size.height + spread * 0.4f),
                cornerRadius = CornerRadius(radiusPx + spread * 0.2f)
            )
            // Delicate top-left highlight
            drawRoundRect(
                color = lightColor.copy(alpha = lightAlpha),
                topLeft = Offset(-shift * 0.55f - spread * 0.2f, -shift * 0.55f - spread * 0.2f),
                size = Size(size.width + spread * 0.4f, size.height + spread * 0.4f),
                cornerRadius = CornerRadius(radiusPx + spread * 0.2f)
            )
        }
        drawRoundRect(
            color = surfaceColor,
            cornerRadius = CornerRadius(radiusPx)
        )
    }
    .clip(RoundedCornerShape(cornerRadius))
    .border(
        width = 0.8.dp,
        brush = Brush.linearGradient(
            colors = listOf(borderColor, Color.Transparent, shadowColor.copy(alpha = 0.16f))
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Draws an inset/sunken neumorphic well for inputs, formula displays, and recessed controls.
 */
fun Modifier.neuInset(
    cornerRadius: Dp = 18.dp,
    depth: Dp = 4.dp,
    lightColor: Color,
    shadowColor: Color,
    wellColor: Color,
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(wellColor)
    .drawBehind {
        val radiusPx = cornerRadius.toPx()
        val depthPx = depth.toPx()
        // Subtle top-left inner shadow
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    shadowColor.copy(alpha = 0.42f),
                    Color.Transparent,
                    Color.Transparent,
                    lightColor.copy(alpha = 0.38f)
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            ),
            cornerRadius = CornerRadius(radiusPx),
            style = Stroke(width = depthPx * 1.4f)
        )
    }
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                shadowColor.copy(alpha = 0.32f),
                Color.Transparent,
                lightColor.copy(alpha = 0.42f)
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

@Composable
fun NeuCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 6.dp,
    accentColor: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val neu = NeuTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedElev by animateDpAsState(
        targetValue = if (onClick != null && isPressed) 1.5.dp else elevation,
        animationSpec = spring(stiffness = 700f),
        label = "neuCardElev"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.985f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "neuCardScale"
    )
    val baseModifier = modifier
        .scale(animatedScale)
        .neuRaised(
            cornerRadius = cornerRadius,
            elevation = animatedElev,
            lightColor = neu.highlight,
            shadowColor = neu.shadow,
            surfaceColor = neu.surface,
            borderColor = accentColor?.copy(alpha = if (neu.isDark) 0.35f else 0.4f)
                ?: neu.highlight.copy(alpha = if (neu.isDark) 0.25f else 0.7f)
        )
        .let {
            if (onClick != null) {
                it.clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(
                        color = accentColor ?: neu.physicsAccent
                    ),
                    role = Role.Button,
                    onClick = onClick
                )
            } else {
                it
            }
        }
        .padding(contentPadding)

    Box(modifier = baseModifier, content = content)
}

@Composable
fun NeuWell(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    depth: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    backgroundTint: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val neu = NeuTheme.colors
    Box(
        modifier = modifier
            .neuInset(
                cornerRadius = cornerRadius,
                depth = depth,
                lightColor = neu.highlight,
                shadowColor = neu.shadow,
                wellColor = backgroundTint ?: neu.insetWell
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun NeuButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    accentColor: Color? = null,
    filledAccent: Boolean = false,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val neu = NeuTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.965f else 1f,
        animationSpec = spring(stiffness = 750f),
        label = "neuBtnScale"
    )
    val effectiveElev by animateDpAsState(
        targetValue = if (!enabled || isPressed || selected) 1.dp else 5.dp,
        animationSpec = spring(stiffness = 700f),
        label = "neuBtnElev"
    )
    val bgColor = when {
        !enabled -> neu.insetWell.copy(alpha = 0.7f)
        filledAccent && accentColor != null -> accentColor
        selected && accentColor != null -> accentColor.copy(alpha = if (neu.isDark) 0.24f else 0.14f)
        else -> neu.surface
    }
    val contentTint = when {
        !enabled -> neu.textMuted
        filledAccent && accentColor != null -> Color.White
        accentColor != null -> accentColor
        else -> neu.textPrimary
    }

    val shapeModifier = if (selected && !filledAccent) {
        modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .neuInset(
                cornerRadius = cornerRadius,
                depth = 3.dp,
                lightColor = neu.highlight,
                shadowColor = neu.shadow,
                wellColor = bgColor
            )
    } else {
        modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .neuRaised(
                cornerRadius = cornerRadius,
                elevation = effectiveElev,
                lightColor = if (filledAccent && accentColor != null) accentColor.copy(alpha = 0.5f) else neu.highlight,
                shadowColor = neu.shadow,
                surfaceColor = bgColor,
                borderColor = when {
                    filledAccent && accentColor != null -> Color.White.copy(alpha = 0.28f)
                    accentColor != null -> accentColor.copy(alpha = 0.35f)
                    else -> neu.highlight.copy(alpha = if (neu.isDark) 0.28f else 0.72f)
                }
            )
    }

    Row(
        modifier = shapeModifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(
                    color = if (filledAccent) Color.White else (accentColor ?: neu.physicsAccent)
                ),
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides contentTint) {
            content()
        }
    }
}

@Composable
fun NeuIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    selected: Boolean = false,
    accentColor: Color? = null,
    visualSize: Dp = 44.dp,
    iconSize: Dp = 21.dp
) {
    val neu = NeuTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 750f),
        label = "neuIconScale"
    )
    val effectiveTint = tint ?: if (selected) (accentColor ?: neu.physicsAccent) else neu.textSecondary

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        val circleModifier = Modifier
            .size(visualSize)
            .scale(scale)
            .let {
                if (selected || isPressed) {
                    it.neuInset(
                        cornerRadius = visualSize / 2,
                        depth = 3.dp,
                        lightColor = neu.highlight,
                        shadowColor = neu.shadow,
                        wellColor = if (selected && accentColor != null) {
                            accentColor.copy(alpha = if (neu.isDark) 0.25f else 0.14f)
                        } else {
                            neu.insetWell
                        }
                    )
                } else {
                    it.neuRaised(
                        cornerRadius = visualSize / 2,
                        elevation = 4.dp,
                        lightColor = neu.highlight,
                        shadowColor = neu.shadow,
                        surfaceColor = neu.surface
                    )
                }
            }
        Box(modifier = circleModifier, contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = effectiveTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun NeuFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    leadingIcon: ImageVector? = null
) {
    val neu = NeuTheme.colors
    val effectiveAccent = accentColor ?: neu.physicsAccent
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(stiffness = 750f),
        label = "chipScale"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Checkbox,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .let {
                    if (selected) {
                        it.neuInset(
                            cornerRadius = 16.dp,
                            depth = 3.dp,
                            lightColor = neu.highlight,
                            shadowColor = neu.shadow,
                            wellColor = effectiveAccent.copy(alpha = if (neu.isDark) 0.26f else 0.14f)
                        )
                    } else {
                        it.neuRaised(
                            cornerRadius = 16.dp,
                            elevation = 3.dp,
                            lightColor = neu.highlight,
                            shadowColor = neu.shadow,
                            surfaceColor = neu.surface
                        )
                    }
                }
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) effectiveAccent else neu.textSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) effectiveAccent else neu.textSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NeuPillBadge(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    leadingIcon: ImageVector? = null
) {
    val neu = NeuTheme.colors
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor ?: accentColor.copy(alpha = if (neu.isDark) 0.20f else 0.12f))
            .border(
                width = 0.75.dp,
                color = accentColor.copy(alpha = 0.28f),
                shape = CircleShape
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            maxLines = 1
        )
    }
}

@Composable
fun NeuCircularProgress(
    progress: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    strokeWidth: Dp = 8.dp,
    centerContent: @Composable BoxScope.() -> Unit
) {
    val neu = NeuTheme.colors
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 200f),
        label = "ringProgress"
    )
    Box(
        modifier = modifier
            .size(size)
            .neuRaised(
                cornerRadius = size / 2,
                elevation = 5.dp,
                lightColor = neu.highlight,
                shadowColor = neu.shadow,
                surfaceColor = neu.surface
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size - 12.dp)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = neu.insetWell,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            if (animatedProgress > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(accentColor.copy(alpha = 0.75f), accentColor, accentColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = stroke
                )
            }
        }
        centerContent()
    }
}

@Composable
fun NeuLinearProgress(
    progress: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 9.dp
) {
    val neu = NeuTheme.colors
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 220f),
        label = "linearProgress"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .neuInset(
                cornerRadius = height / 2,
                depth = 2.dp,
                lightColor = neu.highlight,
                shadowColor = neu.shadow,
                wellColor = neu.insetWell
            )
    ) {
        if (animated > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(height)
                    .clip(RoundedCornerShape(height / 2))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(accentColor.copy(alpha = 0.82f), accentColor)
                        )
                    )
            )
        }
    }
}

@Composable
fun NeuSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val neu = NeuTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = neu.textPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = neu.textSecondary
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = neu.physicsAccent
                )
            }
        }
    }
}
