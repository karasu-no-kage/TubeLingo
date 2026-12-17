package com.example.data.local

import com.example.util.TranscriptSegment
import com.example.util.YouTubeUtils

private fun jsonMap(vararg pairs: Pair<String, String>): String {
    fun escape(s: String): String = buildString {
        for (ch in s) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                else -> append(ch)
            }
        }
    }
    return pairs.joinToString(prefix = "{", postfix = "}", separator = ",") { (k, v) ->
        "\"${escape(k)}\":\"${escape(v)}\""
    }
}

object DemoCourseSeeder {
    const val DEMO_VIDEO_ID = "demo_dark_matter"

    val demoTranscriptSegments = listOf(
        TranscriptSegment(
            startSec = 12,
            text = "For decades, astronomers thought they understood almost everything about what makes up the universe."
        ),
        TranscriptSegment(
            startSec = 48,
            text = "Yet when Vera Rubin and Kent Ford observed the motion of stars in the Andromeda Galaxy, something extraordinary stood out."
        ),
        TranscriptSegment(
            startSec = 95,
            text = "Stars at the outer edges were orbiting just as fast as stars near the bright galactic center, defying Newton's laws unless unseen mass held them together."
        ),
        TranscriptSegment(
            startSec = 152,
            text = "This invisible scaffolding, which neither emits nor absorbs light, became known as dark matter."
        ),
        TranscriptSegment(
            startSec = 225,
            text = "Physicists who had previously doubted the anomaly began building ultra-sensitive underground detectors shielded from cosmic rays."
        ),
        TranscriptSegment(
            startSec = 310,
            text = "In the Northern hemisphere, seasonal winds of dark matter particles should peak in June as Earth sweeps faster through the galactic halo."
        ),
        TranscriptSegment(
            startSec = 402,
            text = "To rule out local weather or seasonal laboratory artifacts, scientists are building an almost identical experiment in the Southern hemisphere where seasons are reversed."
        ),
        TranscriptSegment(
            startSec = 475,
            text = "If both hemispheres detect the exact same annual modulation in June, it will confirm a genuine cosmic signal rather than a terrestrial fluke."
        ),
        TranscriptSegment(
            startSec = 540,
            text = "Meanwhile, gravitational lensing maps out giant cosmic filaments where galaxies cluster along invisible bridges of dark matter."
        ),
        TranscriptSegment(
            startSec = 615,
            text = "Even today, unraveling what dark matter actually consists of remains one of modern physics' greatest quests."
        )
    )

    fun createDemoCourse(now: Long = System.currentTimeMillis()): CourseEntity {
        return CourseEntity(
            videoId = DEMO_VIDEO_ID,
            youtubeUrl = "",
            title = "Dark Matter (Demo)",
            channelOrTopic = "Astrophysics · Science Lesson",
            targetLevel = "B2",
            hintLanguage = "Russian",
            selfPaced = true,
            isDemo = true,
            transcriptJson = YouTubeUtils.encodeTranscript(demoTranscriptSegments),
            createdAt = now,
            lastOpenedAt = now
        )
    }

    fun createDemoTasks(): List<DayTaskEntity> {
        val v = DEMO_VIDEO_ID
        return listOf(
            // DAY 1: Iconic 4 tasks totaling 2000 pts (200 + 300 + 500 + 1000)
            DayTaskEntity(
                id = "${v}_d1_t1",
                videoId = v,
                dayNumber = 1,
                orderIndex = 1,
                type = TaskType.VIDEO_HUNT.name,
                title = "Irregular Verbs",
                subtitleOrCategory = "Video Hunt · Grammar Extraction",
                prompt = "Find a past-tense or past-participle irregular verb spoken in the video (e.g., thought, stood, held, became) and note its mm:ss timestamp.",
                grammarRule = "Irregular verbs do not form their past simple or past participle by adding -ed (e.g., think → thought, stand out → stood out, hold → held, become → became).",
                grammarExample = "\"Astronomers thought they understood the universe.\" (00:12)",
                maxPoints = 200,
                targetTimestampSec = 12,
                extraJson = jsonMap(
                    "answers" to "thought|understood|stood|stood out|held|became|began",
                    "russian" to "неправильный глагол",
                    "definition" to "An English verb whose past tense or past participle does not follow the standard -ed ending pattern."
                )
            ),
            DayTaskEntity(
                id = "${v}_d1_t2",
                videoId = v,
                dayNumber = 1,
                orderIndex = 2,
                type = TaskType.VIDEO_HUNT.name,
                title = "Relative Clauses",
                subtitleOrCategory = "Video Hunt · Syntax Extraction",
                prompt = "Spot a relative clause introduced by 'which', 'who', 'where', or 'that' in the narration and log the timestamp.",
                grammarRule = "Relative clauses give extra or defining information about a noun using relative pronouns like which, who, that, or where.",
                grammarExample = "\"...which neither emits nor absorbs light...\" (02:32)",
                maxPoints = 300,
                targetTimestampSec = 152,
                extraJson = jsonMap(
                    "answers" to "which neither emits nor absorbs light|who had previously doubted|where seasons are reversed|where galaxies cluster|what makes up the universe",
                    "russian" to "придаточное определительное",
                    "definition" to "A subordinate clause modifying a noun, introduced by a relative pronoun such as which, who, that, or where."
                )
            ),
            DayTaskEntity(
                id = "${v}_d1_t3",
                videoId = v,
                dayNumber = 1,
                orderIndex = 3,
                type = TaskType.COMPREHENSION.name,
                title = "Comprehension",
                subtitleOrCategory = "Open-Ended Listening",
                prompt = "Why are scientists building an almost identical experiment in the Southern hemisphere?",
                grammarRule = "Listen for cause-and-effect markers like 'To rule out...' or 'If both hemispheres...' around the 6-to-7 minute mark.",
                grammarExample = "Focus on why reversed seasons in the Southern hemisphere help verify a genuine cosmic signal.",
                maxPoints = 500,
                targetTimestampSec = 402,
                extraJson = jsonMap(
                    "keywords" to "season|seasonal|weather|artifact|fluke|confirm|cosmic|reversed|rule out|local",
                    "modelAnswer" to "To rule out local weather or seasonal laboratory artifacts, because if both hemispheres peak in June despite reversed seasons, it proves a genuine cosmic signal."
                )
            ),
            DayTaskEntity(
                id = "${v}_d1_t4",
                videoId = v,
                dayNumber = 1,
                orderIndex = 4,
                type = TaskType.DAILY_SPECIAL.name,
                title = "Daily Special #2",
                subtitleOrCategory = "CORRECT THE WRONG WORD",
                prompt = "One word is wrong. Tap it, type the right word and the time you hear it.",
                grammarRule = "Watch for false friends or phonetically similar words that change scientific meaning (e.g., motivation vs. motion).",
                grammarExample = "Listen closely at 00:48 to what Vera Rubin and Kent Ford actually observed.",
                maxPoints = 1000,
                targetTimestampSec = 48,
                specialSentence = "Vera Rubin and Kent Ford observed the motivation of stars in the Andromeda Galaxy.",
                wrongWord = "motivation",
                correctWord = "motion",
                attemptsRemaining = 3,
                extraJson = jsonMap(
                    "russian" to "движение (motion), а не мотивация (motivation)",
                    "definition" to "Motion: the action or process of moving or being moved."
                )
            ),

            // DAY 2
            DayTaskEntity(
                id = "${v}_d2_t1",
                videoId = v,
                dayNumber = 2,
                orderIndex = 1,
                type = TaskType.VIDEO_HUNT.name,
                title = "Phrasal Verbs",
                subtitleOrCategory = "Video Hunt · Lexical Extraction",
                prompt = "Find a phrasal verb in the science narration (e.g., makes up, stood out, rule out, maps out).",
                grammarRule = "Phrasal verbs combine a base verb with an adverb or preposition to create a distinct idiomatic meaning.",
                grammarExample = "\"To rule out local weather...\" = to exclude a possibility.",
                maxPoints = 250,
                targetTimestampSec = 402,
                extraJson = jsonMap(
                    "answers" to "makes up|stood out|rule out|maps out",
                    "russian" to "исключить / выделяться / составлять карту",
                    "definition" to "Rule out: to exclude or eliminate as a possibility."
                )
            ),
            DayTaskEntity(
                id = "${v}_d2_t2",
                videoId = v,
                dayNumber = 2,
                orderIndex = 2,
                type = TaskType.VIDEO_HUNT.name,
                title = "Passive Voice",
                subtitleOrCategory = "Video Hunt · Grammar Extraction",
                prompt = "Locate a passive voice construction used to emphasize the scientific object rather than the actor.",
                grammarRule = "Passive voice uses 'be / become + past participle' (e.g., became known as, are reversed, shielded from).",
                grammarExample = "\"...became known as dark matter.\" (02:32)",
                maxPoints = 300,
                targetTimestampSec = 152,
                extraJson = jsonMap(
                    "answers" to "became known|are reversed|shielded from",
                    "russian" to "страдательный залог",
                    "definition" to "Passive structure highlighting the receiver of an action."
                )
            ),
            DayTaskEntity(
                id = "${v}_d2_t3",
                videoId = v,
                dayNumber = 2,
                orderIndex = 3,
                type = TaskType.DAILY_SPECIAL.name,
                title = "Daily Special #3",
                subtitleOrCategory = "CORRECT THE WRONG WORD",
                prompt = "One word is wrong. Tap it, type the right word and the time you hear it.",
                grammarRule = "Focus on exact scientific verbs describing light interaction.",
                grammarExample = "Check 02:32 in the narration.",
                maxPoints = 1000,
                targetTimestampSec = 152,
                specialSentence = "This invisible scaffolding, which neither admits nor absorbs light, became known as dark matter.",
                wrongWord = "admits",
                correctWord = "emits",
                attemptsRemaining = 3,
                extraJson = jsonMap(
                    "russian" to "излучает (emits), а не допускает (admits)",
                    "definition" to "Emit: to produce and discharge something, especially radiation or light."
                )
            ),

            // DAY 3
            DayTaskEntity(
                id = "${v}_d3_t1",
                videoId = v,
                dayNumber = 3,
                orderIndex = 1,
                type = TaskType.LISTENING_CLOZE.name,
                title = "Listening Cloze · Detectors",
                subtitleOrCategory = "Gap-Fill Listening",
                prompt = "Listen to the clip at 03:45 and fill in the missing word in the quote.",
                grammarRule = "Compound adjectives often pair an adverb like 'ultra-' with an adjective to convey extreme precision.",
                grammarExample = "ultra-clean, ultra-sensitive",
                maxPoints = 300,
                targetTimestampSec = 225,
                specialSentence = "Physicists who had previously doubted the anomaly began building ultra-____ underground detectors shielded from cosmic rays.",
                correctWord = "sensitive",
                extraJson = jsonMap(
                    "russian" to "сверхчувствительный",
                    "definition" to "Ultra-sensitive: able to detect extremely small signals or changes."
                )
            ),
            DayTaskEntity(
                id = "${v}_d3_t2",
                videoId = v,
                dayNumber = 3,
                orderIndex = 2,
                type = TaskType.USE_IN_CONTEXT.name,
                title = "Use in Context · Rule Out",
                subtitleOrCategory = "Active Production (B2)",
                prompt = "Write an original English sentence using the phrasal verb 'rule out' in a scientific, work, or everyday context.",
                grammarRule = "'Rule out [something]' means to determine that something is impossible or not worth considering.",
                grammarExample = "The doctors ran two more scans to rule out a fracture.",
                maxPoints = 350,
                targetTimestampSec = 402,
                specialSentence = "rule out",
                extraJson = jsonMap(
                    "russian" to "исключить (возможность)",
                    "definition" to "To exclude or eliminate something as a possibility."
                )
            ),
            DayTaskEntity(
                id = "${v}_d3_t3",
                videoId = v,
                dayNumber = 3,
                orderIndex = 3,
                type = TaskType.COMPREHENSION.name,
                title = "Comprehension · Galactic Rotation",
                subtitleOrCategory = "Open-Ended Listening",
                prompt = "Why did the speeds of outer stars in Andromeda surprise Vera Rubin and Kent Ford?",
                grammarRule = "Listen for comparisons ('just as fast as') and contrasts ('defying Newton's laws').",
                grammarExample = "Check around 01:35 in the narration.",
                maxPoints = 500,
                targetTimestampSec = 95,
                extraJson = jsonMap(
                    "keywords" to "fast|edge|outer|center|newton|mass|invisible|orbit",
                    "modelAnswer" to "Outer stars orbited just as fast as stars near the bright center, defying Newton's laws unless unseen mass held them together."
                )
            ),

            // DAY 4
            DayTaskEntity(
                id = "${v}_d4_t1",
                videoId = v,
                dayNumber = 4,
                orderIndex = 1,
                type = TaskType.VIDEO_HUNT.name,
                title = "Academic Nouns & Idioms",
                subtitleOrCategory = "Video Hunt · C1 Vocabulary",
                prompt = "Extract a vivid noun or metaphor from the narration (e.g., anomaly, scaffolding, fluke, quest, filaments).",
                grammarRule = "Scientific narrators use concrete metaphors like 'scaffolding' or 'bridges' to visualize invisible phenomena.",
                grammarExample = "\"This invisible scaffolding...\" (02:32)",
                maxPoints = 300,
                targetTimestampSec = 152,
                extraJson = jsonMap(
                    "answers" to "anomaly|scaffolding|fluke|quests|quest|filaments|modulation",
                    "russian" to "аномалия / каркас / случайность",
                    "definition" to "Fluke: an unlikely chance occurrence, especially a surprising piece of luck or coincidence."
                )
            ),
            DayTaskEntity(
                id = "${v}_d4_t2",
                videoId = v,
                dayNumber = 4,
                orderIndex = 2,
                type = TaskType.LISTENING_CLOZE.name,
                title = "Listening Cloze · Cosmic Signal",
                subtitleOrCategory = "Gap-Fill Listening",
                prompt = "Play the clip at 07:55 and type the missing word meaning 'annual variation'.",
                grammarRule = "'Modulation' refers to a measurable variation in frequency, amplitude, or rate over time.",
                grammarExample = "annual modulation = yearly rise and fall",
                maxPoints = 350,
                targetTimestampSec = 475,
                specialSentence = "If both hemispheres detect the exact same annual ____ in June, it will confirm a genuine cosmic signal rather than a terrestrial fluke.",
                correctWord = "modulation",
                extraJson = jsonMap(
                    "russian" to "модуляция / колебание",
                    "definition" to "Modulation: the variation of a property of a wave or signal over time."
                )
            ),
            DayTaskEntity(
                id = "${v}_d4_t3",
                videoId = v,
                dayNumber = 4,
                orderIndex = 3,
                type = TaskType.USE_IN_CONTEXT.name,
                title = "Use in Context · Rather Than",
                subtitleOrCategory = "Active Production (B2)",
                prompt = "Write an original sentence using 'rather than' to contrast two explanations or choices.",
                grammarRule = "'A rather than B' introduces a preferred or true alternative instead of another.",
                grammarExample = "She walked to the observatory rather than taking the shuttle.",
                maxPoints = 350,
                targetTimestampSec = 475,
                specialSentence = "rather than",
                extraJson = jsonMap(
                    "russian" to "а не / скорее чем",
                    "definition" to "Used to indicate preference or true cause over an alternative."
                )
            ),

            // DAY 5
            DayTaskEntity(
                id = "${v}_d5_t1",
                videoId = v,
                dayNumber = 5,
                orderIndex = 1,
                type = TaskType.VIDEO_HUNT.name,
                title = "Correlative Conjunctions",
                subtitleOrCategory = "Video Hunt · Advanced Grammar",
                prompt = "Find a paired conjunction such as 'neither ... nor' or 'unless' in the video narration.",
                grammarRule = "'Neither A nor B' negates two possibilities together and takes a singular verb when both subjects are singular.",
                grammarExample = "\"...which neither emits nor absorbs light...\" (02:32)",
                maxPoints = 300,
                targetTimestampSec = 152,
                extraJson = jsonMap(
                    "answers" to "neither emits nor absorbs|neither|nor|unless",
                    "russian" to "ни ... ни",
                    "definition" to "Correlative conjunction negating two linked alternatives."
                )
            ),
            DayTaskEntity(
                id = "${v}_d5_t2",
                videoId = v,
                dayNumber = 5,
                orderIndex = 2,
                type = TaskType.DAILY_SPECIAL.name,
                title = "Daily Special #5",
                subtitleOrCategory = "CORRECT THE WRONG WORD",
                prompt = "One word is wrong. Tap it, type the right word and the time you hear it.",
                grammarRule = "Listen carefully for 'terrestrial' (Earth-based) vs. similar adjectives.",
                grammarExample = "Check 07:55 in the lesson.",
                maxPoints = 1000,
                targetTimestampSec = 475,
                specialSentence = "It will confirm a genuine cosmic signal rather than a territorial fluke.",
                wrongWord = "territorial",
                correctWord = "terrestrial",
                attemptsRemaining = 3,
                extraJson = jsonMap(
                    "russian" to "земной (terrestrial), а не территориальный (territorial)",
                    "definition" to "Terrestrial: of, on, or relating to the Earth."
                )
            ),
            DayTaskEntity(
                id = "${v}_d5_t3",
                videoId = v,
                dayNumber = 5,
                orderIndex = 3,
                type = TaskType.USE_IN_CONTEXT.name,
                title = "Use in Context · Anomaly",
                subtitleOrCategory = "Active Production (C1)",
                prompt = "Write a sentence using the noun 'anomaly' accurately.",
                grammarRule = "An 'anomaly' is something that deviates from what is standard, normal, or expected.",
                grammarExample = "The telescope flagged a thermal anomaly near the star's equator.",
                maxPoints = 400,
                targetTimestampSec = 225,
                specialSentence = "anomaly",
                extraJson = jsonMap(
                    "russian" to "аномалия, отклонение от нормы",
                    "definition" to "Something that deviates from what is standard, normal, or expected."
                )
            ),

            // DAY 6
            DayTaskEntity(
                id = "${v}_d6_t1",
                videoId = v,
                dayNumber = 6,
                orderIndex = 1,
                type = TaskType.LISTENING_CLOZE.name,
                title = "Listening Cloze · Cosmic Web",
                subtitleOrCategory = "Gap-Fill Listening",
                prompt = "Listen to 09:00 and complete the astrophysics phrase.",
                grammarRule = "Gravitational lensing bends light from distant galaxies as it passes massive dark matter structures.",
                grammarExample = "gravitational lensing maps out...",
                maxPoints = 300,
                targetTimestampSec = 540,
                specialSentence = "Meanwhile, gravitational ____ maps out giant cosmic filaments where galaxies cluster along invisible bridges of dark matter.",
                correctWord = "lensing",
                extraJson = jsonMap(
                    "russian" to "гравитационное линзирование",
                    "definition" to "Gravitational lensing: bending of light by massive objects acting like a lens."
                )
            ),
            DayTaskEntity(
                id = "${v}_d6_t2",
                videoId = v,
                dayNumber = 6,
                orderIndex = 2,
                type = TaskType.COMPREHENSION.name,
                title = "Comprehension · June Peak",
                subtitleOrCategory = "Open-Ended Listening",
                prompt = "Why do physicists expect a dark matter wind signal to peak in June?",
                grammarRule = "Listen around 05:10 for Earth's orbital motion through the galactic halo.",
                grammarExample = "Focus on Earth's speed relative to the galactic halo.",
                maxPoints = 500,
                targetTimestampSec = 310,
                extraJson = jsonMap(
                    "keywords" to "earth|faster|sweep|halo|wind|june|orbit",
                    "modelAnswer" to "Because in June, Earth sweeps faster through the galactic halo as its orbital velocity adds to the Sun's motion."
                )
            ),
            DayTaskEntity(
                id = "${v}_d6_t3",
                videoId = v,
                dayNumber = 6,
                orderIndex = 3,
                type = TaskType.USE_IN_CONTEXT.name,
                title = "Use in Context · Shielded From",
                subtitleOrCategory = "Active Production (B2)",
                prompt = "Write an original sentence using 'shielded from' to describe protection against interference.",
                grammarRule = "'Shielded from [noun]' describes something protected against external forces, light, radiation, or noise.",
                grammarExample = "The acoustic lab is shielded from subway vibrations.",
                maxPoints = 350,
                targetTimestampSec = 225,
                specialSentence = "shielded from",
                extraJson = jsonMap(
                    "russian" to "защищённый от",
                    "definition" to "Protected from an unwanted force, signal, or influence."
                )
            ),

            // DAY 7
            DayTaskEntity(
                id = "${v}_d7_t1",
                videoId = v,
                dayNumber = 7,
                orderIndex = 1,
                type = TaskType.VIDEO_HUNT.name,
                title = "Participle Clauses & Gerunds",
                subtitleOrCategory = "Video Hunt · C1 Synthesis",
                prompt = "Find a '-ing' participle or gerund clause such as 'defying Newton's laws' or 'unraveling what dark matter actually consists of'.",
                grammarRule = "Gerund subjects ('Unraveling ... remains') and participle clauses ('...defying Newton's laws') pack dense cause or simultaneous action into one clause.",
                grammarExample = "\"Even today, unraveling what dark matter actually consists of remains...\" (10:15)",
                maxPoints = 300,
                targetTimestampSec = 615,
                extraJson = jsonMap(
                    "answers" to "unraveling|defying|building",
                    "russian" to "разгадывание / бросая вызов",
                    "definition" to "Unraveling: investigating and solving a mystery or complicated situation."
                )
            ),
            DayTaskEntity(
                id = "${v}_d7_t2",
                videoId = v,
                dayNumber = 7,
                orderIndex = 2,
                type = TaskType.DAILY_SPECIAL.name,
                title = "Daily Special #7",
                subtitleOrCategory = "CORRECT THE WRONG WORD",
                prompt = "One word is wrong. Tap it, type the right word and the time you hear it.",
                grammarRule = "Watch for 'unraveling' vs. 'unrivaling' in the closing line.",
                grammarExample = "Listen to 10:15 in the lesson.",
                maxPoints = 1000,
                targetTimestampSec = 615,
                specialSentence = "Even today, unrivaling what dark matter actually consists of remains one of modern physics' greatest quests.",
                wrongWord = "unrivaling",
                correctWord = "unraveling",
                attemptsRemaining = 3,
                extraJson = jsonMap(
                    "russian" to "разгадывание (unraveling), а не непревзойдённый (unrivaled)",
                    "definition" to "Unravel: to investigate and solve or explain something complicated or mysterious."
                )
            ),
            DayTaskEntity(
                id = "${v}_d7_t3",
                videoId = v,
                dayNumber = 7,
                orderIndex = 3,
                type = TaskType.USE_IN_CONTEXT.name,
                title = "Use in Context · Consist Of",
                subtitleOrCategory = "Active Production (B2)",
                prompt = "Write a sentence using 'consist of' to explain the components of something.",
                grammarRule = "'Consist of' is never used in passive voice ('is consisted of' is incorrect). Always use active form: 'A consists of B and C.'",
                grammarExample = "The Milky Way consists of hundreds of billions of stars.",
                maxPoints = 400,
                targetTimestampSec = 615,
                specialSentence = "consist of",
                extraJson = jsonMap(
                    "russian" to "состоять из",
                    "definition" to "To be composed or made up of specific parts or elements."
                )
            )
        )
    }

    fun createStarterWords(): List<SavedWordEntity> = listOf(
        SavedWordEntity(
            videoId = DEMO_VIDEO_ID,
            wordOrPhrase = "rule out",
            englishDefinition = "To exclude or eliminate a possibility after investigation.",
            russianTranslation = "исключить (возможность)",
            videoQuote = "To rule out local weather or seasonal laboratory artifacts...",
            timestampSec = 402,
            isMastered = false
        ),
        SavedWordEntity(
            videoId = DEMO_VIDEO_ID,
            wordOrPhrase = "scaffolding",
            englishDefinition = "A supporting framework, used metaphorically for an underlying structure.",
            russianTranslation = "каркас, несущая основа",
            videoQuote = "This invisible scaffolding, which neither emits nor absorbs light...",
            timestampSec = 152,
            isMastered = true
        )
    )

    fun createStarterTutorMessages(): List<TutorMessageEntity> = listOf(
        TutorMessageEntity(
            videoId = DEMO_VIDEO_ID,
            role = "model",
            text = "Welcome to Dark Matter (Demo)! Ask me about any English phrase, grammar rule, or astrophysics concept from the lesson—or tap + New YouTube Course to generate a custom 7-day curriculum from any YouTube video."
        )
    )
}
