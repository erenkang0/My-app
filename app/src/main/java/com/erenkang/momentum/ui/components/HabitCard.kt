package com.erenkang.momentum.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erenkang.momentum.R
import com.erenkang.momentum.data.Habit
import com.erenkang.momentum.ui.theme.MomentumMotion
import com.erenkang.momentum.ui.theme.habitColor
import com.erenkang.momentum.ui.theme.rememberHaptics
import com.erenkang.momentum.util.currentStreak
import com.erenkang.momentum.util.doneThisWeek

@Composable
fun HabitCard(
    habit: Habit,
    today: Long,
    onClick: () -> Unit,
    onToggleToday: () -> Unit,
    modifier: Modifier = Modifier,
    showCheck: Boolean = true,
) {
    val accent = habitColor(habit.colorIndex)
    val streak = currentStreak(habit.completions, today)

    // The whole card compresses slightly while pressed (spatial, springy).
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = MomentumMotion.spatialFast(),
        label = "cardScale",
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .scale(cardScale),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = habit.emoji, fontSize = 24.sp)
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                StreakLabel(streak = streak)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WeekDots(habit = habit, today = today, accent = accent)
                    Spacer(Modifier.weight(1f))
                    WeeklyGoalLabel(habit = habit, today = today, accent = accent)
                }
            }

            Spacer(Modifier.width(12.dp))

            if (showCheck) {
                CheckButton(
                    checked = habit.isDoneOn(today),
                    accent = accent,
                    onClick = onToggleToday,
                )
            }
        }
    }
}

/** Weekly goal progress, e.g. "3/5"; gains the accent and a target mark when met. */
@Composable
private fun WeeklyGoalLabel(habit: Habit, today: Long, accent: Color) {
    val doneWeek = doneThisWeek(habit.completions, today)
    val met = doneWeek >= habit.weeklyTarget
    Text(
        text = if (met) "🎯 $doneWeek/${habit.weeklyTarget}" else "$doneWeek/${habit.weeklyTarget}",
        style = MaterialTheme.typography.labelSmall,
        color = if (met) accent else MaterialTheme.colorScheme.outline,
    )
}

/** Streak line with a vertical number-roll when the value changes. */
@Composable
private fun StreakLabel(streak: Int) {
    AnimatedContent(
        targetState = streak,
        transitionSpec = {
            val direction = if (targetState > initialState) 1 else -1
            (slideInVertically(MomentumMotion.spatialDefault()) { direction * it } +
                fadeIn(MomentumMotion.effectsDefault())) togetherWith
                (slideOutVertically(MomentumMotion.spatialDefault()) { -direction * it } +
                    fadeOut(MomentumMotion.effectsDefault())) using
                SizeTransform(clip = true)
        },
        label = "streakRoll",
    ) { value ->
        if (value > 0) {
            Text(
                text = "🔥 " + stringResource(R.string.streak_days, value),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = stringResource(R.string.no_streak),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

/** The last seven days as small dots, oldest first. */
@Composable
private fun WeekDots(habit: Habit, today: Long, accent: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        for (offset in 6 downTo 0) {
            val day = today - offset
            val target = when {
                habit.isDoneOn(day) -> accent
                day >= habit.createdAtEpochDay -> MaterialTheme.colorScheme.outlineVariant
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            }
            // Effect spring: pure color change, settles without bouncing.
            val color by animateColorAsState(
                targetValue = target,
                animationSpec = MomentumMotion.effectsDefault(),
                label = "weekDot",
            )
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
fun CheckButton(
    checked: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    // Spatial: pressing squashes the control, releasing springs it back.
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.8f else 1f,
        animationSpec = MomentumMotion.spatialBouncy(),
        label = "checkScale",
    )
    // Effects: fill and outline colors resolve quickly with no bounce.
    val background by animateColorAsState(
        targetValue = if (checked) accent else Color.Transparent,
        animationSpec = MomentumMotion.effectsDefault(),
        label = "checkBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) accent else MaterialTheme.colorScheme.outline,
        animationSpec = MomentumMotion.effectsDefault(),
        label = "checkBorder",
    )

    Box(
        modifier = modifier
            .size(44.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(background)
            .border(2.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = stringResource(R.string.toggle_done),
            ) {
                // Distinct on/off textures, as recommended by the platform
                // haptics guidelines: ToggleOn when completing, ToggleOff
                // when un-completing.
                haptic(if (checked) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = checked,
            enter = scaleIn(MomentumMotion.spatialBouncy()) + fadeIn(MomentumMotion.effectsDefault()),
            exit = scaleOut(MomentumMotion.spatialFast()) + fadeOut(MomentumMotion.effectsDefault()),
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = Color.White,
            )
        }
    }
}
