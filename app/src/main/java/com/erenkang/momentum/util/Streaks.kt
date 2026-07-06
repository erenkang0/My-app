package com.erenkang.momentum.util

/**
 * Current streak in days. A streak is intact if the habit was completed
 * today; when today is still pending, the run ending yesterday counts so
 * the streak does not read as broken before the day is over.
 */
fun currentStreak(completions: Set<Long>, today: Long): Int {
    var day = if (today in completions) today else today - 1
    var streak = 0
    while (day in completions) {
        streak++
        day--
    }
    return streak
}

/** Longest run of consecutive completed days. */
fun bestStreak(completions: Set<Long>): Int {
    if (completions.isEmpty()) return 0
    val sorted = completions.sorted()
    var best = 1
    var run = 1
    for (i in 1 until sorted.size) {
        run = if (sorted[i] == sorted[i - 1] + 1) run + 1 else 1
        if (run > best) best = run
    }
    return best
}

/** Share of tracked days (creation..today) that were completed, in 0..1. */
fun completionRate(completions: Set<Long>, createdAtEpochDay: Long, today: Long): Float {
    val daysTracked = (today - createdAtEpochDay + 1).coerceAtLeast(1)
    val done = completions.count { it in createdAtEpochDay..today }
    return (done.toFloat() / daysTracked).coerceIn(0f, 1f)
}

/** Epoch day of the Monday of the week containing [today]. */
fun weekStart(today: Long): Long =
    today - (java.time.LocalDate.ofEpochDay(today).dayOfWeek.value - 1)

/** Completions in the current week (Monday..today). */
fun doneThisWeek(completions: Set<Long>, today: Long): Int {
    val start = weekStart(today)
    return completions.count { it in start..today }
}
