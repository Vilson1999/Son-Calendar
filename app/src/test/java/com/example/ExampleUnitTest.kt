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
}
