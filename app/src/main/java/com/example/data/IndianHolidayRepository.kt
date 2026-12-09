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

  private val allIndiaFixedRules =
    listOf(
      FixedHolidayRule(1, 1, "New Year's Day", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "Restricted Holiday", "Beginning of the Gregorian calendar year"),
      FixedHolidayRule(1, 12, "Swami Vivekananda Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "National Youth Day", "Birth anniversary of Swami Vivekananda"),
      FixedHolidayRule(1, 23, "Netaji Subhas Chandra Bose Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Parakram Diwas", "Birth anniversary of Netaji Subhas Chandra Bose"),
      FixedHolidayRule(1, 25, "National Voters' Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Promoting voter awareness and democracy"),
      FixedHolidayRule(1, 26, "Republic Day", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "National Holiday", "Commemorating the Constitution of India (1950)"),
      FixedHolidayRule(1, 30, "Martyrs' Day (Shaheed Diwas)", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Tribute to Mahatma Gandhi and freedom martyrs"),
      FixedHolidayRule(2, 19, "Chhatrapati Shivaji Maharaj Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Maharashtra & Pan-India", "Birth anniversary of Chhatrapati Shivaji Maharaj"),
      FixedHolidayRule(2, 28, "National Science Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Commemorating the discovery of the Raman Effect"),
      FixedHolidayRule(3, 8, "International Women's Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating women's achievements and equality"),
      FixedHolidayRule(3, 23, "Shaheed Diwas (Bhagat Singh)", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Martyrdom day of Bhagat Singh, Rajguru & Sukhdev"),
      FixedHolidayRule(4, 14, "Dr. B.R. Ambedkar Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Gazetted Holiday", "Birth anniversary of Babasaheb Dr. B.R. Ambedkar"),
      FixedHolidayRule(4, 22, "Earth Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Environmental awareness and conservation day"),
      FixedHolidayRule(5, 1, "Labour Day / May Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "International Workers' Day"),
      FixedHolidayRule(5, 7, "Rabindranath Tagore Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "West Bengal & Pan-India", "Birth anniversary of Gurudev Rabindranath Tagore"),
      FixedHolidayRule(6, 5, "World Environment Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Action for environmental protection"),
      FixedHolidayRule(6, 21, "International Yoga Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating Yoga for health and well-being"),
      FixedHolidayRule(7, 1, "National Doctors' Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring doctors and Dr. Bidhan Chandra Roy"),
      FixedHolidayRule(7, 26, "Kargil Vijay Diwas", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring Indian Armed Forces victory in Kargil (1999)"),
      FixedHolidayRule(8, 15, "Independence Day", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "National Holiday", "Celebrating India's Independence (1947)"),
      FixedHolidayRule(8, 29, "National Sports Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Major Dhyan Chand Jayanti", "Celebrating sports and Major Dhyan Chand"),
      FixedHolidayRule(9, 5, "Teachers' Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Dr. S. Radhakrishnan Jayanti", "Honoring teachers across India"),
      FixedHolidayRule(9, 14, "Hindi Diwas", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating Hindi as an official language of India"),
      FixedHolidayRule(9, 15, "Engineers' Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "M. Visvesvaraya Jayanti", "Honoring Bharat Ratna Sir M. Visvesvaraya"),
      FixedHolidayRule(10, 2, "Gandhi Jayanti", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "National Holiday", "Birth anniversary of Mahatma Gandhi"),
      FixedHolidayRule(10, 8, "Indian Air Force Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating the Indian Air Force"),
      FixedHolidayRule(10, 15, "World Students' Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Dr. A.P.J. Abdul Kalam Jayanti", "Birth anniversary of Dr. A.P.J. Abdul Kalam"),
      FixedHolidayRule(10, 31, "National Unity Day (Patel Jayanti)", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Rashtriya Ekta Diwas", "Birth anniversary of Sardar Vallabhbhai Patel"),
      FixedHolidayRule(11, 14, "Children's Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Bal Diwas", "Birth anniversary of Pandit Jawaharlal Nehru"),
      FixedHolidayRule(11, 15, "Birsa Munda Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Janjatiya Gaurav Diwas", "Birth anniversary of Bhagwan Birsa Munda"),
      FixedHolidayRule(11, 26, "Constitution Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Samvidhan Divas", "Adoption of the Constitution of India (1949)"),
      FixedHolidayRule(12, 4, "Indian Navy Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring the Indian Navy"),
      FixedHolidayRule(12, 7, "Armed Forces Flag Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring soldiers and veterans of India"),
      FixedHolidayRule(12, 22, "National Mathematics Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Srinivasa Ramanujan Jayanti", "Honoring mathematician Srinivasa Ramanujan"),
      FixedHolidayRule(12, 23, "Kisan Diwas (Farmers' Day)", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring Indian farmers and Chaudhary Charan Singh"),
      FixedHolidayRule(12, 25, "Christmas Day", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "Gazetted Holiday", "Christmas celebrations across India"),
      FixedHolidayRule(12, 25, "Good Governance Day (Vajpayee Jayanti)", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "All India", "Birth anniversary of Shri Atal Bihari Vajpayee"),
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

    allIndiaFixedRules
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

    computeGoodFriday(yearMonth.year)
      ?.takeIf { YearMonth.from(it) == yearMonth }
      ?.let { goodFridayDate ->
        combined.add(
          IndianHoliday(
            date = goodFridayDate,
            title = "Good Friday",
            category = HolidayCategory.NATIONAL,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "Gazetted Holiday",
            summary = "Good Friday observance",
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

  private fun computeGoodFriday(year: Int): LocalDate? {
    val a = year % 19
    val b = year / 100
    val c = year % 100
    val d = b / 4
    val e = b % 4
    val f = (b + 8) / 25
    val g = (b - f + 1) / 3
    val h = (19 * a + b - d - g + 15) % 30
    val i = c / 4
    val k = c % 4
    val l = (32 + 2 * e + 2 * i - h - k) % 7
    val m = (a + 11 * h + 22 * l) / 451
    val month = (h + l - 7 * m + 114) / 31
    val day = ((h + l - 7 * m + 114) % 31) + 1
    return runCatching { LocalDate.of(year, month, day).minusDays(2) }.getOrNull()
  }
}
