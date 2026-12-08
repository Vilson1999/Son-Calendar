package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CalendarSettings
import com.example.model.ColorIntensity
import com.example.model.IndiaRegion
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by
  preferencesDataStore(name = "utsav_calendar_prefs")

class SettingsRepository(private val context: Context) {

  private object Keys {
    val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
    val COLOR_INTENSITY = stringPreferencesKey("color_intensity")
    val SELECTED_REGION = stringPreferencesKey("selected_region")
    val SHOW_PANCHANG = booleanPreferencesKey("show_panchang_observances")
    val LAST_VIEWED_YEAR = intPreferencesKey("last_viewed_year")
    val LAST_VIEWED_MONTH = intPreferencesKey("last_viewed_month")
    val FOLDER_APPEARANCE_OPEN = booleanPreferencesKey("folder_appearance_open")
    val FOLDER_ABOUT_OPEN = booleanPreferencesKey("folder_about_open")
  }

  val settingsFlow: Flow<CalendarSettings> =
    context.dataStore.data.map { prefs ->
      CalendarSettings(
        themePreference =
          prefs[Keys.THEME_PREFERENCE]?.let { raw ->
            ThemePreference.entries.firstOrNull { it.name == raw }
          } ?: ThemePreference.SYSTEM,
        colorIntensity =
          prefs[Keys.COLOR_INTENSITY]?.let { raw ->
            ColorIntensity.entries.firstOrNull { it.name == raw }
          } ?: ColorIntensity.VIVID,
        selectedRegion =
          prefs[Keys.SELECTED_REGION]?.let { raw ->
            IndiaRegion.entries.firstOrNull { it.name == raw }
          } ?: IndiaRegion.ALL_INDIA,
        showPanchangObservances = prefs[Keys.SHOW_PANCHANG] ?: true,
        lastViewedYear = prefs[Keys.LAST_VIEWED_YEAR],
        lastViewedMonth = prefs[Keys.LAST_VIEWED_MONTH],
        folderAppearanceOpen = prefs[Keys.FOLDER_APPEARANCE_OPEN] ?: true,
        folderAboutOpen = prefs[Keys.FOLDER_ABOUT_OPEN] ?: false,
      )
    }

  suspend fun saveSettings(settings: CalendarSettings) {
    context.dataStore.edit { prefs ->
      prefs[Keys.THEME_PREFERENCE] = settings.themePreference.name
      prefs[Keys.COLOR_INTENSITY] = settings.colorIntensity.name
      prefs[Keys.SELECTED_REGION] = settings.selectedRegion.name
      prefs[Keys.SHOW_PANCHANG] = settings.showPanchangObservances
      prefs[Keys.FOLDER_APPEARANCE_OPEN] = settings.folderAppearanceOpen
      prefs[Keys.FOLDER_ABOUT_OPEN] = settings.folderAboutOpen

      if (settings.lastViewedYear != null && settings.lastViewedMonth != null) {
        prefs[Keys.LAST_VIEWED_YEAR] = settings.lastViewedYear
        prefs[Keys.LAST_VIEWED_MONTH] = settings.lastViewedMonth
      }
    }
  }

  suspend fun saveLastViewedMonth(year: Int, month: Int) {
    context.dataStore.edit { prefs ->
      prefs[Keys.LAST_VIEWED_YEAR] = year
      prefs[Keys.LAST_VIEWED_MONTH] = month
    }
  }
}
