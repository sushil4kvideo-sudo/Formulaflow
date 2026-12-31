package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Hexagon
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CardCategory
import com.example.ui.AppUiState
import com.example.ui.LocalAppStrings
import com.example.ui.SubjectStats
import com.example.ui.components.NeuCircularProgress
import com.example.ui.components.NeuLinearProgress
import com.example.ui.components.OrganicMoleculeCanvas
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.OrganicTealDark
import com.example.ui.theme.OrganicTealLight

/**
 * Refined editorial Home screen — crisp hierarchy, restrained surfaces (no nested card soup),
 * featured Chemistry Visual Lab spotlight, animated daily ring, and sleek left-accent subject rows.
 */
@Composable
fun HomeScreen(
    state: AppUiState,
    onStartSmartRevision: () -> Unit,
    onStartWeakFeed: () -> Unit,
    onContinueLast: () -> Unit,
    onStartDaily20: () -> Unit,
    onStartHideMode: () -> Unit,
    onOpenChemLab: () -> Unit,
    onOpenSubject: (String) -> Unit,
    onOpenCategoryFeed: (String, String) -> Unit,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSwitchExam: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    val organicTeal = if (neu.isDark) OrganicTealDark else OrganicTealLight
    val previewAvatar = if (LocalInspectionMode.current) painterResource(R.drawable.img_student_avatar) else null

    val dailyGoal = state.prefs.dailyGoal.coerceAtLeast(1)
    val dailyFraction = (state.todayCompleted.toFloat() / dailyGoal).coerceIn(0f, 1f)
    val remaining = (dailyGoal - state.todayCompleted).coerceAtLeast(0)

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
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // A. Clean Editorial Masthead
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.img_student_avatar,
                        contentDescription = "Profile avatar",
                        placeholder = previewAvatar,
                        error = previewAvatar,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(1.2.dp, neu.divider, CircleShape)
                            .clickable(onClick = onOpenSettings)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${s.greetingPrefix} ${state.prefs.studentName}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = neu.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = s.examDisplay(state.prefs.selectedExam),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = neu.physicsAccent,
                                modifier = Modifier
                                    .clickable(onClick = onSwitchExam)
                                    .testTag("home_exam_badge")
                            )
                            Text("·", color = neu.textMuted)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = neu.streakAccent, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "${state.streakDays}${s.streakSuffix}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = neu.streakAccent
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (s.isHindi) neu.streakAccent else neu.surface)
                            .border(0.8.dp, if (s.isHindi) neu.streakAccent else neu.divider, RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleLanguage)
                            .padding(horizontal = 11.dp, vertical = 8.dp)
                            .testTag("home_lang_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (s.isHindi) "हिंदी" else "EN",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (s.isHindi) Color.White else neu.textPrimary
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(neu.surface)
                            .border(0.8.dp, neu.divider, CircleShape)
                            .testTag("home_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (neu.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle theme",
                            tint = neu.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // B. Hero Start Reels + Daily Ring Panel
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(neu.surface)
                        .border(0.9.dp, neu.divider, RoundedCornerShape(24.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        NeuCircularProgress(
                            progress = dailyFraction,
                            accentColor = neu.physicsAccent,
                            size = 82.dp,
                            strokeWidth = 8.dp
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${state.todayCompleted}",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = neu.textPrimary
                                )
                                Text(
                                    text = "/$dailyGoal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = neu.textMuted
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (remaining == 0) s.dailyGoalDone else s.cardsRemainingFmt.format(remaining),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = neu.textPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                InlineStat(s.dueLabel, "${state.dueCount}", neu.infoAccent)
                                InlineStat(s.weakLabel, "${state.weakCount}", neu.forgetAccent)
                                InlineStat(s.newLabel, "${state.unseenCount}", neu.mathAccent)
                            }
                        }
                    }

                    // Primary Start Reels CTA
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(neu.physicsAccent)
                            .clickable(onClick = onStartSmartRevision)
                            .padding(vertical = 15.dp, horizontal = 18.dp)
                            .testTag("start_random_revision_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.startRandomRevision,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // C. Featured CHEMISTRY VISUAL LAB Spotlight Banner
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    neu.chemistryAccent.copy(alpha = if (neu.isDark) 0.28f else 0.14f),
                                    organicTeal.copy(alpha = if (neu.isDark) 0.20f else 0.10f)
                                )
                            )
                        )
                        .border(1.dp, neu.chemistryAccent.copy(alpha = 0.30f), RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenChemLab)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("home_chem_lab_card"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OrganicMoleculeCanvas(
                        molKey = "phenol",
                        accentColor = neu.chemistryAccent,
                        inkColor = neu.textPrimary,
                        modifier = Modifier.size(width = 62.dp, height = 66.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = if (s.isHindi) "नया · इंटरएक्टिव" else "NEW · INTERACTIVE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, fontSize = 9.5.sp),
                            color = neu.chemistryAccent
                        )
                        Text(
                            text = s.chemLabTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = neu.textPrimary
                        )
                        Text(
                            text = s.chemLabSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = neu.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = s.chemLabTitle,
                        tint = neu.chemistryAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // D. Compact 2×2 Smart Study Strip (hairline, clean)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(neu.surface)
                        .border(0.8.dp, neu.divider, RoundedCornerShape(20.dp))
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        QuickStripCell(s.weakDeck, "${state.weakCount} ${s.cardsUnit}", Icons.Rounded.WarningAmber, neu.forgetAccent, onStartWeakFeed, Modifier.weight(1f).testTag("quick_weak_btn"))
                        Box(Modifier.width(0.8.dp).height(64.dp).background(neu.divider))
                        QuickStripCell(s.daily20, "${state.dailyChallenge?.completedCount ?: 0}/20", Icons.Rounded.Bolt, neu.streakAccent, onStartDaily20, Modifier.weight(1f).testTag("quick_daily20_btn"))
                    }
                    HorizontalDivider(color = neu.divider, thickness = 0.8.dp)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        QuickStripCell(s.continueTitle, s.lastSpot, Icons.Rounded.Replay, neu.infoAccent, onContinueLast, Modifier.weight(1f).testTag("quick_continue_btn"))
                        Box(Modifier.width(0.8.dp).height(64.dp).background(neu.divider))
                        QuickStripCell(s.hideMode, s.recallQuiz, Icons.Rounded.VisibilityOff, neu.chemistryAccent, onStartHideMode, Modifier.weight(1f).testTag("quick_hide_btn"))
                    }
                }
            }

            // E. Editorial Subject Progress Rows (with clean left accent bar)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(s.yourSubjects, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = neu.textPrimary)
                    Text(s.classMappedSub, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
                }
            }
            items(state.subjectStats, key = { it.subject }) { stat ->
                SubjectProgressRow(stat = stat, onClick = { onOpenSubject(stat.subject) })
            }

            // F. Quick Discovery Horizontal Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(s.quickDiscovery, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = neu.textPrimary)
                    Text(s.quickDiscoverySub, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
                }
            }
            item {
                val discoveryItems = listOf(
                    DiscoveryTile(s.categoryDisplay(CardCategory.REACTION), CardCategory.REACTION, Icons.Rounded.Science, neu.chemistryAccent),
                    DiscoveryTile(s.categoryDisplay(CardCategory.STRUCTURE), CardCategory.STRUCTURE, Icons.Rounded.Hexagon, organicTeal),
                    DiscoveryTile(s.categoryDisplay(CardCategory.GRAPH), CardCategory.GRAPH, Icons.Rounded.AutoGraph, neu.physicsAccent),
                    DiscoveryTile(s.categoryDisplay(CardCategory.CONCEPT), CardCategory.CONCEPT, Icons.Rounded.Lightbulb, neu.streakAccent),
                    DiscoveryTile(s.categoryDisplay(CardCategory.COMPARISON), CardCategory.COMPARISON, Icons.Rounded.CompareArrows, neu.infoAccent),
                    DiscoveryTile(s.categoryDisplay(CardCategory.IDENTITY), CardCategory.IDENTITY, Icons.Rounded.Functions, neu.mathAccent),
                    DiscoveryTile(s.categoryDisplay(CardCategory.UNITS_DIMENSIONS), CardCategory.UNITS_DIMENSIONS, Icons.Rounded.Straighten, neu.physicsAccent),
                    DiscoveryTile(s.categoryDisplay(CardCategory.SHORTCUT), CardCategory.SHORTCUT, Icons.Rounded.Speed, neu.mathAccent),
                    DiscoveryTile(s.categoryDisplay(CardCategory.EXCEPTION), CardCategory.EXCEPTION, Icons.Rounded.Explore, neu.forgetAccent),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(discoveryItems, key = { it.category }) { item ->
                        val count = state.allCards.count { it.category == item.category }
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(neu.surface)
                                .border(0.8.dp, neu.divider, RoundedCornerShape(16.dp))
                                .clickable { onOpenCategoryFeed(item.title, item.category) }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("discovery_${item.category}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(item.icon, contentDescription = null, tint = item.accent, modifier = Modifier.size(20.dp))
                            Column {
                                Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = neu.textPrimary)
                                Text("$count ${s.cardsUnit}", style = MaterialTheme.typography.labelSmall, color = neu.textMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class DiscoveryTile(val title: String, val category: String, val icon: ImageVector, val accent: Color)

@Composable
private fun InlineStat(label: String, value: String, color: Color) {
    val neu = NeuTheme.colors
    Column {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = neu.textMuted)
    }
}

@Composable
private fun QuickStripCell(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = NeuTheme.colors
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = neu.textPrimary, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = neu.textMuted, maxLines = 1)
        }
    }
}

@Composable
private fun SubjectProgressRow(stat: SubjectStats, onClick: () -> Unit) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    val accent = neu.subjectAccent(stat.subject)
    val icon = when (stat.subject) {
        "Physics" -> Icons.Rounded.ElectricBolt
        "Chemistry" -> Icons.Rounded.Science
        else -> Icons.Rounded.Calculate
    }
    val pct = (stat.completionFraction * 100).toInt()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(neu.surface)
            .border(0.8.dp, neu.divider, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("subject_card_${stat.subject}")
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(92.dp)
                .background(accent)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                    Column {
                        Text(s.subjectDisplay(stat.subject), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = neu.textPrimary)
                        Text("${stat.totalCards} ${s.cardsUnit} · ${stat.chapters} ${s.chaptersUnit}", style = MaterialTheme.typography.labelSmall, color = neu.textMuted)
                    }
                }
                Text("$pct%", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = accent)
            }
            NeuLinearProgress(progress = stat.completionFraction, accentColor = accent)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("${s.weakLabel}: ${stat.weakCards}", style = MaterialTheme.typography.labelSmall, color = if (stat.weakCards > 0) neu.forgetAccent else neu.textMuted)
                Text("${s.dueLabel}: ${stat.dueCards}", style = MaterialTheme.typography.labelSmall, color = if (stat.dueCards > 0) neu.infoAccent else neu.textMuted)
                Text("${s.masteredLabel}: ${stat.masteredCards}", style = MaterialTheme.typography.labelSmall, color = neu.mathAccent)
            }
        }
    }
}
