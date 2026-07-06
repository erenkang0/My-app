package com.erenkang.momentum.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erenkang.momentum.R
import com.erenkang.momentum.data.Habit
import com.erenkang.momentum.ui.components.Heatmap
import com.erenkang.momentum.ui.rememberToday
import com.erenkang.momentum.ui.theme.MomentumMotion
import com.erenkang.momentum.ui.theme.habitColor
import com.erenkang.momentum.ui.theme.rememberHaptics
import com.erenkang.momentum.util.bestStreak
import com.erenkang.momentum.util.completionRate
import com.erenkang.momentum.util.currentStreak
import com.erenkang.momentum.util.doneThisWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private const val HEATMAP_WEEKS = 15

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    habit: Habit?,
    onBack: () -> Unit,
    onToggle: (epochDay: Long) -> Unit,
    onUpdate: (name: String, emoji: String, colorIndex: Int, weeklyTarget: Int, note: String) -> Unit,
    onArchivedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    if (habit == null) {
        // The habit was deleted (or the id is stale): leave the screen.
        LaunchedEffect(Unit) { onBack() }
        return
    }

    val today = rememberToday()
    val haptic = rememberHaptics()
    var showEditSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val accent = habitColor(habit.colorIndex)
    val locale = Locale.getDefault()
    val createdText = remember(habit.createdAtEpochDay, locale) {
        LocalDate.ofEpochDay(habit.createdAtEpochDay)
            .format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showEditSheet = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.edit),
                        )
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = stringResource(R.string.more_options),
                            )
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(
                                            if (habit.archived) R.string.unarchive else R.string.archive,
                                        ),
                                    )
                                },
                                onClick = {
                                    menuOpen = false
                                    onArchivedChange(!habit.archived)
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(R.string.delete),
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                },
                                onClick = {
                                    menuOpen = false
                                    haptic(HapticFeedbackType.LongPress)
                                    showDeleteDialog = true
                                },
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = habit.emoji, fontSize = 30.sp)
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(text = habit.name, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.started_on, createdText),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (habit.archived) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "📦 " + stringResource(R.string.archived_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            TodayToggleButton(
                doneToday = habit.isDoneOn(today),
                accent = accent,
                onToggle = { onToggle(today) },
            )

            Spacer(Modifier.height(16.dp))

            WeeklyGoalCard(habit = habit, today = today, accent = accent)

            Spacer(Modifier.height(16.dp))

            val streak = currentStreak(habit.completions, today)
            val best = bestStreak(habit.completions)
            val total = habit.completions.size
            val rate = (completionRate(habit.completions, habit.createdAtEpochDay, today) * 100)
                .roundToInt()

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    emoji = "🔥",
                    value = streak.toString(),
                    label = stringResource(R.string.current_streak),
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    emoji = "🏆",
                    value = best.toString(),
                    label = stringResource(R.string.best_streak),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    emoji = "✅",
                    value = total.toString(),
                    label = stringResource(R.string.total_completions),
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    emoji = "🎯",
                    value = stringResource(R.string.rate_value, rate),
                    label = stringResource(R.string.success_rate),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.last_weeks, HEATMAP_WEEKS),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(14.dp))
                    Heatmap(
                        habit = habit,
                        today = today,
                        onToggleDay = onToggle,
                        weeks = HEATMAP_WEEKS,
                    )
                }
            }

            if (habit.note.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.note),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = habit.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_text, habit.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic(HapticFeedbackType.Reject)
                        showDeleteDialog = false
                        onDelete()
                    },
                ) {
                    Text(
                        text = stringResource(R.string.delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showEditSheet) {
        EditHabitSheet(
            initial = habit,
            onDismiss = { showEditSheet = false },
            onSave = { name, emoji, colorIndex, weeklyTarget, note ->
                onUpdate(name, emoji, colorIndex, weeklyTarget, note)
                showEditSheet = false
            },
        )
    }
}

@Composable
private fun WeeklyGoalCard(habit: Habit, today: Long, accent: Color) {
    val doneWeek = doneThisWeek(habit.completions, today)
    val met = doneWeek >= habit.weeklyTarget
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.weekly_goal),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (met) "🎯 $doneWeek/${habit.weeklyTarget}" else "$doneWeek/${habit.weeklyTarget}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (met) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            val progress by animateFloatAsState(
                targetValue = (doneWeek.toFloat() / habit.weeklyTarget).coerceIn(0f, 1f),
                animationSpec = MomentumMotion.spatialSlow(),
                label = "weeklyProgress",
            )
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun TodayToggleButton(
    doneToday: Boolean,
    accent: Color,
    onToggle: () -> Unit,
) {
    val haptic = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = MomentumMotion.spatialFast(),
        label = "todayScale",
    )
    val container by animateColorAsState(
        targetValue = if (doneToday) accent else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = MomentumMotion.effectsDefault(),
        label = "todayContainer",
    )
    val content by animateColorAsState(
        targetValue = if (doneToday) Color.White else MaterialTheme.colorScheme.onSurface,
        animationSpec = MomentumMotion.effectsDefault(),
        label = "todayContent",
    )

    Button(
        onClick = {
            haptic(if (doneToday) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
            onToggle()
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .scale(scale),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
        ),
        interactionSource = interactionSource,
    ) {
        AnimatedContent(
            targetState = doneToday,
            transitionSpec = {
                (scaleIn(MomentumMotion.spatialBouncy()) + fadeIn(MomentumMotion.effectsDefault())) togetherWith
                    fadeOut(MomentumMotion.effectsDefault())
            },
            label = "todayLabel",
        ) { done ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (done) {
                    Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = stringResource(if (done) R.string.done_today else R.string.mark_today),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text = emoji, fontSize = 18.sp)
            Spacer(Modifier.height(10.dp))
            // Stat values roll vertically when history is edited.
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    (slideInVertically(MomentumMotion.spatialDefault()) { it / 2 } +
                        fadeIn(MomentumMotion.effectsDefault())) togetherWith
                        (slideOutVertically(MomentumMotion.spatialDefault()) { -it / 2 } +
                            fadeOut(MomentumMotion.effectsDefault())) using
                        SizeTransform(clip = true)
                },
                label = "statValue",
            ) { text ->
                Text(text = text, style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
