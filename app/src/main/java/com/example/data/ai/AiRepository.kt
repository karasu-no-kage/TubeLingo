package com.example.data.ai

import android.util.Log
import com.example.data.local.CourseEntity
import com.example.data.local.DayTaskEntity
import com.example.data.local.TaskType
import com.example.data.local.TutorMessageEntity
import com.example.util.TranscriptSegment
import com.example.util.YouTubeUtils
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class GeneratedCurriculum(
    val course: CourseEntity,
    val tasks: List<DayTaskEntity>
)

data class VerificationResult(
    val isCorrect: Boolean,
    val pointsAwarded: Int,
    val explanation: String,
    val englishDefinition: String,
    val russianTranslation: String,
    val videoQuote: String
)

class AiRepository {

    private val curriculumSchema: Schema by lazy {
        val segmentSchema = Schema.obj(
            properties = mapOf(
                "startSec" to Schema.integer(description = "Timestamp in whole seconds from start of video"),
                "text" to Schema.string(description = "Spoken sentence or phrase at this timestamp")
            )
        )
        val taskSchema = Schema.obj(
            properties = mapOf(
                "type" to Schema.enumeration(
                    values = listOf(
                        "VIDEO_HUNT",
                        "COMPREHENSION",
                        "DAILY_SPECIAL",
                        "LISTENING_CLOZE",
                        "USE_IN_CONTEXT"
                    ),
                    description = "Exercise type"
                ),
                "title" to Schema.string(description = "Short task title like Irregular Verbs, Relative Clauses, Comprehension, Daily Special #1, Listening Cloze, Use in Context"),
                "subtitleOrCategory" to Schema.string(description = "Category subtitle, use CORRECT THE WRONG WORD for DAILY_SPECIAL"),
                "prompt" to Schema.string(description = "Clear instruction or comprehension question"),
                "grammarRule" to Schema.string(description = "Concise grammar or vocabulary tip shown in info dialog"),
                "grammarExample" to Schema.string(description = "Example sentence from video or grammar pattern"),
                "maxPoints" to Schema.integer(description = "Points: 200-300 for VIDEO_HUNT, 500 for COMPREHENSION, 1000 for DAILY_SPECIAL, 250-400 for LISTENING_CLOZE/USE_IN_CONTEXT"),
                "targetTimestampSec" to Schema.integer(description = "Exact timestamp in seconds where the answer appears in the video"),
                "specialSentence" to Schema.string(description = "For DAILY_SPECIAL: full sentence with 1 swapped distractor word. For LISTENING_CLOZE: quote with ____ blank. For USE_IN_CONTEXT: target B2/C1 phrase. Otherwise empty string."),
                "wrongWord" to Schema.string(description = "For DAILY_SPECIAL: the exact single distractor word present in specialSentence. Otherwise empty string."),
                "correctWord" to Schema.string(description = "For DAILY_SPECIAL or LISTENING_CLOZE: the true word from the video. Otherwise empty string.")
            )
        )
        val daySchema = Schema.obj(
            properties = mapOf(
                "dayNumber" to Schema.integer(description = "Day index 1 to 7"),
                "tasks" to Schema.array(
                    items = taskSchema,
                    description = "3 to 4 progressive tasks for this day"
                )
            )
        )
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Concise engaging course title from the video"),
                "channelOrTopic" to Schema.string(description = "Channel name or subject topic"),
                "transcriptSegments" to Schema.array(
                    items = segmentSchema,
                    description = "Key timestamped transcript segments across the video"
                ),
                "days" to Schema.array(
                    items = daySchema,
                    description = "Exactly 7 progressive learning days"
                )
            )
        )
    }

    private val verificationSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "isCorrect" to Schema.boolean(description = "True if the user's answer is accurate and meets the task criteria"),
                "pointsAwarded" to Schema.integer(description = "Awarded points (full maxPoints if correct, 0 if wrong)"),
                "explanation" to Schema.string(description = "Clear encouraging feedback explaining why it is right or wrong"),
                "englishDefinition" to Schema.string(description = "Concise English definition of the target word/phrase or concept"),
                "russianTranslation" to Schema.string(description = "Natural translation or note in the requested hint language"),
                "videoQuote" to Schema.string(description = "Exact relevant quote from the video transcript")
            )
        )
    }

    private fun curriculumConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = curriculumSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun verificationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = verificationSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun tutorConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryCurriculumModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = curriculumConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackCurriculumModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = curriculumConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryVerificationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = verificationConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackVerificationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = verificationConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryTutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = tutorConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackTutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = tutorConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateCourseFromYouTube(
        youtubeUrl: String,
        videoId: String,
        targetLevel: String,
        hintLanguage: String,
        selfPaced: Boolean
    ): GeneratedCurriculum {
        val canonicalUrl = YouTubeUtils.watchUrl(videoId)
        val promptText = buildCurriculumPrompt(
            sourceDescription = "the YouTube video at $canonicalUrl",
            targetLevel = targetLevel,
            hintLanguage = hintLanguage
        )
        val inputContent = content {
            fileData(uri = canonicalUrl, mimeType = "video/mp4")
            text(promptText)
        }

        val jsonText = runWithFallback(primaryCurriculumModel, fallbackCurriculumModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        return parseCurriculumJson(
            jsonText = jsonText,
            videoId = videoId,
            youtubeUrl = youtubeUrl.ifBlank { canonicalUrl },
            targetLevel = targetLevel,
            hintLanguage = hintLanguage,
            selfPaced = selfPaced
        )
    }

    suspend fun generateCourseFromTranscript(
        youtubeUrl: String,
        videoId: String,
        transcriptText: String,
        targetLevel: String,
        hintLanguage: String,
        selfPaced: Boolean
    ): GeneratedCurriculum {
        val promptText = buildCurriculumPrompt(
            sourceDescription = "the following video transcript/subtitles:\n\n${transcriptText.take(16000)}",
            targetLevel = targetLevel,
            hintLanguage = hintLanguage
        )
        val inputContent = content {
            text(promptText)
        }

        val jsonText = runWithFallback(primaryCurriculumModel, fallbackCurriculumModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        return parseCurriculumJson(
            jsonText = jsonText,
            videoId = videoId,
            youtubeUrl = youtubeUrl.ifBlank { YouTubeUtils.watchUrl(videoId) },
            targetLevel = targetLevel,
            hintLanguage = hintLanguage,
            selfPaced = selfPaced
        )
    }

    private fun buildCurriculumPrompt(
        sourceDescription: String,
        targetLevel: String,
        hintLanguage: String
    ): String = """
        You are an expert English curriculum designer building a gamified 7-day interactive English-learning course based strictly on $sourceDescription.
        Target CEFR level: $targetLevel. Hint language for glosses/explanations: $hintLanguage.

        Requirements:
        1. Extract 10 to 18 accurate timestamped transcriptSegments (startSec in integer seconds, text = exact spoken sentence).
        2. Generate exactly 7 days (dayNumber 1..7), each containing 3 or 4 progressive exercises tailored strictly to the video content:
           - Days 1-2: Focus on VIDEO_HUNT (Irregular Verbs, Relative Clauses, Phrasal Verbs, Passive Voice), COMPREHENSION (500 pts), and at least one DAILY_SPECIAL (1000 pts).
           - Days 3-7: Include a rich mix of VIDEO_HUNT (Idioms, Collocations, Passive Voice), LISTENING_CLOZE (quote with ____ for 1 missing word), USE_IN_CONTEXT (target B2/C1 phrase from the video), COMPREHENSION, and DAILY_SPECIAL.
        3. For DAILY_SPECIAL:
           - Set subtitleOrCategory to "CORRECT THE WRONG WORD" and maxPoints to 1000.
           - Set specialSentence to an exact sentence from the video where you intentionally swap ONE key word with a plausible distractor (e.g., "motion" -> "motivation").
           - Set wrongWord to that single distractor word (exact spelling as it appears in specialSentence) and correctWord to the real word spoken in the video.
        4. For LISTENING_CLOZE:
           - Set specialSentence to the quote with "____" replacing the target word, and correctWord to the missing word.
        5. For USE_IN_CONTEXT:
           - Set specialSentence to the target $targetLevel phrase from the video.
        6. Ensure targetTimestampSec is accurate to where each item occurs in the video.
    """.trimIndent()

    private fun parseCurriculumJson(
        jsonText: String,
        videoId: String,
        youtubeUrl: String,
        targetLevel: String,
        hintLanguage: String,
        selfPaced: Boolean
    ): GeneratedCurriculum {
        if (jsonText.isBlank()) {
            throw IllegalStateException("Gemini returned an empty curriculum response.")
        }
        val root = JSONObject(jsonText)
        val title = root.optString("title", "YouTube English Course").ifBlank { "YouTube English Course" }
        val channelOrTopic = root.optString("channelOrTopic", "Video Lesson").ifBlank { "Video Lesson" }

        val segArray = root.optJSONArray("transcriptSegments")
        val segments = mutableListOf<TranscriptSegment>()
        if (segArray != null) {
            for (i in 0 until segArray.length()) {
                val segObj = segArray.optJSONObject(i) ?: continue
                val text = segObj.optString("text", "").trim()
                if (text.isNotEmpty()) {
                    segments += TranscriptSegment(
                        startSec = segObj.optInt("startSec", i * 30),
                        text = text
                    )
                }
            }
        }

        val now = System.currentTimeMillis()
        val course = CourseEntity(
            videoId = videoId,
            youtubeUrl = youtubeUrl,
            title = title,
            channelOrTopic = channelOrTopic,
            targetLevel = targetLevel,
            hintLanguage = hintLanguage,
            selfPaced = selfPaced,
            isDemo = false,
            transcriptJson = YouTubeUtils.encodeTranscript(segments),
            createdAt = now,
            lastOpenedAt = now
        )

        val tasks = mutableListOf<DayTaskEntity>()
        val daysArray = root.optJSONArray("days")
            ?: throw IllegalStateException("Missing 'days' array in generated curriculum.")

        for (d in 0 until daysArray.length()) {
            val dayObj = daysArray.optJSONObject(d) ?: continue
            val dayNum = dayObj.optInt("dayNumber", d + 1).coerceIn(1, 7)
            val tasksArray = dayObj.optJSONArray("tasks") ?: continue
            for (t in 0 until tasksArray.length()) {
                val tObj = tasksArray.optJSONObject(t) ?: continue
                val type = TaskType.fromString(tObj.optString("type", "VIDEO_HUNT"))
                val maxPts = tObj.optInt("maxPoints", when (type) {
                    TaskType.DAILY_SPECIAL -> 1000
                    TaskType.COMPREHENSION -> 500
                    TaskType.USE_IN_CONTEXT -> 350
                    TaskType.LISTENING_CLOZE -> 300
                    TaskType.VIDEO_HUNT -> 250
                }).coerceIn(100, 1000)

                tasks += DayTaskEntity(
                    id = "${videoId}_d${dayNum}_t${t + 1}",
                    videoId = videoId,
                    dayNumber = dayNum,
                    orderIndex = t + 1,
                    type = type.name,
                    title = tObj.optString("title", type.label),
                    subtitleOrCategory = tObj.optString("subtitleOrCategory", type.label),
                    prompt = tObj.optString("prompt", ""),
                    grammarRule = tObj.optString("grammarRule", ""),
                    grammarExample = tObj.optString("grammarExample", ""),
                    maxPoints = maxPts,
                    targetTimestampSec = tObj.optInt("targetTimestampSec", 0).coerceAtLeast(0),
                    specialSentence = tObj.optString("specialSentence", ""),
                    wrongWord = tObj.optString("wrongWord", ""),
                    correctWord = tObj.optString("correctWord", ""),
                    attemptsRemaining = 3
                )
            }
        }

        if (tasks.isEmpty()) {
            throw IllegalStateException("Generated curriculum contained no tasks.")
        }
        return GeneratedCurriculum(course = course, tasks = tasks)
    }

    suspend fun verifySubmission(
        course: CourseEntity,
        task: DayTaskEntity,
        submittedText: String,
        selectedWrongWord: String?,
        timestampSec: Int?
    ): VerificationResult {
        if (course.isDemo) {
            return evaluateDemoTask(
                task = task,
                submittedText = submittedText,
                selectedWrongWord = selectedWrongWord,
                timestampSec = timestampSec,
                hintLanguage = course.hintLanguage
            )
        }

        val segments = YouTubeUtils.decodeTranscript(course.transcriptJson)
        val effectiveSec = timestampSec ?: task.targetTimestampSec
        val surroundingContext = YouTubeUtils.surroundingContext(segments, effectiveSec, windowSec = 20)

        val promptText = """
            You are evaluating a student's English learning answer for the video "${course.title}" (Level ${course.targetLevel}).
            Hint language: ${course.hintLanguage}.
            Task type: ${task.type} (${task.title})
            Task prompt: ${task.prompt}
            Grammar rule: ${task.grammarRule}
            Expected timestamp: ${YouTubeUtils.formatMmSs(task.targetTimestampSec)}
            Special sentence / phrase: ${task.specialSentence}
            Expected wrong/correct words (if applicable): wrong="${task.wrongWord}", correct="${task.correctWord}"
            Max points: ${task.maxPoints}

            Student submission:
            - Answer text: "$submittedText"
            - Tapped wrong word (for DAILY_SPECIAL): "${selectedWrongWord.orEmpty()}"
            - Submitted timestamp: ${timestampSec?.let { YouTubeUtils.formatMmSs(it) } ?: "none"}

            Surrounding transcript context (±20s):
            $surroundingContext

            Instructions:
            - For VIDEO_HUNT: Verify both that the phrase occurs near the timestamp (or in the video context) and satisfies the grammar rule.
            - For COMPREHENSION: Grade semantically—accept accurate paraphrases showing listening understanding.
            - For DAILY_SPECIAL: Both the tapped wrong word must match "${task.wrongWord}" (case-insensitive, ignoring punctuation) AND the typed right word must match "${task.correctWord}" (case-insensitive). Timestamp should be within ±15s of ${YouTubeUtils.formatMmSs(task.targetTimestampSec)} if provided.
            - For LISTENING_CLOZE: Match "${task.correctWord}" accurately.
            - For USE_IN_CONTEXT: Evaluate whether the student wrote a grammatically sound, natural sentence correctly using "${task.specialSentence}".
            - Provide pointsAwarded = ${task.maxPoints} if isCorrect is true, else 0.
            - Always fill englishDefinition, russianTranslation (or English synonym if Hint language is English-only), and videoQuote so the user can save it to My words.
        """.trimIndent()

        val inputContent = content {
            if (course.youtubeUrl.isNotBlank() && segments.isEmpty()) {
                fileData(uri = course.youtubeUrl, mimeType = "video/mp4")
            }
            text(promptText)
        }

        val jsonText = runWithFallback(primaryVerificationModel, fallbackVerificationModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Gemini returned an empty verification response.")
        }
        val obj = JSONObject(jsonText)
        val isCorrect = obj.optBoolean("isCorrect", false)
        return VerificationResult(
            isCorrect = isCorrect,
            pointsAwarded = if (isCorrect) obj.optInt("pointsAwarded", task.maxPoints) else 0,
            explanation = obj.optString("explanation", ""),
            englishDefinition = obj.optString("englishDefinition", ""),
            russianTranslation = obj.optString("russianTranslation", ""),
            videoQuote = obj.optString("videoQuote", "")
        )
    }

    fun askAiTutorStream(
        course: CourseEntity,
        currentDay: Int,
        spoilerFree: Boolean,
        history: List<TutorMessageEntity>,
        userMessage: String
    ): Flow<String> = flow {
        val segments = YouTubeUtils.decodeTranscript(course.transcriptJson)
        val visibleSegments = if (spoilerFree && !course.selfPaced) {
            val cutoff = (currentDay * 90).coerceAtLeast(120)
            segments.filter { it.startSec <= cutoff }
        } else {
            segments
        }
        val transcriptExcerpt = visibleSegments.joinToString("\n") {
            "[${YouTubeUtils.formatMmSs(it.startSec)}] ${it.text}"
        }.ifBlank { "Course title: ${course.title} (${course.channelOrTopic})" }

        val systemContext = """
            You are an encouraging, concise English & Science AI Tutor for the video course "${course.title}" (${course.targetLevel}).
            Hint language preference: ${course.hintLanguage}.
            ${if (spoilerFree) "SPOILER-FREE MODE IS ON: Do NOT reveal answers or plot details from later parts of the video beyond Day $currentDay." else ""}
            Video transcript context:
            $transcriptExcerpt
        """.trimIndent()

        val chatHistory = mutableListOf<Content>(
            content("user") { text(systemContext) },
            content("model") { text("Got it! I'm ready to help with vocabulary, grammar, and listening questions from ${course.title}.") }
        )
        history.takeLast(10).forEach { msg ->
            chatHistory += content(msg.role) { text(msg.text) }
        }

        val fullReply = runWithFallback(primaryTutorModel, fallbackTutorModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val sb = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    emit(sb.toString())
                }
            }
            sb.toString()
        }
        if (fullReply.isBlank()) {
            throw IllegalStateException("AI Tutor returned an empty response.")
        }
    }

    private fun evaluateDemoTask(
        task: DayTaskEntity,
        submittedText: String,
        selectedWrongWord: String?,
        timestampSec: Int?,
        hintLanguage: String
    ): VerificationResult {
        val extra = runCatching { JSONObject(task.extraJson) }.getOrNull()
        val russianNote = if (hintLanguage == "English-only") {
            extra?.optString("definition", "") ?: ""
        } else {
            extra?.optString("russian", "") ?: ""
        }
        val definition = extra?.optString("definition", "") ?: ""
        val cleanInput = submittedText.trim().lowercase()
        val matchingQuote = YouTubeUtils.surroundingContext(
            com.example.data.local.DemoCourseSeeder.demoTranscriptSegments,
            timestampSec ?: task.targetTimestampSec,
            windowSec = 25
        ).lineSequence().firstOrNull().orEmpty()

        return when (TaskType.fromString(task.type)) {
            TaskType.VIDEO_HUNT -> {
                val expectedList = extra?.optString("answers", "")
                    ?.split("|")
                    ?.map { it.trim().lowercase() }
                    ?.filter { it.isNotEmpty() }
                    .orEmpty()
                val matched = expectedList.any { ans ->
                    cleanInput == ans || cleanInput.contains(ans) || ans.contains(cleanInput) && cleanInput.length >= 4
                }
                if (matched) {
                    VerificationResult(
                        isCorrect = true,
                        pointsAwarded = task.maxPoints,
                        explanation = "Spot on! \"$submittedText\" appears in the narration and fits ${task.title} (${task.grammarRule})",
                        englishDefinition = definition,
                        russianTranslation = russianNote,
                        videoQuote = matchingQuote
                    )
                } else {
                    VerificationResult(
                        isCorrect = false,
                        pointsAwarded = 0,
                        explanation = "Not quite matching ${task.title}. Check the hint (?) for the pattern and listen near ${YouTubeUtils.formatMmSs(task.targetTimestampSec)}.",
                        englishDefinition = definition,
                        russianTranslation = russianNote,
                        videoQuote = matchingQuote
                    )
                }
            }

            TaskType.COMPREHENSION -> {
                val keywords = extra?.optString("keywords", "")
                    ?.split("|")
                    ?.map { it.trim().lowercase() }
                    ?.filter { it.isNotEmpty() }
                    .orEmpty()
                val hits = keywords.count { cleanInput.contains(it) }
                val ok = cleanInput.length >= 12 && hits >= 2
                if (ok) {
                    VerificationResult(
                        isCorrect = true,
                        pointsAwarded = task.maxPoints,
                        explanation = "Great comprehension! You captured the core scientific reasoning explained at ${YouTubeUtils.formatMmSs(task.targetTimestampSec)}.",
                        englishDefinition = extra?.optString("modelAnswer", "") ?: "",
                        russianTranslation = russianNote,
                        videoQuote = matchingQuote
                    )
                } else {
                    VerificationResult(
                        isCorrect = false,
                        pointsAwarded = 0,
                        explanation = "Try mentioning how reversed seasons or Earth's motion help rule out local artifacts. Jump to ${YouTubeUtils.formatMmSs(task.targetTimestampSec)} to listen again!",
                        englishDefinition = extra?.optString("modelAnswer", "") ?: "",
                        russianTranslation = russianNote,
                        videoQuote = matchingQuote
                    )
                }
            }

            TaskType.DAILY_SPECIAL -> {
                val cleanTapped = selectedWrongWord.orEmpty().trim().trim('.', ',', '!', '?', ';', ':').lowercase()
                val cleanTargetWrong = task.wrongWord.trim().lowercase()
                val cleanTargetCorrect = task.correctWord.trim().lowercase()
                val tappedOk = cleanTapped == cleanTargetWrong
                val wordOk = cleanInput == cleanTargetCorrect
                val timeOk = timestampSec == null || kotlin.math.abs(timestampSec - task.targetTimestampSec) <= 20
                if (tappedOk && wordOk && timeOk) {
                    VerificationResult(
                        isCorrect = true,
                        pointsAwarded = task.maxPoints,
                        explanation = "Brilliant ear! You spotted \"$cleanTargetWrong\" and replaced it with \"$cleanTargetCorrect\" at ${YouTubeUtils.formatMmSs(task.targetTimestampSec)}.",
                        englishDefinition = definition,
                        russianTranslation = russianNote,
                        videoQuote = matchingQuote
                    )
                } else {
                    val reason = when {
                        !tappedOk -> "Check which word in the sentence sounds scientifically out of place."
                        !wordOk -> "You tapped the right wrong word, but check the exact replacement heard in the clip."
                        else -> "The word is right, but double-check the mm:ss timestamp near ${YouTubeUtils.formatMmSs(task.targetTimestampSec)}."
                    }
                    VerificationResult(
                        isCorrect = false,
                        pointsAwarded = 0,
                        explanation = reason,
                        englishDefinition = definition,
                        russianTranslation = russianNote,
                        videoQuote = matchingQuote
                    )
                }
            }

            TaskType.LISTENING_CLOZE -> {
                val ok = cleanInput == task.correctWord.trim().lowercase()
                if (ok) {
                    VerificationResult(
                        isCorrect = true,
                        pointsAwarded = task.maxPoints,
                        explanation = "Exact match! \"${task.correctWord}\" completes the astrophysics quote.",
                        englishDefinition = definition,
                        russianTranslation = russianNote,
                        videoQuote = matchingQuote
                    )
                } else {
                    VerificationResult(
                        isCorrect = false,
                        pointsAwarded = 0,
                        explanation = "Not quite—tap Play clip to re-listen to the word right before the pause.",
                        englishDefinition = definition,
                        russianTranslation = russianNote,
                        videoQuote = matchingQuote
                    )
                }
            }

            TaskType.USE_IN_CONTEXT -> {
                val targetPhrase = task.specialSentence.trim().lowercase()
                val containsPhrase = targetPhrase.split(" ").all { token ->
                    cleanInput.contains(token.take(4))
                }
                val ok = containsPhrase && cleanInput.split(Regex("\\s+")).size >= 5
                if (ok) {
                    VerificationResult(
                        isCorrect = true,
                        pointsAwarded = task.maxPoints,
                        explanation = "Well-crafted sentence! You used \"${task.specialSentence}\" naturally in context.",
                        englishDefinition = definition,
                        russianTranslation = russianNote,
                        videoQuote = matchingQuote
                    )
                } else {
                    VerificationResult(
                        isCorrect = false,
                        pointsAwarded = 0,
                        explanation = "Write a complete English sentence (at least 5 words) clearly incorporating \"${task.specialSentence}\".",
                        englishDefinition = definition,
                        russianTranslation = russianNote,
                        videoQuote = matchingQuote
                    )
                }
            }
        }
    }
}
