package com.example.data

import android.content.Context
import com.example.model.CalendarSettings
import com.example.model.ColorIntensity
import com.example.model.IndiaState
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {

  private object Keys {
    const val PREFS_NAME = "utsav_calendar_prefs"
    const val THEME_PREFERENCE = "theme_preference"
    const val COLOR_INTENSITY = "color_intensity"
    const val SELECTED_STATE = "selected_state"
    const val SHOW_PANCHANG = "show_panchang_observances"
    const val LAST_VIEWED_YEAR = "last_viewed_year"
    const val LAST_VIEWED_MONTH = "last_viewed_month"
    const val FOLDER_STATE_AREA_OPEN = "folder_state_area_open"
    const val FOLDER_APPEARANCE_OPEN = "folder_appearance_open"
    const val FOLDER_ABOUT_OPEN = "folder_about_open"
  }

  private val prefs = context.getSharedPreferences(Keys.PREFS_NAME, Context.MODE_PRIVATE)
  private val _settingsFlow = MutableStateFlow(readSettings())
  val settingsFlow: Flow<CalendarSettings> = _settingsFlow.asStateFlow()

  private fun readSettings(): CalendarSettings {
    val savedYear =
      if (prefs.contains(Keys.LAST_VIEWED_YEAR)) prefs.getInt(Keys.LAST_VIEWED_YEAR, 0) else null
    val savedMonth =
      if (prefs.contains(Keys.LAST_VIEWED_MONTH)) prefs.getInt(Keys.LAST_VIEWED_MONTH, 0) else null

    return CalendarSettings(
      themePreference =
        prefs.getString(Keys.THEME_PREFERENCE, null)?.let { raw ->
          ThemePreference.entries.firstOrNull { it.name == raw }
        } ?: ThemePreference.SYSTEM,
      colorIntensity =
        prefs.getString(Keys.COLOR_INTENSITY, null)?.let { raw ->
          ColorIntensity.entries.firstOrNull { it.name == raw }
        } ?: ColorIntensity.VIVID,
      selectedState =
        prefs.getString(Keys.SELECTED_STATE, null)?.let { raw ->
          IndiaState.entries.firstOrNull { it.name == raw }
        } ?: IndiaState.UTTAR_PRADESH,
      showPanchangObservances = prefs.getBoolean(Keys.SHOW_PANCHANG, true),
      lastViewedYear = savedYear,
      lastViewedMonth = savedMonth,
      folderStateAreaOpen = prefs.getBoolean(Keys.FOLDER_STATE_AREA_OPEN, true),
      folderAppearanceOpen = prefs.getBoolean(Keys.FOLDER_APPEARANCE_OPEN, true),
      folderAboutOpen = prefs.getBoolean(Keys.FOLDER_ABOUT_OPEN, false),
    )
  }

  fun saveSettings(settings: CalendarSettings) {
    prefs.edit().apply {
      putString(Keys.THEME_PREFERENCE, settings.themePreference.name)
      putString(Keys.COLOR_INTENSITY, settings.colorIntensity.name)
      putString(Keys.SELECTED_STATE, settings.selectedState.name)
      putBoolean(Keys.SHOW_PANCHANG, settings.showPanchangObservances)
      putBoolean(Keys.FOLDER_STATE_AREA_OPEN, settings.folderStateAreaOpen)
      putBoolean(Keys.FOLDER_APPEARANCE_OPEN, settings.folderAppearanceOpen)
      putBoolean(Keys.FOLDER_ABOUT_OPEN, settings.folderAboutOpen)
      if (settings.lastViewedYear != null && settings.lastViewedMonth != null) {
        putInt(Keys.LAST_VIEWED_YEAR, settings.lastViewedYear)
        putInt(Keys.LAST_VIEWED_MONTH, settings.lastViewedMonth)
      }
      apply()
    }
    _settingsFlow.value = settings
  }

  fun saveLastViewedMonth(year: Int, month: Int) {
    prefs.edit().apply {
      putInt(Keys.LAST_VIEWED_YEAR, year)
      putInt(Keys.LAST_VIEWED_MONTH, month)
      apply()
    }
    _settingsFlow.value = _settingsFlow.value.copy(lastViewedYear = year, lastViewedMonth = month)
  }
}
