package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningCardDao {
    @Query("SELECT * FROM learning_cards ORDER BY addedOrder ASC")
    fun observeAllCards(): Flow<List<LearningCardEntity>>

    @Query("SELECT * FROM learning_cards ORDER BY addedOrder ASC")
    suspend fun getAllCardsOnce(): List<LearningCardEntity>

    @Query("SELECT COUNT(*) FROM learning_cards")
    suspend fun countCards(): Int

    @Query("SELECT * FROM learning_cards WHERE id = :id LIMIT 1")
    fun observeCardById(id: String): Flow<LearningCardEntity?>

    @Query("SELECT * FROM learning_cards WHERE id = :id LIMIT 1")
    suspend fun getCardById(id: String): LearningCardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<LearningCardEntity>)
}

@Dao
interface CardProgressDao {
    @Query("SELECT * FROM card_progress")
    fun observeAllProgress(): Flow<List<CardProgressEntity>>

    @Query("SELECT * FROM card_progress")
    suspend fun getAllProgressOnce(): List<CardProgressEntity>

    @Query("SELECT * FROM card_progress WHERE cardId = :cardId LIMIT 1")
    fun observeProgress(cardId: String): Flow<CardProgressEntity?>

    @Query("SELECT * FROM card_progress WHERE cardId = :cardId LIMIT 1")
    suspend fun getProgressOnce(cardId: String): CardProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: CardProgressEntity)
}

@Dao
interface ReviewLogDao {
    @Query("SELECT * FROM review_logs ORDER BY timestamp DESC")
    fun observeAllLogs(): Flow<List<ReviewLogEntity>>

    @Query("SELECT * FROM review_logs WHERE cardId = :cardId ORDER BY timestamp DESC LIMIT 20")
    fun observeLogsForCard(cardId: String): Flow<List<ReviewLogEntity>>

    @Query("SELECT * FROM review_logs WHERE dayKey = :dayKey ORDER BY timestamp DESC")
    fun observeLogsForDay(dayKey: String): Flow<List<ReviewLogEntity>>

    @Insert
    suspend fun insertLog(log: ReviewLogEntity)
}

@Dao
interface CollectionDao {
    @Query("SELECT * FROM custom_collections ORDER BY createdAt DESC")
    fun observeCollections(): Flow<List<CustomCollectionEntity>>

    @Query("SELECT * FROM collection_cards")
    fun observeAllCrossRefs(): Flow<List<CollectionCardCrossRef>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: CustomCollectionEntity): Long

    @Query("DELETE FROM custom_collections WHERE id = :id")
    suspend fun deleteCollection(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addCardToCollection(ref: CollectionCardCrossRef)

    @Query("DELETE FROM collection_cards WHERE collectionId = :collectionId AND cardId = :cardId")
    suspend fun removeCardFromCollection(collectionId: Long, cardId: String)

    @Query("SELECT COUNT(*) FROM custom_collections")
    suspend fun countCollections(): Int
}

@Dao
interface DailyChallengeDao {
    @Query("SELECT * FROM daily_challenges WHERE dayKey = :dayKey LIMIT 1")
    fun observeChallenge(dayKey: String): Flow<DailyChallengeEntity?>

    @Query("SELECT * FROM daily_challenges WHERE dayKey = :dayKey LIMIT 1")
    suspend fun getChallengeOnce(dayKey: String): DailyChallengeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallenge(challenge: DailyChallengeEntity)
}

@Dao
interface ErrorReportDao {
    @Query("SELECT * FROM error_reports ORDER BY createdAt DESC")
    fun observeAllReports(): Flow<List<ErrorReportEntity>>

    @Insert
    suspend fun insertReport(report: ErrorReportEntity)
}
