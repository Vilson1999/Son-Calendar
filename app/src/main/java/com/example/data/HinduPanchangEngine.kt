package com.example.data

import com.example.data.AstronomyMath.computeSiderealLagnaRashi
import com.example.data.AstronomyMath.computeSunriseSunsetIst
import com.example.data.AstronomyMath.findGrahanOnDate
import com.example.data.AstronomyMath.findLagnaEndHoursIst
import com.example.data.AstronomyMath.findSankrantiDate
import com.example.data.AstronomyMath.formatIstTime
import com.example.data.AstronomyMath.julianDayIst
import com.example.data.AstronomyMath.snapshotAt
import com.example.data.PanchangConstants.KRISHNA_EKADASHI_NAMES
import com.example.data.PanchangConstants.MASA_NAMES
import com.example.data.PanchangConstants.NAKSHATRA_NAMES
import com.example.data.PanchangConstants.RASHI_NAMES
import com.example.data.PanchangConstants.RIKTA_TITHIS
import com.example.data.PanchangConstants.SHUBH_VIVAH_NAKSHATRAS
import com.example.data.PanchangConstants.SHUKLA_EKADASHI_NAMES
import com.example.data.PanchangConstants.TITHI_NAMES
import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.model.IndiaState
import com.example.model.IndianHoliday
import com.example.model.LunarSystem
import com.example.model.PanchangDayInfo
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/**
 * Pure offline astronomical Hindu Panchang and Pan-India festival engine (1980–2050).
 * Delegates orbital math to [AstronomyMath] and festival/vrats rules to [HinduFestivalRules].
 */
object HinduPanchangEngine {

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
      } else snap.amantaMasaIndex
    val masaBase = MASA_NAMES[displayMasaIndex]
    val masaName = if (snap.isAdhikaMasa) "Adhika $masaBase" else masaBase

    // Vikram Samvat starts in Chaitra Shukla 1 (March-April)
    val beforeChaitra =
      date.monthValue <= 2 || (date.monthValue <= 4 && snap.amantaMasaIndex >= 10)
    val vikramSamvat = if (beforeChaitra) date.year + 56 else date.year + 57

    // Sunrise/Sunset, Brahma Muhurat, Abhijit Muhurat, Rahu Kaal
    val dayDuration = (sunsetHours - sunriseHours).coerceAtLeast(8.0)
    val solarNoon = (sunriseHours + sunsetHours) / 2.0
    val abhijitHalf = (dayDuration / 15.0) / 2.0
    val brahmaStart = sunriseHours - 1.6
    val brahmaEnd = sunriseHours - 0.8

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

    val udayaLagnaRashi = computeSiderealLagnaRashi(jdSunrise, state.latitude, state.longitude)
    val lagnaEndHours =
      findLagnaEndHoursIst(date, sunriseHours, udayaLagnaRashi, state.latitude, state.longitude)
    val udayaLagna =
      "${RASHI_NAMES[udayaLagnaRashi]} Lagna (${formatIstTime(sunriseHours)}–${formatIstTime(lagnaEndHours)})"

    val grahanEvent = findGrahanOnDate(date, state)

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
        isBhadra || isRikta -> "Madhyam ($tithiName)"
        isShubhVivahDay ->
          "Shubh Vivah (${NAKSHATRA_NAMES[(snap.nakshatra - 1).coerceIn(0, 26)]})"
        else -> "Madhyam Shubh"
      }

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
    if (pradoshSnap.tithi == 13 || pradoshSnap.tithi == 28) {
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
        if (date.dayOfWeek == DayOfWeek.TUESDAY) "Angarki Sankashti" else "Sankashti Chaturthi"
      vratSignals.add("$sankashtiTitle ($sunriseStr–20:30)")
    } else if (snap.tithi == 4) {
      vratSignals.add("Vinayaka Chaturthi ($sunriseStr–$middayTime)")
    }
    if (nishitaSnap.tithi == 29) {
      val shivTitle =
        if (!snap.isAdhikaMasa && snap.amantaMasaIndex == 10) "Maha Shivaratri" else "Masik Shivaratri"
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
    val specialVratNote = vratSignals.distinct().takeIf { it.isNotEmpty() }?.joinToString(" • ")
    val vratNote = if (specialVratNote != null) "$specialVratNote • $weekdayVrat" else weekdayVrat

    val abhijitLabel =
      if (date.dayOfWeek == DayOfWeek.WEDNESDAY) {
        "${formatIstTime(solarNoon - abhijitHalf)}–${formatIstTime(solarNoon + abhijitHalf)} (Wed)"
      } else {
        "${formatIstTime(solarNoon - abhijitHalf)}–${formatIstTime(solarNoon + abhijitHalf)}"
      }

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
      brahmaMuhurat = "${formatIstTime(brahmaStart)}–${formatIstTime(brahmaEnd)}",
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
    val prevDate = yearMonth.atDay(1).minusDays(1)
    var prevSunRashi = snapshotAt(julianDayIst(prevDate, 6.0)).sunRashi
    var prevSunriseTithi = snapshotAt(julianDayIst(prevDate, 6.0)).tithi
    var prevNakshatra = snapshotAt(julianDayIst(prevDate, 12.0)).nakshatra

    val year = yearMonth.year
    val ctx =
      HinduFestivalRules.YearContext(
        state = state,
        prayagrajKumbh = KumbhMelaEngine.prayagrajKumbhLabel(year),
        haridwarKumbh = KumbhMelaEngine.haridwarKumbhLabel(year),
        isUjjainSimhastha = KumbhMelaEngine.isUjjainSimhasthaYear(year),
        isNashikDynamic =
          KumbhMelaEngine.isNashikSimhasthaYear(year) &&
            !KumbhMelaEngine.hasVerifiedFixedNashikDates(year),
        makarSankrantiDate = findSankrantiDate(year, 1, 9),
        meshaSankrantiDate = findSankrantiDate(year, 4, 0),
      )

    for (dayNum in 1..yearMonth.lengthOfMonth()) {
      val date = yearMonth.atDay(dayNum)
      val day =
        HinduFestivalRules.DaySnapshots(
          date = date,
          sunrise = snapshotAt(julianDayIst(date, 6.0)),
          noon = snapshotAt(julianDayIst(date, 12.0)),
          pradosh = snapshotAt(julianDayIst(date, 18.5)),
          moonrise = snapshotAt(julianDayIst(date, 20.5)),
          nishita = snapshotAt(julianDayIst(date, 23.75)),
          prevSunRashi = prevSunRashi,
          prevSunriseTithi = prevSunriseTithi,
          prevNakshatra = prevNakshatra,
        )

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

      HinduFestivalRules.addSolarAndRegionalEvents(day, ctx, results)
      HinduFestivalRules.addLunarFestivals(day, ctx, results)
      HinduFestivalRules.addSikhAndKumbhEvents(day, ctx, results)
      HinduFestivalRules.addDailyPanchangVrats(day, state, results)

      prevSunRashi = day.sunrise.sunRashi
      prevSunriseTithi = day.sunrise.tithi
      prevNakshatra = day.noon.nakshatra
    }

    return results.distinctBy { it.date to it.title }
  }
}
