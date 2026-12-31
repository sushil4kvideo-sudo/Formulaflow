package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LearningCardEntity::class,
        CardProgressEntity::class,
        ReviewLogEntity::class,
        CustomCollectionEntity::class,
        CollectionCardCrossRef::class,
        DailyChallengeEntity::class,
        ErrorReportEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FormulaFlowDatabase : RoomDatabase() {
    abstract fun cardDao(): LearningCardDao
    abstract fun progressDao(): CardProgressDao
    abstract fun reviewLogDao(): ReviewLogDao
    abstract fun collectionDao(): CollectionDao
    abstract fun dailyChallengeDao(): DailyChallengeDao
    abstract fun errorReportDao(): ErrorReportDao

    companion object {
        @Volatile
        private var INSTANCE: FormulaFlowDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val cols = listOf(
                    "unitHi", "chapterHi", "topicHi", "titleHi",
                    "conditionHi", "assumptionsHi", "exampleHi", "commonMistakeHi",
                    "variablesHi", "reactionReactantHi", "reactionReagentHi", "reactionProductHi"
                )
                cols.forEach { col ->
                    db.execSQL("ALTER TABLE learning_cards ADD COLUMN $col TEXT NOT NULL DEFAULT ''")
                }
            }
        }

        fun getInstance(context: Context): FormulaFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FormulaFlowDatabase::class.java,
                    "formulaflow.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
