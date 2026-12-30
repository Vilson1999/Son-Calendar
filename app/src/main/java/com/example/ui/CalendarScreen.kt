package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.LunarSystem
import com.example.ui.theme.isDarkThemeActive
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(
  uiState: CalendarUiState,
  selectableYears: List<Int>,
  onSelectMonth: (Int) -> Unit,
  onSelectYear: (Int) -> Unit,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onSelectDate: (LocalDate) -> Unit,
  onOpenSettings: () -> Unit,
) {
  val isDark = isDarkThemeActive(uiState.settings.themePreference)
  val activeLunarSystem =
    if (uiState.settings.showAllIndia) LunarSystem.PURNIMANTA
    else uiState.settings.selectedState.lunarSystem
  var showHinduMonthsSheet by remember { mutableStateOf(false) }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      CalendarTopBar(
        currentYearMonth = uiState.currentYearMonth,
        selectableYears = selectableYears,
        onSelectMonth = onSelectMonth,
        onSelectYear = onSelectYear,
        onOpenHinduMonths = { showHinduMonthsSheet = true },
        onOpenSettings = onOpenSettings,
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 14.dp)
    ) {
      val isWideLayout = maxWidth >= 700.dp
      val calendarCard: @Composable () -> Unit = {
        SingleMonthCalendarCard(
          yearMonth = uiState.currentYearMonth,
          selectedDate = uiState.selectedDate,
          today = uiState.today,
          holidaysByDate = uiState.holidaysByDate,
          settings = uiState.settings,
          isDark = isDark,
          onSelectDate = onSelectDate,
          onPreviousMonth = onPreviousMonth,
          onNextMonth = onNextMonth,
        )
      }
      val detailsList: @Composable (Modifier) -> Unit = { paneModifier ->
        CalendarDetailsAndHolidaysList(
          currentYearMonth = uiState.currentYearMonth,
          today = uiState.today,
          selectedDate = uiState.selectedDate,
          selectedDayHolidays = uiState.holidaysByDate[uiState.selectedDate].orEmpty(),
          monthHolidays = uiState.monthHolidays,
          lunarSystem = activeLunarSystem,
          isDark = isDark,
          onSelectDate = onSelectDate,
          onOpenHinduMonths = { showHinduMonthsSheet = true },
          modifier = paneModifier,
        )
      }

      if (isWideLayout) {
        Row(
          modifier = Modifier.fillMaxSize().padding(bottom = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(
            modifier = Modifier.weight(1.15f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            calendarCard()
          }
          detailsList(Modifier.weight(0.95f).fillMaxHeight())
        }
      } else {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          calendarCard()
          detailsList(Modifier.weight(1f))
        }
      }
    }
  }

  if (showHinduMonthsSheet) {
    HinduMonthsSheet(
      year = uiState.currentYearMonth.year,
      today = uiState.today,
      lunarSystem = activeLunarSystem,
      onJumpToMonth = { ym ->
        onSelectYear(ym.year)
        onSelectMonth(ym.monthValue)
      },
      onDismiss = { showHinduMonthsSheet = false },
    )
  }
}

/**
 * Returns the index of the first date group on or after [today] when viewing the current month,
 * the last (most recent previous) date group if no upcoming observances remain in the month,
 * or 0 when viewing another month or when the list is empty.
 */
internal fun firstUpcomingHolidayGroupIndex(
  currentYearMonth: YearMonth,
  today: LocalDate,
  groupedDates: List<LocalDate>,
): Int {
  if (currentYearMonth != YearMonth.from(today) || groupedDates.isEmpty()) return 0
  val upcomingIndex = groupedDates.indexOfFirst { !it.isBefore(today) }
  return if (upcomingIndex >= 0) upcomingIndex else groupedDates.lastIndex
}
