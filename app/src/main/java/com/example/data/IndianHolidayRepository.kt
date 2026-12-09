package com.example.data

import android.content.Context
import com.example.model.CalendarSettings
import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.model.IndiaState
import com.example.model.IndianHoliday
import com.example.model.PanchangDayInfo
import java.time.LocalDate
import java.time.YearMonth

class IndianHolidayRepository(@Suppress("UNUSED_PARAMETER") private val context: Context) {

  private data class FixedHolidayRule(
    val month: Int,
    val day: Int,
    val title: String,
    val category: HolidayCategory,
    val region: IndiaRegion,
    val stateTag: String,
    val summary: String,
  )

  private val nationalHolidayRules =
    listOf(
      FixedHolidayRule(
        month = 1,
        day = 26,
        title = "Republic Day",
        category = HolidayCategory.NATIONAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "National Holiday",
        summary = "Commemorating the Constitution of India (1950)",
      ),
      FixedHolidayRule(
        month = 8,
        day = 15,
        title = "Independence Day",
        category = HolidayCategory.NATIONAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "National Holiday",
        summary = "Celebrating India's Independence (1947)",
      ),
      FixedHolidayRule(
        month = 10,
        day = 2,
        title = "Gandhi Jayanti",
        category = HolidayCategory.NATIONAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "National Holiday",
        summary = "Birth anniversary of Mahatma Gandhi",
      ),
    )

  fun getPanchangForMonth(
    yearMonth: YearMonth,
    state: IndiaState = IndiaState.UTTAR_PRADESH,
  ): Map<LocalDate, PanchangDayInfo> {
    val result = mutableMapOf<LocalDate, PanchangDayInfo>()
    for (day in 1..yearMonth.lengthOfMonth()) {
      val date = yearMonth.atDay(day)
      result[date] = HinduPanchangEngine.computePanchang(date, state)
    }
    return result
  }

  fun getHolidaysForMonth(
    yearMonth: YearMonth,
    settings: CalendarSettings,
  ): Map<LocalDate, List<IndianHoliday>> {
    val combined = mutableListOf<IndianHoliday>()

    nationalHolidayRules
      .filter { it.month == yearMonth.monthValue }
      .forEach { rule ->
        val date = LocalDate.of(yearMonth.year, rule.month, rule.day)
        combined.add(
          IndianHoliday(
            date = date,
            title = rule.title,
            category = rule.category,
            region = rule.region,
            stateTag = rule.stateTag,
            summary = rule.summary,
          )
        )
      }

    combined.addAll(HinduPanchangEngine.computeMonthHolidays(yearMonth, settings.selectedState))

    return combined
      .filter { settings.matches(it) }
      .distinctBy { it.date to it.title }
      .sortedWith(compareBy<IndianHoliday> { it.date }.thenBy { it.category.priority })
      .groupBy { it.date }
  }
}
