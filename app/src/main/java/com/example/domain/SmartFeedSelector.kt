package com.example.domain

import com.example.data.local.CardProgressEntity
import com.example.data.local.ExamTrack
import com.example.data.local.LearningCardEntity
import kotlin.random.Random

/**
 * Selects a personalized, balanced vertical revision feed while preventing back-to-back repetition.
 * Default composition: 40% weak, 30% due, 20% unseen, 10% random discovery.
 */
object SmartFeedSelector {
    data class Weights(
        val weakPct: Int = 40,
        val duePct: Int = 30,
        val unseenPct: Int = 20,
        val randomPct: Int = 10
    )

    fun filterByPreferences(
        allCards: List<LearningCardEntity>,
        exam: String,
        classLevel: String,
        subjects: Set<String>
    ): List<LearningCardEntity> {
        return allCards.filter { card ->
            val examMatch = when (exam) {
                ExamTrack.JEE_MAIN -> card.examScope == ExamTrack.JEE_MAIN || card.examScope == ExamTrack.BOTH
                ExamTrack.JEE_ADVANCED -> card.examScope == ExamTrack.JEE_ADVANCED || card.examScope == ExamTrack.BOTH
                else -> true
            }
            val classMatch = when (classLevel) {
                "11" -> card.classLevel == 11
                "12" -> card.classLevel == 12
                else -> true
            }
            val subjectMatch = subjects.isEmpty() || subjects.contains(card.subject)
            examMatch && classMatch && subjectMatch
        }.ifEmpty { allCards }
    }

    fun buildSmartFeed(
        pool: List<LearningCardEntity>,
        progressMap: Map<String, CardProgressEntity>,
        weights: Weights = Weights(),
        recentIds: List<String> = emptyList(),
        maxItems: Int = 60,
        nowMs: Long = System.currentTimeMillis(),
        seed: Long = System.currentTimeMillis() / 60_000L
    ): List<LearningCardEntity> {
        if (pool.isEmpty()) return emptyList()
        val rng = Random(seed)

        val recentSet = recentIds.takeLast(6).toSet()
        val weakBucket = pool.filter { SpacedRepetitionEngine.isWeak(progressMap[it.id]) }
            .sortedByDescending { (progressMap[it.id]?.forgetCount ?: 0) * 100 - if (it.id in recentSet) 50 else 0 }
            .toMutableList()
        val dueBucket = pool.filter {
            val p = progressMap[it.id]
            SpacedRepetitionEngine.isDue(p, nowMs) && !SpacedRepetitionEngine.isWeak(p)
        }.shuffled(rng).toMutableList()
        val unseenBucket = pool.filter {
            val p = progressMap[it.id]
            p == null || p.totalAttempts == 0
        }.shuffled(rng).toMutableList()
        val randomBucket = pool.shuffled(rng).toMutableList()

        val totalW = maxOf(1, weights.weakPct + weights.duePct + weights.unseenPct + weights.randomPct)
        val result = mutableListOf<LearningCardEntity>()
        val usedIds = mutableSetOf<String>()

        fun pickFrom(bucket: MutableList<LearningCardEntity>): LearningCardEntity? {
            val candidate = bucket.firstOrNull { it.id !in usedIds && (it.id !in recentSet || usedIds.size > pool.size / 2) }
                ?: bucket.firstOrNull { it.id !in usedIds }
            if (candidate != null) {
                bucket.remove(candidate)
                usedIds.add(candidate.id)
            }
            return candidate
        }

        val targetSize = minOf(maxItems, pool.size)
        var guard = 0
        while (result.size < targetSize && guard < targetSize * 4) {
            guard++
            val roll = rng.nextInt(totalW)
            val chosen = when {
                roll < weights.weakPct -> pickFrom(weakBucket) ?: pickFrom(dueBucket) ?: pickFrom(unseenBucket) ?: pickFrom(randomBucket)
                roll < weights.weakPct + weights.duePct -> pickFrom(dueBucket) ?: pickFrom(weakBucket) ?: pickFrom(unseenBucket) ?: pickFrom(randomBucket)
                roll < weights.weakPct + weights.duePct + weights.unseenPct -> pickFrom(unseenBucket) ?: pickFrom(weakBucket) ?: pickFrom(dueBucket) ?: pickFrom(randomBucket)
                else -> pickFrom(randomBucket) ?: pickFrom(unseenBucket) ?: pickFrom(dueBucket) ?: pickFrom(weakBucket)
            }
            if (chosen != null) result.add(chosen)
        }
        return result
    }

    fun buildDaily20Ids(
        pool: List<LearningCardEntity>,
        progressMap: Map<String, CardProgressEntity>,
        daySeed: Long
    ): List<String> {
        return buildSmartFeed(
            pool = pool,
            progressMap = progressMap,
            weights = Weights(weakPct = 35, duePct = 30, unseenPct = 25, randomPct = 10),
            maxItems = 20,
            seed = daySeed
        ).map { it.id }
    }
}
