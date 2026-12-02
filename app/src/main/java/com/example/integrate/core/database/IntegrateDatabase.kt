package com.example.integrate.core.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "topic_mastery")
data class TopicMasteryEntity(
    @PrimaryKey val topicId: String,
    val strandId: String,
    val lessonCompleted: Boolean = false,
    val highestLevelRead: Int = 1,
    val exercisesAttempted: Int = 0,
    val exercisesCorrect: Int = 0,
    val totalHintsUsed: Int = 0,
    val maxDifficultySolved: Int = 0,
    val masteryScore: Float = 0f, // 0f..1f computed by MasteryCalculator
    val weakConceptNotes: String = "",
    val lastStudiedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercise_attempts")
data class ExerciseAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topicId: String,
    val strandId: String,
    val questionPrompt: String,
    val difficulty: Int,
    val questionType: String,
    val userAnswer: String,
    val expectedAnswer: String,
    val isCorrect: Boolean,
    val partialCredit: Float,
    val errorCategory: String,
    val verificationMethod: String,
    val hintsUsed: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notebook_entries")
data class NotebookEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val bodyText: String,
    val latexFormula: String = "",
    val topicId: String? = null,
    val tags: String = "",
    val graphConfigJson: String? = null,
    val handwritingStrokesJson: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tutor_messages")
data class TutorMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topicId: String,
    val mode: String,
    val isUser: Boolean,
    val content: String,
    val isVerifiedMath: Boolean = false,
    val providerLabel: String = "Offline Symbolic Tutor",
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface MasteryDao {
    @Query("SELECT * FROM topic_mastery ORDER BY lastStudiedAt DESC")
    fun observeAllMastery(): Flow<List<TopicMasteryEntity>>

    @Query("SELECT * FROM topic_mastery WHERE topicId = :topicId LIMIT 1")
    fun observeTopicMastery(topicId: String): Flow<TopicMasteryEntity?>

    @Query("SELECT * FROM topic_mastery WHERE topicId = :topicId LIMIT 1")
    suspend fun getTopicMasteryOnce(topicId: String): TopicMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMastery(entity: TopicMasteryEntity)

    @Query("DELETE FROM topic_mastery")
    suspend fun clearAllMastery()
}

@Dao
interface ExerciseAttemptDao {
    @Query("SELECT * FROM exercise_attempts ORDER BY timestamp DESC")
    fun observeAllAttempts(): Flow<List<ExerciseAttemptEntity>>

    @Query("SELECT * FROM exercise_attempts WHERE topicId = :topicId ORDER BY timestamp DESC LIMIT 20")
    fun observeAttemptsForTopic(topicId: String): Flow<List<ExerciseAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: ExerciseAttemptEntity)

    @Query("DELETE FROM exercise_attempts")
    suspend fun clearAllAttempts()
}

@Dao
interface NotebookDao {
    @Query("SELECT * FROM notebook_entries ORDER BY updatedAt DESC")
    fun observeAllEntries(): Flow<List<NotebookEntryEntity>>

    @Query("SELECT * FROM notebook_entries WHERE title LIKE '%' || :query || '%' OR bodyText LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' OR latexFormula LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchEntries(query: String): Flow<List<NotebookEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: NotebookEntryEntity): Long

    @Query("DELETE FROM notebook_entries WHERE id = :id")
    suspend fun deleteEntry(id: Long)

    @Query("DELETE FROM notebook_entries")
    suspend fun clearAllEntries()
}

@Dao
interface TutorDao {
    @Query("SELECT * FROM tutor_messages WHERE topicId = :topicId ORDER BY timestamp ASC")
    fun observeMessagesForTopic(topicId: String): Flow<List<TutorMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: TutorMessageEntity)

    @Query("DELETE FROM tutor_messages WHERE topicId = :topicId")
    suspend fun clearMessagesForTopic(topicId: String)

    @Query("DELETE FROM tutor_messages")
    suspend fun clearAllMessages()
}

@Database(
    entities = [
        TopicMasteryEntity::class,
        ExerciseAttemptEntity::class,
        NotebookEntryEntity::class,
        TutorMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class IntegrateDatabase : RoomDatabase() {
    abstract fun masteryDao(): MasteryDao
    abstract fun exerciseAttemptDao(): ExerciseAttemptDao
    abstract fun notebookDao(): NotebookDao
    abstract fun tutorDao(): TutorDao

    companion object {
        @Volatile
        private var INSTANCE: IntegrateDatabase? = null

        fun getInstance(context: Context): IntegrateDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IntegrateDatabase::class.java,
                    "integrate_math.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
