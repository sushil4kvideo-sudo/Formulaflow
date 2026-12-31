package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object CardCategory {
    const val FORMULA = "FORMULA"
    const val STRUCTURE = "STRUCTURE"
    const val REACTION = "REACTION"
    const val GRAPH = "GRAPH"
    const val CONCEPT = "CONCEPT"
    const val COMPARISON = "COMPARISON"
    const val UNITS_DIMENSIONS = "UNITS_DIMENSIONS"
    const val CONSTANT = "CONSTANT"
    const val EXCEPTION = "EXCEPTION"
    const val IDENTITY = "IDENTITY"
    const val SHORTCUT = "SHORTCUT"

    fun displayLabel(category: String): String = when (category) {
        FORMULA -> "Formula"
        STRUCTURE -> "Structure"
        REACTION -> "Reaction"
        GRAPH -> "Graph"
        CONCEPT -> "Concept"
        COMPARISON -> "Compare"
        UNITS_DIMENSIONS -> "Units & Dim."
        CONSTANT -> "Constant"
        EXCEPTION -> "Exception"
        IDENTITY -> "Identity"
        SHORTCUT -> "Shortcut"
        else -> category
    }
}

object ExamTrack {
    const val JEE_MAIN = "JEE_MAIN"
    const val JEE_ADVANCED = "JEE_ADVANCED"
    const val BOTH = "BOTH"

    fun displayLabel(track: String): String = when (track) {
        JEE_MAIN -> "JEE Main"
        JEE_ADVANCED -> "JEE Advanced"
        else -> "Main & Adv"
    }
}

@Entity(
    tableName = "learning_cards",
    indices = [
        Index("subject"),
        Index("chapter"),
        Index("classLevel"),
        Index("category"),
        Index("examScope")
    ]
)
data class LearningCardEntity(
    @PrimaryKey val id: String,
    val subject: String,            // "Physics", "Chemistry", "Mathematics"
    val classLevel: Int,            // 11 or 12
    val unit: String,
    val chapter: String,
    val topic: String,
    val category: String,           // CardCategory.*
    val title: String,
    val expression: String,         // Structured math notation supporting \frac{a}{b}, ^{x}, _{y}, \sqrt{x}, etc.
    val secondaryExpression: String = "",
    val variablesJson: String = "", // Semicolon-separated "sym|meaning|unit"
    val siUnit: String = "",
    val condition: String = "",
    val assumptions: String = "",
    val example: String = "",
    val commonMistake: String = "",
    val relatedCardIds: String = "",
    val examScope: String = ExamTrack.BOTH,
    val syllabusVersion: String = "NTA-2025/JEE-Adv-2025",
    val examRelevance: String = "High",
    val difficulty: Int = 2,
    val isImportant: Boolean = false,
    val referenceSource: String = "NCERT & Official Syllabus",
    val visualKey: String = "",
    val reactionReactant: String = "",
    val reactionReagent: String = "",
    val reactionProduct: String = "",
    val calculatorKey: String = "",
    val addedOrder: Int = 0,
    // Complete Hindi (देवनागरी) syllabus localization fields
    val unitHi: String = "",
    val chapterHi: String = "",
    val topicHi: String = "",
    val titleHi: String = "",
    val conditionHi: String = "",
    val assumptionsHi: String = "",
    val exampleHi: String = "",
    val commonMistakeHi: String = "",
    val variablesHi: String = "",
    val reactionReactantHi: String = "",
    val reactionReagentHi: String = "",
    val reactionProductHi: String = ""
) {
    fun displayUnit(isHindi: Boolean): String = if (isHindi && unitHi.isNotBlank()) unitHi else unit
    fun displayChapter(isHindi: Boolean): String = if (isHindi && chapterHi.isNotBlank()) chapterHi else chapter
    fun displayTopic(isHindi: Boolean): String = if (isHindi && topicHi.isNotBlank()) topicHi else topic
    fun displayTitle(isHindi: Boolean): String = if (isHindi && titleHi.isNotBlank()) titleHi else title
    fun displayCondition(isHindi: Boolean): String = if (isHindi && conditionHi.isNotBlank()) conditionHi else condition
    fun displayAssumptions(isHindi: Boolean): String = if (isHindi && assumptionsHi.isNotBlank()) assumptionsHi else assumptions
    fun displayExample(isHindi: Boolean): String = if (isHindi && exampleHi.isNotBlank()) exampleHi else example
    fun displayMistake(isHindi: Boolean): String = if (isHindi && commonMistakeHi.isNotBlank()) commonMistakeHi else commonMistake
    fun displayVariables(isHindi: Boolean): String = if (isHindi && variablesHi.isNotBlank()) variablesHi else variablesJson
    fun displayReactant(isHindi: Boolean): String = if (isHindi && reactionReactantHi.isNotBlank()) reactionReactantHi else reactionReactant
    fun displayReagent(isHindi: Boolean): String = if (isHindi && reactionReagentHi.isNotBlank()) reactionReagentHi else reactionReagent
    fun displayProduct(isHindi: Boolean): String = if (isHindi && reactionProductHi.isNotBlank()) reactionProductHi else reactionProduct
}

@Entity(tableName = "card_progress")
data class CardProgressEntity(
    @PrimaryKey val cardId: String,
    val totalAttempts: Int = 0,
    val rememberCount: Int = 0,
    val forgetCount: Int = 0,
    val consecutiveRecalls: Int = 0,
    val easeFactor: Float = 2.5f,
    val intervalHours: Float = 0f,
    val lastAttemptRemembered: Boolean? = null,
    val previousAttemptRemembered: Boolean? = null,
    val lastReviewedAt: Long = 0L,
    val lastFailedAt: Long = 0L,
    val nextReviewAt: Long = 0L,
    val isBookmarked: Boolean = false
)

@Entity(
    tableName = "review_logs",
    indices = [Index("cardId"), Index("dayKey"), Index("timestamp")]
)
data class ReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardId: String,
    val remembered: Boolean,
    val timestamp: Long,
    val dayKey: String,
    val mode: String = "REELS"
)

@Entity(tableName = "custom_collections")
data class CustomCollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val accentHex: String = "3461E5",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "collection_cards",
    primaryKeys = ["collectionId", "cardId"]
)
data class CollectionCardCrossRef(
    val collectionId: Long,
    val cardId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_challenges")
data class DailyChallengeEntity(
    @PrimaryKey val dayKey: String,
    val cardIdsCsv: String,
    val answeredMapCsv: String = "",
    val completedCount: Int = 0,
    val rememberedCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "error_reports")
data class ErrorReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardId: String,
    val cardTitle: String,
    val reason: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "FLAGGED"
)
