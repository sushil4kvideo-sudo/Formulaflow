package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ExamTrack
import com.example.data.local.LearningCardEntity
import com.example.ui.components.neuInset
import com.example.ui.components.neuRaised
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.CalculatorDialog
import com.example.ui.screens.ChemistryLabScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FormulaDetailSheet
import com.example.ui.screens.FormulaReelsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotebookScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ReportErrorDialog
import com.example.ui.theme.FormulaFlowTheme
import com.example.ui.theme.NeuTheme

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private fun buildMainTabs(s: AppStrings) = listOf(
    NavTab(s.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavTab(s.navChemLab, Icons.Rounded.Science, Icons.Outlined.Science, "nav_chem_lab"),
    NavTab(s.navLibrary, Icons.Rounded.LibraryBooks, Icons.Outlined.LibraryBooks, "nav_library"),
    NavTab(s.navProgress, Icons.Rounded.Analytics, Icons.Outlined.Analytics, "nav_progress")
)

@Composable
fun FormulaFlowRoot(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeFeed by viewModel.activeFeed.collectAsStateWithLifecycle()
    val feedbackBanner by viewModel.lastFeedbackBanner.collectAsStateWithLifecycle()
    val detailCardId by viewModel.selectedDetailCardId.collectAsStateWithLifecycle()

    var currentTab by remember { mutableIntStateOf(0) }
    var librarySubTab by remember { mutableIntStateOf(0) } // 0 = Explore, 1 = Notebook
    var exploreSubject by remember { mutableStateOf("All") }
    var activeCalcKey by remember { mutableStateOf<String?>(null) }
    var reportingCard by remember { mutableStateOf<LearningCardEntity?>(null) }

    val isHindi = state.prefs.language == "hi"
    val toggleLanguage: () -> Unit = { viewModel.setLanguage(if (isHindi) "en" else "hi") }

    FormulaFlowTheme(darkTheme = state.prefs.darkTheme, isHindi = isHindi) {
        val neu = NeuTheme.colors
        val s = LocalAppStrings.current
        val tabs = remember(s) { buildMainTabs(s) }

        if (!state.isReady) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(neu.base),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.appName, style = MaterialTheme.typography.displayLarge, color = neu.physicsAccent)
                    Text(
                        if (isHindi) "ऑफ़लाइन सिलेबस तैयार हो रहा है..." else "Preparing your offline syllabus...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = neu.textSecondary
                    )
                }
            }
            return@FormulaFlowTheme
        }

        if (!state.prefs.onboardingCompleted) {
            OnboardingScreen(
                initialLanguage = state.prefs.language,
                onLanguageChange = { viewModel.setLanguage(it) },
                onFinish = { name, exam, cls, subjects, lang ->
                    viewModel.completeOnboarding(name, exam, cls, subjects, lang)
                }
            )
            return@FormulaFlowTheme
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(neu.base)
        ) {
            val isExpanded = maxWidth >= 840.dp

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                if (isExpanded) {
                    NeuNavRail(
                        tabs = tabs,
                        selectedTab = currentTab,
                        onSelectTab = { currentTab = it },
                        onStartReels = { viewModel.startSmartFeed(if (isHindi) "स्मार्ट रिवीज़न" else "Smart Revision") }
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        0 -> HomeScreen(
                            state = state,
                            onStartSmartRevision = { viewModel.startSmartFeed(if (isHindi) "स्मार्ट रिवीज़न" else "Smart Revision") },
                            onStartWeakFeed = { viewModel.startWeakFeed() },
                            onContinueLast = { viewModel.continueWhereLeftOff() },
                            onStartDaily20 = { viewModel.startDaily20Challenge() },
                            onStartHideMode = {
                                viewModel.startCustomFeed(
                                    title = if (isHindi) "हाइड फ़ॉर्मूला चैलेंज" else "Hide Formula Challenge",
                                    cards = state.activePool.shuffled(),
                                    mode = "HIDE_MODE",
                                    hideFormulaInitial = true
                                )
                            },
                            onOpenChemLab = { currentTab = 1 },
                            onOpenSubject = { subject ->
                                exploreSubject = subject
                                librarySubTab = 0
                                currentTab = 2
                            },
                            onOpenCategoryFeed = { title, cat ->
                                val subset = state.allCards.filter { it.category == cat }
                                viewModel.startCustomFeed(title, subset, mode = "LIBRARY")
                            },
                            onToggleTheme = { viewModel.setDarkTheme(!state.prefs.darkTheme) },
                            onToggleLanguage = toggleLanguage,
                            onSwitchExam = {
                                val next = if (state.prefs.selectedExam == ExamTrack.JEE_MAIN) ExamTrack.JEE_ADVANCED else ExamTrack.JEE_MAIN
                                viewModel.setExam(next)
                            },
                            onOpenSettings = { currentTab = 3 }
                        )

                        1 -> ChemistryLabScreen(
                            onLaunchChemistryReels = {
                                val chemCards = state.allCards.filter { it.subject == "Chemistry" }.shuffled()
                                viewModel.startCustomFeed(
                                    title = if (isHindi) "रसायन विज़ुअल रील्स" else "Chemistry Visual Reels",
                                    cards = chemCards,
                                    mode = "LIBRARY"
                                )
                            }
                        )

                        2 -> Column(modifier = Modifier.fillMaxSize()) {
                            // Sleek editorial Library / Notebook segmented switcher
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 10.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(neu.surface)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(s.navExplore, s.navNotebook).forEachIndexed { idx, label ->
                                    val selected = librarySubTab == idx
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .weight(1f)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(if (selected) neu.physicsAccent else Color.Transparent)
                                            .clickable { librarySubTab = idx }
                                            .padding(vertical = 8.dp)
                                            .testTag("library_subtab_$idx"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (selected) Color.White else neu.textSecondary
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = neu.divider, thickness = 0.8.dp)
                            if (librarySubTab == 0) {
                                ExploreScreen(
                                    state = state,
                                    initialSubject = exploreSubject,
                                    onLaunchFeed = { title, cards, idx ->
                                        viewModel.startCustomFeed(title, cards, mode = "LIBRARY", startIndex = idx)
                                    },
                                    onOpenDetail = { viewModel.openDetail(it) },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                NotebookScreen(
                                    state = state,
                                    onStartDaily20 = { viewModel.startDaily20Challenge() },
                                    onLaunchFeed = { title, cards, mode ->
                                        viewModel.startCustomFeed(title, cards, mode = mode)
                                    },
                                    onOpenDetail = { viewModel.openDetail(it) },
                                    onOpenCalculator = { activeCalcKey = it },
                                    onCreateCollection = { name, desc, hex -> viewModel.createCollection(name, desc, hex) },
                                    onDeleteCollection = { viewModel.deleteCollection(it) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        else -> AnalyticsScreen(
                            state = state,
                            onToggleTheme = { viewModel.setDarkTheme(it) },
                            onSetLanguage = { viewModel.setLanguage(it) },
                            onSetExam = { viewModel.setExam(it) },
                            onSetClass = { viewModel.setClassLevel(it) },
                            onSetDailyGoal = { viewModel.setDailyGoal(it) },
                            onSetFeedWeights = { w, d, u, r -> viewModel.setFeedWeights(w, d, u, r) },
                            onSetNotifications = { viewModel.setNotifications(it) }
                        )
                    }

                    // Floating Neumorphic Bottom Navigation Bar for Compact/Medium screens
                    if (!isExpanded) {
                        NeuBottomNavBar(
                            tabs = tabs,
                            selectedTab = currentTab,
                            onSelectTab = { currentTab = it },
                            onQuickReels = { viewModel.startSmartFeed(if (isHindi) "स्मार्ट रिवीज़न" else "Smart Revision") },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Full-Screen Vertical Formula Reels Overlay
        AnimatedVisibility(
            visible = activeFeed != null,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut()
        ) {
            activeFeed?.let { req ->
                FormulaReelsScreen(
                    request = req,
                    progressMap = state.progressMap,
                    feedbackBanner = feedbackBanner,
                    onClearBanner = { viewModel.clearFeedbackBanner() },
                    onCardViewed = { viewModel.onCardViewed(it) },
                    onRecall = { id, rem, mode -> viewModel.recordRecall(id, rem, mode) },
                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                    onToggleLanguage = toggleLanguage,
                    onOpenDetail = { viewModel.openDetail(it) },
                    onOpenCalculator = { activeCalcKey = it },
                    onReportCard = { reportingCard = it },
                    onClose = { viewModel.clearActiveFeed() }
                )
            }
        }

        // Formula Detail Modal Bottom Sheet
        detailCardId?.let { id ->
            val card = state.allCards.firstOrNull { it.id == id }
            if (card != null) {
                val logsFlow = remember(id) { viewModel.observeLogsForCard(id) }
                val logs by logsFlow.collectAsState(initial = emptyList())
                val related = remember(card.relatedCardIds, state.allCards) {
                    val relSet = card.relatedCardIds.split(",").filter { it.isNotBlank() }.toSet()
                    state.allCards.filter { it.id in relSet }
                }
                FormulaDetailSheet(
                    card = card,
                    progress = state.progressMap[card.id],
                    logs = logs,
                    relatedCards = related,
                    collections = state.collections,
                    collectionRefs = state.collectionRefs,
                    onDismiss = { viewModel.closeDetail() },
                    onToggleBookmark = { viewModel.toggleBookmark(card.id) },
                    onOpenCalculator = { key -> activeCalcKey = key },
                    onSelectRelated = { relId -> viewModel.openDetail(relId) },
                    onToggleCollection = { colId, isPresent ->
                        viewModel.toggleCardInCollection(colId, card.id, isPresent)
                    },
                    onSubmitReport = { reason, note ->
                        viewModel.submitReport(card.id, card.title, reason, note)
                    }
                )
            }
        }

        // Interactive Formula Calculator Dialog
        activeCalcKey?.let { key ->
            CalculatorDialog(
                calculatorKey = key,
                onDismiss = { activeCalcKey = null }
            )
        }

        // Report Content Issue Dialog (from Reels)
        reportingCard?.let { card ->
            ReportErrorDialog(
                cardTitle = card.displayTitle(isHindi),
                onDismiss = { reportingCard = null },
                onSubmit = { reason, note ->
                    viewModel.submitReport(card.id, card.title, reason, note)
                    reportingCard = null
                }
            )
        }
    }
}

@Composable
private fun NeuBottomNavBar(
    tabs: List<NavTab>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onQuickReels: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = NeuTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .neuRaised(
                cornerRadius = 26.dp,
                elevation = 8.dp,
                lightColor = neu.highlight,
                shadowColor = neu.shadow,
                surfaceColor = neu.surface
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.take(2).forEachIndexed { idx, tab ->
            NavTabItem(tab, selectedTab == idx) { onSelectTab(idx) }
        }

        // Center Floating Reels Launch Button
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(50.dp)
                .neuRaised(
                    cornerRadius = 25.dp,
                    elevation = 5.dp,
                    lightColor = neu.physicsAccent.copy(alpha = 0.55f),
                    shadowColor = neu.shadow,
                    surfaceColor = neu.physicsAccent
                )
                .clickable(onClick = onQuickReels)
                .testTag("nav_reels_fab"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Start Formula Reels",
                tint = androidx.compose.ui.graphics.Color.White,
                modifier = Modifier.size(28.dp)
            )
        }

        tabs.drop(2).forEachIndexed { offset, tab ->
            val idx = offset + 2
            NavTabItem(tab, selectedTab == idx) { onSelectTab(idx) }
        }
    }
}

@Composable
private fun NavTabItem(tab: NavTab, selected: Boolean, onClick: () -> Unit) {
    val neu = NeuTheme.colors
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .let {
                if (selected) it.neuInset(
                    cornerRadius = 16.dp,
                    depth = 2.dp,
                    lightColor = neu.highlight,
                    shadowColor = neu.shadow,
                    wellColor = neu.physicsAccent.copy(alpha = if (neu.isDark) 0.22f else 0.11f)
                ) else it
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag(tab.tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = if (selected) neu.physicsAccent else neu.textMuted,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) neu.physicsAccent else neu.textMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun NeuNavRail(
    tabs: List<NavTab>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onStartReels: () -> Unit
) {
    val neu = NeuTheme.colors
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(88.dp)
            .background(neu.surface)
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(52.dp)
                .neuRaised(
                    cornerRadius = 18.dp,
                    elevation = 5.dp,
                    lightColor = neu.physicsAccent.copy(alpha = 0.55f),
                    shadowColor = neu.shadow,
                    surfaceColor = neu.physicsAccent
                )
                .clickable(onClick = onStartReels),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Start Reels", tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(8.dp))
        tabs.forEachIndexed { idx, tab ->
            NavTabItem(tab, selectedTab == idx) { onSelectTab(idx) }
        }
    }
}
