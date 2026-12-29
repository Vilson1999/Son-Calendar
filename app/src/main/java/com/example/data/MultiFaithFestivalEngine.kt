package com.example.data

import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.model.IndianHoliday
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

/**
 * Pure offline multi-faith calendar engine covering:
 * - Islamic (Hijri) festivals & observances via the Kuwaiti tabular Hijri algorithm
 * - Christian (Isai) movable observances via the Gregorian Easter (Computus) algorithm
 * - Dynamic Indian/International observance days (Mother's Day, Father's Day)
 * Supports the full 1980–2050 range with zero network access or permissions.
 */
object MultiFaithFestivalEngine {

  private data class HijriDate(val year: Int, val month: Int, val day: Int)

  fun computeMonthEvents(yearMonth: YearMonth): List<IndianHoliday> {
    val results = mutableListOf<IndianHoliday>()
    results.addAll(computeIslamicEvents(yearMonth))
    results.addAll(computeChristianMovableEvents(yearMonth))
    results.addAll(computeDynamicObservanceDays(yearMonth))
    return results
  }

  private fun computeIslamicEvents(yearMonth: YearMonth): List<IndianHoliday> {
    val results = mutableListOf<IndianHoliday>()
    val totalDays = yearMonth.lengthOfMonth()

    for (day in 1..totalDays) {
      val date = yearMonth.atDay(day)
      val hijri = toHijri(date)
      val hYear = hijri.year
      val hMonth = hijri.month
      val hDay = hijri.day

      when {
        hMonth == 1 && hDay == 1 ->
          results.add(
            IndianHoliday(
              date = date,
              title = "Islamic New Year (Muharram)",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Muslim • Hijri $hYear",
              summary = "First day of Muharram & Islamic New Year (dates may vary ±1 day by moon sighting)",
            )
          )
        hMonth == 1 && hDay == 10 ->
          results.add(
            IndianHoliday(
              date = date,
              title = "Muharram (Ashura)",
              category = HolidayCategory.NATIONAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Muslim • Gazetted Holiday",
              summary = "Day of Ashura observance on 10th Muharram (may vary ±1 day by moon sighting)",
            )
          )
        hMonth == 3 && hDay == 12 ->
          results.add(
            IndianHoliday(
              date = date,
              title = "Eid-e-Milad-un-Nabi (Mawlid)",
              category = HolidayCategory.NATIONAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Muslim • Gazetted Holiday",
              summary = "Birth anniversary of Prophet Muhammad (may vary ±1 day by moon sighting)",
            )
          )
        hMonth == 7 && hDay == 27 ->
          results.add(
            IndianHoliday(
              date = date,
              title = "Shab-e-Miraj",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Muslim • All India",
              summary = "Sacred night of Isra and Mi'raj on 27th Rajab (may vary ±1 day by moon sighting)",
            )
          )
        hMonth == 8 && hDay == 15 ->
          results.add(
            IndianHoliday(
              date = date,
              title = "Shab-e-Barat",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Muslim • All India",
              summary = "Night of Forgiveness on 15th Sha'ban (may vary ±1 day by moon sighting)",
            )
          )
        hMonth == 9 && hDay == 1 ->
          results.add(
            IndianHoliday(
              date = date,
              title = "Ramadan Begins (Roza)",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Muslim • All India",
              summary = "Beginning of the holy month of fasting (may vary ±1 day by moon sighting)",
            )
          )
        hMonth == 9 && hDay == 27 ->
          results.add(
            IndianHoliday(
              date = date,
              title = "Shab-e-Qadr (Laylat al-Qadr)",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Muslim • All India",
              summary = "Night of Power observed in the last ten nights of Ramadan",
            )
          )
        hMonth == 10 && hDay == 1 ->
          results.add(
            IndianHoliday(
              date = date,
              title = "Eid-ul-Fitr (Meethi Eid)",
              category = HolidayCategory.NATIONAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Muslim • Gazetted Holiday",
              summary = "Festival marking the end of Ramadan (may vary ±1 day by moon sighting)",
            )
          )
        hMonth == 12 && hDay == 10 ->
          results.add(
            IndianHoliday(
              date = date,
              title = "Eid-ul-Adha (Bakrid)",
              category = HolidayCategory.NATIONAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Muslim • Gazetted Holiday",
              summary = "Festival of Sacrifice on 10th Dhu al-Hijjah (may vary ±1 day by moon sighting)",
            )
          )
      }

      // Jamat-ul-Vida: Last Friday of Ramadan
      if (hMonth == 9 && date.dayOfWeek == DayOfWeek.FRIDAY && toHijri(date.plusDays(7)).month != 9) {
        results.add(
          IndianHoliday(
            date = date,
            title = "Jamat-ul-Vida",
            category = HolidayCategory.FESTIVAL,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "Muslim • Last Friday of Ramadan",
            summary = "Sacred final Friday congregational prayer of Ramadan",
          )
        )
      }
    }

    return results
  }

  private fun computeChristianMovableEvents(yearMonth: YearMonth): List<IndianHoliday> {
    val easter = computeEasterSunday(yearMonth.year) ?: return emptyList()
    val movable =
      listOf(
        easter.minusDays(46) to Triple("Ash Wednesday", HolidayCategory.FESTIVAL, "Christian • Lent Begins"),
        easter.minusDays(7) to Triple("Palm Sunday", HolidayCategory.FESTIVAL, "Christian • Holy Week"),
        easter.minusDays(3) to Triple("Maundy Thursday", HolidayCategory.FESTIVAL, "Christian • Holy Week"),
        easter.minusDays(2) to Triple("Good Friday", HolidayCategory.NATIONAL, "Christian • Gazetted Holiday"),
        easter to Triple("Easter Sunday", HolidayCategory.FESTIVAL, "Christian • All India"),
        easter.plusDays(39) to Triple("Ascension Day", HolidayCategory.FESTIVAL, "Christian • All India"),
        easter.plusDays(49) to Triple("Pentecost", HolidayCategory.FESTIVAL, "Christian • All India"),
      )

    return movable
      .filter { (date, _) -> YearMonth.from(date) == yearMonth }
      .map { (date, info) ->
        val (title, category, stateTag) = info
        IndianHoliday(
          date = date,
          title = title,
          category = category,
          region = IndiaRegion.ALL_INDIA,
          stateTag = stateTag,
          summary = "$title observance in the Christian calendar",
        )
      }
  }

  private fun computeDynamicObservanceDays(yearMonth: YearMonth): List<IndianHoliday> {
    val results = mutableListOf<IndianHoliday>()
    if (yearMonth.monthValue == 5) {
      val mothersDay =
        yearMonth.atDay(1).with(TemporalAdjusters.dayOfWeekInMonth(2, DayOfWeek.SUNDAY))
      results.add(
        IndianHoliday(
          date = mothersDay,
          title = "Mother's Day (Matru Diwas)",
          category = HolidayCategory.DAYS,
          region = IndiaRegion.ALL_INDIA,
          stateTag = "All India",
          summary = "Celebrating mothers and motherhood (second Sunday of May)",
        )
      )
    } else if (yearMonth.monthValue == 6) {
      val fathersDay =
        yearMonth.atDay(1).with(TemporalAdjusters.dayOfWeekInMonth(3, DayOfWeek.SUNDAY))
      results.add(
        IndianHoliday(
          date = fathersDay,
          title = "Father's Day (Pitru Diwas)",
          category = HolidayCategory.DAYS,
          region = IndiaRegion.ALL_INDIA,
          stateTag = "All India",
          summary = "Honoring fathers and fatherhood (third Sunday of June)",
        )
      )
    }
    return results
  }

  /**
   * Standard Gregorian Easter Sunday (Meeus/Jones/Butcher Computus algorithm).
   */
  private fun computeEasterSunday(year: Int): LocalDate? {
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
    return runCatching { LocalDate.of(year, month, day) }.getOrNull()
  }

  /**
   * Standard Kuwaiti tabular Gregorian-to-Hijri conversion (offline, covers 1980–2050 cleanly).
   */
  private fun toHijri(date: LocalDate): HijriDate {
    val y = date.year
    val m = date.monthValue
    val d = date.dayOfMonth
    val a = (14 - m) / 12
    val y2 = y + 4800 - a
    val m2 = m + 12 * a - 3
    val jdn = d + (153 * m2 + 2) / 5 + 365 * y2 + y2 / 4 - y2 / 100 + y2 / 400 - 32045

    var l = jdn - 1948440 + 10632
    val n = (l - 1) / 10631
    l = l - 10631 * n + 354
    val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
    l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
    val hMonth = (24 * l) / 709
    val hDay = l - (709 * hMonth) / 24
    val hYear = 30 * n + j - 30
    return HijriDate(hYear, hMonth, hDay)
  }
}
