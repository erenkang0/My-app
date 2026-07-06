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
) {
    fun isDoneOn(epochDay: Long): Boolean = epochDay in completions
}

@Serializable
data class HabitList(
    val habits: List<Habit> = emptyList(),
)
