package com.erenkang.momentum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.erenkang.momentum.data.AppSettings
import com.erenkang.momentum.data.ThemeMode
import com.erenkang.momentum.ui.HabitViewModel
import com.erenkang.momentum.ui.MomentumApp
import com.erenkang.momentum.ui.theme.LocalHapticsEnabled
import com.erenkang.momentum.ui.theme.MomentumTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: HabitViewModel = viewModel()
            val settingsState by viewModel.settings.collectAsStateWithLifecycle()
            val settings = settingsState ?: AppSettings()

            val darkTheme = when (settings.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK, ThemeMode.BLACK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            MomentumTheme(
                darkTheme = darkTheme,
                blackTheme = settings.themeMode == ThemeMode.BLACK,
                dynamicColor = settings.dynamicColor,
            ) {
                CompositionLocalProvider(LocalHapticsEnabled provides settings.hapticsEnabled) {
                    MomentumApp(viewModel)
                }
            }
        }
    }
}
