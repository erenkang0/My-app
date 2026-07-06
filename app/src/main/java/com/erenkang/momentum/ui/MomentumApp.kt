package com.erenkang.momentum.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.erenkang.momentum.ui.screens.DetailScreen
import com.erenkang.momentum.ui.screens.HomeScreen
import com.erenkang.momentum.ui.theme.MomentumMotion
import java.time.LocalDate

@Composable
fun MomentumApp(viewModel: HabitViewModel = viewModel()) {
    val navController = rememberNavController()
    val habits by viewModel.habits.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "home",
        // Shared-axis X with M3 Expressive physics: spatial springs move the
        // screens, effect springs handle the crossfade.
        enterTransition = {
            slideInHorizontally(MomentumMotion.spatialDefault()) { it / 3 } +
                fadeIn(MomentumMotion.effectsSlow())
        },
        exitTransition = {
            slideOutHorizontally(MomentumMotion.spatialDefault()) { -it / 3 } +
                fadeOut(MomentumMotion.effectsSlow())
        },
        popEnterTransition = {
            slideInHorizontally(MomentumMotion.spatialDefault()) { -it / 3 } +
                fadeIn(MomentumMotion.effectsSlow())
        },
        popExitTransition = {
            slideOutHorizontally(MomentumMotion.spatialDefault()) { it / 3 } +
                fadeOut(MomentumMotion.effectsSlow())
        },
    ) {
        composable("home") {
            HomeScreen(
                habits = habits,
                onToggle = viewModel::toggleCompletion,
                onHabitClick = { id -> navController.navigate("habit/$id") },
                onAdd = viewModel::addHabit,
                onExportData = viewModel::exportJson,
                onImportData = viewModel::importJson,
            )
        }
        composable("habit/{habitId}") { entry ->
            val habitId = entry.arguments?.getString("habitId")
            DetailScreen(
                habit = habits?.firstOrNull { it.id == habitId },
                onBack = { navController.popBackStack() },
                onToggle = { day -> habitId?.let { viewModel.toggleCompletion(it, day) } },
                onUpdate = { name, emoji, color ->
                    habitId?.let { viewModel.updateHabit(it, name, emoji, color) }
                },
                onDelete = { habitId?.let { viewModel.deleteHabit(it) } },
            )
        }
    }
}

/** Today's epoch day, refreshed when the app comes back to the foreground. */
@Composable
fun rememberToday(): Long {
    val lifecycleOwner = LocalLifecycleOwner.current
    var today by remember { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                today = LocalDate.now().toEpochDay()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return today
}
