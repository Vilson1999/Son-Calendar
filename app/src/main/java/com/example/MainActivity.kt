package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.CalendarScreen
import com.example.ui.CalendarViewModel
import com.example.ui.SettingsScreen
import com.example.ui.theme.UtsavCalendarTheme

class MainActivity : ComponentActivity() {

  private val viewModel: CalendarViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      UtsavCalendarTheme(themePreference = uiState.settings.themePreference) {
        if (uiState.isSettingsOpen) {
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
            onGoToToday = viewModel::goToToday,
            onSelectDate = viewModel::selectDate,
            onOpenSettings = viewModel::openSettings,
          )
        }
      }
    }
  }

  override fun onStop() {
    viewModel.saveStateBeforeExit()
    super.onStop()
  }
}
