package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.seed.ChemistryVisualData
import com.example.data.seed.InorganicVisualModule
import com.example.data.seed.NamedReactionVisual
import com.example.data.seed.PhysicalVisualModule
import com.example.data.seed.ReactionEdge
import com.example.data.seed.ReactionNode
import com.example.data.seed.ReagentEntry
import com.example.ui.LocalAppStrings
import com.example.ui.components.InorganicVisualCanvas
import com.example.ui.components.InteractiveFlowchartCanvas
import com.example.ui.components.MathExpressionView
import com.example.ui.components.PhysicalVisualCanvas
import com.example.ui.components.ReactionEquationBanner
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.OrganicTealDark
import com.example.ui.theme.OrganicTealLight

/**
 * Dedicated Chemistry Visual Learning Lab featuring:
 * 1. Interactive Zoomable/Pannable Organic Reaction Flowcharts
 * 2. Visual Named Reactions Library with skeletal equations & recognition tricks
 * 3. Organized Organic Reagent Reference Matrix
 * 4. Inorganic Visual Charts (Periodic Trends, CFT Splitting, VSEPR, Salt Colors)
 * 5. Physical Chemistry Animated Visuals (Daniell Cell, Maxwell-Boltzmann, Kinetics, PV Cycle)
 */
@Composable
fun ChemistryLabScreen(
    onLaunchChemistryReels: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    val isHindi = s.isHindi
    val chemAccent = neu.chemistryAccent
    val organicTeal = if (neu.isDark) OrganicTealDark else OrganicTealLight

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(s.tabFlowcharts, s.tabNamedRxns, s.tabReagents, s.tabInorganic, s.tabPhysical)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(neu.base)
    ) {
        // Editorial header (no boxed soup)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Science,
                        contentDescription = null,
                        tint = chemAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = s.chemLabTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = neu.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = s.chemLabSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = neu.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(chemAccent)
                    .clickable(onClick = onLaunchChemistryReels)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("chem_lab_reels_btn"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = s.launchChemReels, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (isHindi) "रील्स" else "Reels",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }

        // Sleek horizontal scrollable underline tab strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val active = selectedTab == idx
                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedTab = idx }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("chem_tab_$idx"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (active) chemAccent else neu.textMuted
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(if (active) 28.dp else 0.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (active) chemAccent else Color.Transparent)
                    )
                }
            }
        }

        HorizontalDivider(color = neu.divider, thickness = 0.8.dp)

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.weight(1f),
            label = "chem_lab_tab"
        ) { tab ->
            when (tab) {
                0 -> FlowchartsTab(chemAccent, organicTeal, isHindi)
                1 -> NamedReactionsTab(chemAccent, organicTeal, isHindi)
                2 -> ReagentsTab(chemAccent, organicTeal, isHindi)
                3 -> InorganicTab(chemAccent, organicTeal, isHindi)
                else -> PhysicalTab(chemAccent, organicTeal, isHindi)
            }
        }
    }
}

@Composable
private fun FlowchartsTab(chemAccent: Color, organicTeal: Color, isHindi: Boolean) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    var flowIndex by remember { mutableIntStateOf(0) }
    val chart = ChemistryVisualData.flowcharts[flowIndex]
    var selectedNode by remember(chart.id) { mutableStateOf<ReactionNode?>(chart.nodes.firstOrNull()) }
    var selectedEdge by remember(chart.id) { mutableStateOf<ReactionEdge?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ChemistryVisualData.flowcharts.forEachIndexed { idx, f ->
                    val selected = idx == flowIndex
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) chemAccent.copy(alpha = 0.14f) else neu.surface)
                            .border(
                                width = if (selected) 1.5.dp else 0.8.dp,
                                color = if (selected) chemAccent else neu.divider,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { flowIndex = idx }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("flowchart_select_$idx")
                    ) {
                        Column {
                            Text(
                                text = if (idx == 0) {
                                    if (isHindi) "ऐलिफैटिक मैप" else "Aliphatic Map"
                                } else {
                                    if (isHindi) "बेंजीन / ऐरोमैटिक" else "Aromatic Hub"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) chemAccent else neu.textPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "${f.nodes.size} ${if (isHindi) "समूह" else "nodes"} · ${f.edges.size} ${if (isHindi) "मार्ग" else "routes"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = neu.textMuted
                            )
                        }
                    }
                }
            }
        }

        item {
            InteractiveFlowchartCanvas(
                flowchart = chart,
                accentColor = chemAccent,
                isHindi = isHindi,
                selectedNodeId = selectedNode?.id,
                selectedEdge = selectedEdge,
                onNodeTap = { node ->
                    selectedNode = node
                    selectedEdge = null
                },
                onEdgeTap = { edge ->
                    selectedEdge = edge
                    selectedNode = null
                },
                modifier = Modifier.height(350.dp)
            )
        }

        // Inspector card for tapped node OR arrow edge
        item {
            val edge = selectedEdge
            val node = selectedNode
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(neu.surface)
                    .border(1.dp, if (edge != null) neu.streakAccent.copy(alpha = 0.45f) else chemAccent.copy(alpha = 0.30f), RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (edge != null) {
                    val fromLabel = chart.nodes.firstOrNull { it.id == edge.fromId }?.label.orEmpty()
                    val toLabel = chart.nodes.firstOrNull { it.id == edge.toId }?.label.orEmpty()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isHindi) edge.reactionTypeHi else edge.reactionTypeEn,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = neu.streakAccent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(neu.streakAccent.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Text(
                            text = "$fromLabel → $toLabel",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = neu.textPrimary
                        )
                    }
                    Text(
                        text = "${edge.reagent}   •   ${edge.condition}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = chemAccent
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(neu.forgetAccent.copy(alpha = 0.10f))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = neu.forgetAccent, modifier = Modifier.size(18.dp))
                        Column {
                            Text(s.jeeMistakeLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = neu.forgetAccent)
                            Text(
                                text = if (isHindi) edge.mistakeHi else edge.mistakeEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = neu.textPrimary
                            )
                        }
                    }
                } else if (node != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = node.label,
                            style = MaterialTheme.typography.titleLarge,
                            color = neu.textPrimary
                        )
                        Text(
                            text = node.formula,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = organicTeal,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(organicTeal.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = if (isHindi) node.detailHi else node.detailEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = neu.textSecondary
                    )
                    Text(
                        text = if (isHindi) "किसी भी तीर पर टैप करके अभिकर्मक व JEE गलतियाँ देखें।" else "Tap any arrow pill on the map to inspect reagent, condition & JEE traps.",
                        style = MaterialTheme.typography.labelSmall,
                        color = neu.textMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun NamedReactionsTab(chemAccent: Color, organicTeal: Color, isHindi: Boolean) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(ChemistryVisualData.namedReactions, key = { it.id }) { rxn ->
            NamedReactionCard(rxn, chemAccent, organicTeal, isHindi)
        }
    }
}

@Composable
private fun NamedReactionCard(rxn: NamedReactionVisual, chemAccent: Color, organicTeal: Color, isHindi: Boolean) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(neu.surface)
            .border(0.9.dp, neu.divider, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) rxn.nameHi else rxn.nameEn,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = neu.textPrimary
                )
                Text(
                    text = if (isHindi) rxn.categoryHi else rxn.categoryEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = organicTeal
                )
            }
            Text(
                text = rxn.examRelevance,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = chemAccent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(chemAccent.copy(alpha = 0.12f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        ReactionEquationBanner(
            reactantMol = rxn.reactantMol,
            reactantLabel = rxn.reactantLabel,
            reagent = rxn.reagent,
            conditions = rxn.conditions,
            productMol = rxn.productMol,
            productLabel = rxn.productLabel,
            accentColor = chemAccent,
            inkColor = neu.textPrimary,
            animate = true
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(s.mechanismLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = neu.textMuted)
            Text(if (isHindi) rxn.mechanismHi else rxn.mechanismEn, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
        }

        // Recognition TRICK strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(neu.streakAccent.copy(alpha = if (neu.isDark) 0.16f else 0.10f))
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = neu.streakAccent, modifier = Modifier.size(18.dp))
            Column {
                Text(s.recognitionTrickLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = neu.streakAccent)
                Text(if (isHindi) rxn.trickHi else rxn.trickEn, style = MaterialTheme.typography.bodySmall, color = neu.textPrimary)
            }
        }

        // Exception note
        Text(
            text = "${s.exceptionLabel}: ${if (isHindi) rxn.exceptionHi else rxn.exceptionEn}",
            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
            color = neu.forgetAccent
        )
    }
}

@Composable
private fun ReagentsTab(chemAccent: Color, organicTeal: Color, isHindi: Boolean) {
    val neu = NeuTheme.colors
    val groups = listOf(
        "ALL" to (if (isHindi) "सभी" else "All"),
        "OXIDIZING" to (if (isHindi) "ऑक्सीकारक" else "Oxidizing"),
        "REDUCING" to (if (isHindi) "अपचायक" else "Reducing"),
        "DEHYDRATING" to (if (isHindi) "निर्जलीकारक" else "Dehydrating"),
        "SUBSTITUTION" to (if (isHindi) "प्रतिस्थापन" else "Substitution"),
        "ADDITION" to (if (isHindi) "योगात्मक" else "Addition"),
        "ELECTRO_NUCLEO" to (if (isHindi) "E⁺ / Nu⁻" else "E⁺ / Nu⁻")
    )
    var activeGroup by remember { mutableStateOf("ALL") }
    val filtered = remember(activeGroup) {
        if (activeGroup == "ALL") ChemistryVisualData.reagents
        else ChemistryVisualData.reagents.filter { it.groupKey == activeGroup }
    }

    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                groups.forEach { (key, label) ->
                    val selected = activeGroup == key
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) organicTeal else neu.surface)
                            .border(0.8.dp, if (selected) organicTeal else neu.divider, RoundedCornerShape(12.dp))
                            .clickable { activeGroup = key }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) Color.White else neu.textSecondary
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { rg ->
            ReagentRowCard(rg, chemAccent, organicTeal, isHindi, Modifier.padding(horizontal = 16.dp))
        }
    }
}

@Composable
private fun ReagentRowCard(rg: ReagentEntry, chemAccent: Color, organicTeal: Color, isHindi: Boolean, modifier: Modifier = Modifier) {
    val neu = NeuTheme.colors
    val badgeColor = when (rg.groupKey) {
        "OXIDIZING" -> neu.forgetAccent
        "REDUCING" -> neu.rememberAccent
        "DEHYDRATING" -> neu.streakAccent
        "ADDITION" -> organicTeal
        else -> chemAccent
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(neu.surface)
            .border(0.8.dp, neu.divider, RoundedCornerShape(16.dp))
    ) {
        // Restrained editorial left accent bar
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(106.dp)
                .background(badgeColor)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(rg.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = neu.textPrimary)
                Text(
                    text = rg.formula,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = badgeColor
                )
            }
            Text(
                text = if (isHindi) rg.transformationHi else rg.transformationEn,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = neu.textPrimary
            )
            Text(
                text = if (isHindi) rg.selectivityHi else rg.selectivityEn,
                style = MaterialTheme.typography.bodySmall,
                color = neu.textSecondary
            )
            Text(
                text = "⚠ ${if (isHindi) rg.limitationHi else rg.limitationEn}",
                style = MaterialTheme.typography.labelSmall,
                color = neu.textMuted
            )
        }
    }
}

@Composable
private fun InorganicTab(chemAccent: Color, organicTeal: Color, isHindi: Boolean) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(ChemistryVisualData.inorganicModules, key = { it.id }) { mod ->
            InorganicModuleCard(mod, chemAccent, organicTeal, isHindi)
        }
    }
}

@Composable
private fun InorganicModuleCard(mod: InorganicVisualModule, chemAccent: Color, organicTeal: Color, isHindi: Boolean) {
    val neu = NeuTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(neu.surface)
            .border(0.9.dp, neu.divider, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(if (isHindi) mod.titleHi else mod.titleEn, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = neu.textPrimary)
        Text(if (isHindi) mod.summaryHi else mod.summaryEn, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(neu.insetWell.copy(alpha = 0.72f))
                .padding(8.dp)
        ) {
            InorganicVisualCanvas(
                canvasKey = mod.canvasKey,
                accentColor = chemAccent,
                secondaryColor = organicTeal,
                inkColor = neu.textPrimary,
                isHindi = isHindi,
                modifier = Modifier.fillMaxSize()
            )
        }
        val pts = if (isHindi) mod.keyPointsHi else mod.keyPointsEn
        pts.forEach { pt ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = chemAccent, modifier = Modifier.size(14.dp).padding(top = 2.dp))
                Text(pt, style = MaterialTheme.typography.bodySmall, color = neu.textPrimary)
            }
        }
    }
}

@Composable
private fun PhysicalTab(chemAccent: Color, organicTeal: Color, isHindi: Boolean) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(ChemistryVisualData.physicalModules, key = { it.id }) { mod ->
            PhysicalModuleCard(mod, chemAccent, organicTeal, isHindi)
        }
    }
}

@Composable
private fun PhysicalModuleCard(mod: PhysicalVisualModule, chemAccent: Color, organicTeal: Color, isHindi: Boolean) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(neu.surface)
            .border(0.9.dp, neu.divider, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(if (isHindi) mod.titleHi else mod.titleEn, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = neu.textPrimary)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(chemAccent.copy(alpha = if (neu.isDark) 0.16f else 0.08f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            MathExpressionView(expression = mod.equation, color = chemAccent, fontSize = 19.sp)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(neu.insetWell.copy(alpha = 0.72f))
                .padding(8.dp)
        ) {
            PhysicalVisualCanvas(
                canvasKey = mod.canvasKey,
                accentColor = chemAccent,
                secondaryColor = neu.streakAccent,
                inkColor = neu.textPrimary,
                modifier = Modifier.fillMaxSize()
            )
        }
        Text(if (isHindi) mod.insightHi else mod.insightEn, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(organicTeal.copy(alpha = 0.12f))
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = organicTeal, modifier = Modifier.size(18.dp))
            Column {
                Text(s.trickLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = organicTeal)
                Text(if (isHindi) mod.trickHi else mod.trickEn, style = MaterialTheme.typography.bodySmall, color = neu.textPrimary)
            }
        }
    }
}
