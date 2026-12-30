package com.example.data

import android.content.Context
import com.example.model.CalendarSettings
import com.example.model.ColorIntensity
import com.example.model.IndiaState
import com.example.model.ThemePreference

class SettingsRepository(context: Context) {

  private object Keys {
    const val PREFS_NAME = "utsav_calendar_prefs"
    const val THEME_PREFERENCE = "theme_preference"
    const val COLOR_INTENSITY = "color_intensity"
    const val SHOW_ALL_INDIA = "show_all_india"
    const val SELECTED_STATE = "selected_state"
    const val SHOW_PANCHANG = "show_panchang_observances"
    const val FOLDER_STATE_AREA_OPEN = "folder_state_area_open"
    const val FOLDER_APPEARANCE_OPEN = "folder_appearance_open"
  }

  private val prefs = context.getSharedPreferences(Keys.PREFS_NAME, Context.MODE_PRIVATE)

  fun readSettings(): CalendarSettings {
    return CalendarSettings(
      themePreference = readEnum(Keys.THEME_PREFERENCE, ThemePreference.entries, ThemePreference.SYSTEM),
      colorIntensity = readEnum(Keys.COLOR_INTENSITY, ColorIntensity.entries, ColorIntensity.VIVID),
      showAllIndia = prefs.getBoolean(Keys.SHOW_ALL_INDIA, true),
      selectedState = readEnum(Keys.SELECTED_STATE, IndiaState.entries, IndiaState.UTTAR_PRADESH),
      showPanchangObservances = prefs.getBoolean(Keys.SHOW_PANCHANG, false),
      folderStateAreaOpen = prefs.getBoolean(Keys.FOLDER_STATE_AREA_OPEN, true),
      folderAppearanceOpen = prefs.getBoolean(Keys.FOLDER_APPEARANCE_OPEN, true),
    )
  }

  private fun <T : Enum<T>> readEnum(key: String, entries: List<T>, default: T): T {
    val raw = prefs.getString(key, null) ?: return default
    return entries.firstOrNull { it.name == raw } ?: default
  }

  fun saveSettings(settings: CalendarSettings) {
    prefs.edit().apply {
      putString(Keys.THEME_PREFERENCE, settings.themePreference.name)
      putString(Keys.COLOR_INTENSITY, settings.colorIntensity.name)
      putBoolean(Keys.SHOW_ALL_INDIA, settings.showAllIndia)
      putString(Keys.SELECTED_STATE, settings.selectedState.name)
      putBoolean(Keys.SHOW_PANCHANG, settings.showPanchangObservances)
      putBoolean(Keys.FOLDER_STATE_AREA_OPEN, settings.folderStateAreaOpen)
      putBoolean(Keys.FOLDER_APPEARANCE_OPEN, settings.folderAppearanceOpen)
      apply()
    }
  }
}
