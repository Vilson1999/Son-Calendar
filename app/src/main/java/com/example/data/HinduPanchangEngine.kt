package com.example.data

import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.model.IndianHoliday
import com.example.model.PanchangDayInfo
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.chrono.HijrahChronology
import java.time.temporal.ChronoField
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/**
 * Pure offline astronomical Hindu Panchang and Pan-India festival engine (1980–2050).
 * Uses Jean Meeus solar/lunar orbital terms with Lahiri Chitrapaksha Ayanamsa.
 */
object HinduPanchangEngine {

  private const val DEG_TO_RAD = PI / 180.0
  private const val SYNODIC_MONTH = 29.530588853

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

  private val YOGA_NAMES =
    listOf(
      "Vishkambha",
      "Priti",
      "Ayushman",
      "Saubhagya",
      "Shobhana",
      "Atiganda",
      "Sukarma",
      "Dhriti",
      "Shula",
      "Ganda",
      "Vriddhi",
      "Dhruva",
      "Vyaghata",
      "Harshana",
      "Vajra",
      "Siddhi",
      "Vyatipata",
      "Variyan",
      "Parigha",
      "Shiva",
      "Siddha",
      "Sadhya",
      "Shubha",
      "Shukla",
      "Brahma",
      "Indra",
      "Vaidhriti",
    )

  private val MOVABLE_KARANAS =
    listOf("Bava", "Balava", "Kaulava", "Taitila", "Garaja", "Vanija", "Vishti")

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

  private data class LunarSnapshot(
    val tithi: Int, // 1..30
    val nakshatra: Int, // 1..27
    val yoga: Int, // 1..27
    val karanaIndex: Int, // 1..60
    val sunSidereal: Double,
    val moonSidereal: Double,
    val sunRashi: Int, // 0..11
    val amantaMasaIndex: Int, // 0..11 (0=Chaitra..11=Phalguna)
    val isAdhikaMasa: Boolean,
  )

  fun computePanchang(date: LocalDate): PanchangDayInfo {
    val jdSunrise = julianDayIst(date, 6.0)
    val snap = snapshotAt(jdSunrise)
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

    val karanaName =
      when (snap.karanaIndex) {
        1 -> "Kimstughna"
        58 -> "Shakuni"
        59 -> "Chatushpada"
        60 -> "Naga"
        else -> MOVABLE_KARANAS[(snap.karanaIndex - 2) % 7]
      }

    val masaBase = MASA_NAMES[snap.amantaMasaIndex]
    val masaName = if (snap.isAdhikaMasa) "Adhika $masaBase" else masaBase

    // Vikram Samvat starts in Chaitra Shukla 1 (March-April); Shaka Samvat is 135 years behind Vikram
    val beforeChaitra =
      date.monthValue <= 2 ||
        (date.monthValue <= 4 && snap.amantaMasaIndex >= 10)
    val vikramSamvat = if (beforeChaitra) date.year + 56 else date.year + 57
    val shakaSamvat = vikramSamvat - 135

    return PanchangDayInfo(
      tithiName = tithiName,
      paksha = paksha,
      tithiNumber = snap.tithi,
      masaName = masaName,
      isAdhikaMasa = snap.isAdhikaMasa,
      nakshatraName = NAKSHATRA_NAMES[(snap.nakshatra - 1).coerceIn(0, 26)],
      yogaName = YOGA_NAMES[(snap.yoga - 1).coerceIn(0, 26)],
      karanaName = karanaName,
      vikramSamvat = vikramSamvat,
      shakaSamvat = shakaSamvat,
      rashiName = RASHI_NAMES[snap.sunRashi.coerceIn(0, 11)],
    )
  }

  fun computeMonthHolidays(yearMonth: YearMonth): List<IndianHoliday> {
    val results = mutableListOf<IndianHoliday>()
    val totalDays = yearMonth.lengthOfMonth()

    // Precompute snapshots for sunrise, noon, evening, night, and previous day sunrise
    val prevDate = yearMonth.atDay(1).minusDays(1)
    var prevSunRashi = snapshotAt(julianDayIst(prevDate, 6.0)).sunRashi
    var prevSunriseTithi = snapshotAt(julianDayIst(prevDate, 6.0)).tithi
    var prevNakshatra = snapshotAt(julianDayIst(prevDate, 12.0)).nakshatra

    val gregorianYear = yearMonth.year
    val easter = computeGregorianEaster(gregorianYear)
    val goodFriday = easter.minusDays(2)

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

      // 1. Solar Sankranti Festivals
      if (sunrise.sunRashi != prevSunRashi) {
        val rashiName = RASHI_NAMES[sunrise.sunRashi]
        if (sunrise.sunRashi == 9) {
          // Makara Sankranti
          results.add(
            IndianHoliday(
              date = date,
              title = "Makar Sankranti / Pongal",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Pan-India & Tamil Nadu",
              summary = "Sun enters Makara Rashi (Uttarayan & harvest festival)",
            )
          )
        } else if (sunrise.sunRashi == 0) {
          // Mesha Sankranti
          results.add(
            IndianHoliday(
              date = date,
              title = "Vaisakhi / Vishu / Puthandu",
              category = HolidayCategory.REGIONAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Punjab, Kerala, TN, Odisha",
              summary = "Solar New Year (Mesha Sankranti) and spring harvest",
            )
          )
        } else {
          results.add(
            IndianHoliday(
              date = date,
              title = "$rashiName Sankranti",
              category = HolidayCategory.PANCHANG,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Solar Panchang",
              summary = "Sun transits into $rashiName Rashi",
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
              title = "Ugadi / Gudi Padwa / Chaitra Navratri",
              category = HolidayCategory.REGIONAL,
              region = IndiaRegion.SOUTH,
              stateTag = "KA, AP, TS, MH & Pan-India",
              summary = "Traditional Hindu Lunisolar New Year & Chaitra Navratri start",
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
        // Karwa Chauth: Purnimanta Kartik Krishna 4 = Amanta Ashwin (6) Krishna 4 at Moonrise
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
        // Dhanteras: Amanta Ashwin (6) Krishna 13 at Pradosh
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
        // Naraka Chaturdashi: Amanta Ashwin (6) Krishna 14 at Sunrise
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
        // Diwali: Amanta Ashwin (6) Amavasya (30) at Pradosh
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
        if (masa == 7 && sunrise.tithi == 15 && prevSunriseTithi != 15) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Guru Nanak Jayanti / Kartik Purnima",
              category = HolidayCategory.JAYANTI,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "Gazetted Holiday",
              summary = "Gurpurab of Guru Nanak Dev Ji & Dev Deepawali",
            )
          )
        }

        // Margashirsha (8)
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

        // Magha (10)
        if (masa == 10 && sunrise.tithi == 5 && prevSunriseTithi != 5) {
          results.add(
            IndianHoliday(
              date = date,
              title = "Basant Panchami / Saraswati Puja",
              category = HolidayCategory.FESTIVAL,
              region = IndiaRegion.ALL_INDIA,
              stateTag = "North & East India",
              summary = "Worship of Goddess Saraswati & arrival of spring",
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
              stateTag = "North India & Pan-India",
              summary = "Birth anniversary of Sant Guru Ravidas & Magha Snan",
            )
          )
        }
        // Maha Shivaratri: Amanta Magha (10) Krishna 14 at Nishita (23:45)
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
              stateTag = "Gazetted Holiday",
              summary = "Great sacred night dedicated to Lord Shiva",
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
      }

      // 3. Panchang Daily Vrats & Lunar Observances (all 12 months + Adhika Masa)
      val masaLabel = MASA_NAMES[masa]
      // Ekadashi
      if ((sunrise.tithi == 11 || sunrise.tithi == 26) && prevSunriseTithi != sunrise.tithi) {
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
            summary = "Sacred Ekadashi Vrat dedicated to Lord Vishnu",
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
        results.add(
          IndianHoliday(
            date = date,
            title = prefix,
            category = HolidayCategory.PANCHANG,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "$masaLabel $pakshaLabel Trayodashi",
            summary = "Evening Shiva-Parvati observance during Pradosh Kaal",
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
            summary = "Monthly Ganesha fasting observance concluding at moonrise",
          )
        )
      }

      // Purnima (Full Moon)
      if (sunrise.tithi == 15 && prevSunriseTithi != 15) {
        results.add(
          IndianHoliday(
            date = date,
            title = "$masaLabel Purnima",
            category = HolidayCategory.PANCHANG,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "Full Moon • Satyanarayan Vrat",
            summary = "Full moon day in $masaLabel Masa",
          )
        )
      }

      // Amavasya (New Moon)
      if (sunrise.tithi == 30 && prevSunriseTithi != 30) {
        val amavasyaTitle =
          when {
            date.dayOfWeek == DayOfWeek.MONDAY -> "Somvati Amavasya"
            date.dayOfWeek == DayOfWeek.SATURDAY -> "Shani Amavasya"
            masa == 10 && !isAdhika -> "Mauni Amavasya"
            else -> "$masaLabel Amavasya"
          }
        results.add(
          IndianHoliday(
            date = date,
            title = amavasyaTitle,
            category = HolidayCategory.PANCHANG,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "New Moon • Pitru Tarpan",
            summary = "Amavasya observance for sacred baths and ancestral remembrance",
          )
        )
      }

      // 4. Christian Holidays (Gregorian Computus)
      if (date == goodFriday) {
        results.add(
          IndianHoliday(
            date = date,
            title = "Good Friday",
            category = HolidayCategory.NATIONAL,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "Gazetted Holiday",
            summary = "Christian observance commemorating the crucifixion",
          )
        )
      }
      if (date == easter) {
        results.add(
          IndianHoliday(
            date = date,
            title = "Easter Sunday",
            category = HolidayCategory.FESTIVAL,
            region = IndiaRegion.ALL_INDIA,
            stateTag = "Pan-India",
            summary = "Christian festival celebrating the resurrection",
          )
        )
      }

      // 5. Islamic Holidays (via built-in HijrahChronology)
      runCatching {
        val hijri = HijrahChronology.INSTANCE.date(date)
        val hMonth = hijri.get(ChronoField.MONTH_OF_YEAR)
        val hDay = hijri.get(ChronoField.DAY_OF_MONTH)
        when {
          hMonth == 1 && hDay == 10 ->
            results.add(
              IndianHoliday(
                date = date,
                title = "Muharram",
                category = HolidayCategory.NATIONAL,
                region = IndiaRegion.ALL_INDIA,
                stateTag = "Gazetted Holiday",
                summary = "10th of Muharram (Ashura) Islamic remembrance",
              )
            )
          hMonth == 3 && hDay == 12 ->
            results.add(
              IndianHoliday(
                date = date,
                title = "Milad-un-Nabi",
                category = HolidayCategory.JAYANTI,
                region = IndiaRegion.ALL_INDIA,
                stateTag = "Gazetted Holiday",
                summary = "Birthday observance of Prophet Muhammad",
              )
            )
          hMonth == 10 && hDay == 1 ->
            results.add(
              IndianHoliday(
                date = date,
                title = "Eid-ul-Fitr",
                category = HolidayCategory.NATIONAL,
                region = IndiaRegion.ALL_INDIA,
                stateTag = "Gazetted Holiday",
                summary = "Celebration marking the end of Ramadan",
              )
            )
          hMonth == 12 && hDay == 10 ->
            results.add(
              IndianHoliday(
                date = date,
                title = "Eid-ul-Adha (Bakrid)",
                category = HolidayCategory.NATIONAL,
                region = IndiaRegion.ALL_INDIA,
                stateTag = "Gazetted Holiday",
                summary = "Festival of sacrifice on 10th Dhul Hijjah",
              )
            )
        }
      }

      prevSunRashi = sunrise.sunRashi
      prevSunriseTithi = sunrise.tithi
      prevNakshatra = noon.nakshatra
    }

    return results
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

  private fun computeGregorianEaster(year: Int): LocalDate {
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
    return LocalDate.of(year, month, day)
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
    val yoga = (floor(normalize360(sunSid + moonSid) / (360.0 / 27.0)).toInt() + 1).coerceIn(1, 27)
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
      yoga = yoga,
      karanaIndex = karanaIndex,
      sunSidereal = sunSid,
      moonSidereal = moonSid,
      sunRashi = sunRashi,
      amantaMasaIndex = amantaMasa,
      isAdhikaMasa = isAdhika,
    )
  }

  private fun findNearestNewMoon(approxJd: Double): Double {
    var jd = approxJd
    repeat(3) {
      val diff = signedAngleDiff(moonTropicalLongitude(jd), sunTropicalLongitude(jd))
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
