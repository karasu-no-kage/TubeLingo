package com.example.util

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

data class TranscriptSegment(
    val startSec: Int,
    val text: String
)

object YouTubeUtils {
    private val ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")
    private val PATTERNS = listOf(
        Regex("(?:youtube\\.com/watch\\?(?:.*&)?v=)([A-Za-z0-9_-]{11})"),
        Regex("(?:youtu\\.be/)([A-Za-z0-9_-]{11})"),
        Regex("(?:youtube\\.com/shorts/)([A-Za-z0-9_-]{11})"),
        Regex("(?:youtube\\.com/embed/)([A-Za-z0-9_-]{11})"),
        Regex("(?:youtube\\.com/live/)([A-Za-z0-9_-]{11})"),
        Regex("(?:youtube\\.com/v/)([A-Za-z0-9_-]{11})")
    )

    fun extractVideoId(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null
        if (ID_REGEX.matches(trimmed)) return trimmed
        for (pattern in PATTERNS) {
            val match = pattern.find(trimmed)
            if (match != null) {
                return match.groupValues[1]
            }
        }
        return null
    }

    fun watchUrl(videoId: String): String = "https://www.youtube.com/watch?v=$videoId"

    fun thumbnailUrl(videoId: String): String = "https://img.youtube.com/vi/$videoId/hqdefault.jpg"

    fun formatMmSs(seconds: Int): String {
        val safe = max(0, seconds)
        val mins = safe / 60
        val secs = safe % 60
        return "%02d:%02d".format(mins, secs)
    }

    fun parseMmSs(raw: String): Int? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.contains(":")) {
            val parts = trimmed.split(":")
            if (parts.size == 2) {
                val m = parts[0].toIntOrNull() ?: return null
                val s = parts[1].toIntOrNull() ?: return null
                if (m >= 0 && s in 0..59) return m * 60 + s
            }
            return null
        }
        return trimmed.toIntOrNull()?.takeIf { it >= 0 }
    }

    fun encodeTranscript(segments: List<TranscriptSegment>): String {
        val array = JSONArray()
        segments.forEach { seg ->
            val obj = JSONObject()
            obj.put("startSec", seg.startSec)
            obj.put("text", seg.text)
            array.put(obj)
        }
        return array.toString()
    }

    fun decodeTranscript(json: String): List<TranscriptSegment> {
        if (json.isBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            (0 until array.length()).mapNotNull { idx ->
                val obj = array.optJSONObject(idx) ?: return@mapNotNull null
                TranscriptSegment(
                    startSec = obj.optInt("startSec", 0),
                    text = obj.optString("text", "")
                )
            }.sortedBy { it.startSec }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun surroundingContext(
        segments: List<TranscriptSegment>,
        targetSec: Int,
        windowSec: Int = 20
    ): String {
        if (segments.isEmpty()) return ""
        val inWindow = segments.filter {
            it.startSec in (targetSec - windowSec)..(targetSec + windowSec)
        }
        val chosen = if (inWindow.isNotEmpty()) {
            inWindow
        } else {
            val nearest = segments.minByOrNull { kotlin.math.abs(it.startSec - targetSec) }
            listOfNotNull(nearest)
        }
        return chosen.joinToString("\n") { "[${formatMmSs(it.startSec)}] ${it.text}" }
    }
}
