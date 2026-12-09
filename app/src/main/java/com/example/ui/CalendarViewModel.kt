package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.IndianHolidayRepository
import com.example.data.SettingsRepository
import com.example.model.CalendarSettings
import com.example.model.IndianHoliday
import com.example.model.PanchangDayInfo
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CalendarUiState(
  val currentYearMonth: YearMonth = YearMonth.now(),
  val selectedDate: LocalDate = LocalDate.now(),
  val today: LocalDate = LocalDate.now(),
  val holidaysByDate: Map<LocalDate, List<IndianHoliday>> = emptyMap(),
  val panchangByDate: Map<LocalDate, PanchangDayInfo> = emptyMap(),
  val monthHolidays: List<IndianHoliday> = emptyList(),
  val settings: CalendarSettings = CalendarSettings(),
  val isSettingsOpen: Boolean = false,
  val isInitialized: Boolean = false,
)

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

  companion object {
    const val MIN_YEAR = 1980
    const val MAX_YEAR = 2050
  }

  private val holidayRepository = IndianHolidayRepository(application.applicationContext)
  private val settingsRepository = SettingsRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(CalendarUiState())
  val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

  val selectableYears: List<Int> = (MIN_YEAR..MAX_YEAR).toList()

  init {
    viewModelScope.launch {
      val savedSettings = settingsRepository.settingsFlow.first()
      val today = LocalDate.now()
      val rawInitialYm =
        if (
          savedSettings.rememberLastMonth &&
            savedSettings.lastViewedYear != null &&
            savedSettings.lastViewedMonth != null
        ) {
          runCatching {
              YearMonth.of(savedSettings.lastViewedYear, savedSettings.lastViewedMonth)
            }
            .getOrDefault(YearMonth.from(today))
        } else {
          YearMonth.from(today)
        }
      val initialYm = clampYearMonth(rawInitialYm)

      val initialSelected =
        if (YearMonth.from(today) == initialYm) today else initialYm.atDay(1)
      val (holidaysMap, panchangMap) =
        withContext(Dispatchers.Default) {
          holidayRepository.getHolidaysForMonth(initialYm, savedSettings) to
            holidayRepository.getPanchangForMonth(initialYm, savedSettings.selectedState)
        }

      _uiState.value =
        CalendarUiState(
          currentYearMonth = initialYm,
          selectedDate = initialSelected,
          today = today,
          holidaysByDate = holidaysMap,
          panchangByDate = panchangMap,
          monthHolidays = flattenSorted(holidaysMap),
          settings = savedSettings,
          isInitialized = true,
        )
    }
  }

  fun selectMonth(monthNumber: Int) {
    val current = _uiState.value.currentYearMonth
    navigateToYearMonth(YearMonth.of(current.year, monthNumber.coerceIn(1, 12)))
  }

  fun selectYear(year: Int) {
    val current = _uiState.value.currentYearMonth
    navigateToYearMonth(YearMonth.of(year.coerceIn(MIN_YEAR, MAX_YEAR), current.monthValue))
  }

  fun previousMonth() {
    val prev = _uiState.value.currentYearMonth.minusMonths(1)
    if (prev.year >= MIN_YEAR) {
      navigateToYearMonth(prev)
    }
  }

  fun nextMonth() {
    val next = _uiState.value.currentYearMonth.plusMonths(1)
    if (next.year <= MAX_YEAR) {
      navigateToYearMonth(next)
    }
  }

  fun goToToday() {
    val today = LocalDate.now()
    val ym = clampYearMonth(YearMonth.from(today))
    val preferred = if (YearMonth.from(today) == ym) today else ym.atDay(1)
    navigateToYearMonth(ym, preferredDate = preferred)
  }

  fun selectDate(date: LocalDate) {
    _uiState.update { it.copy(selectedDate = date) }
  }

  fun openSettings() {
    _uiState.update { it.copy(isSettingsOpen = true) }
  }

  fun closeSettings() {
    _uiState.update { it.copy(isSettingsOpen = false) }
    saveStateBeforeExit()
  }

  fun updateSettings(transform: (CalendarSettings) -> CalendarSettings) {
    val updatedSettings = transform(_uiState.value.settings)
    val ym = _uiState.value.currentYearMonth
    viewModelScope.launch {
      val (updatedMap, updatedPanchang) =
        withContext(Dispatchers.Default) {
          holidayRepository.getHolidaysForMonth(ym, updatedSettings) to
            holidayRepository.getPanchangForMonth(ym, updatedSettings.selectedState)
        }
      _uiState.update {
        it.copy(
          settings = updatedSettings,
          holidaysByDate = updatedMap,
          panchangByDate = updatedPanchang,
          monthHolidays = flattenSorted(updatedMap),
        )
      }
      settingsRepository.saveSettings(
        updatedSettings.copy(lastViewedYear = ym.year, lastViewedMonth = ym.monthValue)
      )
    }
  }

  fun saveStateBeforeExit() {
    val state = _uiState.value
    if (!state.isInitialized) return
    val ym = state.currentYearMonth
    viewModelScope.launch(NonCancellable) {
      settingsRepository.saveSettings(
        state.settings.copy(lastViewedYear = ym.year, lastViewedMonth = ym.monthValue)
      )
    }
  }

  private fun navigateToYearMonth(
    targetYm: YearMonth,
    preferredDate: LocalDate? = null,
  ) {
    val clampedYm = clampYearMonth(targetYm)
    val state = _uiState.value
    val today = LocalDate.now()
    val nextSelectedDate =
      preferredDate
        ?: when {
          YearMonth.from(today) == clampedYm -> today
          else -> clampedYm.atDay(1)
        }

    viewModelScope.launch {
      val (holidaysMap, panchangMap) =
        withContext(Dispatchers.Default) {
          holidayRepository.getHolidaysForMonth(clampedYm, state.settings) to
            holidayRepository.getPanchangForMonth(clampedYm, state.settings.selectedState)
        }
      _uiState.update {
        it.copy(
          currentYearMonth = clampedYm,
          selectedDate = nextSelectedDate,
          today = today,
          holidaysByDate = holidaysMap,
          panchangByDate = panchangMap,
          monthHolidays = flattenSorted(holidaysMap),
        )
      }
      settingsRepository.saveLastViewedMonth(clampedYm.year, clampedYm.monthValue)
    }
  }

  private fun clampYearMonth(ym: YearMonth): YearMonth =
    when {
      ym.year < MIN_YEAR -> YearMonth.of(MIN_YEAR, 1)
      ym.year > MAX_YEAR -> YearMonth.of(MAX_YEAR, 12)
      else -> ym
    }

  private fun flattenSorted(map: Map<LocalDate, List<IndianHoliday>>): List<IndianHoliday> =
    map.values.flatten().sortedWith(compareBy<IndianHoliday> { it.date }.thenBy { it.category.priority })
}
