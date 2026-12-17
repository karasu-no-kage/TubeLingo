package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY lastOpenedAt DESC")
    fun observeAllCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE videoId = :videoId LIMIT 1")
    suspend fun getCourseById(videoId: String): CourseEntity?

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun getCourseCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Query("UPDATE courses SET lastOpenedAt = :timestamp WHERE videoId = :videoId")
    suspend fun updateLastOpened(videoId: String, timestamp: Long)

    @Query("UPDATE courses SET selfPaced = :selfPaced WHERE videoId = :videoId")
    suspend fun updateSelfPaced(videoId: String, selfPaced: Boolean)

    @Query("SELECT * FROM day_tasks WHERE videoId = :videoId ORDER BY dayNumber ASC, orderIndex ASC")
    fun observeTasksForCourse(videoId: String): Flow<List<DayTaskEntity>>

    @Query("SELECT * FROM day_tasks WHERE videoId = :videoId")
    suspend fun getTasksForCourseOnce(videoId: String): List<DayTaskEntity>

    @Query("SELECT * FROM day_tasks")
    fun observeAllTasks(): Flow<List<DayTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<DayTaskEntity>)

    @Update
    suspend fun updateTask(task: DayTaskEntity)

    @Query("SELECT * FROM task_attempts WHERE videoId = :videoId ORDER BY createdAt ASC")
    fun observeAttemptsForCourse(videoId: String): Flow<List<TaskAttemptEntity>>

    @Query("SELECT * FROM task_attempts ORDER BY createdAt DESC")
    fun observeAllAttempts(): Flow<List<TaskAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: TaskAttemptEntity)

    @Query("SELECT * FROM saved_words ORDER BY createdAt DESC")
    fun observeSavedWords(): Flow<List<SavedWordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedWord(word: SavedWordEntity)

    @Query("UPDATE saved_words SET isMastered = :mastered WHERE id = :id")
    suspend fun updateWordMastered(id: Long, mastered: Boolean)

    @Query("DELETE FROM saved_words WHERE id = :id")
    suspend fun deleteSavedWord(id: Long)

    @Query("SELECT * FROM tutor_messages WHERE videoId = :videoId ORDER BY createdAt ASC")
    fun observeTutorMessages(videoId: String): Flow<List<TutorMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTutorMessage(message: TutorMessageEntity)

    @Query("SELECT * FROM learner_profile WHERE id = 1")
    fun observeProfile(): Flow<LearnerProfileEntity?>

    @Query("SELECT * FROM learner_profile WHERE id = 1")
    suspend fun getProfileOnce(): LearnerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: LearnerProfileEntity)
}
