package com.example.data

import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.model.IndianHoliday
import java.time.LocalDate
import java.time.YearMonth

/**
 * Pure offline helper for India's major Kumbh Mela, Ardh Kumbh, Simhastha, and Prayagraj
 * Triveni Sangam Snan observances (1980–2050).
 */
object KumbhMelaEngine {

  private val PRAYAGRAJ_MAHA_KUMBH_YEARS = setOf(2025)
  private val PRAYAGRAJ_PURNA_KUMBH_YEARS = setOf(1989, 2001, 2013, 2037, 2049)
  private val PRAYAGRAJ_ARDH_KUMBH_YEARS = setOf(1983, 1995, 2007, 2019, 2031, 2043)

  private val HARIDWAR_PURNA_KUMBH_YEARS = setOf(1986, 1998, 2010, 2021, 2033, 2045)
  private val HARIDWAR_ARDH_KUMBH_YEARS = setOf(1992, 2004, 2016, 2027, 2039)

  private val NASHIK_SIMHASTHA_YEARS = setOf(1991, 2003, 2015, 2027, 2039)
  private val UJJAIN_SIMHASTHA_YEARS = setOf(1980, 1992, 2004, 2016, 2028, 2040)

  private val VERIFIED_FIXED_KUMBH_EVENTS =
    listOf(
      // Nashik-Trimbakeshwar Simhastha Kumbh Mela 2027 (official Akhada Amrit Snan dates)
      IndianHoliday(
        date = LocalDate.of(2027, 8, 2),
        title = "Nashik-Trimbakeshwar Kumbh Mela — First Amrit Snan",
        category = HolidayCategory.FESTIVAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Simhastha Kumbh • Godavari Sangam",
        summary = "Pratham Shahi / Amrit Snan on Ashadha Somvati Amavasya at Nashik & Trimbakeshwar",
      ),
      IndianHoliday(
        date = LocalDate.of(2027, 8, 31),
        title = "Nashik-Trimbakeshwar Kumbh Mela — Main Amrit Snan",
        category = HolidayCategory.FESTIVAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Simhastha Kumbh • Godavari Sangam",
        summary = "Principal Amrit Snan on Shravana Amavasya at Ramkund & Kushavarta Kund",
      ),
      IndianHoliday(
        date = LocalDate.of(2027, 9, 11),
        title = "Nashik Simhastha Kumbh — Third Amrit Snan",
        category = HolidayCategory.FESTIVAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Simhastha Kumbh • Ramkund, Nashik",
        summary = "Vaishnava Akhadas Amrit Snan on Bhadrapada Shukla Ekadashi",
      ),
      IndianHoliday(
        date = LocalDate.of(2027, 9, 12),
        title = "Trimbakeshwar Simhastha Kumbh — Third Amrit Snan",
        category = HolidayCategory.FESTIVAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Simhastha Kumbh • Kushavarta Kund",
        summary = "Shaiva Akhadas Amrit Snan on Bhadrapada Shukla Dwadashi",
      ),
    )

  fun prayagrajKumbhLabel(year: Int): String? =
    when (year) {
      in PRAYAGRAJ_MAHA_KUMBH_YEARS -> "Prayagraj Maha Kumbh"
      in PRAYAGRAJ_PURNA_KUMBH_YEARS -> "Prayagraj Kumbh Mela"
      in PRAYAGRAJ_ARDH_KUMBH_YEARS -> "Prayagraj Ardh Kumbh"
      else -> null
    }

  fun haridwarKumbhLabel(year: Int): String? =
    when (year) {
      in HARIDWAR_PURNA_KUMBH_YEARS -> "Haridwar Kumbh Mela"
      in HARIDWAR_ARDH_KUMBH_YEARS -> "Haridwar Ardh Kumbh"
      else -> null
    }

  fun isNashikSimhasthaYear(year: Int): Boolean = year in NASHIK_SIMHASTHA_YEARS

  fun hasVerifiedFixedNashikDates(year: Int): Boolean = year == 2027

  fun isUjjainSimhasthaYear(year: Int): Boolean = year in UJJAIN_SIMHASTHA_YEARS

  fun computeVerifiedMonthEvents(yearMonth: YearMonth): List<IndianHoliday> =
    VERIFIED_FIXED_KUMBH_EVENTS.filter { YearMonth.from(it.date) == yearMonth }
}
