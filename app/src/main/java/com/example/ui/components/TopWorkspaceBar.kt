package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CourseEntity
import com.example.ui.DayStatus
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberSurface
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.AzureBlueLight
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MonoScoreStyle
import com.example.ui.theme.SurfaceWhite

@Composable
fun TubeLingoTopBar(
    activeCourse: CourseEntity?,
    onOpenCourseSwitcher: () -> Unit,
    onOpenNewCourse: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onOpenCourseSwitcher,
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .weight(1f)
                    .testTag("course_switcher_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircleOutline,
                        contentDescription = null,
                        tint = AzureBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeCourse?.title ?: "TubeLingo",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (activeCourse != null) {
                            Text(
                                text = "${activeCourse.targetLevel} · ${activeCourse.hintLanguage}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                                maxLines = 1
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Switch course",
                        tint = InkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Button(
                onClick = onOpenNewCourse,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzureBlue,
                    contentColor = SurfaceWhite
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("new_course_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New YouTube Course",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "New",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun DaySelectorStrip(
    selectedDay: Int,
    dayStatuses: Map<Int, DayStatus>,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        (1..7).forEach { day ->
            val status = dayStatuses[day] ?: DayStatus.IN_PROGRESS
            val isSelected = day == selectedDay
            val isCompleted = status == DayStatus.COMPLETED
            val isLocked = status == DayStatus.LOCKED

            val bgColor = when {
                isSelected -> AzureBlue
                isCompleted -> EmeraldSurface
                isLocked -> Color(0xFFF1F5F9)
                else -> SurfaceWhite
            }
            val borderColor = when {
                isSelected -> AzureBlue
                isCompleted -> EmeraldGreen.copy(alpha = 0.45f)
                else -> CardBorder
            }
            val contentColor = when {
                isSelected -> SurfaceWhite
                isCompleted -> EmeraldDark
                isLocked -> InkMuted
                else -> InkPrimary
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor)
                    .clickable { onSelectDay(day) }
                    .testTag("day_pill_$day"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$day",
                            style = MonoScoreStyle.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = contentColor
                        )
                        if (isCompleted) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) SurfaceWhite else EmeraldGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Day $day completed",
                                    tint = if (isSelected) AzureBlue else SurfaceWhite,
                                    modifier = Modifier.size(9.dp)
                                )
                            }
                        } else if (isLocked) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Day $day locked",
                                tint = InkMuted,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .size(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UtilityChipBar(
    savedWordsCount: Int,
    totalScore: Int,
    onOpenMyWords: () -> Unit,
    onOpenScores: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenAiTutor: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UtilityActionChip(
            icon = Icons.Default.BookmarkBorder,
            label = "My words ($savedWordsCount)",
            containerColor = SurfaceWhite,
            contentColor = InkPrimary,
            iconTint = AzureBlue,
            testTag = "utility_my_words",
            onClick = onOpenMyWords
        )
        UtilityActionChip(
            icon = Icons.Default.BarChart,
            label = "Scores · $totalScore",
            containerColor = AmberSurface,
            contentColor = AmberDark,
            iconTint = AmberDark,
            testTag = "utility_scores",
            onClick = onOpenScores
        )
        UtilityActionChip(
            icon = Icons.Default.EmojiEvents,
            label = "Leaderboard",
            containerColor = SurfaceWhite,
            contentColor = InkPrimary,
            iconTint = AmberDark,
            testTag = "utility_leaderboard",
            onClick = onOpenLeaderboard
        )
        UtilityActionChip(
            icon = Icons.Default.AutoAwesome,
            label = "AI Tutor",
            containerColor = AzureBlueLight,
            contentColor = AzureBlue,
            iconTint = AzureBlue,
            testTag = "utility_ai_tutor",
            onClick = onOpenAiTutor
        )
    }
}

@Composable
private fun UtilityActionChip(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    iconTint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
