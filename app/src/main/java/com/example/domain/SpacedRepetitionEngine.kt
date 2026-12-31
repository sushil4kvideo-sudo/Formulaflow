package com.example.domain

import com.example.data.local.CardProgressEntity
import kotlin.math.max
import kotlin.math.min

/**
 * Two-button spaced repetition model inspired by SM-2.
 * Honest design: since the student responds with only Remember / Not Remember,
 * we adapt ease factor and interval strictly from observed recall history,
 * consecutive successes, and repeated failure count.
 */
object SpacedRepetitionEngine {
    private const val HOUR_MS = 3_600_000L
    private const val MIN_EASE = 1.3f
    private const val MAX_EASE = 3.0f

    fun recordAttempt(
        cardId: String,
        existing: CardProgressEntity?,
        remembered: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): CardProgressEntity {
        val current = existing ?: CardProgressEntity(cardId = cardId)
        val totalAttempts = current.totalAttempts + 1

        return if (remembered) {
            val newConsecutive = current.consecutiveRecalls + 1
            // Moderate ease recovery after a successful recall
            val easeBump = if (current.lastAttemptRemembered == false) 0.05f else 0.12f
            val newEase = min(MAX_EASE, current.easeFactor + easeBump)
            val newIntervalHours = when {
                newConsecutive == 1 -> if (current.forgetCount > 0) 6f else 12f
                newConsecutive == 2 -> if (current.forgetCount > 1) 24f else 36f
                newConsecutive == 3 -> 72f * (newEase / 2.5f)
                else -> min(24f * 90f, max(current.intervalHours, 48f) * newEase)
            }
            current.copy(
                totalAttempts = totalAttempts,
                rememberCount = current.rememberCount + 1,
                consecutiveRecalls = newConsecutive,
                easeFactor = newEase,
                intervalHours = newIntervalHours,
                previousAttemptRemembered = current.lastAttemptRemembered,
                lastAttemptRemembered = true,
                lastReviewedAt = nowMs,
                nextReviewAt = nowMs + (newIntervalHours * HOUR_MS).toLong()
            )
        } else {
            val newForgetCount = current.forgetCount + 1
            val newEase = max(MIN_EASE, current.easeFactor - 0.22f)
            // Repeatedly forgotten cards come back even sooner for strengthening
            val shortIntervalHours = when {
                newForgetCount >= 4 -> 0.5f   // 30 min
                newForgetCount == 3 -> 1f     // 1 hour
                newForgetCount == 2 -> 2f     // 2 hours
                else -> 4f                    // 4 hours
            }
            current.copy(
                totalAttempts = totalAttempts,
                forgetCount = newForgetCount,
                consecutiveRecalls = 0,
                easeFactor = newEase,
                intervalHours = shortIntervalHours,
                previousAttemptRemembered = current.lastAttemptRemembered,
                lastAttemptRemembered = false,
                lastReviewedAt = nowMs,
                lastFailedAt = nowMs,
                nextReviewAt = nowMs + (shortIntervalHours * HOUR_MS).toLong()
            )
        }
    }

    fun isDue(progress: CardProgressEntity?, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (progress == null || progress.totalAttempts == 0) return false
        return progress.nextReviewAt in 1..nowMs
    }

    fun isWeak(progress: CardProgressEntity?): Boolean {
        if (progress == null) return false
        return progress.lastAttemptRemembered == false || (progress.forgetCount >= 2 && progress.consecutiveRecalls < 2)
    }

    fun formatNextReviewLabel(
        progress: CardProgressEntity?,
        nowMs: Long = System.currentTimeMillis(),
        isHindi: Boolean = false
    ): String {
        if (progress == null || progress.totalAttempts == 0) return if (isHindi) "नया" else "Unseen"
        val deltaMs = progress.nextReviewAt - nowMs
        if (deltaMs <= 0) return if (isHindi) "अभी देय" else "Due now"
        val mins = deltaMs / 60_000L
        if (mins < 60) {
            val m = max(1L, mins)
            return if (isHindi) "$m मि. में" else "In ${m}m"
        }
        val hours = mins / 60
        if (hours < 24) return if (isHindi) "$hours घं. में" else "In ${hours}h"
        val days = hours / 24
        return if (isHindi) "$days दिन में" else "In ${days}d"
    }
}
