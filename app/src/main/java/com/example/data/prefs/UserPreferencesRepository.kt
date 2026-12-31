package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "formulaflow_prefs")

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val studentName: String = "Learner",
    val selectedExam: String = "JEE_MAIN",        // JEE_MAIN or JEE_ADVANCED
    val selectedClass: String = "BOTH",           // 11, 12, or BOTH
    val selectedSubjects: Set<String> = setOf("Physics", "Chemistry", "Mathematics"),
    val syllabusYear: String = "2025",
    val darkTheme: Boolean = false,
    val dailyGoal: Int = 25,
    val notificationsEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 30,
    val weakWeightPct: Int = 40,
    val dueWeightPct: Int = 30,
    val unseenWeightPct: Int = 20,
    val randomWeightPct: Int = 10,
    val lastFeedCardId: String = "",
    val hideFormulaDefault: Boolean = false,
    val language: String = "en" // "en" or "hi" (English & pure Hindi toggle)
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val SELECTED_EXAM = stringPreferencesKey("selected_exam")
        val SELECTED_CLASS = stringPreferencesKey("selected_class")
        val SELECTED_SUBJECTS = stringSetPreferencesKey("selected_subjects")
        val SYLLABUS_YEAR = stringPreferencesKey("syllabus_year")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val WEAK_WEIGHT = intPreferencesKey("weak_weight")
        val DUE_WEIGHT = intPreferencesKey("due_weight")
        val UNSEEN_WEIGHT = intPreferencesKey("unseen_weight")
        val RANDOM_WEIGHT = intPreferencesKey("random_weight")
        val LAST_FEED_CARD_ID = stringPreferencesKey("last_feed_card_id")
        val HIDE_FORMULA_DEFAULT = booleanPreferencesKey("hide_formula_default")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { p ->
        UserPreferences(
            onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false,
            studentName = p[Keys.STUDENT_NAME] ?: "Learner",
            selectedExam = p[Keys.SELECTED_EXAM] ?: "JEE_MAIN",
            selectedClass = p[Keys.SELECTED_CLASS] ?: "BOTH",
            selectedSubjects = p[Keys.SELECTED_SUBJECTS] ?: setOf("Physics", "Chemistry", "Mathematics"),
            syllabusYear = p[Keys.SYLLABUS_YEAR] ?: "2025",
            darkTheme = p[Keys.DARK_THEME] ?: false,
            dailyGoal = p[Keys.DAILY_GOAL] ?: 25,
            notificationsEnabled = p[Keys.NOTIFICATIONS_ENABLED] ?: false,
            reminderHour = p[Keys.REMINDER_HOUR] ?: 19,
            reminderMinute = p[Keys.REMINDER_MINUTE] ?: 30,
            weakWeightPct = p[Keys.WEAK_WEIGHT] ?: 40,
            dueWeightPct = p[Keys.DUE_WEIGHT] ?: 30,
            unseenWeightPct = p[Keys.UNSEEN_WEIGHT] ?: 20,
            randomWeightPct = p[Keys.RANDOM_WEIGHT] ?: 10,
            lastFeedCardId = p[Keys.LAST_FEED_CARD_ID] ?: "",
            hideFormulaDefault = p[Keys.HIDE_FORMULA_DEFAULT] ?: false,
            language = p[Keys.LANGUAGE] ?: "en"
        )
    }

    suspend fun completeOnboarding(
        name: String,
        exam: String,
        classLevel: String,
        subjects: Set<String>,
        language: String = "en"
    ) {
        context.dataStore.edit { p ->
            p[Keys.ONBOARDING_DONE] = true
            p[Keys.STUDENT_NAME] = name.trim().ifBlank { "Learner" }
            p[Keys.SELECTED_EXAM] = exam
            p[Keys.SELECTED_CLASS] = classLevel
            p[Keys.SELECTED_SUBJECTS] = if (subjects.isEmpty()) setOf("Physics", "Chemistry", "Mathematics") else subjects
            p[Keys.LANGUAGE] = language
        }
    }

    suspend fun setLanguage(language: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = if (language == "hi") "hi" else "en" }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setSelectedExam(exam: String) {
        context.dataStore.edit { it[Keys.SELECTED_EXAM] = exam }
    }

    suspend fun setSelectedClass(classLevel: String) {
        context.dataStore.edit { it[Keys.SELECTED_CLASS] = classLevel }
    }

    suspend fun setSelectedSubjects(subjects: Set<String>) {
        if (subjects.isNotEmpty()) {
            context.dataStore.edit { it[Keys.SELECTED_SUBJECTS] = subjects }
        }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL] = goal.coerceIn(5, 150) }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean, hour: Int = 19, minute: Int = 30) {
        context.dataStore.edit {
            it[Keys.NOTIFICATIONS_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun setFeedWeights(weak: Int, due: Int, unseen: Int, random: Int) {
        context.dataStore.edit {
            it[Keys.WEAK_WEIGHT] = weak
            it[Keys.DUE_WEIGHT] = due
            it[Keys.UNSEEN_WEIGHT] = unseen
            it[Keys.RANDOM_WEIGHT] = random
        }
    }

    suspend fun setLastFeedCardId(cardId: String) {
        context.dataStore.edit { it[Keys.LAST_FEED_CARD_ID] = cardId }
    }

    suspend fun setStudentName(name: String) {
        context.dataStore.edit { it[Keys.STUDENT_NAME] = name.trim().ifBlank { "Learner" } }
    }
}
