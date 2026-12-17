package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskType(val label: String) {
    VIDEO_HUNT("Video Hunt"),
    COMPREHENSION("Comprehension"),
    DAILY_SPECIAL("Daily Special"),
    LISTENING_CLOZE("Listening Cloze"),
    USE_IN_CONTEXT("Use in Context");

    companion object {
        fun fromString(value: String): TaskType =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: VIDEO_HUNT
    }
}

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val videoId: String,
    val youtubeUrl: String,
    val title: String,
    val channelOrTopic: String,
    val targetLevel: String,
    val hintLanguage: String,
    val selfPaced: Boolean,
    val isDemo: Boolean,
    val transcriptJson: String,
    val createdAt: Long,
    val lastOpenedAt: Long
)

@Entity(tableName = "day_tasks")
data class DayTaskEntity(
    @PrimaryKey val id: String,
    val videoId: String,
    val dayNumber: Int,
    val orderIndex: Int,
    val type: String,
    val title: String,
    val subtitleOrCategory: String,
    val prompt: String,
    val grammarRule: String,
    val grammarExample: String,
    val maxPoints: Int,
    val earnedPoints: Int = 0,
    val isCompleted: Boolean = false,
    val targetTimestampSec: Int = 0,
    val specialSentence: String = "",
    val wrongWord: String = "",
    val correctWord: String = "",
    val attemptsRemaining: Int = 3,
    val extraJson: String = ""
)

@Entity(tableName = "task_attempts")
data class TaskAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: String,
    val videoId: String,
    val dayNumber: Int,
    val submittedText: String,
    val timestampSec: Int?,
    val isCorrect: Boolean,
    val pointsAwarded: Int,
    val aiExplanation: String,
    val englishDefinition: String = "",
    val russianTranslation: String = "",
    val videoQuote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_words")
data class SavedWordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: String,
    val wordOrPhrase: String,
    val englishDefinition: String,
    val russianTranslation: String,
    val videoQuote: String,
    val timestampSec: Int,
    val isMastered: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tutor_messages")
data class TutorMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: String,
    val role: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "learner_profile")
data class LearnerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val nickname: String = "SpaceExplorer",
    val weekStartEpochMs: Long = System.currentTimeMillis(),
    val defaultLevel: String = "B2",
    val defaultHintLanguage: String = "Russian"
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val score: Int,
    val streakDays: Int,
    val isCurrentUser: Boolean
)
