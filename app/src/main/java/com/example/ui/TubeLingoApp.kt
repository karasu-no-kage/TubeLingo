package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DayHeaderCard
import com.example.ui.components.DaySelectorStrip
import com.example.ui.components.DemoInviteBanner
import com.example.ui.components.TaskExerciseCard
import com.example.ui.components.TubeLingoTopBar
import com.example.ui.components.UtilityChipBar
import com.example.ui.modals.AiTutorAndTranscriptSheet
import com.example.ui.modals.CourseSwitcherBottomSheet
import com.example.ui.modals.LeaderboardBottomSheet
import com.example.ui.modals.MyWordsBottomSheet
import com.example.ui.modals.NewCourseBottomSheet
import com.example.ui.modals.PasteTranscriptBottomSheet
import com.example.ui.modals.ScoreHistoryBottomSheet
import com.example.ui.player.YouTubePlayerSection
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.SlateBackground

@Composable
fun TubeLingoApp(viewModel: MainViewModel) {
    val activeCourse by viewModel.activeCourse.collectAsStateWithLifecycle()
    val allCourses by viewModel.allCourses.collectAsStateWithLifecycle()
    val allTasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val courseTasks by viewModel.courseTasks.collectAsStateWithLifecycle()
    val courseAttempts by viewModel.courseAttempts.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    val isVideoCollapsed by viewModel.isVideoCollapsed.collectAsStateWithLifecycle()
    val activeModal by viewModel.activeModal.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val pendingFallback by viewModel.pendingFallback.collectAsStateWithLifecycle()
    val submittingTaskIds by viewModel.submittingTaskIds.collectAsStateWithLifecycle()
    val taskErrors by viewModel.taskErrors.collectAsStateWithLifecycle()
    val savedWords by viewModel.savedWords.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val totalScore by viewModel.totalScoreAcrossCourses.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboardEntries.collectAsStateWithLifecycle()
    val tutorMessages by viewModel.tutorMessages.collectAsStateWithLifecycle()
    val tutorStreaming by viewModel.tutorStreamingText.collectAsStateWithLifecycle()
    val isTutorLoading by viewModel.isTutorLoading.collectAsStateWithLifecycle()
    val tutorError by viewModel.tutorError.collectAsStateWithLifecycle()
    val spoilerFree by viewModel.spoilerFree.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.playbackController.pauseAll()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    Scaffold(
        containerColor = SlateBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TubeLingoTopBar(
                activeCourse = activeCourse,
                onOpenCourseSwitcher = { viewModel.openModal(ActiveModal.COURSE_SWITCHER) },
                onOpenNewCourse = { viewModel.openModal(ActiveModal.NEW_COURSE) }
            )
        }
    ) { innerPadding ->
        val course = activeCourse
        if (course == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AzureBlue)
            }
        } else {
            val dayStatuses = remember(course, courseTasks) {
                (1..7).associateWith { d -> viewModel.computeDayStatus(course, courseTasks, d) }
            }
            val selectedStatus = dayStatuses[selectedDay] ?: DayStatus.IN_PROGRESS
            val dayTasks = remember(courseTasks, selectedDay) {
                courseTasks.filter { it.dayNumber == selectedDay }
            }
            val dayEarned = dayTasks.sumOf { it.earnedPoints }
            val dayMax = dayTasks.sumOf { it.maxPoints }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SlateBackground)
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                ) {
                    // Pinned collapsible video + 7 day pills + 4 utility chips
                    YouTubePlayerSection(
                        course = course,
                        controller = viewModel.playbackController,
                        isCollapsed = isVideoCollapsed,
                        onToggleCollapse = { viewModel.toggleVideoCollapsed() }
                    )

                    DaySelectorStrip(
                        selectedDay = selectedDay,
                        dayStatuses = dayStatuses,
                        onSelectDay = { viewModel.selectDay(it) }
                    )

                    UtilityChipBar(
                        savedWordsCount = savedWords.size,
                        totalScore = totalScore,
                        onOpenMyWords = { viewModel.openModal(ActiveModal.MY_WORDS) },
                        onOpenScores = { viewModel.openModal(ActiveModal.SCORES) },
                        onOpenLeaderboard = { viewModel.openModal(ActiveModal.LEADERBOARD) },
                        onOpenAiTutor = { viewModel.openModal(ActiveModal.AI_TUTOR) }
                    )

                    // Main Scrollable Day Content
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .imePadding(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (course.isDemo) {
                            item(key = "demo_banner") {
                                DemoInviteBanner(
                                    onCreateCourseClick = { viewModel.openModal(ActiveModal.NEW_COURSE) }
                                )
                            }
                        }

                        item(key = "day_header_$selectedDay") {
                            DayHeaderCard(
                                dayNumber = selectedDay,
                                status = selectedStatus,
                                earnedPoints = dayEarned,
                                maxPoints = dayMax,
                                onUnlockSelfPaced = { viewModel.toggleCourseSelfPaced(course) }
                            )
                        }

                        items(dayTasks, key = { it.id }) { task ->
                            val attempts = courseAttempts.filter { it.taskId == task.id }
                            TaskExerciseCard(
                                task = task,
                                attempts = attempts,
                                isSubmitting = task.id in submittingTaskIds,
                                errorMessage = taskErrors[task.id],
                                isLocked = selectedStatus == DayStatus.LOCKED,
                                onGrabCurrentTime = { viewModel.grabCurrentTimestamp() },
                                onSeekToSeconds = { sec -> viewModel.seekToTimestamp(sec) },
                                onSubmit = { text, wrongWord, timeStr ->
                                    viewModel.submitTaskAttempt(
                                        task = task,
                                        submittedText = text,
                                        selectedWrongWord = wrongWord,
                                        timestampInput = timeStr
                                    )
                                },
                                onSaveAttemptWord = { attempt -> viewModel.saveWordFromAttempt(attempt) },
                                onSaveDailySpecialWord = { solvedTask -> viewModel.saveDailySpecialWord(solvedTask) }
                            )
                        }

                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }

    // Active Modal Bottom Sheets
    when (activeModal) {
        ActiveModal.NONE -> Unit

        ActiveModal.NEW_COURSE -> NewCourseBottomSheet(
            generationState = generationState,
            onDismiss = { viewModel.closeModal() },
            onGenerateYouTube = { url, level, hintLang, selfPaced ->
                viewModel.generateFromYouTube(url, level, hintLang, selfPaced)
            },
            onSwitchToTranscript = { url, level, hintLang, selfPaced ->
                viewModel.openManualTranscriptSheet(url, level, hintLang, selfPaced)
            }
        )

        ActiveModal.PASTE_TRANSCRIPT -> PasteTranscriptBottomSheet(
            fallback = pendingFallback,
            generationState = generationState,
            onDismiss = { viewModel.closeModal() },
            onGenerateFromTranscript = { transcript, titleHint ->
                viewModel.generateFromPastedTranscript(transcript, titleHint)
            }
        )

        ActiveModal.COURSE_SWITCHER -> CourseSwitcherBottomSheet(
            courses = allCourses,
            activeVideoId = activeCourse?.videoId.orEmpty(),
            allTasks = allTasks,
            onSelectCourse = { videoId -> viewModel.selectCourse(videoId) },
            onNewCourse = { viewModel.openModal(ActiveModal.NEW_COURSE) },
            onDismiss = { viewModel.closeModal() }
        )

        ActiveModal.MY_WORDS -> MyWordsBottomSheet(
            words = savedWords,
            onToggleMastered = { viewModel.toggleWordMastered(it) },
            onDeleteWord = { viewModel.deleteSavedWord(it) },
            onSeekToSeconds = { sec -> viewModel.seekToTimestamp(sec) },
            onDismiss = { viewModel.closeModal() }
        )

        ActiveModal.SCORES -> ScoreHistoryBottomSheet(
            courseTitle = activeCourse?.title ?: "Course",
            tasks = courseTasks,
            attempts = courseAttempts,
            onDismiss = { viewModel.closeModal() }
        )

        ActiveModal.LEADERBOARD -> LeaderboardBottomSheet(
            profile = profile,
            entries = leaderboard,
            onUpdateNickname = { viewModel.updateNickname(it) },
            onDismiss = { viewModel.closeModal() }
        )

        ActiveModal.AI_TUTOR -> activeCourse?.let { course ->
            AiTutorAndTranscriptSheet(
                course = course,
                currentDay = selectedDay,
                messages = tutorMessages,
                streamingText = tutorStreaming,
                isLoading = isTutorLoading,
                errorMessage = tutorError,
                spoilerFree = spoilerFree,
                onToggleSpoilerFree = { viewModel.toggleSpoilerFree() },
                onSendMessage = { viewModel.sendTutorMessage(it) },
                onSeekToSeconds = { sec -> viewModel.seekToTimestamp(sec) },
                onDismiss = { viewModel.closeModal() }
            )
        }
    }
}
