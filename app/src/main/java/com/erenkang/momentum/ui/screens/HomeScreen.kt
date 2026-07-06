package com.erenkang.momentum.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erenkang.momentum.R
import com.erenkang.momentum.data.Habit
import com.erenkang.momentum.ui.components.ConfettiOverlay
import com.erenkang.momentum.ui.components.HabitCard
import com.erenkang.momentum.ui.components.ProgressRing
import com.erenkang.momentum.ui.rememberToday
import com.erenkang.momentum.ui.theme.MomentumMotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    habits: List<Habit>?,
    onToggle: (id: String, epochDay: Long) -> Unit,
    onHabitClick: (id: String) -> Unit,
    onAdd: (name: String, emoji: String, colorIndex: Int) -> Unit,
    onExportData: () -> String?,
    onImportData: (String) -> Boolean,
) {
    val today = rememberToday()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddSheet by remember { mutableStateOf(false) }

    // --- Backup: system file picker based export/import -----------------
    var pendingExport by remember { mutableStateOf<String?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val payload = pendingExport
        pendingExport = null
        if (uri != null && payload != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(payload.toByteArray())
                            true
                        } ?: false
                    }.getOrDefault(false)
                }
                snackbarHostState.showSnackbar(
                    context.getString(if (ok) R.string.export_done else R.string.export_failed),
                )
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val content = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            stream.readBytes().decodeToString()
                        }
                    }.getOrNull()
                }
                val ok = content != null && onImportData(content)
                snackbarHostState.showSnackbar(
                    context.getString(if (ok) R.string.import_done else R.string.import_failed),
                )
            }
        }
    }

    // --- Celebration: confetti + hero haptic when the day is completed --
    val done = habits?.count { it.isDoneOn(today) } ?: 0
    val total = habits?.size ?: 0
    val allDone = total > 0 && done == total
    var celebration by remember { mutableIntStateOf(0) }
    var wasAllDone by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(allDone, habits == null) {
        if (habits == null) return@LaunchedEffect
        if (wasAllDone == false && allDone) {
            celebration++
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        }
        wasAllDone = allDone
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        showAddSheet = true
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.add_habit),
                    )
                }
            },
        ) { padding ->
            val onExportClick: () -> Unit = {
                val payload = onExportData()
                if (payload == null) {
                    scope.launch {
                        snackbarHostState.showSnackbar(context.getString(R.string.export_failed))
                    }
                } else {
                    pendingExport = payload
                    exportLauncher.launch("momentum-yedek-${LocalDate.ofEpochDay(today)}.json")
                }
            }
            val onImportClick: () -> Unit = {
                importLauncher.launch(
                    arrayOf("application/json", "text/plain", "application/octet-stream"),
                )
            }

            when {
                // First disk read still in flight; the splash just ended, so
                // showing nothing for a frame or two beats a spinner flash.
                habits == null -> Unit

                habits.isEmpty() -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 20.dp),
                ) {
                    HomeHeader(
                        habits = habits,
                        today = today,
                        onExportClick = onExportClick,
                        onImportClick = onImportClick,
                    )
                    EmptyState(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = padding.calculateTopPadding() + 8.dp,
                        bottom = padding.calculateBottomPadding() + 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "header") {
                        HomeHeader(
                            habits = habits,
                            today = today,
                            onExportClick = onExportClick,
                            onImportClick = onImportClick,
                        )
                    }
                    items(habits, key = { it.id }) { habit ->
                        HabitCard(
                            habit = habit,
                            today = today,
                            onClick = { onHabitClick(habit.id) },
                            onToggleToday = { onToggle(habit.id, today) },
                            modifier = Modifier.animateItem(
                                placementSpec = MomentumMotion.spatialDefault(),
                            ),
                        )
                    }
                }
            }
        }

        ConfettiOverlay(
            burstKey = celebration,
            modifier = Modifier.matchParentSize(),
        )
    }

    if (showAddSheet) {
        EditHabitSheet(
            initial = null,
            onDismiss = { showAddSheet = false },
            onSave = { name, emoji, colorIndex ->
                onAdd(name, emoji, colorIndex)
                showAddSheet = false
            },
        )
    }
}

@Composable
private fun HomeHeader(
    habits: List<Habit>,
    today: Long,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
) {
    val locale = Locale.getDefault()
    val dateText = remember(today, locale) {
        LocalDate.ofEpochDay(today)
            .format(DateTimeFormatter.ofPattern("d MMMM, EEEE", locale))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }
    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> stringResource(R.string.greeting_morning)
        in 12..17 -> stringResource(R.string.greeting_afternoon)
        in 18..22 -> stringResource(R.string.greeting_evening)
        else -> stringResource(R.string.greeting_night)
    }
    var menuOpen by remember { mutableStateOf(false) }

    Column {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.more_options),
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.export_data)) },
                        onClick = {
                            menuOpen = false
                            onExportClick()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.import_data)) },
                        onClick = {
                            menuOpen = false
                            onImportClick()
                        },
                    )
                }
            }
        }
        if (habits.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            DailySummaryCard(habits = habits, today = today)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DailySummaryCard(habits: List<Habit>, today: Long) {
    val done = habits.count { it.isDoneOn(today) }
    val total = habits.size
    val fraction = if (total == 0) 0f else done.toFloat() / total

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                ProgressRing(
                    progress = fraction,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxSize(),
                )
                // Completed count rolls vertically as it changes.
                AnimatedContent(
                    targetState = done,
                    transitionSpec = {
                        val direction = if (targetState > initialState) 1 else -1
                        (slideInVertically(MomentumMotion.spatialDefault()) { direction * it } +
                            fadeIn(MomentumMotion.effectsDefault())) togetherWith
                            (slideOutVertically(MomentumMotion.spatialDefault()) { -direction * it } +
                                fadeOut(MomentumMotion.effectsDefault())) using
                            SizeTransform(clip = true)
                    },
                    label = "doneCount",
                ) { value ->
                    Text(
                        text = "$value/$total",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            Spacer(Modifier.width(20.dp))

            Column {
                Text(
                    text = stringResource(R.string.today),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.height(2.dp))
                val message = when {
                    total > 0 && done == total -> stringResource(R.string.summary_all_done)
                    done > 0 -> stringResource(R.string.summary_in_progress)
                    else -> stringResource(R.string.summary_none_done)
                }
                AnimatedContent(
                    targetState = message,
                    transitionSpec = {
                        fadeIn(MomentumMotion.effectsSlow()) togetherWith
                            fadeOut(MomentumMotion.effectsSlow())
                    },
                    label = "summaryMessage",
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    // A slow, breathing float; deliberately a tween because an endless
    // spring has no resting state to spring toward.
    val infinite = rememberInfiniteTransition(label = "emptyFloat")
    val offsetY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "emptyFloatY",
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "🌱",
            fontSize = 56.sp,
            modifier = Modifier.graphicsLayer { translationY = offsetY.dp.toPx() },
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.empty_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Spacer(Modifier.height(48.dp))
    }
}
