package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.CourseEntity
import com.example.data.local.DayTaskEntity
import com.example.data.local.LeaderboardEntry
import com.example.data.local.LearnerProfileEntity
import com.example.data.local.SavedWordEntity
import com.example.data.local.TaskAttemptEntity
import com.example.data.local.TutorMessageEntity
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSurface
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.AzureBlueLight
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralSurface
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MonoScoreStyle
import com.example.ui.theme.MonoTimestampStyle
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.util.YouTubeUtils
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MyWordsBottomSheet(
    words: List<SavedWordEntity>,
    onToggleMastered: (SavedWordEntity) -> Unit,
    onDeleteWord: (Long) -> Unit,
    onSeekToSeconds: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var practiceMode by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "My words (${words.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary
                    )
                    Text(
                        text = "${words.count { it.isMastered }} mastered",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldDark
                    )
                }
                if (words.isNotEmpty()) {
                    FilterChip(
                        selected = practiceMode,
                        onClick = { practiceMode = !practiceMode },
                        leadingIcon = {
                            Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(if (practiceMode) "List View" else "Flashcards") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AzureBlueLight,
                            selectedLabelColor = AzureBlue
                        ),
                        modifier = Modifier.testTag("toggle_flashcards_mode")
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (words.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceSubtle,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "No saved words yet. Tap + Save to My words on any solved answer!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (practiceMode) {
                val pagerState = rememberPagerState(pageCount = { words.size })
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val word = words[page]
                    var flipped by remember(word.id) { mutableStateOf(false) }

                    Surface(
                        onClick = { flipped = !flipped },
                        shape = RoundedCornerShape(20.dp),
                        color = if (flipped) AzureBlueLight else SurfaceSubtle,
                        border = BorderStroke(1.5.dp, if (flipped) AzureBlue else CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .padding(horizontal = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Card ${page + 1} / ${words.size}",
                                    style = MonoScoreStyle,
                                    color = InkSecondary
                                )
                                Text(
                                    text = if (flipped) "Meaning" else "Tap to flip",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AzureBlue
                                )
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (!flipped) {
                                    Text(
                                        text = word.wordOrPhrase,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = InkPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    if (word.videoQuote.isNotBlank()) {
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = "“${word.videoQuote}”",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    Text(
                                        text = word.englishDefinition,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = InkPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    if (word.russianTranslation.isNotBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = word.russianTranslation,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = AzureBlue,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onSeekToSeconds(word.timestampSec)
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(YouTubeUtils.formatMmSs(word.timestampSec), style = MonoTimestampStyle)
                                }

                                Button(
                                    onClick = { onToggleMastered(word) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (word.isMastered) EmeraldGreen else AzureBlue
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (word.isMastered) "Mastered" else "Mark Mastered")
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Swipe left or right for next flashcard",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                ) {
                    items(words, key = { it.id }) { word ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (word.isMastered) EmeraldSurface else SurfaceSubtle,
                            border = BorderStroke(1.dp, if (word.isMastered) EmeraldGreen.copy(alpha = 0.4f) else CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = word.wordOrPhrase,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        onClick = {
                                            onSeekToSeconds(word.timestampSec)
                                            onDismiss()
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = SurfaceWhite,
                                        border = BorderStroke(1.dp, CardBorder),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            text = YouTubeUtils.formatMmSs(word.timestampSec),
                                            style = MonoTimestampStyle,
                                            color = AzureBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteWord(word.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete word",
                                            tint = InkMuted
                                        )
                                    }
                                }
                                Text(
                                    text = word.englishDefinition,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary
                                )
                                if (word.russianTranslation.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = word.russianTranslation,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AzureBlue
                                    )
                                }
                                if (word.videoQuote.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "“${word.videoQuote}”",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    FilterChip(
                                        selected = word.isMastered,
                                        onClick = { onToggleMastered(word) },
                                        label = { Text(if (word.isMastered) "Mastered" else "Studying") },
                                        leadingIcon = {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldGreen,
                                            selectedLabelColor = SurfaceWhite,
                                            selectedLeadingIconColor = SurfaceWhite
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreHistoryBottomSheet(
    courseTitle: String,
    tasks: List<DayTaskEntity>,
    attempts: List<TaskAttemptEntity>,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val totalEarned = tasks.sumOf { it.earnedPoints }
    val totalMax = tasks.sumOf { it.maxPoints }.coerceAtLeast(1)
    val totalAttempts = attempts.size
    val correctAttempts = attempts.count { it.isCorrect }
    val accuracy = if (totalAttempts == 0) 100 else ((correctAttempts * 100f) / totalAttempts).toInt()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Score History",
                style = MaterialTheme.typography.headlineSmall,
                color = InkPrimary
            )
            Text(
                text = courseTitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricBox(
                    label = "Total Points",
                    value = "$totalEarned",
                    subValue = "of $totalMax",
                    bgColor = AmberSurface,
                    accent = AmberDark,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "Accuracy",
                    value = "$accuracy%",
                    subValue = "$correctAttempts / $totalAttempts tries",
                    bgColor = EmeraldSurface,
                    accent = EmeraldDark,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "Solved",
                    value = "${tasks.count { it.isCompleted }}",
                    subValue = "of ${tasks.size} tasks",
                    bgColor = AzureBlueLight,
                    accent = AzureBlue,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = CardBorder)

            Text(
                text = "Day-by-Day Breakdown",
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary
            )

            (1..7).forEach { day ->
                val dayTasks = tasks.filter { it.dayNumber == day }
                val earned = dayTasks.sumOf { it.earnedPoints }
                val max = dayTasks.sumOf { it.maxPoints }.coerceAtLeast(1)
                val progress = (earned.toFloat() / max.toFloat()).coerceIn(0f, 1f)

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Day $day", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                        Text(
                            text = "$earned / $max pts",
                            style = MonoScoreStyle,
                            color = if (earned >= max && dayTasks.isNotEmpty()) EmeraldDark else InkSecondary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (earned >= max && dayTasks.isNotEmpty()) EmeraldGreen else AzureBlue,
                        trackColor = Color(0xFFE2E8F0),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    subValue: String,
    bgColor: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bgColor
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = accent)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MonoScoreStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize), color = accent)
            Text(subValue, style = MaterialTheme.typography.labelSmall, color = accent.copy(alpha = 0.8f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardBottomSheet(
    profile: LearnerProfileEntity,
    entries: List<LeaderboardEntry>,
    onUpdateNickname: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nicknameInput by rememberSaveable(profile.nickname) { mutableStateOf(profile.nickname) }
    var remainingSeconds by remember { mutableIntStateOf(5 * 86400 + 21 * 3600 + 38 * 60 + 42) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
        }
    }

    val days = remainingSeconds / 86400
    val hours = (remainingSeconds % 86400) / 3600
    val mins = (remainingSeconds % 3600) / 60

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AmberGold)
                    Spacer(Modifier.width(8.dp))
                    Text("Weekly Leaderboard", style = MaterialTheme.typography.headlineSmall, color = InkPrimary)
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AmberSurface
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = AmberDark, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${days}d ${hours}h ${mins}m",
                            style = MonoTimestampStyle,
                            color = AmberDark
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nicknameInput,
                    onValueChange = { nicknameInput = it },
                    label = { Text("Your Nickname") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { onUpdateNickname(nicknameInput) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzureBlue),
                    modifier = Modifier.height(50.dp)
                ) {
                    Text("Save")
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
            ) {
                items(entries, key = { "${it.rank}_${it.name}_${it.isCurrentUser}" }) { entry ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (entry.isCurrentUser) AzureBlueLight else SurfaceSubtle,
                        border = BorderStroke(1.dp, if (entry.isCurrentUser) AzureBlue else CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = when (entry.rank) {
                                    1 -> AmberGold
                                    2 -> Color(0xFF94A3B8)
                                    3 -> Color(0xFFD97706)
                                    else -> Color(0xFFE2E8F0)
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "#${entry.rank}",
                                        style = MonoScoreStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
                                        color = if (entry.rank <= 3) SurfaceWhite else InkPrimary
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (entry.isCurrentUser) "${entry.name} (You)" else entry.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (entry.isCurrentUser) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = if (entry.isCurrentUser) AzureBlue else InkPrimary
                                )
                                Text(
                                    text = "${entry.streakDays}-day streak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }

                            Text(
                                text = "${entry.score} pts",
                                style = MonoScoreStyle,
                                color = if (entry.isCurrentUser) AzureBlue else AmberDark
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorAndTranscriptSheet(
    course: CourseEntity,
    currentDay: Int,
    messages: List<TutorMessageEntity>,
    streamingText: String?,
    isLoading: Boolean,
    errorMessage: String?,
    spoilerFree: Boolean,
    onToggleSpoilerFree: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSeekToSeconds: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var chatInput by rememberSaveable { mutableStateOf("") }

    val segments = remember(course.transcriptJson) {
        YouTubeUtils.decodeTranscript(course.transcriptJson)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AzureBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("AI Tutor & Transcript", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                }
            }

            Spacer(Modifier.height(8.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = SurfaceWhite,
                contentColor = AzureBlue
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("AI Tutor Chat") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Transcript (${segments.size})") }
                )
            }

            Spacer(Modifier.height(10.dp))

            // Spoiler-Free toggle shared nicely
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceSubtle,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Spoiler-Free Transcript", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                        Text(
                            text = if (spoilerFree) "Hides segments beyond Day $currentDay" else "Showing full video transcript",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                    Switch(
                        checked = spoilerFree,
                        onCheckedChange = { onToggleSpoilerFree() },
                        colors = SwitchDefaults.colors(checkedTrackColor = AzureBlue),
                        modifier = Modifier.testTag("spoiler_free_switch")
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (selectedTab == 0) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp, max = 320.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val isUser = msg.role == "user"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isUser) AzureBlue else SurfaceSubtle,
                                border = if (isUser) null else BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.fillMaxWidth(0.86f)
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isUser) SurfaceWhite else InkPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    if (streamingText != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AzureBlueLight,
                                modifier = Modifier.fillMaxWidth(0.86f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (streamingText.isBlank()) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        Text("Thinking...", style = MaterialTheme.typography.bodySmall, color = AzureBlue)
                                    } else {
                                        Text(streamingText, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                                    }
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CoralSurface,
                        border = BorderStroke(1.dp, CoralRed.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = CoralDark, modifier = Modifier.padding(10.dp))
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = { Text("Ask about any phrase or grammar...", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tutor_chat_input")
                    )
                    IconButton(
                        onClick = {
                            onSendMessage(chatInput)
                            chatInput = ""
                        },
                        enabled = !isLoading && chatInput.isNotBlank(),
                        modifier = Modifier.testTag("tutor_send_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (!isLoading && chatInput.isNotBlank()) AzureBlue else InkMuted.copy(alpha = 0.35f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Ask AI Tutor", tint = SurfaceWhite, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            } else {
                val cutoffSec = (currentDay * 90).coerceAtLeast(120)
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp, max = 380.dp)
                ) {
                    items(segments) { seg ->
                        val isHidden = spoilerFree && !course.selfPaced && seg.startSec > cutoffSec
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceSubtle,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isHidden) {
                                    onSeekToSeconds(seg.startSec)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AzureBlueLight
                                ) {
                                    Text(
                                        text = YouTubeUtils.formatMmSs(seg.startSec),
                                        style = MonoTimestampStyle,
                                        color = AzureBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = if (isHidden) "Hidden in Spoiler-Free mode (unlocks on later days)" else seg.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isHidden) InkMuted else InkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
