package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.CalendarScreen
import com.example.ui.CalendarViewModel
import com.example.ui.SettingsScreen
import com.example.ui.SplashScreen
import com.example.ui.theme.UtsavCalendarTheme

class MainActivity : ComponentActivity() {

  private val viewModel: CalendarViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      splashScreen.setOnExitAnimationListener { splashScreenView ->
        splashScreenView.remove()
      }
    }
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      var showSplash by rememberSaveable { mutableStateOf(true) }

      UtsavCalendarTheme(themePreference = uiState.settings.themePreference) {
        Crossfade(
          targetState = showSplash,
          animationSpec = tween(durationMillis = 280),
          label = "SplashToHome",
        ) { splashActive ->
          if (splashActive) {
            SplashScreen(
              isDataReady = uiState.isInitialized,
              onFinished = { showSplash = false },
            )
          } else if (uiState.isSettingsOpen) {
            SettingsScreen(
              settings = uiState.settings,
              onUpdateSettings = viewModel::updateSettings,
              onBack = viewModel::closeSettings,
            )
          } else {
            CalendarScreen(
              uiState = uiState,
              selectableYears = viewModel.selectableYears,
              onSelectMonth = viewModel::selectMonth,
              onSelectYear = viewModel::selectYear,
              onPreviousMonth = viewModel::previousMonth,
              onNextMonth = viewModel::nextMonth,
              onTogglePanchang = viewModel::togglePanchang,
              onSelectDate = viewModel::selectDate,
              onOpenSettings = viewModel::openSettings,
            )
          }
        }
      }
    }
  }

  override fun onStop() {
    viewModel.saveStateBeforeExit()
    super.onStop()
  }
}
