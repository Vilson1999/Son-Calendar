package com.example.data

import java.time.LocalDate
import kotlin.math.PI

internal object PanchangConstants {
  const val DEG_TO_RAD = PI / 180.0
  const val RAD_TO_DEG = 180.0 / PI
  const val SYNODIC_MONTH = 29.530588853
  const val OBLIQUITY_RAD = 23.4392911 * DEG_TO_RAD

  val MASA_NAMES =
    listOf(
      "Chaitra",
      "Vaishakha",
      "Jyeshtha",
      "Ashadha",
      "Shravana",
      "Bhadrapada",
      "Ashwin",
      "Kartika",
      "Margashirsha",
      "Pausha",
      "Magha",
      "Phalguna",
    )

  val TITHI_NAMES =
    listOf(
      "Pratipada",
      "Dwitiya",
      "Tritiya",
      "Chaturthi",
      "Panchami",
      "Shashthi",
      "Saptami",
      "Ashtami",
      "Navami",
      "Dashami",
      "Ekadashi",
      "Dwadashi",
      "Trayodashi",
      "Chaturdashi",
    )

  val NAKSHATRA_NAMES =
    listOf(
      "Ashwini",
      "Bharani",
      "Krittika",
      "Rohini",
      "Mrigashira",
      "Ardra",
      "Punarvasu",
      "Pushya",
      "Ashlesha",
      "Magha",
      "Purva Phalguni",
      "Uttara Phalguni",
      "Hasta",
      "Chitra",
      "Swati",
      "Vishakha",
      "Anuradha",
      "Jyeshtha",
      "Mula",
      "Purva Ashadha",
      "Uttara Ashadha",
      "Shravana",
      "Dhanishta",
      "Shatabhisha",
      "Purva Bhadrapada",
      "Uttara Bhadrapada",
      "Revati",
    )

  val RASHI_NAMES =
    listOf(
      "Mesha",
      "Vrishabha",
      "Mithuna",
      "Karka",
      "Simha",
      "Kanya",
      "Tula",
      "Vrishchika",
      "Dhanu",
      "Makara",
      "Kumbha",
      "Meena",
    )

  val SHUKLA_EKADASHI_NAMES =
    listOf(
      "Kamada Ekadashi",
      "Mohini Ekadashi",
      "Nirjala Ekadashi",
      "Devshayani Ekadashi",
      "Shravana Putrada Ekadashi",
      "Parsva Ekadashi",
      "Papankusha Ekadashi",
      "Devutthana Ekadashi",
      "Mokshada Ekadashi",
      "Pausha Putrada Ekadashi",
      "Jaya Ekadashi",
      "Amalaki Ekadashi",
    )

  val KRISHNA_EKADASHI_NAMES =
    listOf(
      "Papamochani Ekadashi",
      "Varuthini Ekadashi",
      "Apara Ekadashi",
      "Yogini Ekadashi",
      "Kamika Ekadashi",
      "Aja Ekadashi",
      "Indira Ekadashi",
      "Rama Ekadashi",
      "Utpanna Ekadashi",
      "Saphala Ekadashi",
      "Shattila Ekadashi",
      "Vijaya Ekadashi",
    )

  val SHUBH_VIVAH_NAKSHATRAS = setOf(4, 5, 10, 12, 13, 15, 17, 19, 21, 22, 23, 26, 27)
  val RIKTA_TITHIS = setOf(4, 9, 14, 19, 24, 29)
}

internal data class LunarSnapshot(
  val tithi: Int, // 1..30
  val nakshatra: Int, // 1..27
  val karanaIndex: Int, // 1..60
  val sunSidereal: Double,
  val moonSidereal: Double,
  val sunRashi: Int, // 0..11
  val amantaMasaIndex: Int, // 0..11 (0=Chaitra..11=Phalguna)
  val isAdhikaMasa: Boolean,
)

internal data class GrahanEvent(
  val date: LocalDate,
  val isSolar: Boolean,
  val isMajorEclipse: Boolean,
  val title: String,
  val isVisibleInState: Boolean,
  val peakIstFormatted: String,
  val stateTag: String,
  val summary: String,
)
