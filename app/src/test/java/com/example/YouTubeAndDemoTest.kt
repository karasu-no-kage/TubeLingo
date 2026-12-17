package com.example

import com.example.data.local.DemoCourseSeeder
import com.example.data.local.TaskType
import com.example.util.YouTubeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeAndDemoTest {
    @Test
    fun extractVideoId_handlesAllFormats() {
        assertEquals("dQw4w9WgXcQ", YouTubeUtils.extractVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YouTubeUtils.extractVideoId("https://www.youtube.com/watch?time_continue=10&v=dQw4w9WgXcQ&t=42s"))
        assertEquals("dQw4w9WgXcQ", YouTubeUtils.extractVideoId("https://youtu.be/dQw4w9WgXcQ?si=abc"))
        assertEquals("dQw4w9WgXcQ", YouTubeUtils.extractVideoId("https://youtube.com/shorts/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YouTubeUtils.extractVideoId("dQw4w9WgXcQ"))
        assertNull(YouTubeUtils.extractVideoId("https://example.com/not-youtube"))
    }

    @Test
    fun timestampFormattingAndParsing_workCorrectly() {
        assertEquals("06:42", YouTubeUtils.formatMmSs(402))
        assertEquals(402, YouTubeUtils.parseMmSs("06:42"))
        assertEquals(48, YouTubeUtils.parseMmSs("0:48"))
        assertNull(YouTubeUtils.parseMmSs("99:99"))
    }

    @Test
    fun demoCourse_hasAllSevenDaysAndIconicDay1() {
        val tasks = DemoCourseSeeder.createDemoTasks()
        val days = tasks.map { it.dayNumber }.toSet()
        assertEquals((1..7).toSet(), days)

        val day1Tasks = tasks.filter { it.dayNumber == 1 }
        assertEquals(4, day1Tasks.size)
        assertEquals(2000, day1Tasks.sumOf { it.maxPoints })
        assertTrue(day1Tasks.any { it.type == TaskType.DAILY_SPECIAL.name && it.wrongWord == "motivation" && it.correctWord == "motion" })
    }
}
