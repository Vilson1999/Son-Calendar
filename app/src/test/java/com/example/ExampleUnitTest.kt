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
    assertEquals(28, IndiaState.entries.size)
    assertEquals(28, IndiaState.entries.map { it.code }.toSet().size)
    assertEquals(28, IndiaState.entries.map { it.displayName }.toSet().size)
    assertEquals(28, IndiaState.entries.chunked(3).flatten().size)
  }

  @Test
  fun festivals_and_holidays_always_match_all_india_regardless_of_state() {
    val northHoliday =
      IndianHoliday(
        date = LocalDate.of(2026, 1, 13),
        title = "Lohri",
        category = HolidayCategory.REGIONAL,
        region = IndiaRegion.NORTH,
        stateTag = "Punjab & North India",
        summary = "Harvest bonfire",
      )
    val southHoliday =
      IndianHoliday(
        date = LocalDate.of(2026, 1, 15),
        title = "Mattu Pongal",
        category = HolidayCategory.REGIONAL,
        region = IndiaRegion.SOUTH,
        stateTag = "Tamil Nadu",
        summary = "Pongal",
      )

    IndiaState.entries.forEach { state ->
      val settings = CalendarSettings(selectedState = state)
      assertTrue(settings.matches(northHoliday))
      assertTrue(settings.matches(southHoliday))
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
  fun important_panchang_events_marked_while_ordinary_day_has_none() {
    val ordinaryDay =
      HinduPanchangEngine.computePanchang(LocalDate.of(2026, 12, 9), IndiaState.UTTAR_PRADESH)
    assertEquals(false, ordinaryDay.isImportantGrahan)
    assertEquals(null, ordinaryDay.importantMuhuratNote)
    assertEquals(false, ordinaryDay.isImportantLagna)
    assertEquals(false, ordinaryDay.isImportantSnanDaan)
    assertEquals(null, ordinaryDay.importantVratNote)

    // Very important Grahan + Purnima Snan/Daan + Purnima Vrat
    val grahanPurnima =
      HinduPanchangEngine.computePanchang(LocalDate.of(2026, 3, 3), IndiaState.WEST_BENGAL)
    assertTrue(grahanPurnima.isImportantGrahan)
    assertTrue(grahanPurnima.isImportantSnanDaan)
    assertTrue(grahanPurnima.importantVratNote?.contains("Purnima Vrat") == true)

    // Very important Ekadashi Snan/Daan + Ekadashi Vrat (Dec 20, 2026)
    val ekadashiDay =
      HinduPanchangEngine.computePanchang(LocalDate.of(2026, 12, 20), IndiaState.UTTAR_PRADESH)
    assertTrue(ekadashiDay.isImportantSnanDaan)
    assertTrue(ekadashiDay.importantVratNote?.contains("Ekadashi") == true)

    // Very important Muhurat & Lagna festival (Akshaya Tritiya, April 2026)
    val akshayaDate =
      HinduPanchangEngine.computeMonthHolidays(YearMonth.of(2026, 4), IndiaState.UTTAR_PRADESH)
        .first { "Akshaya Tritiya" in it.title }
        .date
    val akshayaDay =
      HinduPanchangEngine.computePanchang(akshayaDate, IndiaState.UTTAR_PRADESH)
    assertTrue(akshayaDay.importantMuhuratNote != null)
    assertTrue(akshayaDay.isImportantLagna)
    assertTrue(akshayaDay.isImportantSnanDaan)

    // Toggle off hides routine Panchang items in monthly list but keeps Grahan
    val toggleOff = CalendarSettings(showPanchangObservances = false)
    val grahanHoliday =
      IndianHoliday(
        date = LocalDate.of(2026, 3, 3),
        title = "Chandra Grahan",
        category = HolidayCategory.PANCHANG,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "West Bengal",
        summary = "Lunar Eclipse",
      )
    val routinePanchang =
      IndianHoliday(
        date = LocalDate.of(2026, 12, 20),
        title = "Mokshada Ekadashi",
        category = HolidayCategory.PANCHANG,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Uttar Pradesh",
        summary = "Ekadashi",
      )
    assertTrue(toggleOff.matches(grahanHoliday))
    assertEquals(false, toggleOff.matches(routinePanchang))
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
}
