package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CourseEntity
import com.example.data.local.DayTaskEntity
import com.example.ui.GenerationState
import com.example.ui.PendingTranscriptFallback
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberSurface
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.AzureBlueLight
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralSurface
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.util.YouTubeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewCourseBottomSheet(
    generationState: GenerationState,
    onDismiss: () -> Unit,
    onGenerateYouTube: (url: String, level: String, hintLang: String, selfPaced: Boolean) -> Unit,
    onSwitchToTranscript: (url: String, level: String, hintLang: String, selfPaced: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current

    var youtubeUrl by rememberSaveable { mutableStateOf("") }
    var targetLevel by rememberSaveable { mutableStateOf("B2") }
    var hintLanguage by rememberSaveable { mutableStateOf("Russian") }
    var selfPaced by rememberSaveable { mutableStateOf(true) }

    val isLoading = generationState is GenerationState.Loading

    ModalBottomSheet(
        onDismissRequest = { if (!isLoading) onDismiss() },
        sheetState = sheetState,
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "New YouTube Course",
                style = MaterialTheme.typography.headlineSmall,
                color = InkPrimary
            )
            Text(
                text = "Paste any public YouTube link. Gemini will analyze the video and build a 7-day interactive English curriculum.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )

            OutlinedTextField(
                value = youtubeUrl,
                onValueChange = { youtubeUrl = it },
                label = { Text("YouTube URL") },
                placeholder = { Text("https://www.youtube.com/watch?v=...") },
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AzureBlue,
                    unfocusedBorderColor = CardBorder
                ),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            val clip = clipboard.getText()?.text.orEmpty()
                            if (clip.isNotBlank()) youtubeUrl = clip
                        },
                        enabled = !isLoading
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = "Paste URL", tint = AzureBlue)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_course_url_input")
            )

            Text("Target English Level", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("B1", "B2", "C1").forEach { level ->
                    FilterChip(
                        selected = targetLevel == level,
                        onClick = { if (!isLoading) targetLevel = level },
                        label = { Text(level) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AzureBlueLight,
                            selectedLabelColor = AzureBlue
                        ),
                        modifier = Modifier.testTag("level_chip_$level")
                    )
                }
            }

            Text("Hint Language", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Russian", "English-only").forEach { lang ->
                    FilterChip(
                        selected = hintLanguage == lang,
                        onClick = { if (!isLoading) hintLanguage = lang },
                        label = { Text(lang) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AzureBlueLight,
                            selectedLabelColor = AzureBlue
                        ),
                        modifier = Modifier.testTag("hint_chip_$lang")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceSubtle,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Self-Paced Mode",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary
                        )
                        Text(
                            text = "Unlock all 7 days immediately",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    Switch(
                        checked = selfPaced,
                        onCheckedChange = { if (!isLoading) selfPaced = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = AzureBlue),
                        modifier = Modifier.testTag("self_paced_switch")
                    )
                }
            }

            when (generationState) {
                is GenerationState.Loading -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AzureBlueLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = AzureBlue,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = generationState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = AzureBlue
                            )
                        }
                    }
                }

                is GenerationState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CoralSurface,
                        border = BorderStroke(1.dp, CoralRed.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = generationState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralDark,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                GenerationState.Idle -> Unit
            }

            Button(
                onClick = { onGenerateYouTube(youtubeUrl, targetLevel, hintLanguage, selfPaced) },
                enabled = !isLoading && youtubeUrl.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzureBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("generate_course_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Generate 7-Day Curriculum", style = MaterialTheme.typography.labelLarge)
            }

            TextButton(
                onClick = { onSwitchToTranscript(youtubeUrl, targetLevel, hintLanguage, selfPaced) },
                enabled = !isLoading,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .testTag("switch_to_transcript_button")
            ) {
                Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Paste Transcript / Subtitles instead")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasteTranscriptBottomSheet(
    fallback: PendingTranscriptFallback?,
    generationState: GenerationState,
    onDismiss: () -> Unit,
    onGenerateFromTranscript: (transcript: String, titleHint: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current
    var titleHint by rememberSaveable { mutableStateOf("") }
    var transcriptText by rememberSaveable { mutableStateOf("") }
    val isLoading = generationState is GenerationState.Loading

    ModalBottomSheet(
        onDismissRequest = { if (!isLoading) onDismiss() },
        sheetState = sheetState,
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Paste Transcript / Subtitles",
                style = MaterialTheme.typography.headlineSmall,
                color = InkPrimary
            )
            if (fallback != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = fallback.reason,
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberDark,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = titleHint,
                onValueChange = { titleHint = it },
                label = { Text("Lesson Title (optional)") },
                placeholder = { Text("e.g., Veritasium: Why Gravity Is Not a Force") },
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = transcriptText,
                onValueChange = { transcriptText = it },
                label = { Text("Subtitles or Transcript Text") },
                placeholder = { Text("Paste timestamps & spoken English text here...") },
                minLines = 5,
                maxLines = 9,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            val clip = clipboard.getText()?.text.orEmpty()
                            if (clip.isNotBlank()) transcriptText = clip
                        },
                        enabled = !isLoading
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = "Paste transcript", tint = AzureBlue)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transcript_paste_input")
            )

            when (generationState) {
                is GenerationState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = AzureBlue, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(generationState.message, style = MaterialTheme.typography.bodySmall, color = AzureBlue)
                    }
                }
                is GenerationState.Error -> {
                    Text(generationState.message, style = MaterialTheme.typography.bodySmall, color = CoralDark)
                }
                GenerationState.Idle -> Unit
            }

            Button(
                onClick = { onGenerateFromTranscript(transcriptText, titleHint) },
                enabled = !isLoading && transcriptText.trim().length >= 20,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzureBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("generate_from_transcript_button")
            ) {
                Text("Generate 7-Day Game", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseSwitcherBottomSheet(
    courses: List<CourseEntity>,
    activeVideoId: String,
    allTasks: List<DayTaskEntity>,
    onSelectCourse: (String) -> Unit,
    onNewCourse: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                Text(
                    text = "Your Courses",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkPrimary
                )
                TextButton(onClick = onNewCourse) {
                    Text("+ New YouTube Course", color = AzureBlue)
                }
            }
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(courses, key = { it.videoId }) { course ->
                    val tasks = allTasks.filter { it.videoId == course.videoId }
                    val solved = tasks.count { it.isCompleted }
                    val total = tasks.size
                    val isActive = course.videoId == activeVideoId

                    Surface(
                        onClick = { onSelectCourse(course.videoId) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isActive) AzureBlueLight else SurfaceSubtle,
                        border = BorderStroke(1.dp, if (isActive) AzureBlue else CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 80.dp, height = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            ) {
                                if (course.isDemo) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_dark_matter_hero_1797515524665),
                                        contentDescription = course.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.matchParentSize()
                                    )
                                } else {
                                    AsyncImage(
                                        model = YouTubeUtils.thumbnailUrl(course.videoId),
                                        contentDescription = course.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.matchParentSize()
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = course.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${course.targetLevel} · $solved/$total tasks solved",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                            if (isActive) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Active course",
                                    tint = EmeraldGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
