package com.erenkang.momentum.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erenkang.momentum.R
import com.erenkang.momentum.data.AppSettings
import com.erenkang.momentum.data.Habit
import com.erenkang.momentum.data.SortMode
import com.erenkang.momentum.ui.components.ConfettiOverlay
import com.erenkang.momentum.ui.components.HabitCard
import com.erenkang.momentum.ui.components.ProgressRing
import com.erenkang.momentum.ui.rememberToday
import com.erenkang.momentum.ui.theme.MomentumMotion
import com.erenkang.momentum.ui.theme.rememberHaptics
import com.erenkang.momentum.util.currentStreak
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
    settings: AppSettings,
    recentlyDeleted: Habit?,
    onToggle: (id: String, epochDay: Long) -> Unit,
    onHabitClick: (id: String) -> Unit,
    onAdd: (name: String, emoji: String, colorIndex: Int, weeklyTarget: Int, note: String) -> Unit,
    onExportJson: () -> String?,
    onExportCsv: () -> String?,
    onImportData: (String) -> Boolean,
    onSortChange: (SortMode) -> Unit,
    onStatsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onUndoDelete: () -> Unit,
    onUndoConsumed: () -> Unit,
) {
    val today = rememberToday()
    val haptic = rememberHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddSheet by remember { mutableStateOf(false) }
    var searchActive by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var archiveExpanded by remember { mutableStateOf(false) }

    // --- Backup: system file picker based export/import -----------------
    var pendingJson by remember { mutableStateOf<String?>(null) }
    val jsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val payload = pendingJson
        pendingJson = null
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
    var pendingCsv by remember { mutableStateOf<String?>(null) }
    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        val payload = pendingCsv
        pendingCsv = null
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

    // --- Delete undo -----------------------------------------------------
    LaunchedEffect(recentlyDeleted) {
        val habit = recentlyDeleted ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = context.getString(R.string.deleted_habit, habit.name),
            actionLabel = context.getString(R.string.undo),
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed) onUndoDelete() else onUndoConsumed()
    }

    // --- Celebration: confetti + hero haptic when the day is completed --
    val active = habits.orEmpty().filterNot { it.archived }
    val done = active.count { it.isDoneOn(today) }
    val total = active.size
    val allDone = total > 0 && done == total
    var celebration by remember { mutableIntStateOf(0) }
    var wasAllDone by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(allDone, habits == null) {
        if (habits == null) return@LaunchedEffect
        if (wasAllDone == false && allDone) {
            celebration++
            haptic(HapticFeedbackType.Confirm)
        }
        wasAllDone = allDone
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        haptic(HapticFeedbackType.ContextClick)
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
            val onExportJsonClick: () -> Unit = {
                val payload = onExportJson()
                if (payload == null) {
                    scope.launch {
                        snackbarHostState.showSnackbar(context.getString(R.string.export_failed))
                    }
                } else {
                    pendingJson = payload
                    jsonLauncher.launch("momentum-yedek-${LocalDate.ofEpochDay(today)}.json")
                }
            }
            val onExportCsvClick: () -> Unit = {
                val payload = onExportCsv()
                if (payload == null) {
                    scope.launch {
                        snackbarHostState.showSnackbar(context.getString(R.string.export_failed))
                    }
                } else {
                    pendingCsv = payload
                    csvLauncher.launch("momentum-veriler-${LocalDate.ofEpochDay(today)}.csv")
                }
            }
            val onImportClick: () -> Unit = {
                importLauncher.launch(
                    arrayOf("application/json", "text/plain", "application/octet-stream", "text/csv"),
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
                        activeHabits = active,
                        today = today,
                        sortMode = settings.sortMode,
                        onSortChange = onSortChange,
                        onSearchToggle = {
                            searchActive = !searchActive
                            if (!searchActive) query = ""
                        },
                        onStatsClick = onStatsClick,
                        onSettingsClick = onSettingsClick,
                        onExportJsonClick = onExportJsonClick,
                        onExportCsvClick = onExportCsvClick,
                        onImportClick = onImportClick,
                    )
                    EmptyState(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }

                else -> {
                    val locale = Locale.getDefault()
                    val sorted = when (settings.sortMode) {
                        SortMode.CREATED -> active
                        SortMode.NAME -> active.sortedBy { it.name.lowercase(locale) }
                        SortMode.STREAK -> active.sortedByDescending {
                            currentStreak(it.completions, today)
                        }
                    }
                    val trimmedQuery = query.trim()
                    val visible = if (trimmedQuery.isEmpty()) {
                        sorted
                    } else {
                        sorted.filter { it.name.contains(trimmedQuery, ignoreCase = true) }
                    }
                    val archived = habits.filter { it.archived }.let { list ->
                        if (trimmedQuery.isEmpty()) {
                            list
                        } else {
                            list.filter { it.name.contains(trimmedQuery, ignoreCase = true) }
                        }
                    }

                    LazyColumn(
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
                                activeHabits = active,
                                today = today,
                                sortMode = settings.sortMode,
                                onSortChange = onSortChange,
                                onSearchToggle = {
                                    searchActive = !searchActive
                                    if (!searchActive) query = ""
                                },
                                onStatsClick = onStatsClick,
                                onSettingsClick = onSettingsClick,
                                onExportJsonClick = onExportJsonClick,
                                onExportCsvClick = onExportCsvClick,
                                onImportClick = onImportClick,
                            )
                        }
                        if (searchActive) {
                            item(key = "search") {
                                OutlinedTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text(stringResource(R.string.search_habits)) },
                                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.medium,
                                )
                            }
                        }
                        if (visible.isEmpty() && trimmedQuery.isNotEmpty()) {
                            item(key = "no-results") {
                                Text(
                                    text = stringResource(R.string.no_results),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        items(visible, key = { it.id }) { habit ->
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
                        if (archived.isNotEmpty()) {
                            item(key = "archive-header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { archiveExpanded = !archiveExpanded }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.archived_section,
                                            archived.size,
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                    )
                                    val rotation by animateFloatAsState(
                                        targetValue = if (archiveExpanded) 180f else 0f,
                                        animationSpec = MomentumMotion.spatialDefault(),
                                        label = "archiveChevron",
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.rotate(rotation),
                                    )
                                }
                            }
                            if (archiveExpanded) {
                                items(archived, key = { "arch-${it.id}" }) { habit ->
                                    HabitCard(
                                        habit = habit,
                                        today = today,
                                        onClick = { onHabitClick(habit.id) },
                                        onToggleToday = {},
                                        showCheck = false,
                                        modifier = Modifier
                                            .alpha(0.72f)
                                            .animateItem(
                                                placementSpec = MomentumMotion.spatialDefault(),
                                            ),
                                    )
                                }
                            }
                        }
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
            onSave = { name, emoji, colorIndex, weeklyTarget, note ->
                onAdd(name, emoji, colorIndex, weeklyTarget, note)
                showAddSheet = false
            },
        )
    }
}

@Composable
private fun HomeHeader(
    activeHabits: List<Habit>,
    today: Long,
    sortMode: SortMode,
    onSortChange: (SortMode) -> Unit,
    onSearchToggle: () -> Unit,
    onStatsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onExportJsonClick: () -> Unit,
    onExportCsvClick: () -> Unit,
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
            IconButton(onClick = onSearchToggle) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.search),
                )
            }
            IconButton(onClick = onStatsClick) {
                Text(text = "📊", fontSize = 18.sp)
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.more_options),
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    SortMenuItem(
                        label = stringResource(R.string.sort_created),
                        selected = sortMode == SortMode.CREATED,
                        onClick = { menuOpen = false; onSortChange(SortMode.CREATED) },
                    )
                    SortMenuItem(
                        label = stringResource(R.string.sort_name),
                        selected = sortMode == SortMode.NAME,
                        onClick = { menuOpen = false; onSortChange(SortMode.NAME) },
                    )
                    SortMenuItem(
                        label = stringResource(R.string.sort_streak),
                        selected = sortMode == SortMode.STREAK,
                        onClick = { menuOpen = false; onSortChange(SortMode.STREAK) },
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.export_data)) },
                        onClick = {
                            menuOpen = false
                            onExportJsonClick()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.export_csv)) },
                        onClick = {
                            menuOpen = false
                            onExportCsvClick()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.import_data)) },
                        onClick = {
                            menuOpen = false
                            onImportClick()
                        },
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.settings)) },
                        onClick = {
                            menuOpen = false
                            onSettingsClick()
                        },
                    )
                }
            }
        }
        if (activeHabits.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            DailySummaryCard(habits = activeHabits, today = today)
            Spacer(Modifier.height(10.dp))
            val quotes = stringArrayResource(R.array.quotes)
            if (quotes.isNotEmpty()) {
                Text(
                    text = "“${quotes[(today % quotes.size).toInt()]}”",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SortMenuItem(label: String, selected: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label) },
        onClick = onClick,
        trailingIcon = {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        },
    )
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
