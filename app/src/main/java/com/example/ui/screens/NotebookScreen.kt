package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.LearningCardEntity
import com.example.domain.FormulaCalculators
import com.example.domain.SpacedRepetitionEngine
import com.example.ui.AppUiState
import com.example.ui.LocalAppStrings
import com.example.ui.components.NeuButton
import com.example.ui.components.NeuCard
import com.example.ui.components.NeuIconButton
import com.example.ui.components.NeuLinearProgress
import com.example.ui.components.NeuPillBadge
import com.example.ui.components.NeuSectionHeader
import com.example.ui.theme.NeuTheme

@Composable
fun NotebookScreen(
    state: AppUiState,
    onStartDaily20: () -> Unit,
    onLaunchFeed: (title: String, cards: List<LearningCardEntity>, mode: String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenCalculator: (String) -> Unit,
    onCreateCollection: (name: String, desc: String, accentHex: String) -> Unit,
    onDeleteCollection: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    val isHi = s.isHindi
    var showCreateDialog by remember { mutableStateOf(false) }

    val weakCards = remember(state.allCards, state.progressMap) {
        state.allCards.filter { SpacedRepetitionEngine.isWeak(state.progressMap[it.id]) }
            .sortedByDescending { state.progressMap[it.id]?.forgetCount ?: 0 }
    }
    val bookmarkedCards = remember(state.allCards, state.progressMap) {
        state.allCards.filter { state.progressMap[it.id]?.isBookmarked == true }
    }

    val challenge = state.dailyChallenge
    val dailyDone = challenge?.completedCount ?: 0
    val dailyAcc = if (dailyDone == 0) 0 else ((challenge?.rememberedCount ?: 0) * 100 / dailyDone)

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(s.notebookTitle, style = MaterialTheme.typography.headlineLarge, color = neu.textPrimary)
                    Text(s.notebookSub, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
                }
            }

            // Daily 20 Challenge Card
            item {
                NeuCard(
                    cornerRadius = 24.dp,
                    elevation = 6.dp,
                    accentColor = neu.streakAccent,
                    onClick = onStartDaily20,
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("notebook_daily20_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(neu.streakAccent.copy(alpha = if (neu.isDark) 0.24f else 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = neu.streakAccent, modifier = Modifier.size(24.dp))
                                }
                                Column {
                                    Text(s.daily20Title, style = MaterialTheme.typography.titleLarge, color = neu.textPrimary)
                                    Text(s.daily20Sub, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
                                }
                            }
                            NeuPillBadge(text = "$dailyDone/20", accentColor = neu.streakAccent)
                        }
                        NeuLinearProgress(progress = dailyDone / 20f, accentColor = neu.streakAccent)
                        Text(
                            if (dailyDone == 0) {
                                if (isHi) "आज के 20 फ़ॉर्मूलों का अभ्यास शुरू करने के लिए टैप करें" else "Tap to start today's curated 20-card drill"
                            } else {
                                if (isHi) "आज की सटीकता: $dailyAcc% याद रहे" else "Accuracy today: $dailyAcc% remembered"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = neu.textMuted
                        )
                    }
                }
            }

            // Weak Formula Notebook
            item {
                NeuSectionHeader(
                    title = s.weakNotebookTitle,
                    subtitle = if (isHi) "${weakCards.size} फ़ॉर्मूले 'याद नहीं' में चिह्नित" else "${weakCards.size} formulas marked Not Remember",
                    actionLabel = if (weakCards.isNotEmpty()) s.reviseAll else null,
                    onActionClick = { onLaunchFeed(if (isHi) "कमज़ोर फ़ॉर्मूले" else "Weak Formulas", weakCards, "WEAK") }
                )
            }
            if (weakCards.isEmpty()) {
                item {
                    NeuCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = neu.rememberAccent, modifier = Modifier.size(24.dp))
                            Text(
                                if (isHi) "आपकी कमज़ोर नोटबुक साफ़ है! 'याद नहीं' दबाए गए फ़ॉर्मूले यहाँ अपने आप आ जाएँगे।"
                                else "Your Weak Notebook is clean! Cards you mark 'Not Remember' appear here automatically.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = neu.textSecondary
                            )
                        }
                    }
                }
            } else {
                items(weakCards.take(6), key = { "weak_${it.id}" }) { card ->
                    val p = state.progressMap[card.id]
                    NeuCard(
                        onClick = { onOpenDetail(card.id) },
                        cornerRadius = 18.dp,
                        elevation = 4.dp,
                        accentColor = neu.forgetAccent,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(card.displayTitle(isHi), style = MaterialTheme.typography.titleSmall, color = neu.textPrimary)
                                val forgotLbl = if (isHi) "${p?.forgetCount ?: 1}× भूले" else "Forgotten ${p?.forgetCount ?: 1}×"
                                Text(
                                    "${s.subjectDisplay(card.subject)} • ${card.displayChapter(isHi)} • $forgotLbl",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = neu.forgetAccent
                                )
                            }
                            NeuPillBadge(
                                text = SpacedRepetitionEngine.formatNextReviewLabel(p, isHindi = isHi),
                                accentColor = neu.forgetAccent
                            )
                        }
                    }
                }
            }

            // Bookmarks
            item {
                NeuSectionHeader(
                    title = s.bookmarksTitle,
                    subtitle = "${bookmarkedCards.size} ${s.cardsUnit}",
                    actionLabel = if (bookmarkedCards.isNotEmpty()) (if (isHi) "स्क्रॉल" else "Scroll") else null,
                    onActionClick = { onLaunchFeed(if (isHi) "बुकमार्क" else "Bookmarks", bookmarkedCards, "LIBRARY") }
                )
            }
            if (bookmarkedCards.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(bookmarkedCards, key = { "bm_${it.id}" }) { card ->
                            val accent = neu.subjectAccent(card.subject)
                            NeuCard(
                                onClick = { onOpenDetail(card.id) },
                                cornerRadius = 18.dp,
                                elevation = 4.dp,
                                contentPadding = PaddingValues(14.dp),
                                modifier = Modifier.width(185.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = neu.streakAccent, modifier = Modifier.size(14.dp))
                                        Text(s.subjectDisplay(card.subject), style = MaterialTheme.typography.labelSmall, color = accent)
                                    }
                                    Text(card.displayTitle(isHi), style = MaterialTheme.typography.titleSmall, color = neu.textPrimary, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            }

            // Custom Collections
            item {
                NeuSectionHeader(
                    title = s.collectionsTitle,
                    subtitle = if (isHi) "अंतिम समय के रिवीज़न डेक व्यवस्थित करें" else "Organize last-minute revision decks",
                    actionLabel = if (isHi) "+ नया" else "+ New",
                    onActionClick = { showCreateDialog = true }
                )
            }
            items(state.collections, key = { "col_${it.id}" }) { col ->
                val refIds = state.collectionRefs.filter { it.collectionId == col.id }.map { it.cardId }.toSet()
                val cardsInCol = state.allCards.filter { it.id in refIds }
                val colColor = remember(col.accentHex) {
                    runCatching { Color(android.graphics.Color.parseColor("#${col.accentHex}")) }.getOrDefault(neu.physicsAccent)
                }
                NeuCard(
                    onClick = {
                        if (cardsInCol.isNotEmpty()) onLaunchFeed(col.name, cardsInCol, "LIBRARY")
                    },
                    cornerRadius = 20.dp,
                    elevation = 5.dp,
                    accentColor = colColor,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colColor.copy(alpha = if (neu.isDark) 0.24f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = colColor, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(col.name, style = MaterialTheme.typography.titleMedium, color = neu.textPrimary)
                            Text(
                                "${cardsInCol.size} cards${if (col.description.isNotBlank()) " • ${col.description}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = neu.textSecondary,
                                maxLines = 1
                            )
                        }
                        NeuIconButton(
                            onClick = { onDeleteCollection(col.id) },
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete collection ${col.name}",
                            tint = neu.textMuted,
                            visualSize = 38.dp,
                            iconSize = 19.dp
                        )
                    }
                }
            }

            // Formula Calculators
            item {
                NeuSectionHeader(
                    title = s.calculatorsTitle,
                    subtitle = if (isHi) "चरण-दर-चरण मान रखना व SI मात्रक जाँच" else "Step-by-step substitution & SI unit checking"
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(FormulaCalculators.all, key = { it.key }) { calc ->
                        NeuCard(
                            onClick = { onOpenCalculator(calc.key) },
                            cornerRadius = 18.dp,
                            elevation = 4.dp,
                            accentColor = neu.mathAccent,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier.width(175.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Calculate, contentDescription = null, tint = neu.mathAccent, modifier = Modifier.size(20.dp))
                                Text(calc.title, style = MaterialTheme.typography.titleSmall, color = neu.textPrimary, maxLines = 2)
                                Text(calc.formulaDisplay, style = MaterialTheme.typography.labelSmall, color = neu.textSecondary, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(if (isHi) "नया कलेक्शन" else "New Collection") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(if (isHi) "कलेक्शन का नाम" else "Collection name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(if (isHi) "संक्षिप्त नोट (वैकल्पिक)" else "Short note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onCreateCollection(name, desc, "3461E5")
                    showCreateDialog = false
                }) { Text(if (isHi) "बनाएँ" else "Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text(if (isHi) "रद्द करें" else "Cancel") }
            }
        )
    }
}
