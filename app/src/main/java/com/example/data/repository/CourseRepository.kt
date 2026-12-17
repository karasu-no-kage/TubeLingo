package com.example.data.repository

import com.example.data.ai.AiRepository
import com.example.data.ai.GeneratedCurriculum
import com.example.data.ai.VerificationResult
import com.example.data.local.CourseDao
import com.example.data.local.CourseEntity
import com.example.data.local.DayTaskEntity
import com.example.data.local.DemoCourseSeeder
import com.example.data.local.LearnerProfileEntity
import com.example.data.local.SavedWordEntity
import com.example.data.local.TaskAttemptEntity
import com.example.data.local.TaskType
import com.example.data.local.TutorMessageEntity
import kotlinx.coroutines.flow.Flow

class CourseRepository(
    private val dao: CourseDao,
    private val aiRepository: AiRepository
) {
    val allCourses: Flow<List<CourseEntity>> = dao.observeAllCourses()
    val allTasks: Flow<List<DayTaskEntity>> = dao.observeAllTasks()
    val allAttempts: Flow<List<TaskAttemptEntity>> = dao.observeAllAttempts()
    val savedWords: Flow<List<SavedWordEntity>> = dao.observeSavedWords()
    val profile: Flow<LearnerProfileEntity?> = dao.observeProfile()

    fun observeTasksForCourse(videoId: String): Flow<List<DayTaskEntity>> =
        dao.observeTasksForCourse(videoId)

    fun observeAttemptsForCourse(videoId: String): Flow<List<TaskAttemptEntity>> =
        dao.observeAttemptsForCourse(videoId)

    fun observeTutorMessages(videoId: String): Flow<List<TutorMessageEntity>> =
        dao.observeTutorMessages(videoId)

    suspend fun ensureSeeded(): String {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(LearnerProfileEntity())
        }
        val count = dao.getCourseCount()
        if (count == 0) {
            val demoCourse = DemoCourseSeeder.createDemoCourse()
            dao.insertCourse(demoCourse)
            dao.insertTasks(DemoCourseSeeder.createDemoTasks())
            DemoCourseSeeder.createStarterWords().forEach { dao.insertSavedWord(it) }
            DemoCourseSeeder.createStarterTutorMessages().forEach { dao.insertTutorMessage(it) }
            return demoCourse.videoId
        }
        return DemoCourseSeeder.DEMO_VIDEO_ID
    }

    suspend fun markCourseOpened(videoId: String) {
        dao.updateLastOpened(videoId, System.currentTimeMillis())
    }

    suspend fun updateSelfPaced(videoId: String, selfPaced: Boolean) {
        dao.updateSelfPaced(videoId, selfPaced)
    }

    suspend fun generateCourseFromYouTube(
        youtubeUrl: String,
        videoId: String,
        targetLevel: String,
        hintLanguage: String,
        selfPaced: Boolean
    ): CourseEntity {
        val generated: GeneratedCurriculum = aiRepository.generateCourseFromYouTube(
            youtubeUrl = youtubeUrl,
            videoId = videoId,
            targetLevel = targetLevel,
            hintLanguage = hintLanguage,
            selfPaced = selfPaced
        )
        saveGeneratedCurriculum(generated)
        return generated.course
    }

    suspend fun generateCourseFromTranscript(
        youtubeUrl: String,
        videoId: String,
        transcriptText: String,
        targetLevel: String,
        hintLanguage: String,
        selfPaced: Boolean
    ): CourseEntity {
        val generated: GeneratedCurriculum = aiRepository.generateCourseFromTranscript(
            youtubeUrl = youtubeUrl,
            videoId = videoId,
            transcriptText = transcriptText,
            targetLevel = targetLevel,
            hintLanguage = hintLanguage,
            selfPaced = selfPaced
        )
        saveGeneratedCurriculum(generated)
        return generated.course
    }

    private suspend fun saveGeneratedCurriculum(generated: GeneratedCurriculum) {
        dao.insertCourse(generated.course)
        dao.insertTasks(generated.tasks)
        dao.insertTutorMessage(
            TutorMessageEntity(
                videoId = generated.course.videoId,
                role = "model",
                text = "Your 7-day curriculum for \"${generated.course.title}\" is ready! Ask me about any phrase, accent, or grammar rule as you work through the video."
            )
        )
    }

    suspend fun submitAttempt(
        course: CourseEntity,
        task: DayTaskEntity,
        submittedText: String,
        selectedWrongWord: String?,
        timestampSec: Int?
    ): VerificationResult {
        val result = aiRepository.verifySubmission(
            course = course,
            task = task,
            submittedText = submittedText,
            selectedWrongWord = selectedWrongWord,
            timestampSec = timestampSec
        )

        val displaySubmitted = if (TaskType.fromString(task.type) == TaskType.DAILY_SPECIAL && !selectedWrongWord.isNullOrBlank()) {
            "$selectedWrongWord → $submittedText"
        } else {
            submittedText
        }

        val awarded = if (result.isCorrect && !task.isCompleted) result.pointsAwarded else 0
        dao.insertAttempt(
            TaskAttemptEntity(
                taskId = task.id,
                videoId = course.videoId,
                dayNumber = task.dayNumber,
                submittedText = displaySubmitted,
                timestampSec = timestampSec ?: task.targetTimestampSec,
                isCorrect = result.isCorrect,
                pointsAwarded = awarded,
                aiExplanation = result.explanation,
                englishDefinition = result.englishDefinition,
                russianTranslation = result.russianTranslation,
                videoQuote = result.videoQuote
            )
        )

        val updatedAttemptsRemaining = if (TaskType.fromString(task.type) == TaskType.DAILY_SPECIAL && !result.isCorrect) {
            (task.attemptsRemaining - 1).coerceAtLeast(0)
        } else {
            task.attemptsRemaining
        }

        val updatedTask = if (result.isCorrect) {
            task.copy(
                isCompleted = true,
                earnedPoints = maxOf(task.earnedPoints, result.pointsAwarded),
                attemptsRemaining = updatedAttemptsRemaining
            )
        } else {
            task.copy(attemptsRemaining = updatedAttemptsRemaining)
        }
        dao.updateTask(updatedTask)
        return result
    }

    suspend fun saveWord(
        videoId: String,
        wordOrPhrase: String,
        englishDefinition: String,
        russianTranslation: String,
        videoQuote: String,
        timestampSec: Int
    ) {
        dao.insertSavedWord(
            SavedWordEntity(
                videoId = videoId,
                wordOrPhrase = wordOrPhrase,
                englishDefinition = englishDefinition,
                russianTranslation = russianTranslation,
                videoQuote = videoQuote,
                timestampSec = timestampSec
            )
        )
    }

    suspend fun toggleWordMastered(word: SavedWordEntity) {
        dao.updateWordMastered(word.id, !word.isMastered)
    }

    suspend fun deleteSavedWord(id: Long) {
        dao.deleteSavedWord(id)
    }

    suspend fun updateNickname(nickname: String) {
        val current = dao.getProfileOnce() ?: LearnerProfileEntity()
        dao.upsertProfile(current.copy(nickname = nickname.trim().ifBlank { "SpaceExplorer" }))
    }

    suspend fun saveTutorMessage(videoId: String, role: String, text: String) {
        dao.insertTutorMessage(
            TutorMessageEntity(
                videoId = videoId,
                role = role,
                text = text
            )
        )
    }

    fun askAiTutorStream(
        course: CourseEntity,
        currentDay: Int,
        spoilerFree: Boolean,
        history: List<TutorMessageEntity>,
        userMessage: String
    ) = aiRepository.askAiTutorStream(
        course = course,
        currentDay = currentDay,
        spoilerFree = spoilerFree,
        history = history,
        userMessage = userMessage
    )
}
