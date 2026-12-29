package com.example.data

import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.model.IndiaState
import com.example.model.IndianHoliday
import com.example.model.LunarSystem
import com.example.model.PanchangDayInfo
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure offline astronomical Hindu Panchang and Pan-India festival engine (1980–2050).
 * Uses Jean Meeus solar/lunar orbital terms with Lahiri Chitrapaksha Ayanamsa and
 * state-specific coordinates for Sunrise, Sunset, Muhurat, Lagna, Grahan, Snan/Daan, and Vrat.
 */
object HinduPanchangEngine {

  private const val DEG_TO_RAD = PI / 180.0
  private const val RAD_TO_DEG = 180.0 / PI
  private const val SYNODIC_MONTH = 29.530588853
  private const val OBLIQUITY_RAD = 23.4392911 * DEG_TO_RAD

  private val MASA_NAMES =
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

  private val TITHI_NAMES =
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

  private val NAKSHATRA_NAMES =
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

  private val RASHI_NAMES =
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

  private val SHUKLA_EKADASHI_NAMES =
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

  private val KRISHNA_EKADASHI_NAMES =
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

  private val SHUBH_VIVAH_NAKSHATRAS = setOf(4, 5, 10, 12, 13, 15, 17, 19, 21, 22, 23, 26, 27)
  private val RIKTA_TITHIS = setOf(4, 9, 14, 19, 24, 29)

  private data class LunarSnapshot(
    val tithi: Int, // 1..30
    val nakshatra: Int, // 1..27
    val karanaIndex: Int, // 1..60
    val sunSidereal: Double,
    val moonSidereal: Double,
    val sunRashi: Int, // 0..11
    val amantaMasaIndex: Int, // 0..11 (0=Chaitra..11=Phalguna)
    val isAdhikaMasa: Boolean,
  )

  private data class GrahanEvent(
    val date: LocalDate,
    val isSolar: Boolean,
    val isMajorEclipse: Boolean,
    val title: String,
    val isVisibleInState: Boolean,
    val peakIstFormatted: String,
    val stateTag: String,
    val summary: String,
  )

  fun computePanchang(
    date: LocalDate,
    state: IndiaState = IndiaState.UTTAR_PRADESH,
  ): PanchangDayInfo {
    val (sunriseHours, sunsetHours) = computeSunriseSunsetIst(date, state.latitude, state.longitude)
    val jdSunrise = julianDayIst(date, sunriseHours)
    val snap = snapshotAt(jdSunrise)
    val prevSunSnap = snapshotAt(julianDayIst(date.minusDays(1), sunriseHours))
    val pradoshSnap = snapshotAt(julianDayIst(date, sunsetHours + 0.5))
    val moonriseSnap = snapshotAt(julianDayIst(date, 20.5))
    val nishitaSnap = snapshotAt(julianDayIst(date, 23.75))

    val isShukla = snap.tithi <= 15
    val paksha = if (isShukla) "Shukla" else "Krishna"
    val tithiName =
      when (snap.tithi) {
        15 -> "Purnima"
        30 -> "Amavasya"
        else -> {
          val offset = if (isShukla) snap.tithi - 1 else snap.tithi - 16
          TITHI_NAMES[offset.coerceIn(0, 13)]
        }
      }

    val isPurnimanta = state.lunarSystem == LunarSystem.PURNIMANTA
    val displayMasaIndex =
      if (isPurnimanta && snap.tithi > 15 && !snap.isAdhikaMasa) {
        (snap.amantaMasaIndex + 1) % 12
      } else {
        snap.amantaMasaIndex
      }
    val masaBase = MASA_NAMES[displayMasaIndex]
    val masaName = if (snap.isAdhikaMasa) "Adhika $masaBase" else masaBase

    // Vikram Samvat starts in Chaitra Shukla 1 (March-April)
    val beforeChaitra =
      date.monthValue <= 2 ||
        (date.monthValue <= 4 && snap.amantaMasaIndex >= 10)
    val vikramSamvat = if (beforeChaitra) date.year + 56 else date.year + 57

    // Sunrise/Sunset, Brahma Muhurat, Abhijit Muhurat, Rahu Kaal
    val dayDuration = (sunsetHours - sunriseHours).coerceAtLeast(8.0)
    val solarNoon = (sunriseHours + sunsetHours) / 2.0
    val abhijitHalf = (dayDuration / 15.0) / 2.0 // ~1 Muhurta (1/15th of daytime)
    val brahmaStart = sunriseHours - 1.6 // 96 mins before sunrise
    val brahmaEnd = sunriseHours - 0.8 // 48 mins before sunrise

    val rahuSegmentIndex =
      when (date.dayOfWeek) {
        DayOfWeek.MONDAY -> 1
        DayOfWeek.SATURDAY -> 2
        DayOfWeek.FRIDAY -> 3
        DayOfWeek.WEDNESDAY -> 4
        DayOfWeek.THURSDAY -> 5
        DayOfWeek.TUESDAY -> 6
        DayOfWeek.SUNDAY -> 7
      }
    val segmentLength = dayDuration / 8.0
    val rahuStart = sunriseHours + rahuSegmentIndex * segmentLength
    val rahuEnd = rahuStart + segmentLength

    // Udaya Lagna at Sunrise + transition end time for selected state
    val udayaLagnaRashi = computeSiderealLagnaRashi(jdSunrise, state.latitude, state.longitude)
    val lagnaEndHours =
      findLagnaEndHoursIst(date, sunriseHours, udayaLagnaRashi, state.latitude, state.longitude)
    val udayaLagna =
      "${RASHI_NAMES[udayaLagnaRashi]} Lagna (${formatIstTime(sunriseHours)}–${formatIstTime(lagnaEndHours)})"

    // Grahan check for this date & state
    val grahanEvent = findGrahanOnDate(date, state)

    // Lagna / Vivah & Shubh Muhurat evaluation
    val isKharmas = snap.sunRashi == 8 || snap.sunRashi == 11
    val isChaturmas =
      !snap.isAdhikaMasa &&
        ((snap.amantaMasaIndex == 3 && snap.tithi >= 11) ||
          snap.amantaMasaIndex in 4..6 ||
          (snap.amantaMasaIndex == 7 && snap.tithi <= 11))
    val isBhadra = snap.karanaIndex in 2..57 && (snap.karanaIndex - 2) % 7 == 6
    val isRikta = snap.tithi in RIKTA_TITHIS
    val isShubhNakshatra = snap.nakshatra in SHUBH_VIVAH_NAKSHATRAS
    val isShubhVivahDay =
      isShubhNakshatra &&
        !isKharmas &&
        !isChaturmas &&
        !snap.isAdhikaMasa &&
        !isBhadra &&
        !isRikta &&
        snap.tithi != 30 &&
        date.dayOfWeek != DayOfWeek.TUESDAY &&
        !(grahanEvent != null && grahanEvent.isVisibleInState)

    val lagnaMuhuratNote =
      when {
        grahanEvent != null && grahanEvent.isVisibleInState -> "Grahan Sutak"
        snap.isAdhikaMasa -> "Malmas (Adhika)"
        isKharmas -> "Kharmas"
        isChaturmas -> "Chaturmas"
        snap.tithi == 30 -> "Amavasya"
        isBhadra || isRikta -> "Madhyam (${tithiName})"
        isShubhVivahDay ->
          "Shubh Vivah (${NAKSHATRA_NAMES[(snap.nakshatra - 1).coerceIn(0, 26)]})"
        else -> "Madhyam Shubh"
      }

    // Snan / Daan timings for selected state
    val isSankranti = snap.sunRashi != prevSunSnap.sunRashi
    val arunodayaStart = formatIstTime(sunriseHours - 0.8)
    val sangavaEnd = formatIstTime(sunriseHours + 1.6)
    val middayTime = formatIstTime(solarNoon)

    val snanDaanNote =
      when {
        grahanEvent != null && grahanEvent.isVisibleInState ->
          "${grahanEvent.peakIstFormatted}–${formatIstTime(sunsetHours)} • Moksha Snan & Daan (${state.sacredRiver})"
        isSankranti && snap.sunRashi == 9 ->
          "$arunodayaStart–$middayTime • Makar Sankranti Snan & Daan (${state.sacredRiver})"
        isSankranti ->
          "$arunodayaStart–$middayTime • ${RASHI_NAMES[snap.sunRashi]} Sankranti Snan & Daan"
        snap.tithi == 15 ->
          "$arunodayaStart–$middayTime • $masaBase Purnima Snan & Daan (${state.sacredRiver})"
        snap.tithi == 30 ->
          "$arunodayaStart–$middayTime • $masaBase Amavasya Snan & Daan (${state.sacredRiver})"
        snap.tithi == 11 || snap.tithi == 26 ->
          "$arunodayaStart–$sangavaEnd • Ekadashi Snan & Daan"
        !snap.isAdhikaMasa && snap.amantaMasaIndex == 1 && snap.tithi == 3 ->
          "$arunodayaStart–$middayTime • Akshaya Tritiya Snan & Daan"
        !snap.isAdhikaMasa && snap.amantaMasaIndex == 2 && snap.tithi == 10 ->
          "$arunodayaStart–$middayTime • Ganga Dussehra Snan & Daan (${state.sacredRiver})"
        else ->
          "$arunodayaStart–$sangavaEnd • Pratah Snan & Daan (${state.sacredRiver})"
      }

    // Vrat evaluation + timings for selected state
    val sunriseStr = formatIstTime(sunriseHours)
    val sunsetStr = formatIstTime(sunsetHours)
    val pradoshEndStr = formatIstTime(sunsetHours + 2.4)
    val vratSignals = mutableListOf<String>()
    if ((snap.tithi == 11 || snap.tithi == 26) && prevSunSnap.tithi != snap.tithi) {
      val ekTitle =
        if (snap.isAdhikaMasa) {
          if (snap.tithi == 11) "Padmini Ekadashi" else "Parama Ekadashi"
        } else {
          if (snap.tithi == 11) SHUKLA_EKADASHI_NAMES[snap.amantaMasaIndex]
          else KRISHNA_EKADASHI_NAMES[snap.amantaMasaIndex]
        }
      vratSignals.add("$ekTitle ($sunriseStr onwards)")
    }
    if ((pradoshSnap.tithi == 13 || pradoshSnap.tithi == 28)) {
      val pradoshTitle =
        when (date.dayOfWeek) {
          DayOfWeek.MONDAY -> "Soma Pradosh"
          DayOfWeek.TUESDAY -> "Bhauma Pradosh"
          DayOfWeek.SATURDAY -> "Shani Pradosh"
          else -> "Pradosh Vrat"
        }
      vratSignals.add("$pradoshTitle ($sunsetStr–$pradoshEndStr)")
    }
    if (moonriseSnap.tithi == 19) {
      val sankashtiTitle =
        if (date.dayOfWeek == DayOfWeek.TUESDAY) "Angarki Sankashti"
        else "Sankashti Chaturthi"
      vratSignals.add("$sankashtiTitle ($sunriseStr–20:30)")
    } else if (snap.tithi == 4) {
      vratSignals.add("Vinayaka Chaturthi ($sunriseStr–$middayTime)")
    }
    if (nishitaSnap.tithi == 29) {
      val shivTitle =
        if (!snap.isAdhikaMasa && snap.amantaMasaIndex == 10) "Maha Shivaratri"
        else "Masik Shivaratri"
      vratSignals.add("$shivTitle ($sunriseStr–23:45)")
    }
    if (snap.tithi == 15) vratSignals.add("Purnima Vrat ($sunriseStr–$sunsetStr)")
    if (snap.tithi == 30) vratSignals.add("Amavasya Vrat ($sunriseStr–$sunsetStr)")

    val weekdayVrat =
      when (date.dayOfWeek) {
        DayOfWeek.MONDAY -> "Somvar Vrat ($sunriseStr–$sunsetStr)"
        DayOfWeek.TUESDAY -> "Mangalvar Vrat ($sunriseStr–$sunsetStr)"
        DayOfWeek.WEDNESDAY -> "Budhvar Vrat ($sunriseStr–$sunsetStr)"
        DayOfWeek.THURSDAY -> "Guruvar Vrat ($sunriseStr–$sunsetStr)"
        DayOfWeek.FRIDAY -> "Shukravar Vrat ($sunriseStr–$sunsetStr)"
        DayOfWeek.SATURDAY -> "Shanivar Vrat ($sunriseStr–$sunsetStr)"
        DayOfWeek.SUNDAY -> "Ravivar Vrat ($sunriseStr–$sunsetStr)"
      }
    val distinctVratSignals = vratSignals.distinct()
    val specialVratNote =
      if (distinctVratSignals.isNotEmpty()) distinctVratSignals.joinToString(" • ") else null
    val vratNote =
      if (specialVratNote != null) "$specialVratNote • $weekdayVrat" else weekdayVrat

    val abhijitLabel =
      if (date.dayOfWeek == DayOfWeek.WEDNESDAY) {
        "${formatIstTime(solarNoon - abhijitHalf)}–${formatIstTime(solarNoon + abhijitHalf)} (Wed)"
      } else {
        "${formatIstTime(solarNoon - abhijitHalf)}–${formatIstTime(solarNoon + abhijitHalf)}"
      }
    val brahmaRange = "${formatIstTime(brahmaStart)}–${formatIstTime(brahmaEnd)}"

    return PanchangDayInfo(
      tithiName = tithiName,
      paksha = paksha,
      tithiNumber = snap.tithi,
      masaName = masaName,
      isAdhikaMasa = snap.isAdhikaMasa,
      nakshatraName = NAKSHATRA_NAMES[(snap.nakshatra - 1).coerceIn(0, 26)],
      vikramSamvat = vikramSamvat,
      state = state,
      lunarSystemLabel = state.lunarSystem.label,
      sunriseIst = sunriseStr,
      brahmaMuhurat = brahmaRange,
      abhijitMuhurat = abhijitLabel,
      rahuKaal = "${formatIstTime(rahuStart)}–${formatIstTime(rahuEnd)}",
      udayaLagna = udayaLagna,
      lagnaMuhuratNote = lagnaMuhuratNote,
      snanDaanNote = snanDaanNote,
      vratNote = vratNote,
      grahanNote = grahanEvent?.summary,
    )
  }

  fun computeMonthHolidays(
    yearMonth: YearMonth,
    state: IndiaState = IndiaState.UTTAR_PRADESH,
  ): List<IndianHoliday> {
    val results = mutableListOf<IndianHoliday>()
    val totalDays = yearMonth.lengthOfMonth()

    // Precompute snapshots for sunrise, noon, evening, night, and previous day sunrise
    val prevDate = yearMonth.atDay(1).minusDays(1)
    var prevSunRashi = snapshotAt(julianDayIst(prevDate, 6.0)).sunRashi
    var prevSunriseTithi = snapshotAt(julianDayIst(prevDate, 6.0)).tithi
    var prevNakshatra = snapshotAt(julianDayIst(prevDate, 12.0)).nakshatra

    val gregorianYear = yearMonth.year
    val prayagrajKumbh = KumbhMelaEngine.prayagrajKumbhLabel(gregorianYear)
    val haridwarKumbh = KumbhMelaEngine.haridwarKumbhLabel(gregorianYear)
    val isUjjainSimhastha = KumbhMelaEngine.isUjjainSimhasthaYear(gregorianYear)
    val isNashikDynamic =
      KumbhMelaEngine.isNashikSimhasthaYear(gregorianYear) &&
        !KumbhMelaEngine.hasVerifiedFixedNashikDates(gregorianYear)

    // Precompute Makar Sankranti date for Lohri / Mattu Pongal lookup in Jan
    val makarSankrantiDate = findSankrantiDate(gregorianYear, 1, 9)
    val meshaSankrantiDate = findSankrantiDate(gregorianYear, 4, 0)

    for (day in 1..totalDays) {
      val date = yearMonth.atDay(day)
      val sunrise = snapshotAt(julianDayIst(date, 6.0))
      val noon = snapshotAt(julianDayIst(date, 12.0))
      val pradosh = snapshotAt(julianDayIst(date, 18.5))
      val moonrise = snapshotAt(julianDayIst(date, 20.5))
      val nishita = snapshotAt(julianDayIst(date, 23.75))

      val masa = sunrise.amantaMasaIndex
      val isAdhika = sunrise.isAdhikaMasa

      // 0. Grahan (Solar & Lunar Eclipses) for selected State
      findGrahanOnDate(date, state)?.let { grahan ->
        results.add(
          IndianHoliday(
            date = date,
            title = grahan.title,
            category =
              if (grahan.isMajorEclipse) HolidayCategory.FESTIVAL else HolidayCategory.PANCHANG,
            region = IndiaRegion.ALL_INDIA,
            stateTag = grahan.stateTag,
            summary = grahan.summary,
          )
        )
      }

      // 1. Solar Sankranti Festivals
      if (sunrise.sunRashi != prevSunRashi) {
        val rashiName = RASHI_NAMES[sunrise.sunRashi]
        if (sunrise.sunRashi == 9) {
          val sangamTag =
            if (prayagrajKumbh != null) "$prayagrajKumbh • Shahi Sangam Snan"
            else "Pan-India • Prayagraj Sangam Snan"
          val sangamSummary =
            if (prayagrajKumbh != null) {
              "$prayagrajKumbh Shahi / Amrit Snan at Triveni Sangam & Uttarayan festival"
            } else {
              "Sun enters Makara Rashi • Magh Mela Sangam Snan, Uttarayan & Pongal"
            }
          results.add(
            IndianHoliday(
              date = date,
              title = "Makar Sankranti / Pongal",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = sangamTag,
              summary = sangamSummary,
            )
          )
        } else if (sunrise.sunRashi == 0) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Vaisakhi / Vishu / Puthandu",
              category = HolidayCategory.REGIONAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Sikh (Khalsa Sajna) • Punjab, Kerala, TN",
              summary = "Solar New Year (Mesha Sankranti) and Sikh Khalsa Sajna Diwas",
            )
          )
          if (haridwarKumbh != null) {
            results.add(
              IndianHoliday(
                date = date,
                title = "$haridwarKumbh — Mesha Sankranti Snan",
                category = HolidayCategory.FESTIVAL,
                region = IndiaRegion.ALL_INDIA,
                stateTag = "Haridwar • Har Ki Pauri (Amrit Snan)",
                summary = "Major $haridwarKumbh Shahi / Amrit Snan on Mesha Sankranti (Baisakhi)",
              )
            )
          }
        } else {
          results.add(
            IndianHoliday(
              date = date,
              title = "$rashiName Sankranti (Snan-Daan)",
              category = HolidayCategory.PANCHANG,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Solar Panchang • Snan/Daan",
              summary = "Sun transits into $rashiName Rashi • Punya Kaal Snan & Daan",
            )
          )
        }
      }

      if (makarSankrantiDate != null) {
        if (date == makarSankrantiDate.minusDays(1)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Lohri",
              category = HolidayCategory.REGIONAL,
              region = IndiaRegion.NORTH,
              stateTag = "Punjab & North India",
              summary = "Winter harvest bonfire festival on the eve of Makar Sankranti",
            )
          )
        }
        if (date == makarSankrantiDate.plusDays(1)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Mattu Pongal / Thiruvalluvar Day",
              category = HolidayCategory.REGIONAL,
              region = IndiaRegion.SOUTH,
              stateTag = "Tamil Nadu",
              summary = "Thanksgiving to cattle and tribute to poet Thiruvalluvar",
            )
          )
        }
      }

      if (meshaSankrantiDate != null && date == meshaSankrantiDate.plusDays(1)) {
        results.add(
          IndianHoliday(
            date = date,
            title = "Pohela Boishakh / Bohag Bihu",
            category = HolidayCategory.REGIONAL,
            region = IndiaRegion.EAST,
            stateTag = "West Bengal, Tripura, Assam",
            summary = "Bengali New Year and Assamese Rongali Bihu celebration",
          )
        )
      }

      // Thiruvonam (Onam): Sun in Simha (rashi == 4) and Shravana Nakshatra (22) at midday
      if (noon.sunRashi == 4 && noon.nakshatra == 22 && prevNakshatra != 22) {
        results.add(
          IndianHoliday(
            date = date,
            title = "Thiruvonam (Onam)",
            category = HolidayCategory.REGIONAL,
            region = IndiaRegion.SOUTH,
            stateTag = "Kerala",
            summary = "Kerala's grand harvest festival in Chingam (Shravana Nakshatra)",
          )
        )
      }

      // 2. Hindu Lunar Festivals (non-Adhika Masa)
      if (!isAdhika) {
        // Chaitra (0)
        if (masa == 0 && sunrise.tithi == 1 && prevSunriseTithi != 1) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Vikram Samvat New Year / Ugadi / Gudi Padwa",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Chaitra Shukla Pratipada • Pan-India",
              summary = "Vikram Samvat Hindu New Year, Ugadi, Gudi Padwa & Chaitra Navratri",
            )
          )
        }
        if (masa == 0 && noon.tithi == 9 && !hadTithiAtHour(date.minusDays(1), 12.0, 0, 9)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Ram Navami",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Gazetted / Pan-India",
              summary = "Birth celebration of Lord Rama during Madhyahna",
            )
          )
        }
        if (masa == 0 && sunrise.tithi == 13 && prevSunriseTithi != 13) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Mahavir Jayanti",
              category = HolidayCategory.JAYANTI,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Gazetted Holiday",
              summary = "Birth anniversary of Bhagwan Mahavira",
            )
          )
        }
        if (masa == 0 && sunrise.tithi == 15 && prevSunriseTithi != 15) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Hanuman Jayanti",
              category = HolidayCategory.JAYANTI,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Birth celebration of Lord Hanuman on Chaitra Purnima",
            )
          )
        }

        // Vaishakha (1)
        if (masa == 1 && sunrise.tithi == 3 && prevSunriseTithi != 3) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Akshaya Tritiya",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Auspicious Vaishakha Shukla Tritiya of unending prosperity",
            )
          )
        }
        if (masa == 1 && sunrise.tithi == 14 && prevSunriseTithi != 14) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Narasimha Jayanti",
              category = HolidayCategory.JAYANTI,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Appearance day of Lord Narasimha on Vaishakha Shukla Chaturdashi",
            )
          )
        }
        if (masa == 1 && sunrise.tithi == 15 && prevSunriseTithi != 15) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Buddha Purnima",
              category = HolidayCategory.JAYANTI,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Gazetted Holiday",
              summary = "Birth, enlightenment, and mahaparinirvana of Gautama Buddha",
            )
          )
        }

        // Jyeshtha (2)
        if (masa == 2 && sunrise.tithi == 10 && prevSunriseTithi != 10) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Ganga Dussehra",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.NORTH,
              stateTag = "North & Central India",
              summary = "Celebrates the descent of sacred River Ganga to Earth",
            )
          )
        }

        // Ashadha (3)
        if (masa == 3 && sunrise.tithi == 2 && prevSunriseTithi != 2) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Jagannath Rath Yatra",
              category = HolidayCategory.REGIONAL,
              region = IndiaRegion.EAST,
              stateTag = "Odisha & Gujarat",
              summary = "Grand chariot procession of Lord Jagannath in Puri",
            )
          )
        }
        if (masa == 3 && sunrise.tithi == 15 && prevSunriseTithi != 15) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Guru Purnima",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Ashadha Purnima honoring spiritual gurus and Ved Vyasa",
            )
          )
        }

        // Shravana (4)
        if (masa == 4 && sunrise.tithi == 3 && prevSunriseTithi != 3) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Hariyali Teej",
              category = HolidayCategory.REGIONAL,
              region = IndiaRegion.NORTH,
              stateTag = "Rajasthan, UP, Haryana, MP",
              summary = "Monsoon festival of greenery celebrating Shiva and Parvati",
            )
          )
        }
        if (masa == 4 && sunrise.tithi == 5 && prevSunriseTithi != 5) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Nag Panchami",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Traditional Shravana Panchami observance",
            )
          )
        }
        if (masa == 4 && sunrise.tithi == 15 && prevSunriseTithi != 15) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Raksha Bandhan",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Celebration of sibling bond on Shravana Purnima",
            )
          )
        }
        // Krishna Janmashtami: Amanta Shravana (4) Krishna 8 at Nishita (23:45)
        if (
          masa == 4 &&
            nishita.tithi == 23 &&
            !hadTithiAtHour(date.minusDays(1), 23.75, 4, 23)
        ) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Krishna Janmashtami",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Gazetted Holiday",
              summary = "Midnight birth celebration of Lord Krishna (Ashtami Rohini)",
            )
          )
        }

        // Bhadrapada (5)
        if (masa == 5 && sunrise.tithi == 3 && prevSunriseTithi != 3) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Hartalika Teej",
              category = HolidayCategory.REGIONAL,
              region = IndiaRegion.NORTH,
              stateTag = "UP, Bihar, MP, Rajasthan",
              summary = "Traditional fasting festival of Goddess Parvati",
            )
          )
        }
        if (masa == 5 && noon.tithi == 4 && !hadTithiAtHour(date.minusDays(1), 12.0, 5, 4)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Ganesh Chaturthi",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.WEST,
              stateTag = "Maharashtra, Goa, Karnataka, TS",
              summary = "Arrival of Lord Ganesha during Madhyahna",
            )
          )
        }
        if (masa == 5 && sunrise.tithi == 14 && prevSunriseTithi != 14) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Anant Chaturdashi",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.WEST,
              stateTag = "Maharashtra & Pan-India",
              summary = "Ganesh Visarjan and worship of Lord Ananta",
            )
          )
        }
        if (masa == 5 && pradosh.tithi == 30 && !hadTithiAtHour(date.minusDays(1), 18.5, 5, 30)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Mahalaya Amavasya",
              category = HolidayCategory.REGIONAL,
              region = IndiaRegion.EAST,
              stateTag = "West Bengal & Pan-India",
              summary = "Sarva Pitru Amavasya & beginning of Devi Paksha",
            )
          )
        }

        // Ashwin (6)
        if (masa == 6 && sunrise.tithi == 1 && prevSunriseTithi != 1) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Sharad Navratri Begins",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Ghatasthapana & nine sacred nights of Goddess Durga",
            )
          )
        }
        if (masa == 6 && sunrise.tithi == 8 && prevSunriseTithi != 8) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Durga Ashtami",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.EAST,
              stateTag = "West Bengal & Pan-India",
              summary = "Maha Ashtami of Durga Puja and Sharad Navratri",
            )
          )
        }
        if (masa == 6 && sunrise.tithi == 10 && prevSunriseTithi != 10) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Dussehra (Vijayadashami)",
              category = HolidayCategory.NATIONAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Gazetted Holiday",
              summary = "Triumph of good over evil on Ashwin Shukla Dashami",
            )
          )
        }
        if (masa == 6 && sunrise.tithi == 15 && prevSunriseTithi != 15) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Sharad Purnima / Valmiki Jayanti",
              category = HolidayCategory.JAYANTI,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Kojagiri Purnima & birth anniversary of Maharishi Valmiki",
            )
          )
        }
        if (
          masa == 6 &&
            moonrise.tithi == 19 &&
            !hadTithiAtHour(date.minusDays(1), 20.5, 6, 19)
        ) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Karwa Chauth",
              category = HolidayCategory.REGIONAL,
              region = IndiaRegion.NORTH,
              stateTag = "North & West India",
              summary = "Traditional moonrise fasting observance",
            )
          )
        }
        if (
          masa == 6 &&
            pradosh.tithi == 28 &&
            !hadTithiAtHour(date.minusDays(1), 18.5, 6, 28)
        ) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Dhanteras",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "First day of Deepavali honoring Dhanvantari & Lakshmi",
            )
          )
        }
        if (masa == 6 && sunrise.tithi == 29 && prevSunriseTithi != 29) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Naraka Chaturdashi (Choti Diwali)",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Morning Abhyanga Snan & eve of Diwali",
            )
          )
        }
        if (
          masa == 6 &&
            pradosh.tithi == 30 &&
            !hadTithiAtHour(date.minusDays(1), 18.5, 6, 30)
        ) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Diwali (Deepavali)",
              category = HolidayCategory.NATIONAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Gazetted Holiday",
              summary = "Festival of lights & Lakshmi Puja on Kartik Amavasya",
            )
          )
          results.add(
            IndianHoliday(
              date = date,
              title = "Bandi Chhor Divas",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Sikh • All India",
              summary = "Sikh festival of liberation honoring Sri Guru Hargobind Sahib Ji",
            )
          )
        }

        // Kartika (7)
        if (masa == 7 && sunrise.tithi == 1 && prevSunriseTithi != 1) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Govardhan Puja / Balipratipada",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.NORTH,
              stateTag = "North & West India",
              summary = "Annakut celebration and Gujarati New Year",
            )
          )
        }
        if (masa == 7 && sunrise.tithi == 2 && prevSunriseTithi != 2) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Bhai Dooj",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Yama Dwitiya celebrating the brother-sister bond",
            )
          )
        }
        if (masa == 7 && sunrise.tithi == 6 && prevSunriseTithi != 6) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Chhath Puja",
              category = HolidayCategory.REGIONAL,
              region = IndiaRegion.EAST,
              stateTag = "Bihar, Jharkhand, Eastern UP",
              summary = "Vedic sun worship festival (Sandhya Arghya to Surya)",
            )
          )
        }
        if (masa == 7 && sunrise.tithi == 12 && prevSunriseTithi != 12) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Tulsi Vivah",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Ceremonial wedding of Goddess Tulsi and Lord Shaligram on Prabodhini Dwadashi",
            )
          )
        }
        if (masa == 7 && sunrise.tithi == 15 && prevSunriseTithi != 15) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Guru Nanak Jayanti / Kartik Purnima",
              category = HolidayCategory.JAYANTI,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Sikh & Hindu • Gazetted Holiday",
              summary = "Gurpurab of Guru Nanak Dev Ji & Dev Deepawali",
            )
          )
        }

        // Margashirsha (8)
        if (masa == 8 && sunrise.tithi == 5 && prevSunriseTithi != 5) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Vivah Panchami",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Sacred wedding anniversary of Lord Rama and Goddess Sita",
            )
          )
        }
        if (masa == 8 && sunrise.tithi == 11 && prevSunriseTithi != 11) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Gita Jayanti",
              category = HolidayCategory.JAYANTI,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Sacred anniversary of the Bhagavad Gita discourse",
            )
          )
        }
        if (masa == 8 && sunrise.tithi == 15 && prevSunriseTithi != 15) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Dattatreya Jayanti",
              category = HolidayCategory.JAYANTI,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India",
              summary = "Birth anniversary of Lord Dattatreya on Margashirsha Purnima",
            )
          )
        }

        // Pausha (9)
        if (masa == 9 && sunrise.tithi == 7 && prevSunriseTithi != 7) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Guru Gobind Singh Jayanti",
              category = HolidayCategory.JAYANTI,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Sikh • Parkash Purab",
              summary = "Birth anniversary of the tenth Sikh Guru, Sri Guru Gobind Singh Ji",
            )
          )
        }

        // Magha (10)
        if (masa == 10 && sunrise.tithi == 5 && prevSunriseTithi != 5) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Basant Panchami / Saraswati Puja",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag =
                if (prayagrajKumbh != null) "$prayagrajKumbh • Sangam Snan"
                else "All India • Prayagraj Sangam Snan",
              summary =
                if (prayagrajKumbh != null) {
                  "Worship of Goddess Saraswati and $prayagrajKumbh Shahi Sangam Snan"
                } else {
                  "Worship of Goddess Saraswati, arrival of spring & Magh Mela Sangam Snan"
                },
            )
          )
        }
        if (masa == 10 && sunrise.tithi == 7 && prevSunriseTithi != 7) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Ratha Saptami",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India • Surya Jayanti",
              summary = "Magha Shukla Saptami honoring Lord Surya",
            )
          )
        }
        if (masa == 10 && sunrise.tithi == 15 && prevSunriseTithi != 15) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Guru Ravidas Jayanti / Magha Purnima",
              category = HolidayCategory.JAYANTI,
              region = IndiaRegion.NORTH,
              stateTag =
                if (prayagrajKumbh != null) "$prayagrajKumbh • Sangam Snan"
                else "All India • Prayagraj Sangam Snan",
              summary =
                if (prayagrajKumbh != null) {
                  "Sant Guru Ravidas Jayanti & $prayagrajKumbh Magha Purnima Sangam Snan"
                } else {
                  "Birth anniversary of Sant Guru Ravidas & Magh Mela Triveni Sangam Snan"
                },
            )
          )
        }
        if (
          masa == 10 &&
            nishita.tithi == 29 &&
            !hadTithiAtHour(date.minusDays(1), 23.75, 10, 29)
        ) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Maha Shivaratri",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag =
                when {
                  prayagrajKumbh != null -> "$prayagrajKumbh • Closing Sangam Snan"
                  haridwarKumbh != null -> "$haridwarKumbh • First Amrit Snan"
                  else -> "Gazetted Holiday • Sangam Snan"
                },
              summary = "Great sacred night dedicated to Lord Shiva & holy Kumbh/Sangam Snan",
            )
          )
        }

        // Phalguna (11)
        if (
          masa == 11 &&
            pradosh.tithi == 15 &&
            !hadTithiAtHour(date.minusDays(1), 18.5, 11, 15)
        ) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Holika Dahan",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.NORTH,
              stateTag = "North & West India",
              summary = "Sacred bonfire evening on Phalguna Purnima",
            )
          )
        }
        if (masa == 11 && sunrise.tithi == 16 && prevSunriseTithi != 16) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Holi (Dhulandi)",
              category = HolidayCategory.NATIONAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Gazetted Holiday",
              summary = "Festival of colors celebrating spring",
            )
          )
        }
        if (masa == 11 && sunrise.tithi == 17 && prevSunriseTithi != 17) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Hola Mohalla",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.NORTH,
              stateTag = "Sikh • Punjab & All India",
              summary = "Three-day Sikh festival celebrating courage, martial arts, and community",
            )
          )
        }
      }

      // Sikh lunar observances checked with Kshaya-tithi & masa-boundary fallback
      if (isUdayaOrKshayaTithiDay(date, 2, 4, sunrise, noon, pradosh, prevSunriseTithi)) {
        results.add(
          IndianHoliday(
            date = date,
            title = "Guru Arjan Dev Martyrdom Day",
            category = HolidayCategory.DAYS,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "Sikh • Shaheedi Diwas",
            summary = "Martyrdom remembrance of the fifth Sikh Guru, Sri Guru Arjan Dev Ji",
          )
        )
      }
      if (isUdayaOrKshayaTithiDay(date, 5, 1, sunrise, noon, pradosh, prevSunriseTithi)) {
        results.add(
          IndianHoliday(
            date = date,
            title = "Parkash Purab Guru Granth Sahib",
            category = HolidayCategory.FESTIVAL,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "Sikh • All India",
            summary = "First installation anniversary of Sri Guru Granth Sahib Ji at Harmandir Sahib",
          )
        )
      }

      // Kumbh Mela & Prayagraj Triveni Sangam Snan observances (with Kshaya-tithi support)
      if (isUdayaOrKshayaTithiDay(date, 9, 15, sunrise, noon, pradosh, prevSunriseTithi)) {
        val paushaTitle =
          if (prayagrajKumbh != null) "Pausha Purnima ($prayagrajKumbh Snan)"
          else "Pausha Purnima (Sangam Snan)"
        results.add(
          IndianHoliday(
            date = date,
            title = paushaTitle,
            category = HolidayCategory.FESTIVAL,
            region = IndiaRegion.ALL_INDIA,
            stateTag =
              if (prayagrajKumbh != null) "$prayagrajKumbh • Opening Snan"
              else "Prayagraj • Magh Mela Opening Snan",
            summary = "Opening sacred Triveni Sangam Snan of Magh Mela / Kumbh Mela on Pausha Purnima",
          )
        )
      }
      // Magha Amavasya (Purnimanta) == Pausha Amavasya (Amanta index 9)
      if (isUdayaOrKshayaTithiDay(date, 9, 30, sunrise, noon, pradosh, prevSunriseTithi)) {
        val mauniTitle =
          if (prayagrajKumbh != null) "Mauni Amavasya — $prayagrajKumbh Snan"
          else "Mauni Amavasya (Sangam Snan)"
        results.add(
          IndianHoliday(
            date = date,
            title = mauniTitle,
            category = HolidayCategory.FESTIVAL,
            region = IndiaRegion.ALL_INDIA,
            stateTag =
              if (prayagrajKumbh != null) "$prayagrajKumbh • Main Shahi Snan"
              else "Prayagraj • Main Magh Mela Snan",
            summary = "Most auspicious silent bath (Mauni Amavasya) at Triveni Sangam, Prayagraj",
          )
        )
      }
      if (haridwarKumbh != null) {
        // Phalguna Amavasya (Purnimanta) == Magha Amavasya (Amanta index 10)
        if (isUdayaOrKshayaTithiDay(date, 10, 30, sunrise, noon, pradosh, prevSunriseTithi)) {
          val somvatiSuffix = if (date.dayOfWeek == DayOfWeek.MONDAY) " (Somvati Amavasya)" else ""
          results.add(
            IndianHoliday(
              date = date,
              title = "$haridwarKumbh — Phalguna Amavasya Snan",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Haridwar • Har Ki Pauri (Amrit Snan)",
              summary = "Sacred $haridwarKumbh Amrit Snan on Phalguna Amavasya$somvatiSuffix",
            )
          )
        }
        if (isUdayaOrKshayaTithiDay(date, 0, 15, sunrise, noon, pradosh, prevSunriseTithi)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "$haridwarKumbh — Chaitra Purnima Snan",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Haridwar • Concluding Snan",
              summary = "Concluding $haridwarKumbh Snan on Chaitra Purnima at Har Ki Pauri",
            )
          )
        }
      }
      if (isUjjainSimhastha) {
        if (isUdayaOrKshayaTithiDay(date, 0, 15, sunrise, noon, pradosh, prevSunriseTithi)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Ujjain Simhastha Kumbh — First Shahi Snan",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Ujjain • Shipra River (Chaitra Purnima)",
              summary = "First Shahi / Amrit Snan of Ujjain Simhastha Kumbh Mela",
            )
          )
        }
        if (isUdayaOrKshayaTithiDay(date, 0, 30, sunrise, noon, pradosh, prevSunriseTithi)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Ujjain Simhastha Kumbh — Second Shahi Snan",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Ujjain • Shipra River (Vaishakha Amavasya)",
              summary = "Second Shahi / Amrit Snan of Ujjain Simhastha Kumbh Mela",
            )
          )
        }
        if (isUdayaOrKshayaTithiDay(date, 1, 15, sunrise, noon, pradosh, prevSunriseTithi)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Ujjain Simhastha Kumbh — Main Shahi Snan",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Ujjain • Shipra River (Vaishakha Purnima)",
              summary = "Concluding principal Shahi Snan of Ujjain Simhastha Kumbh Mela",
            )
          )
        }
      }
      if (isNashikDynamic) {
        if (isUdayaOrKshayaTithiDay(date, 4, 30, sunrise, noon, pradosh, prevSunriseTithi)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Nashik-Trimbakeshwar Kumbh — Main Amrit Snan",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Simhastha Kumbh • Godavari Sangam",
              summary = "Principal Shahi / Amrit Snan on Shravana Amavasya at Nashik & Trimbakeshwar",
            )
          )
        }
        if (isUdayaOrKshayaTithiDay(date, 5, 11, sunrise, noon, pradosh, prevSunriseTithi)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Nashik Simhastha Kumbh — Amrit Snan",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Simhastha Kumbh • Ramkund, Nashik",
              summary = "Vaishnava Akhadas Amrit Snan on Bhadrapada Shukla Ekadashi",
            )
          )
        }
        if (isUdayaOrKshayaTithiDay(date, 5, 12, sunrise, noon, pradosh, prevSunriseTithi)) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Trimbakeshwar Simhastha Kumbh — Amrit Snan",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Simhastha Kumbh • Kushavarta Kund",
              summary = "Shaiva Akhadas Amrit Snan on Bhadrapada Shukla Dwadashi",
            )
          )
        }
      }

      // 3. Panchang Daily Vrats & Snan/Daan Observances (adjusted to selected state's Masa system)
      val displayMasaIdx =
        if (state.lunarSystem == LunarSystem.PURNIMANTA && sunrise.tithi > 15 && !isAdhika) {
          (masa + 1) % 12
        } else {
          masa
        }
      val masaLabel = MASA_NAMES[displayMasaIdx]

      // Ekadashi (avoid duplicate row when Gita Jayanti is already listed on the same date)
      val hasNamedFestivalOnDate =
        results.any { it.date == date && it.category != HolidayCategory.PANCHANG }
      if (
        (sunrise.tithi == 11 || sunrise.tithi == 26) &&
          prevSunriseTithi != sunrise.tithi &&
          !hasNamedFestivalOnDate
      ) {
        val ekadashiTitle =
          if (isAdhika) {
            if (sunrise.tithi == 11) "Padmini Ekadashi (Adhika)" else "Parama Ekadashi (Adhika)"
          } else {
            if (sunrise.tithi == 11) SHUKLA_EKADASHI_NAMES[masa] else KRISHNA_EKADASHI_NAMES[masa]
          }
        val pakshaLabel = if (sunrise.tithi == 11) "Shukla" else "Krishna"
        results.add(
          IndianHoliday(
            date = date,
            title = ekadashiTitle,
            category = HolidayCategory.PANCHANG,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "$masaLabel $pakshaLabel Ekadashi",
            summary = "Sacred Ekadashi Vrat & Daan dedicated to Lord Vishnu",
          )
        )
      }

      // Pradosh Vrat (Trayodashi at Pradosh ~18:30 IST)
      if (
        (pradosh.tithi == 13 || pradosh.tithi == 28) &&
          !hadTithiAtHour(date.minusDays(1), 18.5, pradosh.amantaMasaIndex, pradosh.tithi)
      ) {
        val prefix =
          when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> "Soma Pradosh Vrat"
            DayOfWeek.TUESDAY -> "Bhauma Pradosh Vrat"
            DayOfWeek.SATURDAY -> "Shani Pradosh Vrat"
            else -> "Pradosh Vrat"
          }
        val pakshaLabel = if (pradosh.tithi == 13) "Shukla" else "Krishna"
        val pradoshMasaIdx =
          if (state.lunarSystem == LunarSystem.PURNIMANTA && pradosh.tithi > 15 && !pradosh.isAdhikaMasa) {
            (pradosh.amantaMasaIndex + 1) % 12
          } else {
            pradosh.amantaMasaIndex
          }
        val pradoshMasaLabel = MASA_NAMES[pradoshMasaIdx]
        results.add(
          IndianHoliday(
            date = date,
            title = prefix,
            category = HolidayCategory.PANCHANG,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "$pradoshMasaLabel $pakshaLabel Trayodashi",
            summary = "Evening Shiva-Parvati Vrat during Pradosh Kaal",
          )
        )
      }

      // Sankashti Chaturthi (Krishna Chaturthi at Moonrise)
      if (
        moonrise.tithi == 19 &&
          !hadTithiAtHour(date.minusDays(1), 20.5, moonrise.amantaMasaIndex, 19)
      ) {
        val title =
          if (date.dayOfWeek == DayOfWeek.TUESDAY) "Angarki Sankashti Chaturthi"
          else "Sankashti Chaturthi"
        results.add(
          IndianHoliday(
            date = date,
            title = title,
            category = HolidayCategory.PANCHANG,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "Panchang Vrat • Moonrise",
            summary = "Monthly Ganesha Vrat concluding at moonrise",
          )
        )
      }

      // Purnima (Full Moon Snan & Daan - only if no named Purnima festival already on this date)
      if (sunrise.tithi == 15 && prevSunriseTithi != 15 && !hasNamedFestivalOnDate) {
        results.add(
          IndianHoliday(
            date = date,
            title = "${MASA_NAMES[masa]} Purnima (Snan-Daan)",
            category = HolidayCategory.PANCHANG,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "Full Moon • Satyanarayan Vrat",
            summary = "Full moon Snan & Daan in ${MASA_NAMES[masa]} Masa (${state.sacredRiver})",
          )
        )
      }

      // Amavasya (New Moon Snan & Pitru Daan - only if no named Amavasya festival already on this date)
      if (sunrise.tithi == 30 && prevSunriseTithi != 30 && !hasNamedFestivalOnDate) {
        val amavasyaTitle =
          when {
            date.dayOfWeek == DayOfWeek.MONDAY -> "Somvati Amavasya (Snan-Daan)"
            date.dayOfWeek == DayOfWeek.SATURDAY -> "Shani Amavasya (Snan-Daan)"
            else -> "$masaLabel Amavasya (Snan-Daan)"
          }
        results.add(
          IndianHoliday(
            date = date,
            title = amavasyaTitle,
            category = HolidayCategory.PANCHANG,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "New Moon • Pitru Tarpan",
            summary = "Amavasya Snan & Daan (${state.sacredRiver}) and ancestral remembrance",
          )
        )
      }

      prevSunRashi = sunrise.sunRashi
      prevSunriseTithi = sunrise.tithi
      prevNakshatra = noon.nakshatra
    }

    return results.distinctBy { it.date to it.title }
  }

  private fun findGrahanOnDate(date: LocalDate, state: IndiaState): GrahanEvent? {
    val jdStartIst = julianDayIst(date, 0.0)
    val jdEndIst = jdStartIst + 1.0
    val midSnap = snapshotAt(jdStartIst + 0.5)

    // Check only near Amavasya (tithi 29, 30, 1) or Purnima (tithi 14, 15, 16)
    if (midSnap.tithi in listOf(29, 30, 1)) {
      val jdNewMoon = findNearestSyzygy(jdStartIst + 0.5, targetElongationDeg = 0.0)
      if (jdNewMoon in jdStartIst..jdEndIst) {
        val nodeDist = moonNodeDistanceDeg(jdNewMoon)
        if (nodeDist <= 16.5) {
          val istHour = (jdNewMoon - jdStartIst) * 24.0
          val peakTime = formatIstTime(istHour)
          val sunAltAtPeak = solarAltitudeDeg(jdNewMoon, state.latitude, state.longitude)
          val sunAltBefore = solarAltitudeDeg(jdNewMoon - 1.2 / 24.0, state.latitude, state.longitude)
          val sunAltAfter = solarAltitudeDeg(jdNewMoon + 1.2 / 24.0, state.latitude, state.longitude)
          val daytimeInState = maxOf(sunAltAtPeak, sunAltBefore, sunAltAfter) > 2.0
          val moonLatDeg = 5.145 * sin(moonArgumentOfLatitudeDeg(jdNewMoon) * DEG_TO_RAD)
          val sunDeclDeg = solarDeclinationDeg(jdNewMoon)
          val shadowApproxLat = sunDeclDeg + moonLatDeg * 55.0
          val inLatitudeBand = abs(shadowApproxLat - state.latitude) < 42.0
          val visible = daytimeInState && inLatitudeBand
          val title = "Surya Grahan (Solar Eclipse)"
          val sutakStart = formatIstTime(istHour - 12.0)
          val stateTag =
            if (visible) {
              "${state.code} • Visible • Sutak $sutakStart–$peakTime IST"
            } else {
              "${state.code} • Not visible in ${state.displayName}"
            }
          val summary =
            if (visible) {
              "Surya Grahan • Peak $peakTime IST (Sutak $sutakStart–$peakTime)"
            } else {
              "Surya Grahan • Peak $peakTime IST (Not visible in ${state.displayName})"
            }
          return GrahanEvent(
            date = date,
            isSolar = true,
            isMajorEclipse = true,
            title = title,
            isVisibleInState = visible,
            peakIstFormatted = peakTime,
            stateTag = stateTag,
            summary = summary,
          )
        }
      }
    }

    if (midSnap.tithi in 14..16) {
      val jdFullMoon = findNearestSyzygy(jdStartIst + 0.5, targetElongationDeg = 180.0)
      if (jdFullMoon in jdStartIst..jdEndIst) {
        val nodeDist = moonNodeDistanceDeg(jdFullMoon)
        if (nodeDist <= 12.2) {
          val istHour = (jdFullMoon - jdStartIst) * 24.0
          val peakTime = formatIstTime(istHour)
          // Lunar eclipse is visible when the Sun is below the horizon (nighttime/twilight) at the state
          val sunAltAtPeak = solarAltitudeDeg(jdFullMoon, state.latitude, state.longitude)
          val sunAltStart = solarAltitudeDeg(jdFullMoon - 1.5 / 24.0, state.latitude, state.longitude)
          val sunAltEnd = solarAltitudeDeg(jdFullMoon + 1.5 / 24.0, state.latitude, state.longitude)
          val visible = minOf(sunAltAtPeak, sunAltStart, sunAltEnd) < 2.0
          val isUmbral = nodeDist <= 10.6
          val title =
            if (isUmbral) "Chandra Grahan (Lunar Eclipse)" else "Upachhaya Chandra Grahan"
          val sutakStart = formatIstTime(istHour - 9.0)
          val stateTag =
            when {
              visible && isUmbral -> "${state.code} • Visible • Sutak $sutakStart–$peakTime IST"
              visible -> "${state.code} • Penumbral • No Sutak"
              isUmbral -> "${state.code} • Not visible in ${state.displayName}"
              else -> "${state.code} • Penumbral • Not visible"
            }
          val summary =
            if (visible && isUmbral) {
              "Chandra Grahan • Peak $peakTime IST (Sutak $sutakStart–$peakTime)"
            } else if (visible) {
              "Upachhaya Chandra Grahan • $peakTime IST (No Sutak)"
            } else {
              "Chandra Grahan • Peak $peakTime IST (Not visible in ${state.displayName})"
            }
          return GrahanEvent(
            date = date,
            isSolar = false,
            isMajorEclipse = isUmbral,
            title = title,
            isVisibleInState = visible,
            peakIstFormatted = peakTime,
            stateTag = stateTag,
            summary = summary,
          )
        }
      }
    }

    return null
  }

  private fun computeSunriseSunsetIst(
    date: LocalDate,
    latitudeDeg: Double,
    longitudeDeg: Double,
  ): Pair<Double, Double> {
    val jdNoon = julianDayIst(date, 12.0)
    val t = (jdNoon - 2451545.0) / 36525.0
    val meanSunLon = normalize360(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
    val sunTrop = sunTropicalLongitude(jdNoon)
    val sunRad = sunTrop * DEG_TO_RAD

    val sinDecl = sin(OBLIQUITY_RAD) * sin(sunRad)
    val declRad = asin(sinDecl.coerceIn(-1.0, 1.0))
    val raDeg =
      normalize360(atan2(cos(OBLIQUITY_RAD) * sin(sunRad), cos(sunRad)) * RAD_TO_DEG)

    var lonDiff = meanSunLon - raDeg
    if (lonDiff > 180.0) lonDiff -= 360.0
    if (lonDiff < -180.0) lonDiff += 360.0
    val equationOfTimeMinutes = 4.0 * lonDiff

    // IST reference meridian is 82.5° East
    val solarNoonIst = 12.0 + (82.5 - longitudeDeg) / 15.0 - equationOfTimeMinutes / 60.0

    val latRad = latitudeDeg * DEG_TO_RAD
    val zenithRad = 90.833 * DEG_TO_RAD
    val cosH0 =
      ((cos(zenithRad) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad)))
        .coerceIn(-0.99, 0.99)
    val halfDayHours = acos(cosH0) * RAD_TO_DEG / 15.0

    return (solarNoonIst - halfDayHours) to (solarNoonIst + halfDayHours)
  }

  private fun computeSiderealLagnaRashi(
    jd: Double,
    latitudeDeg: Double,
    longitudeDeg: Double,
  ): Int {
    val t = (jd - 2451545.0) / 36525.0
    val d = jd - 2451545.0
    val gmst = normalize360(280.46061837 + 360.98564736629 * d + 0.000387933 * t * t)
    val lstRad = normalize360(gmst + longitudeDeg) * DEG_TO_RAD
    val latRad = latitudeDeg * DEG_TO_RAD
    val y = cos(lstRad)
    val x = -(sin(lstRad) * cos(OBLIQUITY_RAD) + tan(latRad) * sin(OBLIQUITY_RAD))
    val ascTrop = normalize360(atan2(y, x) * RAD_TO_DEG)
    val ascSid = normalize360(ascTrop - lahiriAyanamsa(jd))
    return floor(ascSid / 30.0).toInt().coerceIn(0, 11)
  }

  private fun findLagnaEndHoursIst(
    date: LocalDate,
    sunriseHours: Double,
    sunriseRashi: Int,
    latitudeDeg: Double,
    longitudeDeg: Double,
  ): Double {
    var h = sunriseHours
    val maxH = sunriseHours + 3.2
    while (h < maxH) {
      h += 0.1 // 6-minute steps
      val rashi = computeSiderealLagnaRashi(julianDayIst(date, h), latitudeDeg, longitudeDeg)
      if (rashi != sunriseRashi) {
        return h
      }
    }
    return sunriseHours + 2.0
  }

  private fun solarDeclinationDeg(jd: Double): Double {
    val sunRad = sunTropicalLongitude(jd) * DEG_TO_RAD
    return asin((sin(OBLIQUITY_RAD) * sin(sunRad)).coerceIn(-1.0, 1.0)) * RAD_TO_DEG
  }

  private fun solarAltitudeDeg(jd: Double, latitudeDeg: Double, longitudeDeg: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val d = jd - 2451545.0
    val gmst = normalize360(280.46061837 + 360.98564736629 * d + 0.000387933 * t * t)
    val lstDeg = normalize360(gmst + longitudeDeg)

    val sunRad = sunTropicalLongitude(jd) * DEG_TO_RAD
    val declRad = asin((sin(OBLIQUITY_RAD) * sin(sunRad)).coerceIn(-1.0, 1.0))
    val raDeg =
      normalize360(atan2(cos(OBLIQUITY_RAD) * sin(sunRad), cos(sunRad)) * RAD_TO_DEG)

    val hourAngleRad = (lstDeg - raDeg) * DEG_TO_RAD
    val latRad = latitudeDeg * DEG_TO_RAD
    val sinAlt =
      sin(latRad) * sin(declRad) + cos(latRad) * cos(declRad) * cos(hourAngleRad)
    return asin(sinAlt.coerceIn(-1.0, 1.0)) * RAD_TO_DEG
  }

  private fun moonArgumentOfLatitudeDeg(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val t2 = t * t
    val t3 = t2 * t
    val omega = normalize360(125.04452 - 1934.136261 * t + 0.0020708 * t2 + t3 / 450000.0)
    return normalize360(moonTropicalLongitude(jd) - omega)
  }

  private fun moonNodeDistanceDeg(jd: Double): Double {
    val arg = moonArgumentOfLatitudeDeg(jd) % 180.0
    return minOf(arg, 180.0 - arg)
  }

  private fun formatIstTime(hours: Double): String {
    val wrapped = ((hours % 24.0) + 24.0) % 24.0
    var totalMinutes = (wrapped * 60.0).roundToInt()
    if (totalMinutes >= 24 * 60) totalMinutes -= 24 * 60
    val hh = totalMinutes / 60
    val mm = totalMinutes % 60
    return String.format(Locale.ENGLISH, "%02d:%02d", hh, mm)
  }

  private fun hadTithiAtHour(
    date: LocalDate,
    istHour: Double,
    expectedMasa: Int,
    expectedTithi: Int,
  ): Boolean {
    val snap = snapshotAt(julianDayIst(date, istHour))
    return !snap.isAdhikaMasa && snap.amantaMasaIndex == expectedMasa && snap.tithi == expectedTithi
  }

  private fun isUdayaOrKshayaTithiDay(
    date: LocalDate,
    expectedMasa: Int,
    expectedTithi: Int,
    sunrise: LunarSnapshot,
    noon: LunarSnapshot,
    pradosh: LunarSnapshot,
    prevSunriseTithi: Int,
  ): Boolean {
    val sunriseMatches =
      !sunrise.isAdhikaMasa && sunrise.amantaMasaIndex == expectedMasa && sunrise.tithi == expectedTithi
    if (sunriseMatches) {
      return prevSunriseTithi != expectedTithi
    }
    val nextSunriseMatches = hadTithiAtHour(date.plusDays(1), 6.0, expectedMasa, expectedTithi)
    if (nextSunriseMatches) return false
    val noonMatches =
      !noon.isAdhikaMasa && noon.amantaMasaIndex == expectedMasa && noon.tithi == expectedTithi
    val pradoshMatches =
      !pradosh.isAdhikaMasa && pradosh.amantaMasaIndex == expectedMasa && pradosh.tithi == expectedTithi
    return noonMatches || pradoshMatches
  }

  private fun findSankrantiDate(year: Int, month: Int, targetRashi: Int): LocalDate? {
    val ym = YearMonth.of(year, month)
    var prev = snapshotAt(julianDayIst(ym.atDay(1).minusDays(1), 6.0)).sunRashi
    for (d in 1..ym.lengthOfMonth()) {
      val date = ym.atDay(d)
      val current = snapshotAt(julianDayIst(date, 6.0)).sunRashi
      if (current != prev && current == targetRashi) {
        return date
      }
      prev = current
    }
    return null
  }

  private fun snapshotAt(jd: Double): LunarSnapshot {
    val sunTrop = sunTropicalLongitude(jd)
    val moonTrop = moonTropicalLongitude(jd)
    val ayanamsa = lahiriAyanamsa(jd)

    val sunSid = normalize360(sunTrop - ayanamsa)
    val moonSid = normalize360(moonTrop - ayanamsa)
    val elongation = normalize360(moonTrop - sunTrop)

    val tithi = (floor(elongation / 12.0).toInt() + 1).coerceIn(1, 30)
    val nakshatra = (floor(moonSid / (360.0 / 27.0)).toInt() + 1).coerceIn(1, 27)
    val karanaIndex = (floor(elongation / 6.0).toInt() + 1).coerceIn(1, 60)
    val sunRashi = (floor(sunSid / 30.0).toInt()).coerceIn(0, 11)

    // Determine Amanta Lunar Month & Adhika Masa by bracketing New Moons
    val prevNewMoonJd = findNearestNewMoon(jd - (elongation / 360.0) * SYNODIC_MONTH)
    val nextNewMoonJd = findNearestNewMoon(prevNewMoonJd + SYNODIC_MONTH)

    val rashiAtStart = rashiAt(prevNewMoonJd)
    val rashiAtEnd = rashiAt(nextNewMoonJd)
    val isAdhika = (rashiAtStart == rashiAtEnd)
    val amantaMasa = if (isAdhika) (rashiAtEnd + 1) % 12 else rashiAtEnd

    return LunarSnapshot(
      tithi = tithi,
      nakshatra = nakshatra,
      karanaIndex = karanaIndex,
      sunSidereal = sunSid,
      moonSidereal = moonSid,
      sunRashi = sunRashi,
      amantaMasaIndex = amantaMasa,
      isAdhikaMasa = isAdhika,
    )
  }

  private fun findNearestNewMoon(approxJd: Double): Double =
    findNearestSyzygy(approxJd, targetElongationDeg = 0.0)

  private fun findNearestSyzygy(approxJd: Double, targetElongationDeg: Double): Double {
    var jd = approxJd
    repeat(5) {
      val diff =
        signedAngleDiff(
          normalize360(moonTropicalLongitude(jd) - sunTropicalLongitude(jd)),
          targetElongationDeg,
        )
      jd -= diff / 12.190749
    }
    return jd
  }

  private fun rashiAt(jd: Double): Int {
    val sunSid = normalize360(sunTropicalLongitude(jd) - lahiriAyanamsa(jd))
    return floor(sunSid / 30.0).toInt().coerceIn(0, 11)
  }

  private fun julianDayIst(date: LocalDate, istHour: Double): Double {
    val utcHour = istHour - 5.5
    var y = date.year
    var m = date.monthValue
    val d = date.dayOfMonth.toDouble() + utcHour / 24.0
    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = y / 100
    val b = 2 - a + a / 4
    return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + d + b - 1524.5
  }

  private fun lahiriAyanamsa(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    return 23.85300 + 1.39697 * t
  }

  private fun sunTropicalLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val l0 = 280.46646 + 36000.76983 * t + 0.0003032 * t * t
    val m = 357.52911 + 35999.05029 * t - 0.0001537 * t * t
    val mRad = m * DEG_TO_RAD
    val c =
      (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(mRad) +
        (0.019993 - 0.000101 * t) * sin(2.0 * mRad) +
        0.000289 * sin(3.0 * mRad)
    return normalize360(l0 + c)
  }

  private fun moonTropicalLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val t2 = t * t
    val t3 = t2 * t
    val lPrime = 218.3164477 + 481267.88123421 * t - 0.0015786 * t2 + t3 / 538841.0
    val d = (297.8501921 + 445267.1114034 * t - 0.0018819 * t2 + t3 / 545868.0) * DEG_TO_RAD
    val m = (357.5291092 + 35999.0502909 * t - 0.0001536 * t2) * DEG_TO_RAD
    val mPrime = (134.9633964 + 477198.8675055 * t + 0.0087414 * t2 + t3 / 69699.0) * DEG_TO_RAD
    val f = (93.2720950 + 483202.0175233 * t - 0.0036539 * t2) * DEG_TO_RAD

    val dl =
      6.288774 * sin(mPrime) +
        1.274027 * sin(2 * d - mPrime) +
        0.658314 * sin(2 * d) +
        0.213618 * sin(2 * mPrime) -
        0.185116 * sin(m) -
        0.114332 * sin(2 * f) +
        0.058793 * sin(2 * d - 2 * mPrime) +
        0.057066 * sin(2 * d - m - mPrime) +
        0.053322 * sin(2 * d + mPrime) +
        0.045758 * sin(2 * d - m) -
        0.040923 * sin(mPrime - m) -
        0.034720 * sin(d) -
        0.030383 * sin(m + mPrime) +
        0.015327 * sin(2 * d - 2 * f) -
        0.012528 * sin(mPrime + 2 * f) +
        0.010980 * sin(mPrime - 2 * f) +
        0.010675 * sin(4 * d - mPrime) +
        0.010034 * sin(3 * mPrime) +
        0.008548 * sin(4 * d - 2 * mPrime) -
        0.007888 * sin(2 * d + m - mPrime) -
        0.006766 * sin(2 * d + m) -
        0.005163 * sin(d - mPrime) +
        0.004987 * sin(d + m) +
        0.004036 * sin(2 * d - m + mPrime)

    return normalize360(lPrime + dl)
  }

  private fun normalize360(angle: Double): Double {
    val mod = angle % 360.0
    return if (mod < 0.0) mod + 360.0 else mod
  }

  private fun signedAngleDiff(a: Double, b: Double): Double {
    var diff = normalize360(a - b)
    if (diff > 180.0) diff -= 360.0
    return diff
  }
}
