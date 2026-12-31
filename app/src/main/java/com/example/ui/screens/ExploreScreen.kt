package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CardCategory
import com.example.data.local.ExamTrack
import com.example.data.local.LearningCardEntity
import com.example.domain.SpacedRepetitionEngine
import com.example.ui.AppUiState
import com.example.ui.LocalAppStrings
import com.example.ui.components.MathExpressionView
import com.example.ui.components.NeuButton
import com.example.ui.components.NeuCard
import com.example.ui.components.NeuFilterChip
import com.example.ui.components.NeuIconButton
import com.example.ui.components.NeuPillBadge
import com.example.ui.components.NeuWell
import com.example.ui.theme.NeuTheme
import com.example.util.PdfSheetGenerator

@Composable
fun ExploreScreen(
    state: AppUiState,
    initialSubject: String = "All",
    onLaunchFeed: (title: String, cards: List<LearningCardEntity>, startIndex: Int) -> Unit,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    val isHi = s.isHindi
    val context = LocalContext.current

    var query by remember { mutableStateOf("") }
    var selectedSubject by remember(initialSubject) { mutableStateOf(initialSubject) }
    var selectedClass by remember { mutableStateOf("All") }
    var selectedStatus by remember { mutableStateOf("All") }

    val filteredCards by remember(state.allCards, state.progressMap, query, selectedSubject, selectedClass, selectedStatus) {
        derivedStateOf {
            val q = query.trim().lowercase()
            state.allCards.filter { card ->
                val p = state.progressMap[card.id]
                val subjectOk = selectedSubject == "All" || card.subject == selectedSubject
                val classOk = selectedClass == "All" || card.classLevel.toString() == selectedClass
                val statusOk = when (selectedStatus) {
                    "Unseen" -> p == null || p.totalAttempts == 0
                    "Remembered" -> p?.lastAttemptRemembered == true
                    "Weak" -> SpacedRepetitionEngine.isWeak(p)
                    "Due" -> SpacedRepetitionEngine.isDue(p)
                    "Bookmarked" -> p?.isBookmarked == true
                    "Important" -> card.isImportant
                    "Structures" -> card.category == CardCategory.STRUCTURE
                    "Reactions" -> card.category == CardCategory.REACTION
                    "Graphs" -> card.category == CardCategory.GRAPH
                    "Concepts" -> card.category == CardCategory.CONCEPT
                    "Compare" -> card.category == CardCategory.COMPARISON
                    else -> true
                }
                val searchOk = q.isBlank() ||
                    card.title.lowercase().contains(q) ||
                    card.chapter.lowercase().contains(q) ||
                    card.topic.lowercase().contains(q) ||
                    card.unit.lowercase().contains(q) ||
                    card.expression.lowercase().contains(q) ||
                    card.reactionReagent.lowercase().contains(q) ||
                    card.reactionProduct.lowercase().contains(q) ||
                    card.titleHi.lowercase().contains(q) ||
                    card.chapterHi.lowercase().contains(q) ||
                    card.topicHi.lowercase().contains(q) ||
                    card.unitHi.lowercase().contains(q) ||
                    card.conditionHi.lowercase().contains(q) ||
                    card.reactionReagentHi.lowercase().contains(q) ||
                    card.reactionProductHi.lowercase().contains(q)

                subjectOk && classOk && statusOk && searchOk
            }
        }
    }

    val groupedByChapter by remember(filteredCards) {
        derivedStateOf { filteredCards.groupBy { "${it.subject} • ${it.chapter}" } }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(neu.base),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(s.exploreTitle, style = MaterialTheme.typography.headlineLarge, color = neu.textPrimary)
                        Text(
                            "${filteredCards.size} ${s.cardsUnit}  •  ${groupedByChapter.size} ${s.chaptersUnit}",
                            style = MaterialTheme.typography.bodySmall,
                            color = neu.textSecondary
                        )
                    }
                    NeuIconButton(
                        onClick = {
                            if (filteredCards.isNotEmpty()) {
                                val title = if (selectedSubject == "All") {
                                    if (isHi) "FormulaFlow शीट" else "FormulaFlow Sheet"
                                } else {
                                    "${s.subjectDisplay(selectedSubject)} ${if (isHi) "रिवीज़न" else "Revision"}"
                                }
                                PdfSheetGenerator.generateAndShareSheet(
                                    context = context,
                                    title = title,
                                    subtitle = "${if (isHi) "कक्षा" else "Class"} $selectedClass • $selectedStatus",
                                    cards = filteredCards,
                                    isHindi = isHi
                                )
                            }
                        },
                        icon = Icons.Rounded.PictureAsPdf,
                        contentDescription = "Export filtered formulas as PDF sheet",
                        accentColor = neu.physicsAccent,
                        modifier = Modifier.testTag("explore_export_pdf_btn")
                    )
                }
            }

            // Search bar
            item {
                NeuWell(
                    cornerRadius = 18.dp,
                    depth = 3.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = neu.textMuted, modifier = Modifier.size(20.dp))
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = neu.textPrimary),
                            cursorBrush = SolidColor(neu.physicsAccent),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("explore_search_input"),
                            decorationBox = { inner ->
                                if (query.isEmpty()) {
                                    Text(
                                        s.searchHint,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = neu.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                inner()
                            }
                        )
                        if (query.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { query = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = neu.textMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Subject Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "Physics", "Chemistry", "Mathematics")) { sub ->
                        val accent = if (sub == "All") neu.physicsAccent else neu.subjectAccent(sub)
                        val label = if (sub == "All") (if (isHi) "सभी" else "All") else s.subjectDisplay(sub)
                        NeuFilterChip(
                            label = label,
                            selected = selectedSubject == sub,
                            accentColor = accent,
                            onClick = { selectedSubject = sub }
                        )
                    }
                    items(listOf("11", "12")) { cls ->
                        NeuFilterChip(
                            label = if (isHi) "कक्षा $cls" else "Class $cls",
                            selected = selectedClass == cls,
                            accentColor = neu.infoAccent,
                            onClick = { selectedClass = if (selectedClass == cls) "All" else cls }
                        )
                    }
                }
            }

            // Status / Type Filter Chips
            item {
                val statuses = listOf(
                    "All" to (if (isHi) "सभी" else "All"),
                    "Weak" to (if (isHi) "कमज़ोर" else "Weak"),
                    "Due" to (if (isHi) "देय" else "Due"),
                    "Unseen" to (if (isHi) "नए" else "Unseen"),
                    "Remembered" to (if (isHi) "याद रहे" else "Remembered"),
                    "Bookmarked" to (if (isHi) "बुकमार्क" else "Bookmarked"),
                    "Structures" to s.categoryDisplay(CardCategory.STRUCTURE),
                    "Reactions" to s.categoryDisplay(CardCategory.REACTION),
                    "Graphs" to s.categoryDisplay(CardCategory.GRAPH),
                    "Concepts" to s.categoryDisplay(CardCategory.CONCEPT),
                    "Compare" to s.categoryDisplay(CardCategory.COMPARISON)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(statuses, key = { it.first }) { (stKey, stLabel) ->
                        NeuFilterChip(
                            label = stLabel,
                            selected = selectedStatus == stKey,
                            accentColor = when (stKey) {
                                "Weak" -> neu.forgetAccent
                                "Remembered" -> neu.rememberAccent
                                "Bookmarked" -> neu.streakAccent
                                "Structures", "Reactions" -> neu.chemistryAccent
                                else -> neu.physicsAccent
                            },
                            onClick = { selectedStatus = stKey }
                        )
                    }
                }
            }

            if (filteredCards.isNotEmpty()) {
                item {
                    val feedTitle = "${if (selectedSubject == "All") (if (isHi) "सभी" else "All") else s.subjectDisplay(selectedSubject)} • $selectedStatus"
                    NeuButton(
                        onClick = { onLaunchFeed(feedTitle, filteredCards, 0) },
                        accentColor = neu.physicsAccent,
                        cornerRadius = 18.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.scrollAllMatches.format(filteredCards.size))
                    }
                }
            }

            if (filteredCards.isEmpty()) {
                item {
                    NeuCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(28.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(s.noMatchesTitle, style = MaterialTheme.typography.titleMedium, color = neu.textPrimary)
                            Text(s.noMatchesSub, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
                        }
                    }
                }
            } else {
                groupedByChapter.forEach { (chapterKey, cardsInChapter) ->
                    item(key = "hdr_$chapterKey") {
                        val firstCard = cardsInChapter.first()
                        val sub = firstCard.subject
                        val accent = neu.subjectAccent(sub)
                        val chapterDisplay = firstCard.displayChapter(isHi)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapterDisplay,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = neu.textPrimary
                                )
                                Text(
                                    text = "${s.subjectDisplay(sub)} • ${if (isHi) "कक्षा" else "Class"} ${firstCard.classLevel} • ${cardsInChapter.size} ${s.cardsUnit}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                            NeuButton(
                                onClick = {
                                    onLaunchFeed(chapterDisplay, cardsInChapter, 0)
                                },
                                accentColor = accent,
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.reviseBtn, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    items(cardsInChapter, key = { it.id }) { card ->
                        val p = state.progressMap[card.id]
                        val accent = neu.subjectAccent(card.subject)
                        val isWeak = SpacedRepetitionEngine.isWeak(p)
                        NeuCard(
                            onClick = { onOpenDetail(card.id) },
                            cornerRadius = 18.dp,
                            elevation = 4.dp,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        NeuPillBadge(
                                            text = s.categoryDisplay(card.category),
                                            accentColor = accent
                                        )
                                        if (card.examScope == ExamTrack.JEE_ADVANCED) {
                                            NeuPillBadge(text = if (isHi) "एडवांस" else "Adv", accentColor = neu.streakAccent)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (isWeak) {
                                            Icon(Icons.Rounded.WarningAmber, contentDescription = "Weak", tint = neu.forgetAccent, modifier = Modifier.size(16.dp))
                                        }
                                        if (p?.isBookmarked == true) {
                                            Icon(Icons.Rounded.Bookmark, contentDescription = "Bookmarked", tint = neu.streakAccent, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                                Text(card.displayTitle(isHi), style = MaterialTheme.typography.titleSmall, color = neu.textPrimary)
                                NeuWell(
                                    cornerRadius = 12.dp,
                                    depth = 2.dp,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    MathExpressionView(
                                        expression = card.expression,
                                        color = neu.textPrimary,
                                        fontSize = 14.sp,
                                        centered = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
