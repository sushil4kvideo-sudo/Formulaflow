package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ExamTrack
import com.example.notifications.RevisionReminderScheduler
import com.example.ui.AppUiState
import com.example.ui.LocalAppStrings
import com.example.ui.components.NeuButton
import com.example.ui.components.NeuCard
import com.example.ui.components.NeuFilterChip
import com.example.ui.components.NeuLinearProgress
import com.example.ui.components.NeuPillBadge
import com.example.ui.components.NeuSectionHeader
import com.example.ui.theme.NeuTheme
import com.example.util.PdfSheetGenerator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AnalyticsScreen(
    state: AppUiState,
    onToggleTheme: (Boolean) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetExam: (String) -> Unit,
    onSetClass: (String) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onSetFeedWeights: (weak: Int, due: Int, unseen: Int, random: Int) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    val isHi = s.isHindi
    val context = LocalContext.current

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetNotifications(true)
            RevisionReminderScheduler.scheduleDailyReminder(context, state.prefs.reminderHour, state.prefs.reminderMinute)
        } else {
            onSetNotifications(false)
        }
    }

    val totalAttempts = state.allLogs.size
    val totalRemember = state.allLogs.count { it.remembered }
    val totalForget = totalAttempts - totalRemember
    val recallRate = if (totalAttempts == 0) 0 else (totalRemember * 100 / totalAttempts)
    val reviewedUnique = state.progressMap.values.count { it.totalAttempts > 0 }
    val coveragePct = if (state.allCards.isEmpty()) 0 else (reviewedUnique * 100 / state.allCards.size)

    var goalSlider by remember(state.prefs.dailyGoal) { mutableFloatStateOf(state.prefs.dailyGoal.toFloat()) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(s.progressTitle, style = MaterialTheme.typography.headlineLarge, color = neu.textPrimary)
                        Text(s.progressSub, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
                    }
                    NeuPillBadge(
                        text = "${state.streakDays}${if (isHi) " दि." else "d"}",
                        accentColor = neu.streakAccent,
                        leadingIcon = Icons.Rounded.LocalFireDepartment
                    )
                }
            }

            // Key honest stats grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        s.coverageLabel,
                        "$coveragePct%",
                        if (isHi) "$reviewedUnique/${state.allCards.size} देखे" else "$reviewedUnique/${state.allCards.size} seen",
                        neu.physicsAccent,
                        Modifier.weight(1f)
                    )
                    StatTile(
                        s.recallRateLabel,
                        "$recallRate%",
                        if (isHi) "$totalAttempts कुल प्रयास" else "$totalAttempts total",
                        neu.rememberAccent,
                        Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        s.rememberedLabel,
                        "$totalRemember",
                        if (isHi) "सफल लॉग" else "successful logs",
                        neu.mathAccent,
                        Modifier.weight(1f)
                    )
                    StatTile(
                        s.forgotLabel,
                        "$totalForget",
                        if (isHi) "मज़बूती जारी" else "strengthening",
                        neu.forgetAccent,
                        Modifier.weight(1f)
                    )
                }
            }

            // Weekly Activity Bar Chart
            item {
                NeuCard(cornerRadius = 22.dp, contentPadding = PaddingValues(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(s.last7Days, style = MaterialTheme.typography.titleMedium, color = neu.textPrimary)
                        val maxVal = (state.weeklyActivity.maxOfOrNull { it.total } ?: 1).coerceAtLeast(1)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        ) {
                            val barCount = state.weeklyActivity.size.coerceAtLeast(1)
                            val slotW = size.width / barCount
                            val barW = slotW * 0.48f
                            state.weeklyActivity.forEachIndexed { idx, day ->
                                val x = idx * slotW + (slotW - barW) / 2f
                                drawRoundRect(
                                    color = neu.insetWell,
                                    topLeft = Offset(x, 0f),
                                    size = Size(barW, size.height),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                                val frac = day.total.toFloat() / maxVal
                                if (frac > 0f) {
                                    val bh = (size.height * frac).coerceAtLeast(10f)
                                    drawRoundRect(
                                        color = neu.physicsAccent,
                                        topLeft = Offset(x, size.height - bh),
                                        size = Size(barW, bh),
                                        cornerRadius = CornerRadius(12f, 12f)
                                    )
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            state.weeklyActivity.forEach { day ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${day.total}", style = MaterialTheme.typography.labelSmall, color = neu.textPrimary)
                                    Text(day.label, style = MaterialTheme.typography.labelSmall, color = neu.textMuted)
                                }
                            }
                        }
                    }
                }
            }

            // Revision Calendar (Compact 4-week rolling visual grid)
            item {
                val activeDays = remember(state.allLogs) { state.allLogs.map { it.dayKey }.toSet() }
                val dueDays = remember(state.progressMap) {
                    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    state.progressMap.values.filter { it.nextReviewAt > 0L }.map {
                        fmt.format(java.util.Date(it.nextReviewAt))
                    }.toSet()
                }
                NeuCard(cornerRadius = 22.dp, contentPadding = PaddingValues(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = neu.physicsAccent, modifier = Modifier.size(20.dp))
                            Text(s.revisionCalendar, style = MaterialTheme.typography.titleMedium, color = neu.textPrimary)
                        }
                        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        val cal = Calendar.getInstance()
                        cal.add(Calendar.DAY_OF_YEAR, -13)
                        val daysList = (0..20).map {
                            val key = fmt.format(cal.time)
                            val dom = cal.get(Calendar.DAY_OF_MONTH)
                            cal.add(Calendar.DAY_OF_YEAR, 1)
                            Triple(key, dom, key == SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date()))
                        }
                        daysList.chunked(7).forEach { week ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                week.forEach { (key, dom, isToday) ->
                                    val didStudy = key in activeDays
                                    val hasDue = key in dueDays
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isToday -> neu.physicsAccent.copy(alpha = 0.22f)
                                                    didStudy -> neu.rememberAccent.copy(alpha = 0.16f)
                                                    else -> neu.insetWell.copy(alpha = 0.55f)
                                                }
                                            ),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text("$dom", style = MaterialTheme.typography.labelSmall, color = if (isToday) neu.physicsAccent else neu.textPrimary)
                                        if (didStudy || hasDue) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(if (didStudy) neu.rememberAccent else neu.streakAccent)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(if (isHi) "● पूर्ण" else "● Completed", style = MaterialTheme.typography.labelSmall, color = neu.rememberAccent)
                            Text(if (isHi) "● देय निर्धारित" else "● Scheduled due", style = MaterialTheme.typography.labelSmall, color = neu.streakAccent)
                        }
                    }
                }
            }

            // Subject Mastery Breakdown
            item {
                NeuSectionHeader(title = s.subjectMastery)
            }
            item {
                NeuCard(cornerRadius = 22.dp, contentPadding = PaddingValues(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.subjectStats.forEach { stat ->
                            val accent = neu.subjectAccent(stat.subject)
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(s.subjectDisplay(stat.subject), style = MaterialTheme.typography.titleSmall, color = neu.textPrimary)
                                    Text(
                                        "${stat.masteredCards}/${stat.totalCards} ${s.masteredLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent
                                    )
                                }
                                NeuLinearProgress(
                                    progress = if (stat.totalCards == 0) 0f else stat.masteredCards.toFloat() / stat.totalCards,
                                    accentColor = accent
                                )
                            }
                        }
                    }
                }
            }

            // PDF Formula Sheet Export
            item {
                NeuButton(
                    onClick = {
                        PdfSheetGenerator.generateAndShareSheet(
                            context = context,
                            title = if (isHi) {
                                "पूर्ण ${s.examDisplay(state.prefs.selectedExam)} फ़ॉर्मूला शीट"
                            } else {
                                "Complete ${s.examDisplay(state.prefs.selectedExam)} Formula Sheet"
                            },
                            subtitle = if (isHi) "भौतिक • रसायन • गणित" else "Verified Physics • Chemistry • Mathematics",
                            cards = state.activePool,
                            isHindi = isHi
                        )
                    },
                    filledAccent = true,
                    accentColor = neu.physicsAccent,
                    modifier = Modifier.fillMaxWidth().testTag("export_full_pdf_btn")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.generatePdf)
                }
            }

            // Preferences & Settings
            item {
                NeuSectionHeader(title = s.studyPrefs)
            }
            item {
                NeuCard(cornerRadius = 22.dp, contentPadding = PaddingValues(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Language Switcher (English / pure Hindi)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, tint = neu.streakAccent)
                            Text(s.syllabusLanguage, style = MaterialTheme.typography.titleSmall, color = neu.textPrimary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeuFilterChip(
                                label = "English",
                                selected = !isHi,
                                accentColor = neu.physicsAccent,
                                onClick = { onSetLanguage("en") },
                                modifier = Modifier.testTag("settings_lang_en")
                            )
                            NeuFilterChip(
                                label = "हिंदी (देवनागरी)",
                                selected = isHi,
                                accentColor = neu.streakAccent,
                                onClick = { onSetLanguage("hi") },
                                modifier = Modifier.testTag("settings_lang_hi")
                            )
                        }

                        // Theme Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(
                                    if (state.prefs.darkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    contentDescription = null,
                                    tint = neu.physicsAccent
                                )
                                Column {
                                    Text(s.darkThemeTitle, style = MaterialTheme.typography.titleSmall, color = neu.textPrimary)
                                    Text(
                                        if (isHi) "सॉफ्ट शैडो के साथ गहरी सतहें" else "Crafted obsidian surfaces & soft shadows",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = neu.textMuted
                                    )
                                }
                            }
                            Switch(
                                checked = state.prefs.darkTheme,
                                onCheckedChange = onToggleTheme,
                                colors = SwitchDefaults.colors(checkedTrackColor = neu.physicsAccent),
                                modifier = Modifier.testTag("settings_dark_theme_switch")
                            )
                        }

                        // Notification Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = neu.streakAccent)
                                Column {
                                    Text(s.dailyReminderTitle, style = MaterialTheme.typography.titleSmall, color = neu.textPrimary)
                                    Text(
                                        if (isHi) "शाम 7:30 बजे देय फ़ॉर्मूलों की याद" else "Gentle nudge at 7:30 PM for due formulas",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = neu.textMuted
                                    )
                                }
                            }
                            Switch(
                                checked = state.prefs.notificationsEnabled,
                                onCheckedChange = { enable ->
                                    if (enable) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            onSetNotifications(true)
                                            RevisionReminderScheduler.scheduleDailyReminder(context, state.prefs.reminderHour, state.prefs.reminderMinute)
                                        }
                                    } else {
                                        onSetNotifications(false)
                                        RevisionReminderScheduler.cancelReminder(context)
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = neu.streakAccent)
                            )
                        }

                        // Exam selector
                        Text(if (isHi) "सिलेबस ट्रैक" else "Syllabus Track", style = MaterialTheme.typography.labelLarge, color = neu.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeuFilterChip(
                                label = s.examDisplay(ExamTrack.JEE_MAIN),
                                selected = state.prefs.selectedExam == ExamTrack.JEE_MAIN,
                                onClick = { onSetExam(ExamTrack.JEE_MAIN) }
                            )
                            NeuFilterChip(
                                label = s.examDisplay(ExamTrack.JEE_ADVANCED),
                                selected = state.prefs.selectedExam == ExamTrack.JEE_ADVANCED,
                                onClick = { onSetExam(ExamTrack.JEE_ADVANCED) }
                            )
                        }

                        // Class selector
                        Text(if (isHi) "कक्षा फ़िल्टर" else "Class Filter", style = MaterialTheme.typography.labelLarge, color = neu.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val classList = if (isHi) {
                                listOf("11" to "कक्षा 11", "12" to "कक्षा 12", "BOTH" to "11 + 12")
                            } else {
                                listOf("11" to "Class 11", "12" to "Class 12", "BOTH" to "11 + 12")
                            }
                            classList.forEach { (k, lbl) ->
                                NeuFilterChip(
                                    label = lbl,
                                    selected = state.prefs.selectedClass == k,
                                    onClick = { onSetClass(k) }
                                )
                            }
                        }

                        // Daily Goal Slider
                        Text(
                            if (isHi) "दैनिक लक्ष्य: ${goalSlider.toInt()} कार्ड/दिन" else "Daily Goal: ${goalSlider.toInt()} cards/day",
                            style = MaterialTheme.typography.labelLarge,
                            color = neu.textSecondary
                        )
                        Slider(
                            value = goalSlider,
                            onValueChange = { goalSlider = it },
                            onValueChangeFinished = { onSetDailyGoal(goalSlider.toInt()) },
                            valueRange = 10f..100f,
                            steps = 17,
                            colors = SliderDefaults.colors(thumbColor = neu.physicsAccent, activeTrackColor = neu.physicsAccent)
                        )

                        // Smart Feed Mix presets
                        Text(
                            if (isHi) {
                                "स्मार्ट मिक्स: ${state.prefs.weakWeightPct}% कमज़ोर • ${state.prefs.dueWeightPct}% देय • ${state.prefs.unseenWeightPct}% नए • ${state.prefs.randomWeightPct}% रैंडम"
                            } else {
                                "Smart Feed Mix: ${state.prefs.weakWeightPct}% Weak • ${state.prefs.dueWeightPct}% Due • ${state.prefs.unseenWeightPct}% New • ${state.prefs.randomWeightPct}% Random"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = neu.textSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeuFilterChip(
                                label = if (isHi) "संतुलित" else "Balanced",
                                selected = state.prefs.weakWeightPct == 40,
                                onClick = { onSetFeedWeights(40, 30, 20, 10) }
                            )
                            NeuFilterChip(
                                label = if (isHi) "कमज़ोर पर ध्यान" else "Weak Focus",
                                selected = state.prefs.weakWeightPct == 60,
                                onClick = { onSetFeedWeights(60, 25, 10, 5) }
                            )
                            NeuFilterChip(
                                label = if (isHi) "नए खोजें" else "Explore New",
                                selected = state.prefs.unseenWeightPct == 50,
                                onClick = { onSetFeedWeights(20, 20, 50, 10) }
                            )
                        }
                    }
                }
            }

            // Offline Ready & Error Reports Status
            item {
                NeuCard(cornerRadius = 20.dp, contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = neu.rememberAccent, modifier = Modifier.size(20.dp))
                            Text(s.offlineReadyFmt.format(state.allCards.size), style = MaterialTheme.typography.labelMedium, color = neu.textPrimary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Flag, contentDescription = null, tint = neu.textMuted, modifier = Modifier.size(18.dp))
                            Text(
                                if (isHi) "${state.errorReports.size} त्रुटि रिपोर्ट स्थानीय रूप से दर्ज"
                                else "${state.errorReports.size} content issue reports logged locally",
                                style = MaterialTheme.typography.bodySmall,
                                color = neu.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    sub: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val neu = NeuTheme.colors
    NeuCard(cornerRadius = 20.dp, elevation = 5.dp, contentPadding = PaddingValues(14.dp), modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = neu.textMuted)
            Text(value, style = MaterialTheme.typography.displayMedium, color = accent)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
        }
    }
}
