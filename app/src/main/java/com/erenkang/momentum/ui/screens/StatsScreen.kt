package com.erenkang.momentum.ui.screens

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erenkang.momentum.R
import com.erenkang.momentum.data.Habit
import com.erenkang.momentum.ui.rememberToday
import com.erenkang.momentum.ui.theme.MomentumMotion
import com.erenkang.momentum.util.bestStreak
import com.erenkang.momentum.util.currentStreak
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private data class BadgeSpec(val emoji: String, val title: String, val unlocked: Boolean)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StatsScreen(habits: List<Habit>, onBack: () -> Unit) {
    val today = rememberToday()
    val context = LocalContext.current
    val locale = Locale.getDefault()

    val totalCompletions = habits.sumOf { it.completions.size }
    val longestEver = habits.maxOfOrNull { bestStreak(it.completions) } ?: 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.stats)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val text = context.getString(
                                R.string.share_stats,
                                habits.size,
                                longestEver,
                                totalCompletions,
                            )
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(send, null))
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.share),
                        )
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
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HeroTile(
                    emoji = "✅",
                    value = totalCompletions.toString(),
                    label = stringResource(R.string.total_all),
                    modifier = Modifier.weight(1f),
                )
                HeroTile(
                    emoji = "🏆",
                    value = longestEver.toString(),
                    label = stringResource(R.string.longest_ever),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(16.dp))

            ChartCard(title = stringResource(R.string.last_7_days)) {
                val values = remember(habits, today) { last7Fractions(habits, today) }
                val labels = remember(today, locale) {
                    (6 downTo 0).map { offset ->
                        LocalDate.ofEpochDay(today - offset).dayOfWeek
                            .getDisplayName(TextStyle.NARROW, locale)
                    }
                }
                val valueLabels = List(values.size) { index ->
                    if (index == values.lastIndex) {
                        stringResource(R.string.rate_value, (values[index] * 100).roundToInt())
                    } else {
                        null
                    }
                }
                BarChart(
                    values = values,
                    labels = labels,
                    valueLabels = valueLabels,
                    highlightIndex = values.lastIndex,
                )
            }

            Spacer(Modifier.height(16.dp))

            ChartCard(title = stringResource(R.string.by_weekday)) {
                val values = remember(habits, today) { weekdayRates(habits, today) }
                val labels = remember(locale) {
                    DayOfWeek.entries.map { it.getDisplayName(TextStyle.NARROW, locale) }
                }
                val bestIndex = remember(values) {
                    values.withIndex().filter { it.value > 0f }.maxByOrNull { it.value }?.index
                }
                val valueLabels = List(values.size) { index ->
                    if (index == bestIndex) {
                        stringResource(R.string.rate_value, (values[index] * 100).roundToInt())
                    } else {
                        null
                    }
                }
                BarChart(
                    values = values,
                    labels = labels,
                    valueLabels = valueLabels,
                    highlightIndex = bestIndex,
                )
            }

            Spacer(Modifier.height(16.dp))

            if (habits.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.top_streaks),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(6.dp))
                        habits
                            .sortedByDescending { currentStreak(it.completions, today) }
                            .take(3)
                            .forEach { habit ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(text = habit.emoji, fontSize = 18.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = habit.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "🔥 ${currentStreak(habit.completions, today)}",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                            }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.badges),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    val badges = listOf(
                        BadgeSpec("🌱", stringResource(R.string.badge_first_habit), habits.isNotEmpty()),
                        BadgeSpec("✅", stringResource(R.string.badge_first_done), totalCompletions >= 1),
                        BadgeSpec("🔥", stringResource(R.string.streak_days, 3), longestEver >= 3),
                        BadgeSpec("⚡", stringResource(R.string.streak_days, 7), longestEver >= 7),
                        BadgeSpec("🚀", stringResource(R.string.streak_days, 14), longestEver >= 14),
                        BadgeSpec("🌟", stringResource(R.string.streak_days, 30), longestEver >= 30),
                        BadgeSpec("👑", stringResource(R.string.streak_days, 100), longestEver >= 100),
                        BadgeSpec("💯", stringResource(R.string.badge_completions, 100), totalCompletions >= 100),
                        BadgeSpec("🏔️", stringResource(R.string.badge_completions, 500), totalCompletions >= 500),
                        BadgeSpec("🎨", stringResource(R.string.badge_habits, 5), habits.size >= 5),
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        badges.forEach { BadgeItem(it) }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun HeroTile(emoji: String, value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text = emoji, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun ChartCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

/**
 * Single-series bar chart. One hue for the whole series (magnitude job);
 * the highlighted bar is full-strength, the rest are muted steps of the
 * same hue. Only the highlighted bar carries a direct value label.
 */
@Composable
private fun BarChart(
    values: List<Float>,
    labels: List<String>,
    valueLabels: List<String?>,
    highlightIndex: Int?,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            values.forEachIndexed { index, raw ->
                val value = raw.coerceIn(0f, 1f)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    valueLabels.getOrNull(index)?.let { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    val animated by animateFloatAsState(
                        targetValue = value,
                        animationSpec = MomentumMotion.spatialSlow(),
                        label = "barHeight",
                    )
                    val barColor = when {
                        value <= 0f -> MaterialTheme.colorScheme.outlineVariant
                        index == highlightIndex -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    }
                    Box(
                        modifier = Modifier
                            .widthIn(max = 26.dp)
                            .fillMaxWidth()
                            .height((104.dp * animated.coerceIn(0f, 1f)).coerceAtLeast(3.dp))
                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                            .background(barColor),
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            labels.forEachIndexed { index, label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (index == highlightIndex) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun BadgeItem(spec: BadgeSpec) {
    Column(
        modifier = Modifier.width(72.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    if (spec.unlocked) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = spec.emoji,
                fontSize = 22.sp,
                modifier = Modifier.alpha(if (spec.unlocked) 1f else 0.35f),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = spec.title,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
        )
    }
}

private fun last7Fractions(habits: List<Habit>, today: Long): List<Float> =
    (6 downTo 0).map { offset ->
        val day = today - offset
        val tracked = habits.count { day >= it.createdAtEpochDay }
        if (tracked == 0) 0f else habits.count { it.isDoneOn(day) }.toFloat() / tracked
    }

/** All-time (capped at one year) completion rate per weekday, Monday first. */
private fun weekdayRates(habits: List<Habit>, today: Long): List<Float> {
    val done = IntArray(7)
    val tracked = IntArray(7)
    habits.forEach { habit ->
        var day = maxOf(habit.createdAtEpochDay, today - 364)
        while (day <= today) {
            val index = LocalDate.ofEpochDay(day).dayOfWeek.value - 1
            tracked[index]++
            if (habit.isDoneOn(day)) done[index]++
            day++
        }
    }
    return (0..6).map { if (tracked[it] == 0) 0f else done[it].toFloat() / tracked[it] }
}
