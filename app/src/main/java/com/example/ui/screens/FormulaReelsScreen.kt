package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.CardCategory
import com.example.data.local.CardProgressEntity
import com.example.data.local.LearningCardEntity
import com.example.data.seed.FormulaTricks
import com.example.domain.SpacedRepetitionEngine
import com.example.ui.FeedLaunchRequest
import com.example.ui.LocalAppStrings
import com.example.ui.components.ChemStructureCanvas
import com.example.ui.components.GraphPlotCanvas
import com.example.ui.components.InorganicVisualCanvas
import com.example.ui.components.MathExpressionView
import com.example.ui.components.NeuButton
import com.example.ui.components.NeuCard
import com.example.ui.components.NeuWell
import com.example.ui.components.PhysicalVisualCanvas
import com.example.ui.components.PhysicsMathDiagramCanvas
import com.example.ui.components.ReactionEquationBanner
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.OrganicTealDark
import com.example.ui.theme.OrganicTealLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/**
 * True full-bleed, edge-to-edge Instagram-style Formula Reels experience.
 * Features gesture-driven VerticalPager parallax/scale transforms, content-specific visual
 * templates, right-side floating action rail, expandable TRICK drawer, and haptic feedback.
 */
@Composable
fun FormulaReelsScreen(
    request: FeedLaunchRequest,
    progressMap: Map<String, CardProgressEntity>,
    feedbackBanner: String?,
    onClearBanner: () -> Unit,
    onCardViewed: (String) -> Unit,
    onRecall: (cardId: String, remembered: Boolean, mode: String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenCalculator: (String) -> Unit,
    onReportCard: (LearningCardEntity) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    val cards = request.cards
    val pagerState = rememberPagerState(
        initialPage = request.startIndex.coerceIn(0, (cards.size - 1).coerceAtLeast(0)),
        pageCount = { cards.size }
    )
    val scope = rememberCoroutineScope()
    var hideFormulaMode by remember { mutableStateOf(request.hideFormulaInitial) }
    var zoomedVisualKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pagerState.currentPage, cards) {
        cards.getOrNull(pagerState.currentPage)?.let { onCardViewed(it.id) }
    }

    LaunchedEffect(feedbackBanner) {
        if (feedbackBanner != null) {
            delay(2000)
            onClearBanner()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(neu.base)
    ) {
        if (cards.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().statusBarsPadding(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    if (s.isHindi) "इस फ़िल्टर के लिए अभी कोई फ़ॉर्मूला नहीं है।" else "No formulas match this filter yet.",
                    style = MaterialTheme.typography.titleMedium,
                    color = neu.textPrimary
                )
                Spacer(Modifier.height(14.dp))
                NeuButton(onClick = onClose, accentColor = neu.physicsAccent) {
                    Text(if (s.isHindi) "वापस जाएँ" else "Go Back")
                }
            }
            return@Box
        }

        VerticalPager(
            state = pagerState,
            beyondViewportPageCount = 2,
            modifier = Modifier
                .fillMaxSize()
                .testTag("formula_reels_pager")
        ) { page ->
            val card = cards[page]
            val progress = progressMap[card.id]
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1f - 0.055f * pageOffset
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - 0.30f * pageOffset
                        translationY = pageOffset * 48f
                    }
            ) {
                FullScreenReelPage(
                    card = card,
                    progress = progress,
                    pageIndex = page,
                    totalPages = cards.size,
                    hideFormulaMode = hideFormulaMode,
                    onRemember = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRecall(card.id, true, request.mode)
                        if (page < cards.lastIndex) {
                            scope.launch {
                                delay(320)
                                pagerState.animateScrollToPage(page + 1)
                            }
                        }
                    },
                    onNotRemember = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRecall(card.id, false, request.mode)
                        if (page < cards.lastIndex) {
                            scope.launch {
                                delay(320)
                                pagerState.animateScrollToPage(page + 1)
                            }
                        }
                    },
                    onToggleBookmark = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleBookmark(card.id)
                    },
                    onOpenDetail = { onOpenDetail(card.id) },
                    onOpenCalculator = { if (card.calculatorKey.isNotBlank()) onOpenCalculator(card.calculatorKey) },
                    onReport = { onReportCard(card) },
                    onZoomVisual = { key -> zoomedVisualKey = key }
                )
            }
        }

        // Minimal floating top chrome (edge-to-edge safe)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(neu.surface.copy(alpha = 0.80f))
                    .testTag("reels_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit reels", tint = neu.textPrimary)
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(neu.surface.copy(alpha = 0.78f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = request.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = neu.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${pagerState.currentPage + 1} / ${cards.size}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = neu.textSecondary
                )
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (s.isHindi) neu.streakAccent else neu.surface.copy(alpha = 0.80f))
                    .clickable(onClick = onToggleLanguage)
                    .padding(horizontal = 11.dp, vertical = 10.dp)
                    .testTag("reels_lang_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (s.isHindi) "हि" else "EN",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (s.isHindi) Color.White else neu.textPrimary
                )
            }

            IconButton(
                onClick = { hideFormulaMode = !hideFormulaMode },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (hideFormulaMode) neu.chemistryAccent else neu.surface.copy(alpha = 0.80f))
                    .testTag("reels_hide_toggle")
            ) {
                Icon(
                    imageVector = if (hideFormulaMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = "Toggle hide formula mode",
                    tint = if (hideFormulaMode) Color.White else neu.textPrimary
                )
            }
        }

        // Brief top toast feedback pill
        AnimatedVisibility(
            visible = feedbackBanner != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 62.dp, start = 20.dp, end = 20.dp)
        ) {
            Text(
                text = feedbackBanner.orEmpty(),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(neu.rememberAccent.copy(alpha = 0.94f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }

    if (zoomedVisualKey != null) {
        Dialog(onDismissRequest = { zoomedVisualKey = null }) {
            NeuCard(
                cornerRadius = 26.dp,
                elevation = 8.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (s.isHindi) "ज़ूम करने के लिए पिंच करें" else "Pinch to zoom structure",
                        style = MaterialTheme.typography.titleSmall,
                        color = neu.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    NeuWell(
                        modifier = Modifier.fillMaxWidth().height(290.dp),
                        cornerRadius = 20.dp
                    ) {
                        ChemStructureCanvas(
                            visualKey = zoomedVisualKey!!,
                            accentColor = neu.chemistryAccent,
                            inkColor = neu.textPrimary,
                            interactiveZoom = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    NeuButton(onClick = { zoomedVisualKey = null }, accentColor = neu.chemistryAccent) {
                        Text(if (s.isHindi) "बंद करें" else "Close")
                    }
                }
            }
        }
    }
}

@Composable
private fun FullScreenReelPage(
    card: LearningCardEntity,
    progress: CardProgressEntity?,
    pageIndex: Int,
    totalPages: Int,
    hideFormulaMode: Boolean,
    onRemember: () -> Unit,
    onNotRemember: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenDetail: () -> Unit,
    onOpenCalculator: () -> Unit,
    onReport: () -> Unit,
    onZoomVisual: (String) -> Unit
) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    val isHi = s.isHindi
    val accent = neu.subjectAccent(card.subject)
    val secondary = if (neu.isDark) OrganicTealDark else OrganicTealLight
    val trick = remember(card.id) { FormulaTricks.forCard(card) }
    val visualKey = remember(card.id, card.visualKey) { FormulaTricks.visualKeyForCard(card) }

    var revealed by remember(card.id, hideFormulaMode) { mutableStateOf(!hideFormulaMode) }
    var showTrickDrawer by remember(card.id) { mutableStateOf(false) }
    var recallPulse by remember(card.id) { mutableStateOf<Boolean?>(null) } // true=remember, false=forget

    val bookmarked = progress?.isBookmarked == true
    val bookmarkScale by animateFloatAsState(
        targetValue = if (bookmarked) 1.24f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "bookmark_pop"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accent.copy(alpha = if (neu.isDark) 0.22f else 0.13f),
                        neu.base,
                        accent.copy(alpha = if (neu.isDark) 0.10f else 0.05f),
                        neu.surface
                    )
                )
            )
    ) {
        // Subtle editorial top accent rule
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(accent.copy(alpha = 0.65f))
                .align(Alignment.TopCenter)
        )

        // MAIN CONTENT STAGE (Full-bleed, leaving space for right rail & bottom panel)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 60.dp, bottom = 14.dp)
        ) {
            // Scrollable Visual / Formula Stage with Right-Side Action Rail overlay
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 68.dp, top = 8.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    // Editorial category kicker line
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 18.dp, height = 3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(accent)
                        )
                        Text(
                            text = "${s.subjectDisplay(card.subject).uppercase()}  ·  ${s.categoryDisplay(card.category).uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.0.sp
                            ),
                            color = accent
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Big Bold Display Title
                    Text(
                        text = card.displayTitle(isHi),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = if (isHi) 25.sp else 28.sp,
                            lineHeight = 33.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = neu.textPrimary
                    )

                    Spacer(Modifier.height(6.dp))

                    // Metadata line
                    val classLbl = if (isHi) "कक्षा ${card.classLevel}" else "Class ${card.classLevel}"
                    Text(
                        text = "$classLbl  •  ${card.displayChapter(isHi)}  •  ${s.examDisplay(card.examScope)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = neu.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(22.dp))

                    // CONTENT-SPECIFIC FULL-SCREEN TEMPLATE
                    if (!revealed) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(accent.copy(alpha = if (neu.isDark) 0.20f else 0.12f))
                                .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                                .clickable { revealed = true }
                                .testTag("reveal_formula_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Visibility, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
                                Text(s.tapRevealFormula, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = accent)
                            }
                        }
                    } else {
                        when {
                            // 1. Chemistry Reaction Pathway Template
                            card.category == CardCategory.REACTION && card.reactionReactant.isNotBlank() -> {
                                val reactantMol = inferMolKey(card.reactionReactant)
                                val productMol = inferMolKey(card.reactionProduct)
                                ReactionEquationBanner(
                                    reactantMol = reactantMol,
                                    reactantLabel = card.displayReactant(isHi),
                                    reagent = card.displayReagent(isHi),
                                    conditions = "",
                                    productMol = productMol,
                                    productLabel = card.displayProduct(isHi),
                                    accentColor = accent,
                                    inkColor = neu.textPrimary,
                                    animate = true
                                )
                                Spacer(Modifier.height(14.dp))
                                MathExpressionView(
                                    expression = card.expression,
                                    color = neu.textPrimary,
                                    fontSize = if (card.expression.length > 50) 18.sp else 22.sp,
                                    centered = false
                                )
                            }

                            // 2. Comparison Split-Screen Template
                            card.category == CardCategory.COMPARISON && card.secondaryExpression.isNotBlank() -> {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(neu.surface.copy(alpha = 0.85f))
                                            .border(1.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(18.dp))
                                            .padding(16.dp)
                                    ) {
                                        MathExpressionView(card.expression, neu.textPrimary, 20.sp, centered = false)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        HorizontalDivider(modifier = Modifier.weight(1f), color = neu.divider)
                                        Text("VS", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 2.sp), color = accent)
                                        HorizontalDivider(modifier = Modifier.weight(1f), color = neu.divider)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(accent.copy(alpha = if (neu.isDark) 0.16f else 0.08f))
                                            .border(1.dp, accent.copy(alpha = 0.40f), RoundedCornerShape(18.dp))
                                            .padding(16.dp)
                                    ) {
                                        MathExpressionView(card.secondaryExpression, accent, 20.sp, centered = false)
                                    }
                                }
                            }

                            // 3. Formula / Concept Hero Template
                            else -> {
                                HorizontalDivider(color = accent.copy(alpha = 0.25f), thickness = 1.dp)
                                Spacer(Modifier.height(18.dp))
                                MathExpressionView(
                                    expression = card.expression,
                                    color = neu.textPrimary,
                                    fontSize = when {
                                        card.expression.length > 65 -> 19.sp
                                        card.expression.length > 42 -> 23.sp
                                        else -> 28.sp
                                    },
                                    centered = false
                                )
                                if (card.secondaryExpression.isNotBlank()) {
                                    Spacer(Modifier.height(12.dp))
                                    MathExpressionView(
                                        expression = card.secondaryExpression,
                                        color = accent,
                                        fontSize = 18.sp,
                                        centered = false
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                                if (card.siUnit.isNotBlank()) {
                                    Text(
                                        text = "${if (isHi) "SI मात्रक" else "SI UNIT"}  ·  ${card.siUnit}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.6.sp
                                        ),
                                        color = accent
                                    )
                                }
                            }
                        }

                        // Integrated Full-Width Animated Visual Stage (Graph / Chem / Physics / Math Diagram)
                        if (visualKey.isNotBlank()) {
                            Spacer(Modifier.height(18.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(195.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(neu.surface.copy(alpha = if (neu.isDark) 0.72f else 0.88f))
                                    .border(0.9.dp, neu.divider, RoundedCornerShape(22.dp))
                                    .clickable { if (visualKey.startsWith("chem_") && !visualKey.startsWith("chem_lab_")) onZoomVisual(visualKey) }
                                    .padding(10.dp)
                            ) {
                                when {
                                    visualKey.startsWith("graph_") -> GraphPlotCanvas(
                                        visualKey = visualKey,
                                        accentColor = accent,
                                        secondaryColor = neu.streakAccent,
                                        axisColor = neu.textSecondary,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    visualKey.startsWith("diagram_") -> PhysicsMathDiagramCanvas(
                                        diagramKey = visualKey,
                                        accentColor = accent,
                                        secondaryColor = neu.streakAccent,
                                        inkColor = neu.textPrimary,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    visualKey == "chem_lab_daniell" || visualKey == "chem_lab_kinetics" -> PhysicalVisualCanvas(
                                        canvasKey = visualKey,
                                        accentColor = accent,
                                        secondaryColor = neu.streakAccent,
                                        inkColor = neu.textPrimary,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    visualKey.startsWith("chem_lab_") -> InorganicVisualCanvas(
                                        canvasKey = visualKey,
                                        accentColor = accent,
                                        secondaryColor = secondary,
                                        inkColor = neu.textPrimary,
                                        isHindi = isHi,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    visualKey.startsWith("chem_") -> {
                                        ChemStructureCanvas(
                                            visualKey = visualKey,
                                            accentColor = accent,
                                            inkColor = neu.textPrimary,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Icon(
                                            Icons.Rounded.ZoomIn,
                                            contentDescription = "Zoom structure",
                                            tint = accent,
                                            modifier = Modifier.align(Alignment.BottomEnd).size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Historical Recall Cue
                        if (progress != null && progress.totalAttempts > 0) {
                            Spacer(Modifier.height(14.dp))
                            val bad = progress.forgetCount >= 3 || progress.lastAttemptRemembered == false
                            val statusColor = if (bad) neu.forgetAccent else neu.rememberAccent
                            val nextLbl = SpacedRepetitionEngine.formatNextReviewLabel(progress, isHindi = isHi)
                            Text(
                                text = when {
                                    progress.forgetCount >= 3 ->
                                        if (isHi) "⚠ ${progress.forgetCount} बार भूले — अभी पक्का करें"
                                        else "⚠ Forgotten ${progress.forgetCount}× — lock this one in"
                                    progress.previousAttemptRemembered == false && progress.lastAttemptRemembered == true ->
                                        s.improvedLabel
                                    progress.lastAttemptRemembered == false ->
                                        "${s.prevNotRemembered}  ·  $nextLbl"
                                    else ->
                                        "${s.prevRemembered}  ·  $nextLbl"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = statusColor
                            )
                        }

                        // Concise key condition / takeaway
                        val cond = card.displayCondition(isHi)
                        if (cond.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = cond,
                                style = MaterialTheme.typography.bodyMedium,
                                color = neu.textSecondary,
                                maxLines = if (showTrickDrawer) 4 else 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // EXPANDABLE TRICK & SHORTCUT SECTION
                        if (trick != null) {
                            Spacer(Modifier.height(14.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(neu.streakAccent.copy(alpha = if (neu.isDark) 0.16f else 0.11f))
                                    .border(0.9.dp, neu.streakAccent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                    .clickable { showTrickDrawer = !showTrickDrawer }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("reel_trick_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = neu.streakAccent, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = s.trickLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                                        color = neu.streakAccent
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = if (showTrickDrawer) (if (isHi) "छिपाएँ" else "Hide") else (if (isHi) "देखें" else "Tap"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = neu.streakAccent.copy(alpha = 0.8f)
                                    )
                                }
                                AnimatedVisibility(visible = showTrickDrawer) {
                                    Column(
                                        modifier = Modifier.padding(top = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(trick.trick(isHi), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = neu.textPrimary)
                                        if (trick.whenToUse(isHi).isNotBlank()) {
                                            Text("${s.whenToUseLabel}: ${trick.whenToUse(isHi)}", style = MaterialTheme.typography.labelSmall, color = neu.textSecondary)
                                        }
                                        if (trick.derivation(isHi).isNotBlank()) {
                                            Text("${s.derivationLabel}: ${trick.derivation(isHi)}", style = MaterialTheme.typography.labelSmall, color = neu.textSecondary)
                                        }
                                        if (trick.specialCase(isHi).isNotBlank()) {
                                            Text("${s.specialCaseLabel}: ${trick.specialCase(isHi)}", style = MaterialTheme.typography.labelSmall, color = accent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // RIGHT-SIDE FLOATING INSTAGRAM-STYLE ACTION RAIL
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReelRailButton(
                        icon = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        label = if (isHi) "सेव" else "Save",
                        tint = if (bookmarked) neu.streakAccent else neu.textPrimary,
                        iconScale = bookmarkScale,
                        onClick = onToggleBookmark,
                        testTag = "reel_bookmark_button"
                    )
                    if (trick != null) {
                        ReelRailButton(
                            icon = Icons.Rounded.Lightbulb,
                            label = if (isHi) "ट्रिक" else "Trick",
                            tint = if (showTrickDrawer) neu.streakAccent else neu.textPrimary,
                            onClick = { showTrickDrawer = !showTrickDrawer },
                            testTag = "reel_trick_button"
                        )
                    }
                    ReelRailButton(
                        icon = Icons.Rounded.Info,
                        label = if (isHi) "विवरण" else "Notes",
                        tint = accent,
                        onClick = onOpenDetail,
                        testTag = "reel_detail_button"
                    )
                    if (card.calculatorKey.isNotBlank()) {
                        ReelRailButton(
                            icon = Icons.Rounded.Calculate,
                            label = if (isHi) "गणना" else "Calc",
                            tint = neu.mathAccent,
                            onClick = onOpenCalculator,
                            testTag = "reel_calc_button"
                        )
                    }
                    ReelRailButton(
                        icon = Icons.Rounded.Flag,
                        label = if (isHi) "रिपोर्ट" else "Report",
                        tint = neu.textMuted,
                        onClick = onReport,
                        testTag = "reel_report_button"
                    )
                }
            }

            // BOTTOM ERGONOMIC RECALL BAR (Always anchored & effortless)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(neu.forgetAccent.copy(alpha = if (neu.isDark) 0.22f else 0.12f))
                        .border(1.2.dp, neu.forgetAccent.copy(alpha = 0.50f), RoundedCornerShape(18.dp))
                        .clickable {
                            recallPulse = false
                            onNotRemember()
                        }
                        .testTag("not_remember_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = neu.forgetAccent, modifier = Modifier.size(20.dp))
                        Text(
                            text = s.notRememberBtn,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = neu.forgetAccent,
                            maxLines = 1
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(neu.rememberAccent)
                        .clickable {
                            recallPulse = true
                            onRemember()
                        }
                        .testTag("remember_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text(
                            text = s.rememberBtn,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Animated Remember / Not Remember Center Pulse Confirmation
        AnimatedVisibility(
            visible = recallPulse != null,
            enter = scaleIn(tween(150)) + fadeIn(tween(120)),
            exit = scaleOut(tween(180)) + fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            val isRem = recallPulse == true
            val color = if (isRem) neu.rememberAccent else neu.forgetAccent
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.90f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isRem) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(46.dp)
                )
            }
        }
    }
}

@Composable
private fun ReelRailButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    iconScale: Float = 1f
) {
    val neu = NeuTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(neu.surface.copy(alpha = if (neu.isDark) 0.78f else 0.88f))
                .border(0.8.dp, neu.divider, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Medium),
            color = neu.textSecondary,
            maxLines = 1
        )
    }
}

private fun inferMolKey(raw: String): String {
    val s = raw.lowercase()
    return when {
        s.contains("phenol") || s.contains("c6h5oh") || s.contains("c₆h₅oh") -> "phenol"
        s.contains("benzene") || s.contains("c6h6") || s.contains("c₆h₆") -> "benzene"
        s.contains("nitro") || s.contains("no2") || s.contains("no₂") -> "nitro"
        s.contains("aniline") || s.contains("nh2") || s.contains("nh₂") || s.contains("amine") -> "amine"
        s.contains("chlorobenzene") || s.contains("c6h5cl") -> "chlorobenzene"
        s.contains("cho") || s.contains("aldehyde") -> "aldehyde"
        s.contains("cooh") || s.contains("acid") -> "acid"
        s.contains("ester") || s.contains("coor") -> "ester"
        s.contains("amide") || s.contains("conh") -> "amide"
        s.contains("ketone") || s.contains("c=o") -> "ketone"
        s.contains("alkene") || s.contains("c=c") -> "alkene"
        s.contains("r-x") || s.contains("r–x") || s.contains("cl") || s.contains("br") -> "haloalkane"
        else -> "alcohol"
    }
}
