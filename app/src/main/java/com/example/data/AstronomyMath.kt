package com.example.data

import com.example.data.PanchangConstants.DEG_TO_RAD
import com.example.data.PanchangConstants.OBLIQUITY_RAD
import com.example.data.PanchangConstants.RAD_TO_DEG
import com.example.data.PanchangConstants.SYNODIC_MONTH
import com.example.model.IndiaState
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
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
 * Pure offline Jean Meeus solar/lunar orbital math, Lahiri Ayanamsa, Sunrise/Sunset,
 * Lagna, Eclipse (Grahan), and Tithi helpers.
 */
internal object AstronomyMath {

  fun findGrahanOnDate(date: LocalDate, state: IndiaState): GrahanEvent? {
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
          val sutakStart = formatIstTime(istHour - 12.0)
          val stateTag =
            if (visible) "${state.code} • Visible • Sutak $sutakStart–$peakTime IST"
            else "${state.code} • Not visible in ${state.displayName}"
          val summary =
            if (visible) "Surya Grahan • Peak $peakTime IST (Sutak $sutakStart–$peakTime)"
            else "Surya Grahan • Peak $peakTime IST (Not visible in ${state.displayName})"
          return GrahanEvent(
            date = date,
            isSolar = true,
            isMajorEclipse = true,
            title = "Surya Grahan (Solar Eclipse)",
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

  fun computeSunriseSunsetIst(
    date: LocalDate,
    latitudeDeg: Double,
    longitudeDeg: Double,
  ): Pair<Double, Double> {
    val jdNoon = julianDayIst(date, 12.0)
    val t = (jdNoon - 2451545.0) / 36525.0
    val meanSunLon = normalize360(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
    val sunRad = sunTropicalLongitude(jdNoon) * DEG_TO_RAD

    val declRad = asin((sin(OBLIQUITY_RAD) * sin(sunRad)).coerceIn(-1.0, 1.0))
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

  fun computeSiderealLagnaRashi(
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

  fun findLagnaEndHoursIst(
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
      if (rashi != sunriseRashi) return h
    }
    return sunriseHours + 2.0
  }

  fun formatIstTime(hours: Double): String {
    val wrapped = ((hours % 24.0) + 24.0) % 24.0
    var totalMinutes = (wrapped * 60.0).roundToInt()
    if (totalMinutes >= 24 * 60) totalMinutes -= 24 * 60
    return String.format(Locale.ENGLISH, "%02d:%02d", totalMinutes / 60, totalMinutes % 60)
  }

  fun hadTithiAtHour(
    date: LocalDate,
    istHour: Double,
    expectedMasa: Int,
    expectedTithi: Int,
  ): Boolean {
    val snap = snapshotAt(julianDayIst(date, istHour))
    return !snap.isAdhikaMasa && snap.amantaMasaIndex == expectedMasa && snap.tithi == expectedTithi
  }

  fun isUdayaOrKshayaTithiDay(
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
    if (sunriseMatches) return prevSunriseTithi != expectedTithi
    if (hadTithiAtHour(date.plusDays(1), 6.0, expectedMasa, expectedTithi)) return false
    val noonMatches =
      !noon.isAdhikaMasa && noon.amantaMasaIndex == expectedMasa && noon.tithi == expectedTithi
    val pradoshMatches =
      !pradosh.isAdhikaMasa && pradosh.amantaMasaIndex == expectedMasa && pradosh.tithi == expectedTithi
    return noonMatches || pradoshMatches
  }

  fun findSankrantiDate(year: Int, month: Int, targetRashi: Int): LocalDate? {
    val ym = YearMonth.of(year, month)
    var prev = snapshotAt(julianDayIst(ym.atDay(1).minusDays(1), 6.0)).sunRashi
    for (d in 1..ym.lengthOfMonth()) {
      val date = ym.atDay(d)
      val current = snapshotAt(julianDayIst(date, 6.0)).sunRashi
      if (current != prev && current == targetRashi) return date
      prev = current
    }
    return null
  }

  fun snapshotAt(jd: Double): LunarSnapshot {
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

  fun julianDayIst(date: LocalDate, istHour: Double): Double {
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
