package com.example

import com.example.data.HinduPanchangEngine
import com.example.model.CalendarSettings
import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.model.IndiaState
import com.example.model.IndianHoliday
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun default_settings_show_all_india_and_all_28_states_exist() {
    assertEquals(true, CalendarSettings().showAllIndia)
    assertEquals(IndiaState.UTTAR_PRADESH, CalendarSettings().selectedState)
    assertEquals(28, IndiaState.entries.size)
    assertEquals(28, IndiaState.entries.map { it.code }.toSet().size)
    assertEquals(28, IndiaState.entries.map { it.displayName }.toSet().size)
    assertEquals(28, IndiaState.entries.chunked(3).flatten().size)
  }

  @Test
  fun daily_panchang_vrats_and_minor_sankrantis_are_removed() {
    for (month in 1..12) {
      val ym = YearMonth.of(2026, month)
      val computed = HinduPanchangEngine.computeMonthHolidays(ym, IndiaState.UTTAR_PRADESH)
      assertTrue(
        "Unexpected PANCHANG category item in 2026-$month: ${computed.filter { it.category == HolidayCategory.PANCHANG }.map { it.title }}",
        computed.none { it.category == HolidayCategory.PANCHANG },
      )
      assertFalse(
        "Unexpected Ekadashi item in 2026-$month",
        computed.any { "Ekadashi" in it.title },
      )
      assertFalse(
        "Unexpected Pradosh Vrat item in 2026-$month",
        computed.any { "Pradosh Vrat" in it.title },
      )
      assertFalse(
        "Unexpected Sankashti item in 2026-$month",
        computed.any { "Sankashti Chaturthi" in it.title },
      )
    }
  }

  @Test
  fun hindu_and_regional_festivals_and_vrats_cover_full_range() {
    for (year in listOf(1980, 1995, 2010, 2026, 2035, 2050)) {
      val yearly =
        (1..12).flatMap { m ->
          HinduPanchangEngine.computeMonthHolidays(YearMonth.of(year, m), IndiaState.UTTAR_PRADESH)
        }
      assertTrue("Missing Diwali in $year", yearly.any { "Diwali" in it.title })
      assertTrue("Missing Kali Puja in $year", yearly.any { it.title == "Kali Puja" })
      assertTrue("Missing Holi in $year", yearly.any { "Holi" in it.title })
      assertTrue("Missing Maha Shivaratri in $year", yearly.any { "Maha Shivaratri" in it.title })
      assertTrue("Missing Parshuram Jayanti in $year", yearly.any { it.title == "Parshuram Jayanti" })
      assertTrue("Missing Shani Jayanti in $year", yearly.any { it.title == "Shani Jayanti" })
      assertTrue("Missing Vat Savitri Vrat in $year", yearly.any { it.title == "Vat Savitri Vrat" })
      assertTrue("Missing Kabir Jayanti in $year", yearly.any { it.title == "Kabir Jayanti" })
      assertTrue("Missing Tulsidas Jayanti in $year", yearly.any { it.title == "Tulsidas Jayanti" })
      assertTrue("Missing Surdas Jayanti in $year", yearly.any { it.title == "Surdas Jayanti" })
      assertTrue("Missing Gangaur in $year", yearly.any { it.title == "Gangaur" })
      assertTrue("Missing Ugadi in $year", yearly.any { it.title == "Ugadi" })
      assertTrue("Missing Gudi Padwa in $year", yearly.any { it.title == "Gudi Padwa" })
      assertTrue("Missing Bhogi in $year", yearly.any { it.title == "Bhogi" })
      assertTrue("Missing Kaanum Pongal in $year", yearly.any { it.title == "Kaanum Pongal" })
      assertTrue("Missing Magh Bihu in $year", yearly.any { "Magh Bihu" in it.title })
      assertTrue("Missing Kati Bihu in $year", yearly.any { "Kati Bihu" in it.title })
      assertTrue("Missing Karthigai Deepam in $year", yearly.any { it.title == "Karthigai Deepam" })
      assertTrue("Missing Ahoi Ashtami in $year", yearly.any { it.title == "Ahoi Ashtami" })
      assertTrue("Missing Sheetala Ashtami in $year", yearly.any { "Sheetala Ashtami" in it.title })
      assertTrue("Missing Dev Deepawali in $year", yearly.any { it.title == "Dev Deepawali" })
      assertTrue("Missing Skanda Sashti in $year", yearly.any { "Skanda Sashti" in it.title })
      assertTrue("Missing Bahuda Yatra in $year", yearly.any { it.title == "Bahuda Yatra" })
      assertTrue("Missing Bonalu in $year", yearly.any { it.title == "Bonalu" })
      assertTrue("Missing Varalakshmi Vrat in $year", yearly.any { it.title == "Varalakshmi Vrat" })
      assertTrue("Missing Pitru Paksha Begins in $year", yearly.any { "Pitru Paksha Begins" in it.title })
      assertTrue("Missing Saddula Bathukamma in $year", yearly.any { it.title == "Saddula Bathukamma" })
      assertTrue("Missing Bhishma Ashtami in $year", yearly.any { it.title == "Bhishma Ashtami" })
      assertTrue("Missing Maha Kalashtami in $year", yearly.any { "Maha Kalashtami" in it.title })
      assertTrue("Missing Losar in $year", yearly.any { "Losar" in it.title })
      assertTrue("Missing Navratri Day 7 in $year", yearly.any { "Maha Saptami" in it.title })
      assertTrue("Missing Navratri Day 9 in $year", yearly.any { "Maha Navami" in it.title })
      assertTrue("Missing Kajari Teej in $year", yearly.any { it.title == "Kajari Teej" })
      assertEquals(
        "Expected Karthigai Deepam strictly once in $year",
        1,
        yearly.count { it.title == "Karthigai Deepam" },
      )
    }

    val dec2026 = HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 12), IndiaState.UTTAR_PRADESH)
    assertTrue("Expected Vivah Panchami in Dec 2026", dec2026.any { it.title == "Vivah Panchami" })
    assertTrue("Expected Gita Jayanti in Dec 2026", dec2026.any { it.title == "Gita Jayanti" })
    assertTrue("Expected Dattatreya Jayanti in Dec 2026", dec2026.any { it.title == "Dattatreya Jayanti" })
  }

  @Test
  fun all_india_holidays_festivals_grahan_jayantis_and_days_have_no_duplicates() {
    for (month in 1..12) {
      val ym = YearMonth.of(2026, month)
      val computed = HinduPanchangEngine.computeMonthHolidays(ym, IndiaState.UTTAR_PRADESH)
      val byDate = computed.groupBy { it.date }
      byDate.forEach { (date, list) ->
        assertEquals(
          "Duplicate titles on $date: ${list.map { it.title }}",
          list.size,
          list.map { it.title }.distinct().size,
        )
      }
    }
  }

  @Test
  fun multi_faith_events_cover_all_four_religions_and_days() {
    for (year in listOf(1980, 2000, 2026, 2035, 2050)) {
      val multiFaith =
        (1..12).flatMap { m ->
          com.example.data.MultiFaithFestivalEngine.computeMonthEvents(YearMonth.of(year, m))
        }
      assertTrue("Missing Eid-ul-Fitr in $year", multiFaith.any { "Eid-ul-Fitr" in it.title })
      assertTrue("Missing Eid-ul-Adha in $year", multiFaith.any { "Eid-ul-Adha" in it.title })
      assertTrue("Missing Muharram (Ashura) in $year", multiFaith.any { "Ashura" in it.title })
      assertTrue("Missing Eid-e-Milad-un-Nabi in $year", multiFaith.any { "Milad-un-Nabi" in it.title })
      assertTrue("Missing Ramadan Begins in $year", multiFaith.any { "Ramadan Begins" in it.title })
      assertTrue("Missing Jamat-ul-Vida in $year", multiFaith.any { it.title == "Jamat-ul-Vida" })
      assertTrue("Missing Good Friday in $year", multiFaith.any { it.title == "Good Friday" })
      assertTrue("Missing Easter Sunday in $year", multiFaith.any { it.title == "Easter Sunday" })
      assertTrue("Missing Mother's Day in $year", multiFaith.any { "Mother's Day" in it.title })
      assertTrue("Missing Father's Day in $year", multiFaith.any { "Father's Day" in it.title })

      val hinduAndSikh =
        (1..12).flatMap { m ->
          HinduPanchangEngine.computeMonthHolidays(YearMonth.of(year, m), IndiaState.UTTAR_PRADESH)
        }
      assertTrue("Missing Bandi Chhor Divas in $year", hinduAndSikh.any { it.title == "Bandi Chhor Divas" })
      assertTrue("Missing Hola Mohalla in $year", hinduAndSikh.any { it.title == "Hola Mohalla" })
      assertTrue("Missing Guru Nanak Jayanti in $year", hinduAndSikh.any { "Guru Nanak Jayanti" in it.title })
      assertTrue("Missing Guru Arjan Dev Martyrdom Day in $year", hinduAndSikh.any { "Guru Arjan Dev" in it.title })
      assertTrue("Missing Parkash Purab Guru Granth Sahib in $year", hinduAndSikh.any { "Guru Granth Sahib" in it.title })
    }
    val ggsAround2026 =
      listOf(2025, 2026, 2027).flatMap { y ->
        (1..12).flatMap { m ->
          HinduPanchangEngine.computeMonthHolidays(YearMonth.of(y, m), IndiaState.UTTAR_PRADESH)
        }
      }
    assertTrue(
      "Expected Guru Gobind Singh Jayanti in 2025–2027 window",
      ggsAround2026.any { "Guru Gobind Singh Jayanti" in it.title },
    )
  }

  @Test
  fun upcoming_holiday_scroll_index_targets_current_or_next_date_or_previous() {
    val ym = YearMonth.of(2026, 12)
    val dates =
      listOf(
        LocalDate.of(2026, 12, 1),
        LocalDate.of(2026, 12, 2),
        LocalDate.of(2026, 12, 9),
        LocalDate.of(2026, 12, 15),
        LocalDate.of(2026, 12, 25),
      )

    assertEquals(2, com.example.ui.firstUpcomingHolidayGroupIndex(ym, LocalDate.of(2026, 12, 4), dates))
    assertEquals(2, com.example.ui.firstUpcomingHolidayGroupIndex(ym, LocalDate.of(2026, 12, 9), dates))
    assertEquals(0, com.example.ui.firstUpcomingHolidayGroupIndex(YearMonth.of(2027, 1), LocalDate.of(2026, 12, 4), dates))
    assertEquals(dates.lastIndex, com.example.ui.firstUpcomingHolidayGroupIndex(ym, LocalDate.of(2026, 12, 30), dates))
    assertEquals(0, com.example.ui.firstUpcomingHolidayGroupIndex(ym, LocalDate.of(2026, 12, 30), emptyList()))
  }

  @Test
  fun grahan_and_kumbh_mela_sangam_snan_events_appear_in_list() {
    val mar2026 =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 3), IndiaState.WEST_BENGAL)
    val chandra = mar2026.firstOrNull { it.date == LocalDate.of(2026, 3, 3) && "Chandra Grahan" in it.title }
    assertTrue("Expected main Chandra Grahan on 2026-03-03", chandra != null)
    assertEquals(HolidayCategory.FESTIVAL, chandra?.category)
    assertTrue("Expected visible/Sutak tag on 2026-03-03 Chandra Grahan", chandra?.stateTag?.contains("Visible") == true)

    val aug2027 =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2027, 8), IndiaState.UTTAR_PRADESH)
    val surya = aug2027.firstOrNull { it.date == LocalDate.of(2027, 8, 2) && "Surya Grahan" in it.title }
    assertTrue("Expected main Surya Grahan on 2027-08-02", surya != null)
    assertEquals(HolidayCategory.FESTIVAL, surya?.category)
    assertTrue("Expected visible tag on 2027-08-02 Surya Grahan", surya?.stateTag?.contains("Visible") == true)

    val jan2025 =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2025, 1), IndiaState.UTTAR_PRADESH)
    assertTrue("Expected Maha Kumbh Mauni Amavasya in Jan 2025", jan2025.any { "Mauni Amavasya" in it.title && "Maha Kumbh" in it.title })
    assertTrue("Expected Maha Kumbh Pausha Purnima in Jan 2025", jan2025.any { "Pausha Purnima" in it.title && "Maha Kumbh" in it.title })
    assertTrue("Expected Makar Sankranti Sangam Snan in Jan 2025", jan2025.any { "Makar Sankranti" in it.title && "Sangam Snan" in it.stateTag })

    val jan2026 =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 1), IndiaState.UTTAR_PRADESH)
    assertTrue("Expected Sangam Snan on Mauni Amavasya Jan 2026", jan2026.any { "Mauni Amavasya" in it.title && "Sangam Snan" in it.title && it.category == HolidayCategory.FESTIVAL })

    val nashikAug = com.example.data.KumbhMelaEngine.computeVerifiedMonthEvents(YearMonth.of(2027, 8))
    assertTrue(nashikAug.any { it.date == LocalDate.of(2027, 8, 2) && "Nashik-Trimbakeshwar" in it.title })
    assertTrue(nashikAug.any { it.date == LocalDate.of(2027, 8, 31) && "Main Amrit Snan" in it.title })
    val nashikSep = com.example.data.KumbhMelaEngine.computeVerifiedMonthEvents(YearMonth.of(2027, 9))
    assertTrue(nashikSep.any { it.date == LocalDate.of(2027, 9, 11) && "Nashik Simhastha" in it.title })
    assertTrue(nashikSep.any { it.date == LocalDate.of(2027, 9, 12) && "Trimbakeshwar Simhastha" in it.title })

    val mar2027 = HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2027, 3), IndiaState.UTTARAKHAND)
    assertTrue("Expected Haridwar Ardh Kumbh Phalguna Amavasya in Mar 2027", mar2027.any { "Haridwar Ardh Kumbh" in it.title && "Phalguna Amavasya" in it.title })
    assertTrue("Expected Haridwar Ardh Kumbh Maha Shivaratri tag in Mar 2027", mar2027.any { it.title == "Maha Shivaratri" && "Haridwar Ardh Kumbh" in it.stateTag })
    val apr2027 = HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2027, 4), IndiaState.UTTARAKHAND)
    assertTrue("Expected Haridwar Ardh Kumbh Mesha Sankranti in Apr 2027", apr2027.any { "Haridwar Ardh Kumbh" in it.title && "Mesha Sankranti" in it.title })
    assertTrue("Expected Haridwar Ardh Kumbh Chaitra Purnima in Apr 2027", apr2027.any { "Haridwar Ardh Kumbh" in it.title && "Chaitra Purnima" in it.title })

    val ujjain2028 =
      (3..6).flatMap { m ->
        HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2028, m), IndiaState.MADHYA_PRADESH)
      }
    assertTrue("Expected Ujjain Simhastha Shahi Snan in 2028", ujjain2028.any { "Ujjain Simhastha" in it.title })
  }

  @Test
  fun holiday_icon_mapping_assigns_distinct_icons_per_event_type() {
    val d = LocalDate.of(2026, 1, 1)
    fun sample(title: String, category: HolidayCategory, stateTag: String) =
      IndianHoliday(d, title, category, IndiaRegion.ALL_INDIA, stateTag, "")

    assertEquals(R.drawable.ic_event_eclipse, com.example.ui.resolveHolidayIconRes(sample("Purna Chandra Grahan", HolidayCategory.FESTIVAL, "Visible")))
    assertEquals(R.drawable.ic_event_snan, com.example.ui.resolveHolidayIconRes(sample("Mauni Amavasya (Sangam Snan)", HolidayCategory.FESTIVAL, "Prayagraj")))
    assertEquals(R.drawable.ic_event_muslim, com.example.ui.resolveHolidayIconRes(sample("Eid-ul-Fitr", HolidayCategory.FESTIVAL, "Muslim")))
    assertEquals(R.drawable.ic_event_christian, com.example.ui.resolveHolidayIconRes(sample("Christmas", HolidayCategory.FESTIVAL, "Christian")))
    assertEquals(R.drawable.ic_event_national, com.example.ui.resolveHolidayIconRes(sample("Republic Day", HolidayCategory.NATIONAL, "India")))
    assertEquals(R.drawable.ic_event_jayanti, com.example.ui.resolveHolidayIconRes(sample("Guru Nanak Jayanti", HolidayCategory.JAYANTI, "Sikh")))
    assertEquals(R.drawable.ic_event_day, com.example.ui.resolveHolidayIconRes(sample("Teachers' Day", HolidayCategory.DAYS, "India")))
    assertEquals(R.drawable.ic_event_diya, com.example.ui.resolveHolidayIconRes(sample("Diwali", HolidayCategory.FESTIVAL, "Hindu")))
  }

  @Test
  fun hindu_months_and_sacred_periods_cover_2025_and_2026() {
    val y2026 =
      com.example.data.HinduMonthPeriodEngine.getYearPeriods(
        2026,
        com.example.model.LunarSystem.PURNIMANTA,
      )
    assertTrue("Expected at least 12 Hindu months in 2026", y2026.months.size >= 12)
    assertTrue("All months must have start <= end", y2026.months.all { !it.startDate.isAfter(it.endDate) })
    assertTrue("Expected Sawan in 2026", y2026.months.any { "Sawan" in it.name })
    assertTrue("Expected Bhadon in 2026", y2026.months.any { "Bhadon" in it.name })
    assertTrue("Expected Jeth in 2026", y2026.months.any { "Jeth" in it.name })
    assertTrue("Expected Kartik in 2026", y2026.months.any { "Kartik" in it.name })
    assertTrue("Expected Adhika Jyeshtha (Malmaas) in 2026", y2026.months.any { it.isAdhika && "Jyeshtha" in it.name })

    val periodTitles2026 = y2026.sacredPeriods.map { it.title }
    assertTrue("Missing Khar Maas (Meena) in 2026: $periodTitles2026", "Khar Maas (Meena)" in periodTitles2026)
    assertTrue("Missing Khar Maas (Dhanu) in 2026: $periodTitles2026", "Khar Maas (Dhanu)" in periodTitles2026)
    assertTrue("Missing Malmaas in 2026: $periodTitles2026", "Malmaas / Purushottam Maas" in periodTitles2026)
    assertTrue("Missing Chaturmas in 2026: $periodTitles2026", "Chaturmas" in periodTitles2026)
    assertTrue("Missing Pitru Paksha in 2026: $periodTitles2026", "Pitru Paksha (Shraddha)" in periodTitles2026)
    assertTrue("Missing Sawan period in 2026: $periodTitles2026", "Sawan (Shravana Maas)" in periodTitles2026)
    assertTrue("Missing Kartik period in 2026: $periodTitles2026", "Kartik Maas" in periodTitles2026)
    assertTrue("Missing Magh period in 2026: $periodTitles2026", "Magh Maas" in periodTitles2026)
    assertTrue(
      "All sacred periods must have start <= end",
      y2026.sacredPeriods.all { !it.startDate.isAfter(it.endDate) },
    )

    val y2025 =
      com.example.data.HinduMonthPeriodEngine.getYearPeriods(
        2025,
        com.example.model.LunarSystem.PURNIMANTA,
      )
    assertTrue("Expected at least 12 Hindu months in 2025", y2025.months.size >= 12)
    assertFalse("Did not expect Malmaas in 2025", y25HasAdhika(y2025))
    assertTrue("Missing Chaturmas in 2025", y2025.sacredPeriods.any { it.title == "Chaturmas" })
    assertEquals(1, y2025.sacredPeriods.count { it.title == "Chaturmas" })
  }

  private fun y25HasAdhika(periods: com.example.data.YearHinduPeriods): Boolean =
    periods.months.any { it.isAdhika }
}
