package com.erenkang.momentum.data

import kotlinx.serialization.Serializable

/**
 * A single habit. Completions are stored as epoch days
 * ([java.time.LocalDate.toEpochDay]) which makes streak math trivial
 * and keeps the persisted payload tiny.
 */
@Serializable
data class Habit(
    val id: String,
    val name: String,
    val emoji: String = "✨",
    val colorIndex: Int = 0,
    val createdAtEpochDay: Long,
    val completions: Set<Long> = emptySet(),
    // The fields below have defaults so v1.0.0 backups and stored data
    // deserialize unchanged.
    /** Days per week the user aims for; 7 = every day. */
    val weeklyTarget: Int = 7,
    /** Free-form note shown on the detail screen. */
    val note: String = "",
    /** Archived habits are hidden from the daily flow but keep history. */
    val archived: Boolean = false,
) {
    fun isDoneOn(epochDay: Long): Boolean = epochDay in completions
}

@Serializable
data class HabitList(
    val habits: List<Habit> = emptyList(),
)
