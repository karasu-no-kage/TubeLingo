package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.local.AppDatabase
import com.example.data.local.CourseEntity
import com.example.data.local.DayTaskEntity
import com.example.data.local.DemoCourseSeeder
import com.example.data.local.LeaderboardEntry
import com.example.data.local.LearnerProfileEntity
import com.example.data.local.SavedWordEntity
import com.example.data.local.TaskAttemptEntity
import com.example.data.local.TutorMessageEntity
import com.example.data.repository.CourseRepository
import com.example.ui.player.MediaPlaybackController
import com.example.util.YouTubeUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

enum class DayStatus(val label: String) {
    COMPLETED("Completed"),
    IN_PROGRESS("In progress"),
    LATE_ANSWERS("Late answers accepted"),
    LOCKED("Locked")
}

enum class ActiveModal {
    NONE,
    NEW_COURSE,
    COURSE_SWITCHER,
    PASTE_TRANSCRIPT,
    MY_WORDS,
    SCORES,
    LEADERBOARD,
    AI_TUTOR
}

sealed interface GenerationState {
    data object Idle : GenerationState
    data class Loading(val message: String) : GenerationState
    data class Error(val message: String) : GenerationState
}

data class PendingTranscriptFallback(
    val youtubeUrl: String,
    val videoId: String,
    val targetLevel: String,
    val hintLanguage: String,
    val selfPaced: Boolean,
    val reason: String
)

data class DayBreakdown(
    val dayNumber: Int,
    val earnedPoints: Int,
    val maxPoints: Int,
    val completedTasks: Int,
    val totalTasks: Int
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val aiRepo = AiRepository()
    private val repository = CourseRepository(db.courseDao(), aiRepo)

    val playbackController = MediaPlaybackController(application, viewModelScope)

    private val _activeVideoId = MutableStateFlow(DemoCourseSeeder.DEMO_VIDEO_ID)
    private val _selectedDay = MutableStateFlow(1)
    val selectedDay: StateFlow<Int> = _selectedDay.asStateFlow()

    private val _isVideoCollapsed = MutableStateFlow(false)
    val isVideoCollapsed: StateFlow<Boolean> = _isVideoCollapsed.asStateFlow()

    private val _activeModal = MutableStateFlow(ActiveModal.NONE)
    val activeModal: StateFlow<ActiveModal> = _activeModal.asStateFlow()

    private val _generationState = MutableStateFlow<GenerationState>(GenerationState.Idle)
    val generationState: StateFlow<GenerationState> = _generationState.asStateFlow()

    private val _pendingFallback = MutableStateFlow<PendingTranscriptFallback?>(null)
    val pendingFallback: StateFlow<PendingTranscriptFallback?> = _pendingFallback.asStateFlow()

    private val _submittingTaskIds = MutableStateFlow<Set<String>>(emptySet())
    val submittingTaskIds: StateFlow<Set<String>> = _submittingTaskIds.asStateFlow()

    private val _taskErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val taskErrors: StateFlow<Map<String, String>> = _taskErrors.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _spoilerFree = MutableStateFlow(true)
    val spoilerFree: StateFlow<Boolean> = _spoilerFree.asStateFlow()

    private val _tutorStreamingText = MutableStateFlow<String?>(null)
    val tutorStreamingText: StateFlow<String?> = _tutorStreamingText.asStateFlow()

    private val _isTutorLoading = MutableStateFlow(false)
    val isTutorLoading: StateFlow<Boolean> = _isTutorLoading.asStateFlow()

    private val _tutorError = MutableStateFlow<String?>(null)
    val tutorError: StateFlow<String?> = _tutorError.asStateFlow()

    val allCourses: StateFlow<List<CourseEntity>> = repository.allCourses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCourse: StateFlow<CourseEntity?> = combine(
        allCourses,
        _activeVideoId
    ) { courses, activeId ->
        courses.firstOrNull { it.videoId == activeId } ?: courses.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val courseTasks: StateFlow<List<DayTaskEntity>> = _activeVideoId
        .flatMapLatest { repository.observeTasksForCourse(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val courseAttempts: StateFlow<List<TaskAttemptEntity>> = _activeVideoId
        .flatMapLatest { repository.observeAttemptsForCourse(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val tutorMessages: StateFlow<List<TutorMessageEntity>> = _activeVideoId
        .flatMapLatest { repository.observeTutorMessages(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTasks: StateFlow<List<DayTaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAttempts: StateFlow<List<TaskAttemptEntity>> = repository.allAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedWords: StateFlow<List<SavedWordEntity>> = repository.savedWords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<LearnerProfileEntity> = repository.profile
        .combine(_activeVideoId) { prof, _ -> prof ?: LearnerProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LearnerProfileEntity())

    val totalScoreAcrossCourses: StateFlow<Int> = allTasks.combine(allCourses) { tasks, _ ->
        tasks.sumOf { it.earnedPoints }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val leaderboardEntries: StateFlow<List<LeaderboardEntry>> = combine(
        totalScoreAcrossCourses,
        profile,
        allTasks
    ) { userScore, prof, tasks ->
        val completedDays = tasks.groupBy { "${it.videoId}_${it.dayNumber}" }
            .count { (_, list) -> list.isNotEmpty() && list.all { it.isCompleted } }
        val simulated = listOf(
            LeaderboardEntry(0, "Elena_Astrophysics", 4850, 6, false),
            LeaderboardEntry(0, "Marcus_C1", 3400, 5, false),
            LeaderboardEntry(0, "Sophia_Lingua", 2150, 4, false),
            LeaderboardEntry(0, "Dmitry_B2", 1450, 3, false),
            LeaderboardEntry(0, "Kira_Polyglot", 750, 2, false),
            LeaderboardEntry(0, prof.nickname, userScore, completedDays.coerceAtLeast(1), true)
        ).sortedByDescending { it.score }
            .mapIndexed { idx, item -> item.copy(rank = idx + 1) }
        simulated
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val initialId = repository.ensureSeeded()
            _activeVideoId.value = initialId
        }
        viewModelScope.launch {
            activeCourse.collect { course ->
                if (course != null) {
                    playbackController.setMode(course.isDemo, course.videoId)
                }
            }
        }
    }

    fun selectCourse(videoId: String) {
        _activeVideoId.value = videoId
        _selectedDay.value = 1
        _activeModal.value = ActiveModal.NONE
        viewModelScope.launch { repository.markCourseOpened(videoId) }
    }

    fun selectDay(day: Int) {
        _selectedDay.value = day.coerceIn(1, 7)
    }

    fun toggleVideoCollapsed() {
        _isVideoCollapsed.value = !_isVideoCollapsed.value
    }

    fun openModal(modal: ActiveModal) {
        if (modal == ActiveModal.NEW_COURSE) {
            _generationState.value = GenerationState.Idle
        }
        _activeModal.value = modal
    }

    fun closeModal() {
        _activeModal.value = ActiveModal.NONE
    }

    fun toggleCourseSelfPaced(course: CourseEntity) {
        viewModelScope.launch {
            repository.updateSelfPaced(course.videoId, !course.selfPaced)
        }
    }

    fun computeDayStatus(course: CourseEntity, tasks: List<DayTaskEntity>, day: Int): DayStatus {
        val dayTasks = tasks.filter { it.dayNumber == day }
        if (dayTasks.isNotEmpty() && dayTasks.all { it.isCompleted }) {
            return DayStatus.COMPLETED
        }
        if (course.selfPaced) {
            val highestActive = (1..7).lastOrNull { d ->
                tasks.any { it.dayNumber == d && it.earnedPoints > 0 }
            } ?: 1
            return if (day < highestActive) DayStatus.LATE_ANSWERS else DayStatus.IN_PROGRESS
        }
        // Sequential unlock: Day 1 always unlocked; Day D unlocked if Day D-1 has all tasks completed
        var unlockedUpTo = 1
        for (d in 1..6) {
            val dTasks = tasks.filter { it.dayNumber == d }
            if (dTasks.isNotEmpty() && dTasks.all { it.isCompleted }) {
                unlockedUpTo = d + 1
            } else {
                break
            }
        }
        return when {
            day > unlockedUpTo -> DayStatus.LOCKED
            day < unlockedUpTo -> DayStatus.LATE_ANSWERS
            else -> DayStatus.IN_PROGRESS
        }
    }

    fun generateFromYouTube(
        rawUrl: String,
        targetLevel: String,
        hintLanguage: String,
        selfPaced: Boolean
    ) {
        val videoId = YouTubeUtils.extractVideoId(rawUrl)
        if (videoId == null) {
            _generationState.value = GenerationState.Error(
                "Please enter a valid YouTube URL (watch?v=, youtu.be/, or /shorts/)."
            )
            return
        }
        viewModelScope.launch {
            _generationState.value = GenerationState.Loading("Analyzing video & crafting 7-day curriculum...")
            try {
                val course = repository.generateCourseFromYouTube(
                    youtubeUrl = YouTubeUtils.watchUrl(videoId),
                    videoId = videoId,
                    targetLevel = targetLevel,
                    hintLanguage = hintLanguage,
                    selfPaced = selfPaced
                )
                _generationState.value = GenerationState.Idle
                _activeVideoId.value = course.videoId
                _selectedDay.value = 1
                _activeModal.value = ActiveModal.NONE
                _toastMessage.value = "Generated 7-day course: ${course.title}"
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "YouTube generation timed out", e)
                offerTranscriptFallback(
                    youtubeUrl = YouTubeUtils.watchUrl(videoId),
                    videoId = videoId,
                    targetLevel = targetLevel,
                    hintLanguage = hintLanguage,
                    selfPaced = selfPaced,
                    reason = "The video took too long to process directly. Paste the transcript or subtitles below to build the 7-day game instantly!"
                )
            } catch (e: Exception) {
                Log.e(TAG, "YouTube generation failed", e)
                offerTranscriptFallback(
                    youtubeUrl = YouTubeUtils.watchUrl(videoId),
                    videoId = videoId,
                    targetLevel = targetLevel,
                    hintLanguage = hintLanguage,
                    selfPaced = selfPaced,
                    reason = "Could not load video directly (${e.localizedMessage ?: "restricted or unavailable"}). Paste the transcript or subtitles below to generate the full 7-day course!"
                )
            }
        }
    }

    fun openManualTranscriptSheet(
        rawUrl: String,
        targetLevel: String,
        hintLanguage: String,
        selfPaced: Boolean
    ) {
        val videoId = YouTubeUtils.extractVideoId(rawUrl) ?: "custom_${System.currentTimeMillis().toString().takeLast(6)}"
        val url = if (YouTubeUtils.extractVideoId(rawUrl) != null) YouTubeUtils.watchUrl(videoId) else rawUrl
        _pendingFallback.value = PendingTranscriptFallback(
            youtubeUrl = url,
            videoId = videoId,
            targetLevel = targetLevel,
            hintLanguage = hintLanguage,
            selfPaced = selfPaced,
            reason = "Paste YouTube subtitles or any English transcript to build your 7-day interactive curriculum."
        )
        _generationState.value = GenerationState.Idle
        _activeModal.value = ActiveModal.PASTE_TRANSCRIPT
    }

    private fun offerTranscriptFallback(
        youtubeUrl: String,
        videoId: String,
        targetLevel: String,
        hintLanguage: String,
        selfPaced: Boolean,
        reason: String
    ) {
        _pendingFallback.value = PendingTranscriptFallback(
            youtubeUrl = youtubeUrl,
            videoId = videoId,
            targetLevel = targetLevel,
            hintLanguage = hintLanguage,
            selfPaced = selfPaced,
            reason = reason
        )
        _generationState.value = GenerationState.Idle
        _activeModal.value = ActiveModal.PASTE_TRANSCRIPT
    }

    fun generateFromPastedTranscript(transcriptText: String, customTitleHint: String = "") {
        val fallback = _pendingFallback.value ?: return
        if (transcriptText.trim().length < 40) {
            _generationState.value = GenerationState.Error("Please paste at least a few sentences of transcript text.")
            return
        }
        val combinedText = if (customTitleHint.isNotBlank()) {
            "Title: $customTitleHint\n\n$transcriptText"
        } else {
            transcriptText
        }
        viewModelScope.launch {
            _generationState.value = GenerationState.Loading("Building 7-day curriculum from transcript...")
            try {
                val course = repository.generateCourseFromTranscript(
                    youtubeUrl = fallback.youtubeUrl,
                    videoId = fallback.videoId,
                    transcriptText = combinedText,
                    targetLevel = fallback.targetLevel,
                    hintLanguage = fallback.hintLanguage,
                    selfPaced = fallback.selfPaced
                )
                _generationState.value = GenerationState.Idle
                _pendingFallback.value = null
                _activeVideoId.value = course.videoId
                _selectedDay.value = 1
                _activeModal.value = ActiveModal.NONE
                _toastMessage.value = "Generated 7-day course: ${course.title}"
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Transcript generation timed out", e)
                _generationState.value = GenerationState.Error("Generation timed out. Please try again with a shorter excerpt.")
            } catch (e: Exception) {
                Log.e(TAG, "Transcript generation failed", e)
                _generationState.value = GenerationState.Error(e.localizedMessage ?: "Failed to generate curriculum.")
            }
        }
    }

    fun submitTaskAttempt(
        task: DayTaskEntity,
        submittedText: String,
        selectedWrongWord: String? = null,
        timestampInput: String? = null
    ) {
        val course = activeCourse.value ?: return
        val trimmed = submittedText.trim()
        if (trimmed.isEmpty()) return

        val parsedSec = timestampInput?.let { YouTubeUtils.parseMmSs(it) }
        viewModelScope.launch {
            _submittingTaskIds.value = _submittingTaskIds.value + task.id
            _taskErrors.value = _taskErrors.value - task.id
            try {
                val res = repository.submitAttempt(
                    course = course,
                    task = task,
                    submittedText = trimmed,
                    selectedWrongWord = selectedWrongWord,
                    timestampSec = parsedSec
                )
                if (res.isCorrect && res.pointsAwarded > 0) {
                    _toastMessage.value = "+${res.pointsAwarded} pts! ${task.title} solved"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Verification timed out", e)
                _taskErrors.value = _taskErrors.value + (task.id to "Verification timed out. Please try again.")
            } catch (e: Exception) {
                Log.e(TAG, "Verification failed", e)
                _taskErrors.value = _taskErrors.value + (task.id to (e.localizedMessage ?: "AI verification failed."))
            } finally {
                _submittingTaskIds.value = _submittingTaskIds.value - task.id
            }
        }
    }

    fun saveWordFromAttempt(attempt: TaskAttemptEntity) {
        viewModelScope.launch {
            repository.saveWord(
                videoId = attempt.videoId,
                wordOrPhrase = attempt.submittedText,
                englishDefinition = attempt.englishDefinition.ifBlank { attempt.aiExplanation },
                russianTranslation = attempt.russianTranslation,
                videoQuote = attempt.videoQuote,
                timestampSec = attempt.timestampSec ?: 0
            )
            _toastMessage.value = "Saved \"${attempt.submittedText}\" to My words"
        }
    }

    fun saveDailySpecialWord(task: DayTaskEntity) {
        val course = activeCourse.value ?: return
        viewModelScope.launch {
            val correct = task.correctWord.ifBlank { task.title }
            val fixedQuote = if (task.wrongWord.isNotBlank() && task.correctWord.isNotBlank()) {
                task.specialSentence.replace(task.wrongWord, task.correctWord, ignoreCase = true)
            } else {
                task.specialSentence
            }
            repository.saveWord(
                videoId = course.videoId,
                wordOrPhrase = correct,
                englishDefinition = task.grammarRule,
                russianTranslation = "",
                videoQuote = fixedQuote,
                timestampSec = task.targetTimestampSec
            )
            _toastMessage.value = "Saved \"$correct\" to My words"
        }
    }

    fun toggleWordMastered(word: SavedWordEntity) {
        viewModelScope.launch { repository.toggleWordMastered(word) }
    }

    fun deleteSavedWord(id: Long) {
        viewModelScope.launch { repository.deleteSavedWord(id) }
    }

    fun updateNickname(name: String) {
        viewModelScope.launch { repository.updateNickname(name) }
    }

    fun toggleSpoilerFree() {
        _spoilerFree.value = !_spoilerFree.value
    }

    fun sendTutorMessage(text: String) {
        val course = activeCourse.value ?: return
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _isTutorLoading.value) return

        val history = tutorMessages.value
        viewModelScope.launch {
            _isTutorLoading.value = true
            _tutorError.value = null
            _tutorStreamingText.value = ""
            repository.saveTutorMessage(course.videoId, "user", trimmed)
            try {
                var latestText = ""
                repository.askAiTutorStream(
                    course = course,
                    currentDay = _selectedDay.value,
                    spoilerFree = _spoilerFree.value,
                    history = history,
                    userMessage = trimmed
                ).collect { accumulated ->
                    latestText = accumulated
                    _tutorStreamingText.value = accumulated
                }
                if (latestText.isNotBlank()) {
                    repository.saveTutorMessage(course.videoId, "model", latestText)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor timed out", e)
                _tutorError.value = "Tutor response timed out. Please try again."
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor failed", e)
                _tutorError.value = e.localizedMessage ?: "AI Tutor request failed."
            } finally {
                _tutorStreamingText.value = null
                _isTutorLoading.value = false
            }
        }
    }

    fun seekToTimestamp(seconds: Int) {
        playbackController.seekTo(seconds, autoPlay = true)
    }

    fun grabCurrentTimestamp(): String {
        val sec = playbackController.requestCurrentTime()
        return YouTubeUtils.formatMmSs(sec)
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        playbackController.release()
    }
}
