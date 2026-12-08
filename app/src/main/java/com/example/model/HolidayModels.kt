package com.example.model

import java.time.LocalDate

enum class HolidayCategory(val label: String, val priority: Int) {
  NATIONAL("National & Gazetted", 1),
  FESTIVAL("Festivals", 2),
  JAYANTI("Jayantis", 3),
  REGIONAL("Regional Events", 4),
  PANCHANG("Panchang & Vrats", 5),
}

enum class IndiaRegion(val label: String) {
  ALL_INDIA("All India"),
  NORTH("North India"),
  SOUTH("South India"),
  EAST("East India"),
  WEST("West India"),
  CENTRAL_NE("Central & North-East"),
}

enum class ThemePreference(val label: String) {
  SYSTEM("System Default"),
  LIGHT("Light"),
  DARK("Dark"),
}

enum class ColorIntensity(val label: String) {
  SOFT("Soft Pastel"),
  VIVID("Vivid Festive"),
}

data class IndianHoliday(
  val date: LocalDate,
  val title: String,
  val category: HolidayCategory,
  val region: IndiaRegion,
  val stateTag: String,
  val summary: String,
)

data class PanchangDayInfo(
  val tithiName: String,
  val paksha: String,
  val tithiNumber: Int,
  val masaName: String,
  val isAdhikaMasa: Boolean,
  val nakshatraName: String,
  val yogaName: String,
  val karanaName: String,
  val vikramSamvat: Int,
  val shakaSamvat: Int,
  val rashiName: String,
)

data class CalendarSettings(
  val themePreference: ThemePreference = ThemePreference.SYSTEM,
  val colorIntensity: ColorIntensity = ColorIntensity.VIVID,
  val selectedRegion: IndiaRegion = IndiaRegion.ALL_INDIA,
  val showPanchangObservances: Boolean = true,
  val rememberLastMonth: Boolean = true,
  val lastViewedYear: Int? = null,
  val lastViewedMonth: Int? = null,
  val folderAppearanceOpen: Boolean = true,
  val folderAboutOpen: Boolean = false,
) {
  fun matches(holiday: IndianHoliday): Boolean =
    (showPanchangObservances || holiday.category != HolidayCategory.PANCHANG) &&
      (selectedRegion == IndiaRegion.ALL_INDIA ||
        holiday.region == IndiaRegion.ALL_INDIA ||
        holiday.region == selectedRegion)
}
