package com.example.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.dp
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
  onTogglePanchang: () -> Unit,
  onSelectDate: (LocalDate) -> Unit,
  onOpenSettings: () -> Unit,
) {
  val isDark = isDarkThemeActive(uiState.settings.themePreference)

  val currentOnPreviousMonth by rememberUpdatedState(onPreviousMonth)
  val currentOnNextMonth by rememberUpdatedState(onNextMonth)

  Scaffold(
    modifier =
      Modifier.fillMaxSize().pointerInput(Unit) {
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          var totalDragX = 0f
          val dragStart =
            awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
              totalDragX += over
              change.consume()
            }
          if (dragStart != null) {
            horizontalDrag(dragStart.id) { change ->
              totalDragX += change.positionChange().x
              change.consume()
            }
            if (totalDragX > 85f) {
              currentOnPreviousMonth()
            } else if (totalDragX < -85f) {
              currentOnNextMonth()
            }
          }
        }
      },
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      CalendarTopBar(
        currentYearMonth = uiState.currentYearMonth,
        showPanchang = uiState.settings.showPanchangObservances,
        selectableYears = selectableYears,
        onSelectMonth = onSelectMonth,
        onSelectYear = onSelectYear,
        onTogglePanchang = onTogglePanchang,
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
        )
      }
      val detailsList: @Composable (Modifier) -> Unit = { paneModifier ->
        CalendarDetailsAndHolidaysList(
          currentYearMonth = uiState.currentYearMonth,
          today = uiState.today,
          selectedDate = uiState.selectedDate,
          selectedDayHolidays = uiState.holidaysByDate[uiState.selectedDate].orEmpty(),
          selectedPanchang = uiState.panchangByDate[uiState.selectedDate],
          showPanchang = uiState.settings.showPanchangObservances,
          monthHolidays = uiState.monthHolidays,
          isDark = isDark,
          onSelectDate = onSelectDate,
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
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          calendarCard()
          detailsList(Modifier.weight(1f))
        }
      }
    }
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
