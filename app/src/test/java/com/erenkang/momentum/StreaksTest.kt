package com.erenkang.momentum

import com.erenkang.momentum.util.bestStreak
import com.erenkang.momentum.util.completionRate
import com.erenkang.momentum.util.currentStreak
import com.erenkang.momentum.util.doneThisWeek
import com.erenkang.momentum.util.weekStart
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreaksTest {

    private val today = 20_000L

    @Test
    fun `current streak counts consecutive days ending today`() {
        val completions = setOf(today, today - 1, today - 2)
        assertEquals(3, currentStreak(completions, today))
    }

    @Test
    fun `current streak survives when today is still pending`() {
        val completions = setOf(today - 1, today - 2, today - 3)
        assertEquals(3, currentStreak(completions, today))
    }

    @Test
    fun `current streak is zero after a missed day`() {
        val completions = setOf(today - 2, today - 3)
        assertEquals(0, currentStreak(completions, today))
    }

    @Test
    fun `current streak ignores gaps further back`() {
        val completions = setOf(today, today - 1, today - 5, today - 6)
        assertEquals(2, currentStreak(completions, today))
    }

    @Test
    fun `current streak of empty set is zero`() {
        assertEquals(0, currentStreak(emptySet(), today))
    }

    @Test
    fun `best streak finds the longest run`() {
        val completions = setOf(1L, 2L, 3L, 4L, 10L, 11L, 20L)
        assertEquals(4, bestStreak(completions))
    }

    @Test
    fun `best streak of a single day is one`() {
        assertEquals(1, bestStreak(setOf(42L)))
    }

    @Test
    fun `best streak of empty set is zero`() {
        assertEquals(0, bestStreak(emptySet()))
    }

    @Test
    fun `completion rate covers tracked window only`() {
        // Created 9 days ago -> 10 tracked days, 5 completed.
        val created = today - 9
        val completions = setOf(today, today - 1, today - 2, today - 3, today - 4)
        assertEquals(0.5f, completionRate(completions, created, today), 0.0001f)
    }

    @Test
    fun `completion rate is full on creation day when completed`() {
        assertEquals(1f, completionRate(setOf(today), today, today), 0.0001f)
    }

    @Test
    fun `completion rate is zero without completions`() {
        assertEquals(0f, completionRate(emptySet(), today - 30, today), 0.0001f)
    }

    // 2026-01-05 is a Monday.
    private val monday = LocalDate.of(2026, 1, 5).toEpochDay()

    @Test
    fun `week start of a monday is itself`() {
        assertEquals(monday, weekStart(monday))
    }

    @Test
    fun `week start of a sunday is the previous monday`() {
        assertEquals(monday, weekStart(monday + 6))
    }

    @Test
    fun `done this week counts monday through today only`() {
        val wednesday = monday + 2
        val completions = setOf(monday, monday + 1, monday - 1, monday + 5)
        // monday-1 is last week; monday+5 is in the future relative to wednesday.
        assertEquals(2, doneThisWeek(completions, wednesday))
    }

    @Test
    fun `done this week is zero with no completions`() {
        assertEquals(0, doneThisWeek(emptySet(), monday + 3))
    }
}
