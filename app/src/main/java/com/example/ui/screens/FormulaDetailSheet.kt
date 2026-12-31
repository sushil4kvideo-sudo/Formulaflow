package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CardCategory
import com.example.data.local.CardProgressEntity
import com.example.data.local.CollectionCardCrossRef
import com.example.data.local.CustomCollectionEntity
import com.example.data.local.ExamTrack
import com.example.data.local.LearningCardEntity
import com.example.data.local.ReviewLogEntity
import com.example.data.seed.FormulaTricks
import com.example.domain.SpacedRepetitionEngine
import com.example.ui.LocalAppStrings
import com.example.ui.components.ChemStructureCanvas
import com.example.ui.components.GraphPlotCanvas
import com.example.ui.components.InorganicVisualCanvas
import com.example.ui.components.MathExpressionView
import com.example.ui.components.NeuButton
import com.example.ui.components.NeuIconButton
import com.example.ui.components.NeuPillBadge
import com.example.ui.components.NeuWell
import com.example.ui.components.PhysicalVisualCanvas
import com.example.ui.components.PhysicsMathDiagramCanvas
import com.example.ui.theme.NeuTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulaDetailSheet(
    card: LearningCardEntity,
    progress: CardProgressEntity?,
    logs: List<ReviewLogEntity>,
    relatedCards: List<LearningCardEntity>,
    collections: List<CustomCollectionEntity>,
    collectionRefs: List<CollectionCardCrossRef>,
    onDismiss: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenCalculator: (String) -> Unit,
    onSelectRelated: (String) -> Unit,
    onToggleCollection: (Long, Boolean) -> Unit,
    onSubmitReport: (reason: String, note: String) -> Unit
) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    val isHi = s.isHindi
    val accent = neu.subjectAccent(card.subject)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showReportDialog by remember { mutableStateOf(false) }
    var showCollectionsDialog by remember { mutableStateOf(false) }
    val trick = remember(card.id) { FormulaTricks.forCard(card) }
    val visualKey = remember(card.id, card.visualKey) { FormulaTricks.visualKeyForCard(card) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = neu.base
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 34.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NeuPillBadge(text = s.subjectDisplay(card.subject), accentColor = accent)
                    NeuPillBadge(text = s.categoryDisplay(card.category), accentColor = neu.textSecondary)
                }
                Row {
                    NeuIconButton(
                        onClick = { showCollectionsDialog = true },
                        icon = Icons.Rounded.FolderOpen,
                        contentDescription = "Add to collection"
                    )
                    NeuIconButton(
                        onClick = onToggleBookmark,
                        icon = if (progress?.isBookmarked == true) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark",
                        selected = progress?.isBookmarked == true,
                        accentColor = neu.streakAccent
                    )
                    NeuIconButton(
                        onClick = { showReportDialog = true },
                        icon = Icons.Rounded.Flag,
                        contentDescription = "Report error"
                    )
                }
            }

            Text(card.displayTitle(isHi), style = MaterialTheme.typography.headlineMedium, color = neu.textPrimary)
            val classLbl = if (isHi) "कक्षा ${card.classLevel}" else "Class ${card.classLevel}"
            Text(
                "$classLbl  •  ${card.displayUnit(isHi)}  •  ${card.displayChapter(isHi)}  •  ${card.displayTopic(isHi)}",
                style = MaterialTheme.typography.bodySmall,
                color = neu.textSecondary
            )

            // Prominent Expression Well
            NeuWell(
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MathExpressionView(expression = card.expression, color = neu.textPrimary, fontSize = 21.sp)
                    if (card.secondaryExpression.isNotBlank()) {
                        MathExpressionView(expression = card.secondaryExpression, color = accent, fontSize = 17.sp)
                    }
                    if (card.siUnit.isNotBlank()) {
                        Text("${if (isHi) "SI मात्रक" else "SI Unit"}: ${card.siUnit}", style = MaterialTheme.typography.labelSmall, color = accent)
                    }
                }
            }

            // Memory Trick & Shortcut Section (Curated & Bilingual)
            if (trick != null) {
                DetailSection(s.trickLabel, neu.streakAccent) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = neu.streakAccent, modifier = Modifier.size(18.dp))
                        Text(trick.trick(isHi), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = neu.textPrimary)
                    }
                    if (trick.whenToUse(isHi).isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("${s.whenToUseLabel}: ${trick.whenToUse(isHi)}", style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
                    }
                    if (trick.derivation(isHi).isNotBlank()) {
                        Text("${s.derivationLabel}: ${trick.derivation(isHi)}", style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
                    }
                    if (trick.specialCase(isHi).isNotBlank()) {
                        Text("${s.specialCaseLabel}: ${trick.specialCase(isHi)}", style = MaterialTheme.typography.bodySmall, color = accent)
                    }
                }
            }

            // Rich Animated Visual Diagram / Structure / Graph
            when {
                visualKey.startsWith("diagram_") -> {
                    NeuWell(modifier = Modifier.fillMaxWidth().height(205.dp), cornerRadius = 18.dp) {
                        PhysicsMathDiagramCanvas(
                            diagramKey = visualKey,
                            accentColor = accent,
                            secondaryColor = neu.streakAccent,
                            inkColor = neu.textPrimary,
                            modifier = Modifier.fillMaxWidth().height(185.dp)
                        )
                    }
                }
                visualKey == "chem_lab_daniell" || visualKey == "chem_lab_kinetics" -> {
                    NeuWell(modifier = Modifier.fillMaxWidth().height(205.dp), cornerRadius = 18.dp) {
                        PhysicalVisualCanvas(
                            canvasKey = visualKey,
                            accentColor = accent,
                            secondaryColor = neu.streakAccent,
                            inkColor = neu.textPrimary,
                            modifier = Modifier.fillMaxWidth().height(185.dp)
                        )
                    }
                }
                visualKey.startsWith("chem_lab_") -> {
                    NeuWell(modifier = Modifier.fillMaxWidth().height(205.dp), cornerRadius = 18.dp) {
                        InorganicVisualCanvas(
                            canvasKey = visualKey,
                            accentColor = accent,
                            secondaryColor = neu.streakAccent,
                            inkColor = neu.textPrimary,
                            isHindi = isHi,
                            modifier = Modifier.fillMaxWidth().height(185.dp)
                        )
                    }
                }
                visualKey.startsWith("chem_") -> {
                    NeuWell(modifier = Modifier.fillMaxWidth().height(195.dp), cornerRadius = 18.dp) {
                        ChemStructureCanvas(
                            visualKey = visualKey,
                            accentColor = accent,
                            inkColor = neu.textPrimary,
                            interactiveZoom = true,
                            modifier = Modifier.fillMaxWidth().height(170.dp)
                        )
                    }
                }
                visualKey.startsWith("graph_") -> {
                    NeuWell(modifier = Modifier.fillMaxWidth().height(195.dp), cornerRadius = 18.dp) {
                        GraphPlotCanvas(
                            visualKey = visualKey,
                            accentColor = accent,
                            secondaryColor = neu.streakAccent,
                            axisColor = neu.textSecondary,
                            modifier = Modifier.fillMaxWidth().height(170.dp)
                        )
                    }
                }
            }

            if (card.calculatorKey.isNotBlank()) {
                NeuButton(
                    onClick = { onOpenCalculator(card.calculatorKey) },
                    filledAccent = true,
                    accentColor = neu.mathAccent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.openCalculator)
                }
            }

            if (card.reactionReactant.isNotBlank()) {
                DetailSection(if (isHi) "अभिक्रिया पथ" else "Reaction Pathway", accent) {
                    Text("${if (isHi) "अभिकारक" else "Reactant"}: ${card.displayReactant(isHi)}", style = MaterialTheme.typography.bodyMedium, color = neu.textPrimary)
                    Text("${if (isHi) "अभिकर्मक / स्थिति" else "Reagent / Condition"}: ${card.displayReagent(isHi)}", style = MaterialTheme.typography.bodyMedium, color = accent)
                    Text("${if (isHi) "उत्पाद" else "Product"}: ${card.displayProduct(isHi)}", style = MaterialTheme.typography.bodyMedium, color = neu.rememberAccent)
                }
            }

            val varsRaw = card.displayVariables(isHi)
            if (varsRaw.isNotBlank()) {
                DetailSection(s.variablesLabel, accent) {
                    varsRaw.split(";").filter { it.isNotBlank() }.forEach { entry ->
                        val p = entry.split("|")
                        val sym = p.getOrElse(0) { "" }
                        val mean = p.getOrElse(1) { "" }
                        val unit = p.getOrElse(2) { "" }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("$sym — $mean", style = MaterialTheme.typography.bodyMedium, color = neu.textPrimary, modifier = Modifier.weight(1f))
                            if (unit.isNotBlank()) {
                                Text(unit, style = MaterialTheme.typography.labelSmall, color = accent)
                            }
                        }
                    }
                }
            }

            val cond = card.displayCondition(isHi)
            if (cond.isNotBlank()) DetailSection(s.conditionLabel, accent) {
                Text(cond, style = MaterialTheme.typography.bodyMedium, color = neu.textPrimary)
            }
            val assump = card.displayAssumptions(isHi)
            if (assump.isNotBlank()) DetailSection(s.assumptionsLabel, neu.infoAccent) {
                Text(assump, style = MaterialTheme.typography.bodyMedium, color = neu.textPrimary)
            }
            val ex = card.displayExample(isHi)
            if (ex.isNotBlank()) DetailSection(s.exampleLabel, neu.mathAccent) {
                Text(ex, style = MaterialTheme.typography.bodyMedium, color = neu.textPrimary)
            }
            val mistake = card.displayMistake(isHi)
            if (mistake.isNotBlank()) DetailSection(s.commonMistakeLabel, neu.forgetAccent) {
                Text(mistake, style = MaterialTheme.typography.bodyMedium, color = neu.textPrimary)
            }

            // Syllabus & Metadata
            DetailSection(s.syllabusSourceLabel, neu.textSecondary) {
                Text(
                    if (isHi) {
                        "दायरा: ${s.examDisplay(card.examScope)}  •  महत्व: ${card.examRelevance}\nसंस्करण: ${card.syllabusVersion}\nस्रोत: ${card.referenceSource}"
                    } else {
                        "Scope: ${s.examDisplay(card.examScope)}  •  Relevance: ${card.examRelevance}\nVersion: ${card.syllabusVersion}\nSource: ${card.referenceSource}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = neu.textSecondary
                )
            }

            // Memory Status & History
            DetailSection(s.recallHistoryLabel, accent) {
                if (progress == null || progress.totalAttempts == 0) {
                    Text(
                        if (isHi) "अभी तक प्रयास नहीं किया गया — स्क्रॉल करते समय 'याद है' या 'याद नहीं' टैप करें।"
                        else "Not attempted yet — tap Remember or Not Remember while scrolling.",
                        style = MaterialTheme.typography.bodySmall,
                        color = neu.textMuted
                    )
                } else {
                    val nextLbl = SpacedRepetitionEngine.formatNextReviewLabel(progress, isHindi = isHi)
                    Text(
                        if (isHi) {
                            "प्रयास: ${progress.totalAttempts}  •  याद रहे: ${progress.rememberCount}  •  भूले: ${progress.forgetCount}  •  अगला: $nextLbl"
                        } else {
                            "Attempts: ${progress.totalAttempts}  •  Remembered: ${progress.rememberCount}  •  Forgotten: ${progress.forgetCount}  •  Next: $nextLbl"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = neu.textPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.US) }
                    logs.take(5).forEach { log ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = if (log.remembered) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = if (log.remembered) neu.rememberAccent else neu.forgetAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            val remLbl = if (log.remembered) s.rememberBtn else s.notRememberBtn
                            Text(
                                "$remLbl  •  ${fmt.format(Date(log.timestamp))}  •  ${log.mode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = neu.textSecondary
                            )
                        }
                    }
                }
            }

            if (relatedCards.isNotEmpty()) {
                DetailSection(s.relatedLabel, accent) {
                    relatedCards.forEach { rel ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectRelated(rel.id) }
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rel.displayTitle(isHi), style = MaterialTheme.typography.titleSmall, color = neu.textPrimary)
                                Text(rel.displayChapter(isHi), style = MaterialTheme.typography.bodySmall, color = neu.textMuted)
                            }
                            NeuPillBadge(text = s.subjectDisplay(rel.subject), accentColor = neu.subjectAccent(rel.subject))
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        ReportErrorDialog(
            cardTitle = card.displayTitle(isHi),
            onDismiss = { showReportDialog = false },
            onSubmit = { reason, note ->
                onSubmitReport(reason, note)
                showReportDialog = false
            }
        )
    }

    if (showCollectionsDialog) {
        AlertDialog(
            onDismissRequest = { showCollectionsDialog = false },
            title = { Text(if (isHi) "कलेक्शन में सहेजें" else "Save to Collection") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    collections.forEach { col ->
                        val present = collectionRefs.any { it.collectionId == col.id && it.cardId == card.id }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (present) accent.copy(alpha = 0.14f) else Color.Transparent)
                                .clickable { onToggleCollection(col.id, present) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(col.name, style = MaterialTheme.typography.bodyLarge)
                            Icon(
                                imageVector = if (present) Icons.Rounded.CheckCircle else Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                tint = if (present) accent else neu.textMuted
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCollectionsDialog = false }) { Text(if (isHi) "हो गया" else "Done") }
            }
        )
    }
}

@Composable
private fun DetailSection(title: String, accent: Color, content: @Composable () -> Unit) {
    val neu = NeuTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(neu.surface)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = accent)
        content()
    }
}

@Composable
fun ReportErrorDialog(
    cardTitle: String,
    onDismiss: () -> Unit,
    onSubmit: (reason: String, note: String) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.isHindi
    val reasons = if (isHi) {
        listOf(
            "गलत फ़ॉर्मूला",
            "गलत रासायनिक संरचना",
            "गलत व्याख्या",
            "गलत सिलेबस मैपिंग",
            "टाइपिंग त्रुटि",
            "अधूरी जानकारी"
        )
    } else {
        listOf(
            "Incorrect formula",
            "Incorrect chemical structure",
            "Incorrect explanation",
            "Incorrect syllabus mapping",
            "Typographical issue",
            "Missing information"
        )
    }
    var selectedReason by remember(isHi) { mutableStateOf(reasons.first()) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isHi) "सामग्री त्रुटि रिपोर्ट करें" else "Report Content Issue") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(cardTitle, style = MaterialTheme.typography.labelLarge)
                reasons.forEach { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedReason = r }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedReason == r) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(r, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (isHi) "वैकल्पिक टिप्पणी" else "Optional note") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSubmit(selectedReason, note) }) { Text(if (isHi) "रिपोर्ट भेजें" else "Submit Report") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isHi) "रद्द करें" else "Cancel") }
        }
    )
}
