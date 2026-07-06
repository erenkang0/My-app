package com.erenkang.momentum.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erenkang.momentum.R
import com.erenkang.momentum.data.Habit
import com.erenkang.momentum.ui.theme.HabitColors
import com.erenkang.momentum.ui.theme.MomentumMotion
import com.erenkang.momentum.ui.theme.rememberHaptics

/** Curated icon choices; broad enough to cover most habits. */
private val HabitEmojis = listOf(
    "💪", "🏃", "🚶", "🏋️", "🧘", "🚴", "💧", "🥗", "🍎", "😴",
    "📚", "✍️", "🧠", "💻", "🎨", "🎸", "🎯", "⏰", "🧹", "🌱",
    "☀️", "🙏", "💰", "📵", "🚭", "🦷", "💊", "🐕", "🔥", "✨",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditHabitSheet(
    initial: Habit?,
    onDismiss: () -> Unit,
    onSave: (name: String, emoji: String, colorIndex: Int, weeklyTarget: Int, note: String) -> Unit,
) {
    val haptic = rememberHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var emoji by remember { mutableStateOf(initial?.emoji ?: HabitEmojis.first()) }
    var colorIndex by remember { mutableIntStateOf(initial?.colorIndex ?: 0) }
    var weeklyTarget by remember { mutableIntStateOf(initial?.weeklyTarget ?: 7) }
    var note by remember { mutableStateOf(initial?.note ?: "") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
                .imePadding(),
        ) {
            Text(
                text = stringResource(
                    if (initial == null) R.string.add_habit else R.string.edit_habit,
                ),
                style = MaterialTheme.typography.titleLarge,
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.habit_name)) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.note_hint)) },
                minLines = 2,
                maxLines = 3,
                shape = MaterialTheme.shapes.medium,
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.emoji),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HabitEmojis.forEach { candidate ->
                    EmojiCell(
                        emoji = candidate,
                        selected = candidate == emoji,
                        onSelect = {
                            haptic(HapticFeedbackType.SegmentTick)
                            emoji = candidate
                        },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.color),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HabitColors.forEachIndexed { index, color ->
                    ColorCell(
                        color = color,
                        selected = index == colorIndex,
                        onSelect = {
                            haptic(HapticFeedbackType.SegmentTick)
                            colorIndex = index
                        },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.weekly_goal),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                (1..7).forEach { target ->
                    TargetCell(
                        value = target,
                        selected = target == weeklyTarget,
                        onSelect = {
                            haptic(HapticFeedbackType.SegmentTick)
                            weeklyTarget = target
                        },
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = {
                    haptic(HapticFeedbackType.Confirm)
                    onSave(name, emoji, colorIndex, weeklyTarget, note)
                },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = MaterialTheme.shapes.large,
            ) {
                Text(
                    text = stringResource(R.string.save),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun EmojiCell(emoji: String, selected: Boolean, onSelect: () -> Unit) {
    // Spatial pop on select; effect springs for the surface and outline.
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = MomentumMotion.spatialBouncy(),
        label = "emojiScale",
    )
    val background by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = MomentumMotion.effectsDefault(),
        label = "emojiBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = MomentumMotion.effectsDefault(),
        label = "emojiBorder",
    )
    Box(
        modifier = Modifier
            .size(44.dp)
            .scale(scale)
            .clip(MaterialTheme.shapes.small)
            .background(background)
            .border(2.dp, borderColor, MaterialTheme.shapes.small)
            .clickable(onClick = onSelect),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = emoji, fontSize = 20.sp)
    }
}

@Composable
private fun ColorCell(color: Color, selected: Boolean, onSelect: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = MomentumMotion.spatialBouncy(),
        label = "colorScale",
    )
    Box(
        modifier = Modifier
            .size(38.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onSelect),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = selected,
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

@Composable
private fun TargetCell(value: Int, selected: Boolean, onSelect: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.1f else 1f,
        animationSpec = MomentumMotion.spatialBouncy(),
        label = "targetScale",
    )
    val background by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = MomentumMotion.effectsDefault(),
        label = "targetBackground",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = MomentumMotion.effectsDefault(),
        label = "targetText",
    )
    Box(
        modifier = Modifier
            .size(40.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onSelect),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleSmall,
            color = textColor,
        )
    }
}
