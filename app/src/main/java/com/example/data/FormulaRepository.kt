package com.example.data

import com.example.data.local.CardProgressEntity
import com.example.data.local.CollectionCardCrossRef
import com.example.data.local.CustomCollectionEntity
import com.example.data.local.DailyChallengeEntity
import com.example.data.local.ErrorReportEntity
import com.example.data.local.FormulaFlowDatabase
import com.example.data.local.LearningCardEntity
import com.example.data.local.ReviewLogEntity
import com.example.data.seed.ChemistryFullExpansion
import com.example.data.seed.ChemistrySeed
import com.example.data.seed.HindiTranslations
import com.example.data.seed.MathFullExpansion
import com.example.data.seed.MathSeed
import com.example.data.seed.PhysicsFullExpansion
import com.example.data.seed.PhysicsSeed
import com.example.domain.SmartFeedSelector
import com.example.domain.SpacedRepetitionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FormulaRepository(private val db: FormulaFlowDatabase) {
    private val cardDao = db.cardDao()
    private val progressDao = db.progressDao()
    private val reviewLogDao = db.reviewLogDao()
    private val collectionDao = db.collectionDao()
    private val dailyChallengeDao = db.dailyChallengeDao()
    private val errorReportDao = db.errorReportDao()

    val allCards: Flow<List<LearningCardEntity>> = cardDao.observeAllCards()
    val allProgress: Flow<List<CardProgressEntity>> = progressDao.observeAllProgress()
    val allLogs: Flow<List<ReviewLogEntity>> = reviewLogDao.observeAllLogs()
    val allCollections: Flow<List<CustomCollectionEntity>> = collectionDao.observeCollections()
    val allCollectionRefs: Flow<List<CollectionCardCrossRef>> = collectionDao.observeAllCrossRefs()
    val allErrorReports: Flow<List<ErrorReportEntity>> = errorReportDao.observeAllReports()

    fun observeCardLogs(cardId: String): Flow<List<ReviewLogEntity>> =
        reviewLogDao.observeLogsForCard(cardId)

    fun observeDailyChallenge(dayKey: String = todayKey()): Flow<DailyChallengeEntity?> =
        dailyChallengeDao.observeChallenge(dayKey)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val count = cardDao.countCards()
        val combined = buildCompleteBilingualSyllabus()
        val sampleMissingHindi = cardDao.getCardById("phy_kin_01")?.titleHi.isNullOrBlank()
        if (count < combined.size || sampleMissingHindi) {
            cardDao.insertAll(combined)
        }
        if (collectionDao.countCollections() == 0) {
            val c1 = collectionDao.insertCollection(
                CustomCollectionEntity(
                    name = "Important Physics",
                    description = "High-yield mechanics & electromagnetism laws",
                    accentHex = "3461E5"
                )
            )
            val c2 = collectionDao.insertCollection(
                CustomCollectionEntity(
                    name = "Difficult Organic Reactions",
                    description = "Named reactions, reagents & stereochemistry",
                    accentHex = "734CE0"
                )
            )
            val c3 = collectionDao.insertCollection(
                CustomCollectionEntity(
                    name = "Last-Minute Revision",
                    description = "Must-recall identities, shortcuts & exceptions",
                    accentHex = "0E9F75"
                )
            )
            listOf("phy_kin_03", "phy_rot_01", "phy_els_01", "phy_mod_01").forEach {
                collectionDao.addCardToCollection(CollectionCardCrossRef(c1, it))
            }
            listOf("chm_rxn_01", "chm_rxn_02", "chm_rxn_04", "chm_rxn_05").forEach {
                collectionDao.addCardToCollection(CollectionCardCrossRef(c2, it))
            }
            listOf("mth_cal_04", "mth_trg_01", "chm_exc_01", "phy_err_01").forEach {
                collectionDao.addCardToCollection(CollectionCardCrossRef(c3, it))
            }
        }
    }

    suspend fun recordRecallResponse(
        cardId: String,
        remembered: Boolean,
        mode: String = "REELS"
    ): CardProgressEntity = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val day = todayKey(now)
        val existing = progressDao.getProgressOnce(cardId)
        val updated = SpacedRepetitionEngine.recordAttempt(cardId, existing, remembered, now)
        progressDao.upsertProgress(updated)
        reviewLogDao.insertLog(
            ReviewLogEntity(
                cardId = cardId,
                remembered = remembered,
                timestamp = now,
                dayKey = day,
                mode = mode
            )
        )
        if (mode == "DAILY_20") {
            updateDailyChallengeProgress(day, cardId, remembered)
        }
        updated
    }

    suspend fun toggleBookmark(cardId: String): Boolean = withContext(Dispatchers.IO) {
        val existing = progressDao.getProgressOnce(cardId) ?: CardProgressEntity(cardId = cardId)
        val next = !existing.isBookmarked
        progressDao.upsertProgress(existing.copy(isBookmarked = next))
        next
    }

    suspend fun ensureDailyChallenge(
        exam: String,
        classLevel: String,
        subjects: Set<String>
    ): DailyChallengeEntity = withContext(Dispatchers.IO) {
        val day = todayKey()
        val existing = dailyChallengeDao.getChallengeOnce(day)
        if (existing != null) return@withContext existing

        val all = cardDao.getAllCardsOnce()
        val pool = SmartFeedSelector.filterByPreferences(all, exam, classLevel, subjects)
        val progress = progressDao.getAllProgressOnce().associateBy { it.cardId }
        val daySeed = day.replace("-", "").toLongOrNull() ?: System.currentTimeMillis()
        val ids = SmartFeedSelector.buildDaily20Ids(pool, progress, daySeed)
        val entity = DailyChallengeEntity(
            dayKey = day,
            cardIdsCsv = ids.joinToString(",")
        )
        dailyChallengeDao.upsertChallenge(entity)
        entity
    }

    private suspend fun updateDailyChallengeProgress(dayKey: String, cardId: String, remembered: Boolean) {
        val challenge = dailyChallengeDao.getChallengeOnce(dayKey) ?: return
        val ids = challenge.cardIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
        if (cardId !in ids) return

        val map = challenge.answeredMapCsv
            .split(",")
            .filter { it.contains(":") }
            .associate {
                val parts = it.split(":")
                parts[0] to parts[1]
            }
            .toMutableMap()
        map[cardId] = if (remembered) "1" else "0"
        val updated = challenge.copy(
            answeredMapCsv = map.entries.joinToString(",") { "${it.key}:${it.value}" },
            completedCount = map.size,
            rememberedCount = map.values.count { it == "1" }
        )
        dailyChallengeDao.upsertChallenge(updated)
    }

    suspend fun createCollection(name: String, description: String, accentHex: String) =
        withContext(Dispatchers.IO) {
            collectionDao.insertCollection(
                CustomCollectionEntity(
                    name = name.trim(),
                    description = description.trim(),
                    accentHex = accentHex
                )
            )
        }

    suspend fun deleteCollection(id: Long) = withContext(Dispatchers.IO) {
        collectionDao.deleteCollection(id)
    }

    suspend fun toggleCardInCollection(collectionId: Long, cardId: String, isPresent: Boolean) =
        withContext(Dispatchers.IO) {
            if (isPresent) {
                collectionDao.removeCardFromCollection(collectionId, cardId)
            } else {
                collectionDao.addCardToCollection(CollectionCardCrossRef(collectionId, cardId))
            }
        }

    suspend fun submitErrorReport(cardId: String, cardTitle: String, reason: String, note: String) =
        withContext(Dispatchers.IO) {
            errorReportDao.insertReport(
                ErrorReportEntity(
                    cardId = cardId,
                    cardTitle = cardTitle,
                    reason = reason,
                    note = note.trim()
                )
            )
        }

    companion object {
        fun buildCompleteBilingualSyllabus(): List<LearningCardEntity> {
            val enrichedPhysics = PhysicsSeed.cards.map(HindiTranslations::enrich)
            val enrichedChemistry = ChemistrySeed.cards.map(HindiTranslations::enrich)
            val enrichedMath = MathSeed.cards.map(HindiTranslations::enrich)
            return enrichedPhysics +
                enrichedChemistry +
                enrichedMath +
                PhysicsFullExpansion.cards +
                ChemistryFullExpansion.cards +
                MathFullExpansion.cards
        }

        fun todayKey(timestampMs: Long = System.currentTimeMillis()): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestampMs))
        }

        fun computeStreak(logs: List<ReviewLogEntity>): Int {
            if (logs.isEmpty()) return 0
            val activeDays = logs.map { it.dayKey }.toSet()
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            var streak = 0
            val cal = java.util.Calendar.getInstance()
            val today = fmt.format(cal.time)
            if (today !in activeDays) {
                cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
                val yesterday = fmt.format(cal.time)
                if (yesterday !in activeDays) return 0
            }
            while (activeDays.contains(fmt.format(cal.time))) {
                streak++
                cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
            }
            return streak
        }
    }
}
