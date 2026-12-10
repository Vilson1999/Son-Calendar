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
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

  private var monthLoadJob: Job? = null

  init {
    monthLoadJob =
      viewModelScope.launch {
      val savedSettings = settingsRepository.readSettings()
      val today = LocalDate.now()
      val initialYm = clampYearMonth(YearMonth.from(today))
      val initialSelected =
        if (YearMonth.from(today) == initialYm) today else initialYm.atDay(1)
      val (holidaysMap, panchangMap) = loadMonthData(initialYm, savedSettings)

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

  fun togglePanchang() {
    updateSettings { it.copy(showPanchangObservances = !it.showPanchangObservances) }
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
    _uiState.update { it.copy(settings = updatedSettings) }
    settingsRepository.saveSettings(updatedSettings)
    val ym = _uiState.value.currentYearMonth
    monthLoadJob?.cancel()
    monthLoadJob =
      viewModelScope.launch {
        val (updatedMap, updatedPanchang) = loadMonthData(ym, updatedSettings)
        _uiState.update { current ->
          if (current.currentYearMonth == ym && current.settings == updatedSettings) {
            current.copy(
              holidaysByDate = updatedMap,
              panchangByDate = updatedPanchang,
              monthHolidays = flattenSorted(updatedMap),
            )
          } else {
            current
          }
        }
      }
  }

  fun saveStateBeforeExit() {
    val state = _uiState.value
    if (!state.isInitialized) return
    settingsRepository.saveSettings(state.settings)
  }

  private fun navigateToYearMonth(
    targetYm: YearMonth,
    preferredDate: LocalDate? = null,
  ) {
    val clampedYm = clampYearMonth(targetYm)
    val today = LocalDate.now()
    val nextSelectedDate =
      preferredDate
        ?: if (YearMonth.from(today) == clampedYm) today else clampedYm.atDay(1)

    _uiState.update {
      it.copy(
        currentYearMonth = clampedYm,
        selectedDate = nextSelectedDate,
        today = today,
      )
    }

    val currentSettings = _uiState.value.settings
    monthLoadJob?.cancel()
    monthLoadJob =
      viewModelScope.launch {
        val (holidaysMap, panchangMap) = loadMonthData(clampedYm, currentSettings)
        _uiState.update { current ->
          if (current.currentYearMonth == clampedYm && current.settings == currentSettings) {
            current.copy(
              holidaysByDate = holidaysMap,
              panchangByDate = panchangMap,
              monthHolidays = flattenSorted(holidaysMap),
            )
          } else {
            current
          }
        }
      }
  }

  private suspend fun loadMonthData(
    ym: YearMonth,
    settings: CalendarSettings,
  ): Pair<Map<LocalDate, List<IndianHoliday>>, Map<LocalDate, PanchangDayInfo>> =
    withContext(Dispatchers.Default) {
      holidayRepository.getHolidaysForMonth(ym, settings) to
        holidayRepository.getPanchangForMonth(ym, settings.selectedState)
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
