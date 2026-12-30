package com.example

import com.example.data.HinduPanchangEngine
import com.example.model.CalendarSettings
import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.model.IndiaState
import com.example.model.IndianHoliday
import com.example.model.LunarSystem
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun default_state_is_uttar_pradesh_and_all_28_states_exist() {
    assertEquals(IndiaState.UTTAR_PRADESH, CalendarSettings().selectedState)
    assertEquals(false, CalendarSettings().showPanchangObservances)
    assertEquals(28, IndiaState.entries.size)
    assertEquals(28, IndiaState.entries.map { it.code }.toSet().size)
    assertEquals(28, IndiaState.entries.map { it.displayName }.toSet().size)
    assertEquals(28, IndiaState.entries.chunked(3).flatten().size)
  }

  @Test
  fun panchang_holidays_show_all_india_for_every_state() {
    IndiaState.entries.forEach { state ->
      val janHolidays = HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 1), state)
      assertTrue(janHolidays.any { it.title == "Lohri" })
      assertTrue(janHolidays.any { "Mattu Pongal" in it.title })
    }
  }

  @Test
  fun panchang_computes_state_specific_muhurat_lagna_snan_vrat_and_grahan() {
    val assam = HinduPanchangEngine.computePanchang(LocalDate.of(2026, 8, 15), IndiaState.ASSAM)
    val gujarat = HinduPanchangEngine.computePanchang(LocalDate.of(2026, 8, 15), IndiaState.GUJARAT)

    assertNotEquals(assam.sunriseIst, gujarat.sunriseIst)
    assertTrue(assam.brahmaMuhurat.contains("–"))
    assertTrue(assam.abhijitMuhurat.contains("–"))
    assertTrue(assam.rahuKaal.contains("–"))
    assertTrue(assam.udayaLagna.contains("Lagna") && assam.udayaLagna.contains("–"))
    assertTrue(assam.snanDaanNote.contains("Brahmaputra") && assam.snanDaanNote.contains("–"))
    assertTrue(gujarat.snanDaanNote.contains("Narmada") && gujarat.snanDaanNote.contains("–"))
    assertTrue(assam.vratNote.contains("–"))

    // Purnimanta vs Amanta difference during Krishna Paksha (e.g., 2026-09-04 Krishna Janmashtami)
    val upKrishna =
      HinduPanchangEngine.computePanchang(LocalDate.of(2026, 9, 4), IndiaState.UTTAR_PRADESH)
    val mhKrishna =
      HinduPanchangEngine.computePanchang(LocalDate.of(2026, 9, 4), IndiaState.MAHARASHTRA)
    assertEquals(LunarSystem.PURNIMANTA.label, upKrishna.lunarSystemLabel)
    assertEquals(LunarSystem.AMANTA.label, mhKrishna.lunarSystemLabel)
    assertNotEquals(
      "Expected Purnimanta (${upKrishna.masaName}, tithi=${upKrishna.tithiNumber}, adhika=${upKrishna.isAdhikaMasa}) != Amanta (${mhKrishna.masaName})",
      upKrishna.masaName,
      mhKrishna.masaName,
    )

    // Chandra Grahan on 2026-03-03
    val grahanDay =
      HinduPanchangEngine.computePanchang(LocalDate.of(2026, 3, 3), IndiaState.WEST_BENGAL)
    assertTrue(grahanDay.grahanNote?.contains("Grahan") == true)

    val marchHolidays =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 3), IndiaState.WEST_BENGAL)
    assertTrue(marchHolidays.any { it.date == LocalDate.of(2026, 3, 3) && "Grahan" in it.title })
  }

  @Test
  fun panchang_toggle_off_keeps_settings_flag_false_for_daily_card_only() {
    val toggleOff = CalendarSettings(showPanchangObservances = false)
    assertEquals(false, toggleOff.showPanchangObservances)
    val marchHolidays =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 3), IndiaState.WEST_BENGAL)
    assertTrue(marchHolidays.any { "Grahan" in it.title })
    assertTrue(marchHolidays.any { "Holi" in it.title })
  }

  @Test
  fun all_india_holidays_festivals_grahan_jayantis_and_days_have_no_duplicates() {
    val context = com.example.data.IndianHolidayRepository::class.java
    assertTrue(context.simpleName.isNotBlank())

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
        val nonPanchang = list.filter { it.category != HolidayCategory.PANCHANG }
        val purnimaOrAmavasyaDup =
          nonPanchang.isNotEmpty() &&
            list.any {
              it.category == HolidayCategory.PANCHANG &&
                ("Purnima (Snan-Daan)" in it.title || "Amavasya (Snan-Daan)" in it.title)
            }
        assertEquals(
          "Duplicate festival + Purnima/Amavasya Snan-Daan on $date: ${list.map { it.title }}",
          false,
          purnimaOrAmavasyaDup,
        )
      }
    }
  }

  @Test
  fun jan_2026_and_full_range_include_all_india_festivals_and_days() {
    val janList = HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 1), IndiaState.TAMIL_NADU)
    assertTrue(janList.any { "Makar Sankranti" in it.title && it.category == HolidayCategory.FESTIVAL })
    assertTrue(janList.any { it.date == LocalDate.of(2026, 1, 23) && it.category == HolidayCategory.FESTIVAL })
    assertTrue(janList.any { it.title == "Lohri" })
    assertTrue(janList.any { "Mattu Pongal" in it.title })
    assertTrue(janList.any { it.category == HolidayCategory.PANCHANG })

    for (year in listOf(1980, 1995, 2010, 2035, 2050)) {
      val yearly =
        (1..12).flatMap { m ->
          HinduPanchangEngine.computeMonthHolidays(YearMonth.of(year, m), IndiaState.UTTAR_PRADESH)
        }
      assertTrue("Missing Diwali in $year", yearly.any { "Diwali" in it.title })
      assertTrue("Missing Holi in $year", yearly.any { "Holi" in it.title })
      assertTrue("Missing Ekadashi in $year", yearly.any { "Ekadashi" in it.title })
      assertTrue("Missing Maha Shivaratri in $year", yearly.any { "Maha Shivaratri" in it.title })
    }

    for (month in 1..12) {
      val list = HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, month), IndiaState.UTTAR_PRADESH)
      assertTrue("Expected non-empty lunar list for 2026-$month", list.isNotEmpty())
    }
    val dec2026 = HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 12), IndiaState.UTTAR_PRADESH)
    assertTrue("Expected Vivah Panchami in Dec 2026", dec2026.any { it.title == "Vivah Panchami" })
    assertTrue("Expected Gita Jayanti in Dec 2026", dec2026.any { it.title == "Gita Jayanti" })
    assertTrue("Expected Dattatreya Jayanti in Dec 2026", dec2026.any { it.title == "Dattatreya Jayanti" })
  }

  @Test
  fun startup_dates_and_all_states_compute_without_errors() {
    val dates = listOf(LocalDate.now(), LocalDate.of(1980, 1, 1), LocalDate.of(2026, 12, 10), LocalDate.of(2050, 12, 31))
    dates.forEach { date ->
      IndiaState.entries.forEach { state ->
        val info = HinduPanchangEngine.computePanchang(date, state)
        assertTrue(info.tithiName.isNotBlank())
        assertTrue(info.nakshatraName.isNotBlank())
        assertTrue(info.udayaLagna.isNotBlank())
      }
      val holidays = HinduPanchangEngine.computeMonthHolidays(YearMonth.from(date), IndiaState.UTTAR_PRADESH)
      assertTrue(holidays.distinctBy { it.date to it.title }.size == holidays.size)
    }
  }

  @Test
  fun dec_2026_same_day_festivals_group_cleanly() {
    val decHolidays =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 12), IndiaState.UTTAR_PRADESH)
    val grouped = decHolidays.groupBy { it.date }
    val dec4Titles = grouped[LocalDate.of(2026, 12, 4)].orEmpty().map { it.title }
    assertTrue("Expected Rama Ekadashi on 2026-12-04", "Rama Ekadashi" in dec4Titles)

    val janHolidays =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 1), IndiaState.TAMIL_NADU)
    val janGrouped = janHolidays.groupBy { it.date }
    assertTrue("Expected grouped entries to preserve total count", janGrouped.values.sumOf { it.size } == janHolidays.size)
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
    // Guru Gobind Singh Jayanti (Pausha Shukla Saptami) falls in Dec/Jan so a given Gregorian year can have 0, 1, or 2 dates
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
  fun upcoming_holiday_scroll_index_targets_current_or_next_date() {
    val ym = YearMonth.of(2026, 12)
    val dates =
      listOf(
        LocalDate.of(2026, 12, 1),
        LocalDate.of(2026, 12, 2),
        LocalDate.of(2026, 12, 9),
        LocalDate.of(2026, 12, 15),
        LocalDate.of(2026, 12, 25),
      )

    // Today is day 4 -> upcoming festival is day 9 (index 2)
    assertEquals(
      2,
      com.example.ui.firstUpcomingHolidayGroupIndex(ym, LocalDate.of(2026, 12, 4), dates),
    )
    // Today is day 9 -> current festival is day 9 (index 2)
    assertEquals(
      2,
      com.example.ui.firstUpcomingHolidayGroupIndex(ym, LocalDate.of(2026, 12, 9), dates),
    )
    // Different month -> always starts at index 0
    assertEquals(
      0,
      com.example.ui.firstUpcomingHolidayGroupIndex(YearMonth.of(2027, 1), LocalDate.of(2026, 12, 4), dates),
    )
    // Past all festivals in the month -> scrolls to most recent previous festival (index 4 / day 25)
    assertEquals(
      dates.lastIndex,
      com.example.ui.firstUpcomingHolidayGroupIndex(ym, LocalDate.of(2026, 12, 30), dates),
    )
    // Empty list -> safely returns 0
    assertEquals(
      0,
      com.example.ui.firstUpcomingHolidayGroupIndex(ym, LocalDate.of(2026, 12, 30), emptyList()),
    )
  }

  @Test
  fun grahan_and_kumbh_mela_sangam_snan_events_appear_in_list() {
    // Main Chandra Grahan on 2026-03-03 promoted to FESTIVAL with visible + Sutak tag
    val mar2026 =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 3), IndiaState.WEST_BENGAL)
    val chandra = mar2026.firstOrNull { it.date == LocalDate.of(2026, 3, 3) && "Chandra Grahan" in it.title }
    assertTrue("Expected main Chandra Grahan on 2026-03-03", chandra != null)
    assertEquals(HolidayCategory.FESTIVAL, chandra?.category)
    assertTrue("Expected visible/Sutak tag on 2026-03-03 Chandra Grahan", chandra?.stateTag?.contains("Visible") == true)

    // Main Surya Grahan on 2027-08-02 promoted to FESTIVAL
    val aug2027 =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2027, 8), IndiaState.UTTAR_PRADESH)
    val surya = aug2027.firstOrNull { it.date == LocalDate.of(2027, 8, 2) && "Surya Grahan" in it.title }
    assertTrue("Expected main Surya Grahan on 2027-08-02", surya != null)
    assertEquals(HolidayCategory.FESTIVAL, surya?.category)
    assertTrue("Expected visible tag on 2027-08-02 Surya Grahan", surya?.stateTag?.contains("Visible") == true)

    // Prayagraj Maha Kumbh 2025 + regular Sangam Snan in 2026
    val jan2025 =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2025, 1), IndiaState.UTTAR_PRADESH)
    assertTrue("Expected Maha Kumbh Mauni Amavasya in Jan 2025", jan2025.any { "Mauni Amavasya" in it.title && "Maha Kumbh" in it.title })
    assertTrue("Expected Maha Kumbh Pausha Purnima in Jan 2025", jan2025.any { "Pausha Purnima" in it.title && "Maha Kumbh" in it.title })
    assertTrue("Expected Makar Sankranti Sangam Snan in Jan 2025", jan2025.any { "Makar Sankranti" in it.title && "Sangam Snan" in it.stateTag })

    val jan2026 =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 1), IndiaState.UTTAR_PRADESH)
    assertTrue("Expected Sangam Snan on Mauni Amavasya Jan 2026", jan2026.any { "Mauni Amavasya" in it.title && "Sangam Snan" in it.title && it.category == HolidayCategory.FESTIVAL })

    // No duplicate Amavasya/Purnima Snan-Daan on Mauni Amavasya or Pausha Purnima
    for (year in listOf(2025, 2026, 2027, 2028)) {
      for (month in 1..12) {
        val list = HinduPanchangEngine.computeMonthHolidays(YearMonth.of(year, month), IndiaState.UTTAR_PRADESH)
        assertEquals(
          "Duplicate titles in $year-$month",
          list.size,
          list.distinctBy { it.date to it.title }.size,
        )
        list.groupBy { it.date }.forEach { (d, dayList) ->
          val hasNonPanchang = dayList.any { it.category != HolidayCategory.PANCHANG }
          val hasGenericMoonSnan =
            dayList.any {
              it.category == HolidayCategory.PANCHANG &&
                ("Purnima (Snan-Daan)" in it.title || "Amavasya (Snan-Daan)" in it.title)
            }
          assertTrue("Duplicate generic moon snan-daan on $d: ${dayList.map { it.title }}", !(hasNonPanchang && hasGenericMoonSnan))
        }
      }
    }

    // Verified Nashik-Trimbakeshwar 2027 Amrit Snan dates & Haridwar Ardh Kumbh 2027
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

    // Ujjain Simhastha 2028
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

    assertEquals(
      R.drawable.ic_event_eclipse,
      com.example.ui.resolveHolidayIconRes(sample("Purna Chandra Grahan", HolidayCategory.FESTIVAL, "Visible")),
    )
    assertEquals(
      R.drawable.ic_event_snan,
      com.example.ui.resolveHolidayIconRes(sample("Mauni Amavasya (Sangam Snan)", HolidayCategory.FESTIVAL, "Prayagraj")),
    )
    assertEquals(
      R.drawable.ic_event_muslim,
      com.example.ui.resolveHolidayIconRes(sample("Eid-ul-Fitr", HolidayCategory.FESTIVAL, "Muslim")),
    )
    assertEquals(
      R.drawable.ic_event_christian,
      com.example.ui.resolveHolidayIconRes(sample("Christmas", HolidayCategory.FESTIVAL, "Christian")),
    )
    assertEquals(
      R.drawable.ic_event_national,
      com.example.ui.resolveHolidayIconRes(sample("Republic Day", HolidayCategory.NATIONAL, "India")),
    )
    assertEquals(
      R.drawable.ic_event_jayanti,
      com.example.ui.resolveHolidayIconRes(sample("Guru Nanak Jayanti", HolidayCategory.JAYANTI, "Sikh")),
    )
    assertEquals(
      R.drawable.ic_event_day,
      com.example.ui.resolveHolidayIconRes(sample("Teachers' Day", HolidayCategory.DAYS, "India")),
    )
    assertEquals(
      R.drawable.ic_event_panchang,
      com.example.ui.resolveHolidayIconRes(sample("Pradosh Vrat", HolidayCategory.PANCHANG, "All India")),
    )
    assertEquals(
      R.drawable.ic_event_diya,
      com.example.ui.resolveHolidayIconRes(sample("Diwali", HolidayCategory.FESTIVAL, "Hindu")),
    )
  }
}
