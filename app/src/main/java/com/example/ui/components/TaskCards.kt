package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.data.local.DayTaskEntity
import com.example.data.local.TaskAttemptEntity
import com.example.data.local.TaskType
import com.example.ui.DayStatus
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

@Composable
fun DemoInviteBanner(
    onCreateCourseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AzureBlueLight,
        border = BorderStroke(1.dp, AzureBlue.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = AzureBlue,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = SurfaceWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Try any public YouTube video!",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary
                )
                Text(
                    text = "Tap + New YouTube Course to generate a custom 7-day game powered by Gemini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
            Button(
                onClick = onCreateCourseClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzureBlue),
                modifier = Modifier.testTag("demo_banner_new_course")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Start", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun DayHeaderCard(
    dayNumber: Int,
    status: DayStatus,
    earnedPoints: Int,
    maxPoints: Int,
    onUnlockSelfPaced: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (badgeBg, badgeFg) = when (status) {
        DayStatus.COMPLETED -> EmeraldSurface to EmeraldDark
        DayStatus.IN_PROGRESS -> AzureBlueLight to AzureBlue
        DayStatus.LATE_ANSWERS -> AmberSurface to AmberDark
        DayStatus.LOCKED -> Color(0xFFF1F5F9) to InkSecondary
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Day $dayNumber",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = status.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberSurface,
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "$earnedPoints / $maxPoints pts",
                            style = MonoScoreStyle,
                            color = AmberDark
                        )
                    }
                }
            }

            if (status == DayStatus.LOCKED) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceSubtle,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = InkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Complete earlier days or enable Self-Paced Mode to unlock.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        TextButton(onClick = onUnlockSelfPaced) {
                            Text("Unlock All")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskExerciseCard(
    task: DayTaskEntity,
    attempts: List<TaskAttemptEntity>,
    isSubmitting: Boolean,
    errorMessage: String?,
    isLocked: Boolean,
    onGrabCurrentTime: () -> String,
    onSeekToSeconds: (Int) -> Unit,
    onSubmit: (submittedText: String, selectedWrongWord: String?, timestampInput: String?) -> Unit,
    onSaveAttemptWord: (TaskAttemptEntity) -> Unit,
    onSaveDailySpecialWord: (DayTaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val taskType = TaskType.fromString(task.type)
    var showRuleDialog by remember { mutableStateOf(false) }

    if (showRuleDialog) {
        AlertDialog(
            onDismissRequest = { showRuleDialog = false },
            title = { Text(task.title, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (task.grammarRule.isNotBlank()) {
                        Text(task.grammarRule, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
                    }
                    if (task.grammarExample.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AzureBlueLight
                        ) {
                            Text(
                                text = "Example: ${task.grammarExample}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AzureBlue,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRuleDialog = false }) {
                    Text("Got it")
                }
            }
        )
    }

    val isDailySpecial = taskType == TaskType.DAILY_SPECIAL
    val cardBorderColor = when {
        task.isCompleted -> EmeraldGreen.copy(alpha = 0.55f)
        isDailySpecial -> AmberGold.copy(alpha = 0.65f)
        else -> CardBorder
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(if (isDailySpecial || task.isCompleted) 1.5.dp else 1.dp, cardBorderColor),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (isDailySpecial) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AmberSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${task.title} · ${task.maxPoints} points",
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberDark
                            )
                            Text(
                                text = task.subtitleOrCategory.ifBlank { "CORRECT THE WRONG WORD" },
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberDark.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(
                            onClick = { showRuleDialog = true },
                            modifier = Modifier.testTag("task_info_${task.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = "Grammar hint",
                                tint = AmberDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Text(
                            text = task.subtitleOrCategory,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                    IconButton(
                        onClick = { showRuleDialog = true },
                        modifier = Modifier.testTag("task_info_${task.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "Task guide",
                            tint = InkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    PointsBadge(
                        earned = task.earnedPoints,
                        max = task.maxPoints,
                        isCompleted = task.isCompleted
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            if (task.prompt.isNotBlank()) {
                Text(
                    text = task.prompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkPrimary
                )
                Spacer(Modifier.height(10.dp))
            }

            when (taskType) {
                TaskType.VIDEO_HUNT -> VideoHuntContent(
                    task = task,
                    attempts = attempts,
                    isSubmitting = isSubmitting,
                    isLocked = isLocked,
                    onGrabCurrentTime = onGrabCurrentTime,
                    onSeekToSeconds = onSeekToSeconds,
                    onSubmit = { answer, mmss -> onSubmit(answer, null, mmss) },
                    onSaveAttemptWord = onSaveAttemptWord
                )

                TaskType.COMPREHENSION -> ComprehensionContent(
                    task = task,
                    attempts = attempts,
                    isSubmitting = isSubmitting,
                    isLocked = isLocked,
                    onSeekToSeconds = onSeekToSeconds,
                    onSubmit = { answer -> onSubmit(answer, null, null) },
                    onSaveAttemptWord = onSaveAttemptWord
                )

                TaskType.DAILY_SPECIAL -> DailySpecialContent(
                    task = task,
                    attempts = attempts,
                    isSubmitting = isSubmitting,
                    isLocked = isLocked,
                    onGrabCurrentTime = onGrabCurrentTime,
                    onSeekToSeconds = onSeekToSeconds,
                    onSubmit = { rightWord, wrongWord, mmss -> onSubmit(rightWord, wrongWord, mmss) },
                    onSaveDailySpecialWord = onSaveDailySpecialWord
                )

                TaskType.LISTENING_CLOZE -> ListeningClozeContent(
                    task = task,
                    attempts = attempts,
                    isSubmitting = isSubmitting,
                    isLocked = isLocked,
                    onSeekToSeconds = onSeekToSeconds,
                    onSubmit = { word -> onSubmit(word, null, null) },
                    onSaveAttemptWord = onSaveAttemptWord
                )

                TaskType.USE_IN_CONTEXT -> UseInContextContent(
                    task = task,
                    attempts = attempts,
                    isSubmitting = isSubmitting,
                    isLocked = isLocked,
                    onSeekToSeconds = onSeekToSeconds,
                    onSubmit = { sentence -> onSubmit(sentence, null, null) },
                    onSaveAttemptWord = onSaveAttemptWord
                )
            }

            if (errorMessage != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CoralSurface,
                    border = BorderStroke(1.dp, CoralRed.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralDark,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PointsBadge(earned: Int, max: Int, isCompleted: Boolean) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isCompleted) EmeraldSurface else AmberSurface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Solved",
                    tint = EmeraldGreen,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = if (isCompleted) "$earned pts" else "$max pts",
                style = MonoScoreStyle,
                color = if (isCompleted) EmeraldDark else AmberDark
            )
        }
    }
}

@Composable
private fun VideoHuntContent(
    task: DayTaskEntity,
    attempts: List<TaskAttemptEntity>,
    isSubmitting: Boolean,
    isLocked: Boolean,
    onGrabCurrentTime: () -> String,
    onSeekToSeconds: (Int) -> Unit,
    onSubmit: (String, String?) -> Unit,
    onSaveAttemptWord: (TaskAttemptEntity) -> Unit
) {
    var answerText by rememberSaveable(task.id) { mutableStateOf("") }
    var mmssText by rememberSaveable(task.id) { mutableStateOf("") }

    if (attempts.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            attempts.forEach { attempt ->
                AttemptStackRow(
                    attempt = attempt,
                    onSeekToSeconds = onSeekToSeconds,
                    onSaveWord = { onSaveAttemptWord(attempt) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedTextField(
            value = answerText,
            onValueChange = { answerText = it },
            placeholder = { Text("add your answer", style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            enabled = !isLocked && !isSubmitting,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AzureBlue,
                unfocusedBorderColor = CardBorder
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("hunt_input_${task.id}")
        )

        OutlinedTextField(
            value = mmssText,
            onValueChange = { mmssText = it },
            placeholder = { Text("mm:ss", style = MonoTimestampStyle) },
            singleLine = true,
            enabled = !isLocked && !isSubmitting,
            textStyle = MonoTimestampStyle.copy(color = InkPrimary),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AzureBlue,
                unfocusedBorderColor = CardBorder
            ),
            trailingIcon = {
                IconButton(
                    onClick = { mmssText = onGrabCurrentTime() },
                    enabled = !isLocked && !isSubmitting,
                    modifier = Modifier.testTag("grab_time_${task.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Grab current video time",
                        tint = AzureBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            modifier = Modifier
                .width(120.dp)
                .testTag("time_input_${task.id}")
        )

        SendIconButton(
            enabled = !isLocked && !isSubmitting && answerText.isNotBlank(),
            isLoading = isSubmitting,
            testTag = "send_task_${task.id}",
            onClick = {
                onSubmit(answerText, mmssText.ifBlank { null })
                answerText = ""
            }
        )
    }
}

@Composable
private fun ComprehensionContent(
    task: DayTaskEntity,
    attempts: List<TaskAttemptEntity>,
    isSubmitting: Boolean,
    isLocked: Boolean,
    onSeekToSeconds: (Int) -> Unit,
    onSubmit: (String) -> Unit,
    onSaveAttemptWord: (TaskAttemptEntity) -> Unit
) {
    var answerText by rememberSaveable(task.id) { mutableStateOf("") }
    val latest = attempts.lastOrNull()

    if (attempts.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            attempts.forEach { attempt ->
                AttemptStackRow(
                    attempt = attempt,
                    onSeekToSeconds = onSeekToSeconds,
                    onSaveWord = { onSaveAttemptWord(attempt) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    if (latest != null) {
        OutlinedButton(
            onClick = { onSeekToSeconds(task.targetTimestampSec) },
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, AzureBlue.copy(alpha = 0.4f)),
            modifier = Modifier.testTag("jump_answer_${task.id}")
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = AzureBlue, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Jump to ${YouTubeUtils.formatMmSs(task.targetTimestampSec)}",
                style = MonoTimestampStyle,
                color = AzureBlue
            )
        }
        Spacer(Modifier.height(10.dp))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = answerText,
            onValueChange = { answerText = it },
            placeholder = { Text("Explain in your own words...", style = MaterialTheme.typography.bodySmall) },
            minLines = 2,
            maxLines = 4,
            enabled = !isLocked && !isSubmitting,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AzureBlue,
                unfocusedBorderColor = CardBorder
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("comp_input_${task.id}")
        )

        SendIconButton(
            enabled = !isLocked && !isSubmitting && answerText.isNotBlank(),
            isLoading = isSubmitting,
            testTag = "send_task_${task.id}",
            onClick = {
                onSubmit(answerText)
                answerText = ""
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailySpecialContent(
    task: DayTaskEntity,
    attempts: List<TaskAttemptEntity>,
    isSubmitting: Boolean,
    isLocked: Boolean,
    onGrabCurrentTime: () -> String,
    onSeekToSeconds: (Int) -> Unit,
    onSubmit: (rightWord: String, wrongWord: String, timestampInput: String?) -> Unit,
    onSaveDailySpecialWord: (DayTaskEntity) -> Unit
) {
    val words = remember(task.specialSentence) {
        task.specialSentence.split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    var selectedTokenIndex by rememberSaveable(task.id) { mutableStateOf(-1) }
    var rightWordText by rememberSaveable(task.id) { mutableStateOf("") }
    var mmssText by rememberSaveable(task.id) { mutableStateOf("") }

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        words.forEachIndexed { index, rawToken ->
            val isSelected = index == selectedTokenIndex
            val cleanToken = rawToken.trim('.', ',', '!', '?', ';', ':')
            val isSolvedWord = task.isCompleted && cleanToken.equals(task.wrongWord, ignoreCase = true)
            val bg = when {
                isSolvedWord -> EmeraldSurface
                isSelected -> AzureBlue
                else -> SurfaceSubtle
            }
            val border = when {
                isSolvedWord -> EmeraldGreen
                isSelected -> AzureBlue
                else -> CardBorder
            }
            val fg = when {
                isSolvedWord -> EmeraldDark
                isSelected -> SurfaceWhite
                else -> InkPrimary
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .clickable(enabled = !isLocked && !task.isCompleted) {
                        selectedTokenIndex = index
                    }
                    .testTag("special_word_${task.id}_$index")
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, border)
                ) {
                    Text(
                        text = if (isSolvedWord) task.correctWord else rawToken,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isSelected || isSolvedWord) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = fg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(10.dp))

    if (attempts.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            attempts.forEach { attempt ->
                AttemptStackRow(
                    attempt = attempt,
                    onSeekToSeconds = onSeekToSeconds,
                    onSaveWord = { onSaveDailySpecialWord(task) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    if (task.isCompleted) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { onSeekToSeconds((task.targetTimestampSec - 3).coerceAtLeast(0)) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                modifier = Modifier.testTag("verify_video_${task.id}")
            ) {
                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Verify in video", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = { onSaveDailySpecialWord(task) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("save_special_${task.id}")
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = AzureBlue, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Save word", color = AzureBlue)
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = rightWordText,
                onValueChange = { rightWordText = it },
                placeholder = { Text("the right word", style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                enabled = !isLocked && !isSubmitting && task.attemptsRemaining > 0,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AzureBlue,
                    unfocusedBorderColor = CardBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("special_right_input_${task.id}")
            )

            OutlinedTextField(
                value = mmssText,
                onValueChange = { mmssText = it },
                placeholder = { Text("mm:ss", style = MonoTimestampStyle) },
                singleLine = true,
                enabled = !isLocked && !isSubmitting && task.attemptsRemaining > 0,
                textStyle = MonoTimestampStyle.copy(color = InkPrimary),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AzureBlue,
                    unfocusedBorderColor = CardBorder
                ),
                trailingIcon = {
                    IconButton(
                        onClick = { mmssText = onGrabCurrentTime() },
                        enabled = !isLocked && !isSubmitting,
                        modifier = Modifier.testTag("grab_time_${task.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Grab current video time",
                            tint = AzureBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                modifier = Modifier
                    .width(120.dp)
                    .testTag("time_input_${task.id}")
            )

            val selectedToken = words.getOrNull(selectedTokenIndex)
                ?.trim('.', ',', '!', '?', ';', ':')
                .orEmpty()
            SendIconButton(
                enabled = !isLocked && !isSubmitting &&
                    task.attemptsRemaining > 0 &&
                    selectedToken.isNotBlank() &&
                    rightWordText.isNotBlank(),
                isLoading = isSubmitting,
                testTag = "send_task_${task.id}",
                onClick = {
                    onSubmit(rightWordText, selectedToken, mmssText.ifBlank { null })
                }
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${task.attemptsRemaining} attempts left",
            style = MaterialTheme.typography.labelSmall,
            color = if (task.attemptsRemaining <= 1) CoralRed else InkSecondary
        )
    }
}

@Composable
private fun ListeningClozeContent(
    task: DayTaskEntity,
    attempts: List<TaskAttemptEntity>,
    isSubmitting: Boolean,
    isLocked: Boolean,
    onSeekToSeconds: (Int) -> Unit,
    onSubmit: (String) -> Unit,
    onSaveAttemptWord: (TaskAttemptEntity) -> Unit
) {
    var wordInput by rememberSaveable(task.id) { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceSubtle,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "“${task.specialSentence}”",
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onSeekToSeconds((task.targetTimestampSec - 2).coerceAtLeast(0)) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("play_clip_${task.id}")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = AzureBlue, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Play clip (${YouTubeUtils.formatMmSs((task.targetTimestampSec - 2).coerceAtLeast(0))})",
                    style = MonoTimestampStyle,
                    color = AzureBlue
                )
            }
        }
    }

    if (attempts.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            attempts.forEach { attempt ->
                AttemptStackRow(
                    attempt = attempt,
                    onSeekToSeconds = onSeekToSeconds,
                    onSaveWord = { onSaveAttemptWord(attempt) }
                )
            }
        }
    }

    Spacer(Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = wordInput,
            onValueChange = { wordInput = it },
            placeholder = { Text("missing word...", style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            enabled = !isLocked && !isSubmitting,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AzureBlue,
                unfocusedBorderColor = CardBorder
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("cloze_input_${task.id}")
        )
        SendIconButton(
            enabled = !isLocked && !isSubmitting && wordInput.isNotBlank(),
            isLoading = isSubmitting,
            testTag = "send_task_${task.id}",
            onClick = {
                onSubmit(wordInput)
                wordInput = ""
            }
        )
    }
}

@Composable
private fun UseInContextContent(
    task: DayTaskEntity,
    attempts: List<TaskAttemptEntity>,
    isSubmitting: Boolean,
    isLocked: Boolean,
    onSeekToSeconds: (Int) -> Unit,
    onSubmit: (String) -> Unit,
    onSaveAttemptWord: (TaskAttemptEntity) -> Unit
) {
    var sentenceInput by rememberSaveable(task.id) { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = AzureBlueLight,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Target: \"${task.specialSentence}\"",
                style = MaterialTheme.typography.titleSmall,
                color = AzureBlue
            )
            Surface(
                onClick = { onSeekToSeconds(task.targetTimestampSec) },
                shape = RoundedCornerShape(8.dp),
                color = SurfaceWhite,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = YouTubeUtils.formatMmSs(task.targetTimestampSec),
                    style = MonoTimestampStyle,
                    color = AzureBlue,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }

    if (attempts.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            attempts.forEach { attempt ->
                AttemptStackRow(
                    attempt = attempt,
                    onSeekToSeconds = onSeekToSeconds,
                    onSaveWord = { onSaveAttemptWord(attempt) }
                )
            }
        }
    }

    Spacer(Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = sentenceInput,
            onValueChange = { sentenceInput = it },
            placeholder = { Text("Write your own sentence...", style = MaterialTheme.typography.bodySmall) },
            minLines = 2,
            maxLines = 4,
            enabled = !isLocked && !isSubmitting,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AzureBlue,
                unfocusedBorderColor = CardBorder
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("context_input_${task.id}")
        )
        SendIconButton(
            enabled = !isLocked && !isSubmitting && sentenceInput.isNotBlank(),
            isLoading = isSubmitting,
            testTag = "send_task_${task.id}",
            onClick = {
                onSubmit(sentenceInput)
                sentenceInput = ""
            }
        )
    }
}

@Composable
private fun AttemptStackRow(
    attempt: TaskAttemptEntity,
    onSeekToSeconds: (Int) -> Unit,
    onSaveWord: () -> Unit
) {
    var expanded by remember { mutableStateOf(attempt.isCorrect) }
    val bg = if (attempt.isCorrect) EmeraldSurface else CoralSurface
    val border = if (attempt.isCorrect) EmeraldGreen.copy(alpha = 0.4f) else CoralRed.copy(alpha = 0.4f)
    val accent = if (attempt.isCorrect) EmeraldDark else CoralDark

    Surface(
        onClick = { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = attempt.submittedText,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    modifier = Modifier.weight(1f)
                )

                if (attempt.timestampSec != null) {
                    Surface(
                        onClick = { onSeekToSeconds(attempt.timestampSec) },
                        shape = RoundedCornerShape(8.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, border),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = YouTubeUtils.formatMmSs(attempt.timestampSec),
                            style = MonoTimestampStyle,
                            color = AzureBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Icon(
                    imageVector = if (attempt.isCorrect) Icons.Default.CheckCircle else Icons.Default.Flag,
                    contentDescription = if (attempt.isCorrect) "Correct" else "Incorrect",
                    tint = if (attempt.isCorrect) EmeraldGreen else CoralRed,
                    modifier = Modifier.size(18.dp)
                )
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = "Toggle explanation",
                    tint = InkSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    HorizontalDivider(color = border.copy(alpha = 0.5f))
                    Spacer(Modifier.height(6.dp))
                    if (attempt.aiExplanation.isNotBlank()) {
                        Text(
                            text = attempt.aiExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary
                        )
                    }
                    if (attempt.russianTranslation.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Hint: ${attempt.russianTranslation}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = onSaveWord,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AzureBlue.copy(alpha = 0.4f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkAdd,
                                contentDescription = null,
                                tint = AzureBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Save to My words",
                                style = MaterialTheme.typography.labelSmall,
                                color = AzureBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SendIconButton(
    enabled: Boolean,
    isLoading: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.testTag(testTag)
    ) {
        Surface(
            shape = CircleShape,
            color = if (enabled) AzureBlue else InkMuted.copy(alpha = 0.35f),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = SurfaceWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Submit answer",
                        tint = SurfaceWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
