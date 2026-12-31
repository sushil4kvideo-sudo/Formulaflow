package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FormulaRepository
import com.example.data.local.CardProgressEntity
import com.example.data.local.CollectionCardCrossRef
import com.example.data.local.CustomCollectionEntity
import com.example.data.local.DailyChallengeEntity
import com.example.data.local.ErrorReportEntity
import com.example.data.local.LearningCardEntity
import com.example.data.local.ReviewLogEntity
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesRepository
import com.example.domain.SmartFeedSelector
import com.example.domain.SpacedRepetitionEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SubjectStats(
    val subject: String,
    val totalCards: Int,
    val chapters: Int,
    val reviewedCards: Int,
    val weakCards: Int,
    val dueCards: Int,
    val masteredCards: Int
) {
    val completionFraction: Float
        get() = if (totalCards == 0) 0f else reviewedCards.toFloat() / totalCards.toFloat()
}

data class DailyActivityBar(
    val dayKey: String,
    val label: String,
    val total: Int,
    val remembered: Int
)

data class AppUiState(
    val isReady: Boolean = false,
    val prefs: UserPreferences = UserPreferences(),
    val allCards: List<LearningCardEntity> = emptyList(),
    val activePool: List<LearningCardEntity> = emptyList(),
    val progressMap: Map<String, CardProgressEntity> = emptyMap(),
    val allLogs: List<ReviewLogEntity> = emptyList(),
    val collections: List<CustomCollectionEntity> = emptyList(),
    val collectionRefs: List<CollectionCardCrossRef> = emptyList(),
    val errorReports: List<ErrorReportEntity> = emptyList(),
    val dailyChallenge: DailyChallengeEntity? = null,
    val todayCompleted: Int = 0,
    val todayRemembered: Int = 0,
    val dueCount: Int = 0,
    val weakCount: Int = 0,
    val unseenCount: Int = 0,
    val streakDays: Int = 0,
    val subjectStats: List<SubjectStats> = emptyList(),
    val weeklyActivity: List<DailyActivityBar> = emptyList()
)

data class FeedLaunchRequest(
    val title: String,
    val cards: List<LearningCardEntity>,
    val mode: String = "REELS",       // REELS, WEAK, DAILY_20, HIDE_MODE, LIBRARY
    val startIndex: Int = 0,
    val hideFormulaInitial: Boolean = false
)

class MainViewModel(
    private val repository: FormulaRepository,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    private val _recentSessionIds = MutableStateFlow<List<String>>(emptyList())
    private val _activeFeed = MutableStateFlow<FeedLaunchRequest?>(null)
    val activeFeed: StateFlow<FeedLaunchRequest?> = _activeFeed.asStateFlow()

    private val _lastFeedbackBanner = MutableStateFlow<String?>(null)
    val lastFeedbackBanner: StateFlow<String?> = _lastFeedbackBanner.asStateFlow()

    private val _selectedDetailCardId = MutableStateFlow<String?>(null)
    val selectedDetailCardId: StateFlow<String?> = _selectedDetailCardId.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private data class CoreBundle(
        val prefs: UserPreferences,
        val cards: List<LearningCardEntity>,
        val progress: List<CardProgressEntity>,
        val logs: List<ReviewLogEntity>
    )

    private data class ExtraBundle(
        val collections: List<CustomCollectionEntity>,
        val refs: List<CollectionCardCrossRef>,
        val reports: List<ErrorReportEntity>,
        val challenge: DailyChallengeEntity?
    )

    private val coreFlow = combine(
        prefsRepo.preferencesFlow,
        repository.allCards,
        repository.allProgress,
        repository.allLogs
    ) { prefs, cards, progress, logs ->
        CoreBundle(prefs, cards, progress, logs)
    }

    private val extraFlow = combine(
        repository.allCollections,
        repository.allCollectionRefs,
        repository.allErrorReports,
        repository.observeDailyChallenge()
    ) { collections, refs, reports, challenge ->
        ExtraBundle(collections, refs, reports, challenge)
    }

    val uiState: StateFlow<AppUiState> = combine(coreFlow, extraFlow) { core, extra ->
        val progressMap = core.progress.associateBy { it.cardId }
        val pool = SmartFeedSelector.filterByPreferences(
            core.cards,
            core.prefs.selectedExam,
            core.prefs.selectedClass,
            core.prefs.selectedSubjects
        )
        val now = System.currentTimeMillis()
        val today = FormulaRepository.todayKey(now)
        val todayLogs = core.logs.filter { it.dayKey == today }
        val due = pool.count { SpacedRepetitionEngine.isDue(progressMap[it.id], now) }
        val weak = pool.count { SpacedRepetitionEngine.isWeak(progressMap[it.id]) }
        val unseen = pool.count { (progressMap[it.id]?.totalAttempts ?: 0) == 0 }
        val streak = FormulaRepository.computeStreak(core.logs)

        val subjectOrder = listOf("Physics", "Chemistry", "Mathematics")
        val stats = subjectOrder.map { subject ->
            val subCards = core.cards.filter { it.subject == subject }
            val chapters = subCards.map { it.chapter }.toSet().size
            val reviewed = subCards.count { (progressMap[it.id]?.totalAttempts ?: 0) > 0 }
            val subWeak = subCards.count { SpacedRepetitionEngine.isWeak(progressMap[it.id]) }
            val subDue = subCards.count { SpacedRepetitionEngine.isDue(progressMap[it.id], now) }
            val mastered = subCards.count { (progressMap[it.id]?.consecutiveRecalls ?: 0) >= 2 }
            SubjectStats(
                subject = subject,
                totalCards = subCards.size,
                chapters = chapters,
                reviewedCards = reviewed,
                weakCards = subWeak,
                dueCards = subDue,
                masteredCards = mastered
            )
        }

        val logsByDay = core.logs.groupBy { it.dayKey }
        val dayFmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val labelFmt = java.text.SimpleDateFormat("EEE", java.util.Locale.US)
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, -6)
        val weekly = (0..6).map {
            val key = dayFmt.format(cal.time)
            val lbl = labelFmt.format(cal.time)
            val dayLogs = logsByDay[key].orEmpty()
            cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
            DailyActivityBar(
                dayKey = key,
                label = lbl,
                total = dayLogs.size,
                remembered = dayLogs.count { it.remembered }
            )
        }

        AppUiState(
            isReady = core.cards.isNotEmpty(),
            prefs = core.prefs,
            allCards = core.cards,
            activePool = pool,
            progressMap = progressMap,
            allLogs = core.logs,
            collections = extra.collections,
            collectionRefs = extra.refs,
            errorReports = extra.reports,
            dailyChallenge = extra.challenge,
            todayCompleted = todayLogs.size,
            todayRemembered = todayLogs.count { it.remembered },
            dueCount = due,
            weakCount = weak,
            unseenCount = unseen,
            streakDays = streak,
            subjectStats = stats,
            weeklyActivity = weekly
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState()
    )

    fun completeOnboarding(
        name: String,
        exam: String,
        classLevel: String,
        subjects: Set<String>,
        language: String = "en"
    ) {
        viewModelScope.launch {
            prefsRepo.completeOnboarding(name, exam, classLevel, subjects, language)
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
        }
    }

    fun startSmartFeed(title: String = "Smart Revision") {
        val state = uiState.value
        val weights = SmartFeedSelector.Weights(
            weakPct = state.prefs.weakWeightPct,
            duePct = state.prefs.dueWeightPct,
            unseenPct = state.prefs.unseenWeightPct,
            randomPct = state.prefs.randomWeightPct
        )
        val feed = SmartFeedSelector.buildSmartFeed(
            pool = state.activePool,
            progressMap = state.progressMap,
            weights = weights,
            recentIds = _recentSessionIds.value,
            maxItems = state.activePool.size
        )
        _activeFeed.value = FeedLaunchRequest(title = title, cards = feed, mode = "REELS")
    }

    fun startCustomFeed(
        title: String,
        cards: List<LearningCardEntity>,
        mode: String = "LIBRARY",
        startIndex: Int = 0,
        hideFormulaInitial: Boolean = false
    ) {
        if (cards.isEmpty()) return
        _activeFeed.value = FeedLaunchRequest(
            title = title,
            cards = cards,
            mode = mode,
            startIndex = startIndex.coerceIn(0, cards.lastIndex),
            hideFormulaInitial = hideFormulaInitial
        )
    }

    fun continueWhereLeftOff() {
        val state = uiState.value
        val isHi = state.prefs.language == "hi"
        val lastId = state.prefs.lastFeedCardId
        val pool = state.activePool
        val idx = pool.indexOfFirst { it.id == lastId }.coerceAtLeast(0)
        startCustomFeed(
            if (isHi) "आगे बढ़ें" else "Continue Revising",
            pool,
            mode = "REELS",
            startIndex = idx
        )
    }

    fun startWeakFeed() {
        val state = uiState.value
        val isHi = state.prefs.language == "hi"
        val weak = state.allCards.filter { SpacedRepetitionEngine.isWeak(state.progressMap[it.id]) }
            .sortedByDescending { state.progressMap[it.id]?.forgetCount ?: 0 }
        if (weak.isNotEmpty()) {
            startCustomFeed(if (isHi) "कमज़ोर फ़ॉर्मूले" else "Weak Formulas", weak, mode = "WEAK")
        } else {
            _lastFeedbackBanner.value = if (isHi) {
                "अभी कोई कमज़ोर फ़ॉर्मूला नहीं है — स्मार्ट रिवीज़न शुरू हो रहा है।"
            } else {
                "No weak formulas yet — great work! Starting Smart Revision."
            }
            startSmartFeed(if (isHi) "स्मार्ट रिवीज़न" else "Smart Revision")
        }
    }

    fun startDaily20Challenge() {
        viewModelScope.launch {
            val state = uiState.value
            val isHi = state.prefs.language == "hi"
            val challenge = repository.ensureDailyChallenge(
                exam = state.prefs.selectedExam,
                classLevel = state.prefs.selectedClass,
                subjects = state.prefs.selectedSubjects
            )
            val cardMap = state.allCards.associateBy { it.id }
            val ordered = challenge.cardIdsCsv.split(",").mapNotNull { cardMap[it] }
            if (ordered.isNotEmpty()) {
                _activeFeed.value = FeedLaunchRequest(
                    title = if (isHi) "डेली 20 चैलेंज" else "Daily 20 Challenge",
                    cards = ordered,
                    mode = "DAILY_20"
                )
            }
        }
    }

    fun clearActiveFeed() {
        _activeFeed.value = null
    }

    fun onCardViewed(cardId: String) {
        viewModelScope.launch {
            prefsRepo.setLastFeedCardId(cardId)
            val updated = (_recentSessionIds.value + cardId).takeLast(12)
            _recentSessionIds.value = updated
        }
    }

    fun recordRecall(cardId: String, remembered: Boolean, mode: String) {
        viewModelScope.launch {
            val isHi = uiState.value.prefs.language == "hi"
            val updated = repository.recordRecallResponse(cardId, remembered, mode)
            val nextLbl = SpacedRepetitionEngine.formatNextReviewLabel(updated, isHindi = isHi)
            _lastFeedbackBanner.value = if (remembered) {
                if (isHi) "बढ़िया याद है! अगला रिवीज़न: $nextLbl"
                else "Great recall! Next review ${nextLbl.lowercase()}."
            } else {
                if (updated.forgetCount >= 3) {
                    if (isHi) "${updated.forgetCount} बार भूले — इसे मज़बूत करने के लिए शीर्ष प्राथमिकता दी गई।"
                    else "Forgotten ${updated.forgetCount} times — added to top priority for strengthening."
                } else {
                    if (isHi) "कमज़ोर नोटबुक में जोड़ा गया। अगला रिवीज़न: $nextLbl"
                    else "Added to Weak Notebook. It will return ${nextLbl.lowercase()}."
                }
            }
        }
    }

    fun clearFeedbackBanner() {
        _lastFeedbackBanner.value = null
    }

    fun toggleBookmark(cardId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(cardId)
        }
    }

    fun openDetail(cardId: String) {
        _selectedDetailCardId.value = cardId
    }

    fun closeDetail() {
        _selectedDetailCardId.value = null
    }

    fun observeLogsForCard(cardId: String) = repository.observeCardLogs(cardId)

    fun createCollection(name: String, desc: String, accentHex: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.createCollection(name, desc, accentHex) }
    }

    fun deleteCollection(id: Long) {
        viewModelScope.launch { repository.deleteCollection(id) }
    }

    fun toggleCardInCollection(collectionId: Long, cardId: String, isPresent: Boolean) {
        viewModelScope.launch { repository.toggleCardInCollection(collectionId, cardId, isPresent) }
    }

    fun submitReport(cardId: String, cardTitle: String, reason: String, note: String) {
        viewModelScope.launch {
            val isHi = uiState.value.prefs.language == "hi"
            repository.submitErrorReport(cardId, cardTitle, reason, note)
            _lastFeedbackBanner.value = if (isHi) {
                "धन्यवाद — सिलेबस समीक्षा के लिए फ्लैग किया गया।"
            } else {
                "Thank you — flagged for syllabus review."
            }
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    }

    fun setExam(exam: String) {
        viewModelScope.launch { prefsRepo.setSelectedExam(exam) }
    }

    fun setClassLevel(level: String) {
        viewModelScope.launch { prefsRepo.setSelectedClass(level) }
    }

    fun setSubjects(subjects: Set<String>) {
        viewModelScope.launch { prefsRepo.setSelectedSubjects(subjects) }
    }

    fun setDailyGoal(goal: Int) {
        viewModelScope.launch { prefsRepo.setDailyGoal(goal) }
    }

    fun setFeedWeights(weak: Int, due: Int, unseen: Int, random: Int) {
        viewModelScope.launch { prefsRepo.setFeedWeights(weak, due, unseen, random) }
    }

    fun setNotifications(enabled: Boolean, hour: Int = 19, minute: Int = 30) {
        viewModelScope.launch { prefsRepo.setNotificationsEnabled(enabled, hour, minute) }
    }

    fun setStudentName(name: String) {
        viewModelScope.launch { prefsRepo.setStudentName(name) }
    }

    class Factory(
        private val repository: FormulaRepository,
        private val prefsRepo: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, prefsRepo) as T
        }
    }
}
