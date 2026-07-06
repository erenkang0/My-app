package com.erenkang.momentum.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erenkang.momentum.data.Habit
import com.erenkang.momentum.ui.theme.MomentumMotion
import com.erenkang.momentum.ui.theme.habitColor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/**
 * GitHub-style completion heatmap: one column per week (Monday-first),
 * newest week on the right. Tapping a past or present cell toggles that day.
 */
@Composable
fun Heatmap(
    habit: Habit,
    today: Long,
    onToggleDay: (Long) -> Unit,
    modifier: Modifier = Modifier,
    // 15 weeks keeps the full grid within a 360dp-wide screen:
    // 14dp labels + 6dp gap + 15*14dp cells + 14*3dp gaps = 272dp.
    weeks: Int = 15,
) {
    val accent = habitColor(habit.colorIndex)
    val mondayThisWeek = today - (LocalDate.ofEpochDay(today).dayOfWeek.value - 1)
    val start = mondayThisWeek - (weeks - 1) * 7L
    val locale = Locale.getDefault()
    val dayLabels = remember(locale) {
        DayOfWeek.entries.map { it.getDisplayName(TextStyle.NARROW, locale) }
    }

    Row(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            dayLabels.forEach { label ->
                Box(Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        fontSize = 8.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.width(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(weeks) { week ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(7) { dayOfWeek ->
                        val day = start + week * 7L + dayOfWeek
                        HeatmapCell(
                            done = habit.isDoneOn(day),
                            isToday = day == today,
                            isFuture = day > today,
                            accent = accent,
                            onClick = { onToggleDay(day) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeatmapCell(
    done: Boolean,
    isToday: Boolean,
    isFuture: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(4.dp)
    val target = when {
        done -> accent
        isFuture -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.4f)
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    // Effect spring: the fill snaps in cleanly without bounce.
    val background by animateColorAsState(
        targetValue = target,
        animationSpec = MomentumMotion.effectsDefault(),
        label = "cellColor",
    )
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(shape)
            .background(background)
            .then(
                if (isToday) Modifier.border(1.5.dp, accent, shape) else Modifier
            )
            .clickable(enabled = !isFuture) {
                // A light tick: editing history is a fine-grained selection
                // gesture, not a primary confirmation.
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onClick()
            },
    )
}
