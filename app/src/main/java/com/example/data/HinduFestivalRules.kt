package com.example.data

import com.example.data.AstronomyMath.hadTithiAtHour
import com.example.data.AstronomyMath.isUdayaOrKshayaTithiDay
import com.example.data.PanchangConstants.KRISHNA_EKADASHI_NAMES
import com.example.data.PanchangConstants.MASA_NAMES
import com.example.data.PanchangConstants.RASHI_NAMES
import com.example.data.PanchangConstants.SHUKLA_EKADASHI_NAMES
import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.model.IndiaState
import com.example.model.IndianHoliday
import com.example.model.LunarSystem
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Modular rule helpers for solar Sankrantis, Hindu & Sikh lunar festivals,
 * Kumbh Mela / Sangam Snan observances, and daily Panchang Vrats.
 */
internal object HinduFestivalRules {

  data class DaySnapshots(
    val date: LocalDate,
    val sunrise: LunarSnapshot,
    val noon: LunarSnapshot,
    val pradosh: LunarSnapshot,
    val moonrise: LunarSnapshot,
    val nishita: LunarSnapshot,
    val prevSunRashi: Int,
    val prevSunriseTithi: Int,
    val prevNakshatra: Int,
  )

  data class YearContext(
    val state: IndiaState,
    val prayagrajKumbh: String?,
    val haridwarKumbh: String?,
    val isUjjainSimhastha: Boolean,
    val isNashikDynamic: Boolean,
    val makarSankrantiDate: LocalDate?,
    val meshaSankrantiDate: LocalDate?,
  )

  fun addSolarAndRegionalEvents(
    day: DaySnapshots,
    ctx: YearContext,
    out: MutableList<IndianHoliday>,
  ) {
    val date = day.date
    if (day.sunrise.sunRashi != day.prevSunRashi) {
      val rashiName = RASHI_NAMES[day.sunrise.sunRashi]
      when (day.sunrise.sunRashi) {
        9 -> {
          val sangamTag =
            if (ctx.prayagrajKumbh != null) "${ctx.prayagrajKumbh} • Shahi Sangam Snan"
            else "Pan-India • Prayagraj Sangam Snan"
          val sangamSummary =
            if (ctx.prayagrajKumbh != null) {
              "${ctx.prayagrajKumbh} Shahi / Amrit Snan at Triveni Sangam & Uttarayan festival"
            } else {
              "Sun enters Makara Rashi • Magh Mela Sangam Snan, Uttarayan & Pongal"
            }
          out.add(
            IndianHoliday(date, "Makar Sankranti / Pongal", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, sangamTag, sangamSummary)
          )
        }
        0 -> {
          out.add(
            IndianHoliday(
              date,
              "Vaisakhi / Vishu / Puthandu",
              HolidayCategory.REGIONAL,
              IndiaRegion.ALL_INDIA,
              "Sikh (Khalsa Sajna) • Punjab, Kerala, TN",
              "Solar New Year (Mesha Sankranti) and Sikh Khalsa Sajna Diwas",
            )
          )
          ctx.haridwarKumbh?.let { label ->
            out.add(
              IndianHoliday(
                date,
                "$label — Mesha Sankranti Snan",
                HolidayCategory.FESTIVAL,
                IndiaRegion.ALL_INDIA,
                "Haridwar • Har Ki Pauri (Amrit Snan)",
                "Major $label Shahi / Amrit Snan on Mesha Sankranti (Baisakhi)",
              )
            )
          }
        }
        else -> {
          out.add(
            IndianHoliday(
              date,
              "$rashiName Sankranti (Snan-Daan)",
              HolidayCategory.PANCHANG,
              IndiaRegion.ALL_INDIA,
              "Solar Panchang • Snan/Daan",
              "Sun transits into $rashiName Rashi • Punya Kaal Snan & Daan",
            )
          )
        }
      }
    }

    ctx.makarSankrantiDate?.let { makarDate ->
      if (date == makarDate.minusDays(1)) {
        out.add(
          IndianHoliday(date, "Lohri", HolidayCategory.REGIONAL, IndiaRegion.NORTH, "Punjab & North India", "Winter harvest bonfire festival on the eve of Makar Sankranti")
        )
      }
      if (date == makarDate.plusDays(1)) {
        out.add(
          IndianHoliday(date, "Mattu Pongal / Thiruvalluvar Day", HolidayCategory.REGIONAL, IndiaRegion.SOUTH, "Tamil Nadu", "Thanksgiving to cattle and tribute to poet Thiruvalluvar")
        )
      }
    }

    if (ctx.meshaSankrantiDate != null && date == ctx.meshaSankrantiDate.plusDays(1)) {
      out.add(
        IndianHoliday(date, "Pohela Boishakh / Bohag Bihu", HolidayCategory.REGIONAL, IndiaRegion.EAST, "West Bengal, Tripura, Assam", "Bengali New Year and Assamese Rongali Bihu celebration")
      )
    }

    // Thiruvonam (Onam): Sun in Simha (rashi == 4) and Shravana Nakshatra (22) at midday
    if (day.noon.sunRashi == 4 && day.noon.nakshatra == 22 && day.prevNakshatra != 22) {
      out.add(
        IndianHoliday(date, "Thiruvonam (Onam)", HolidayCategory.REGIONAL, IndiaRegion.SOUTH, "Kerala", "Kerala's grand harvest festival in Chingam (Shravana Nakshatra)")
      )
    }
  }

  fun addLunarFestivals(
    day: DaySnapshots,
    ctx: YearContext,
    out: MutableList<IndianHoliday>,
  ) {
    if (day.sunrise.isAdhikaMasa) return
    val date = day.date
    val masa = day.sunrise.amantaMasaIndex
    val sTithi = day.sunrise.tithi
    val prevTithi = day.prevSunriseTithi
    val isNew = { t: Int -> sTithi == t && prevTithi != t }

    fun add(title: String, cat: HolidayCategory, region: IndiaRegion, tag: String, summary: String) {
      out.add(IndianHoliday(date, title, cat, region, tag, summary))
    }

    when (masa) {
      0 -> { // Chaitra
        if (isNew(1)) add("Vikram Samvat New Year / Ugadi / Gudi Padwa", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Chaitra Shukla Pratipada • Pan-India", "Vikram Samvat Hindu New Year, Ugadi, Gudi Padwa & Chaitra Navratri")
        if (day.noon.tithi == 9 && !hadTithiAtHour(date.minusDays(1), 12.0, 0, 9)) add("Ram Navami", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Gazetted / Pan-India", "Birth celebration of Lord Rama during Madhyahna")
        if (isNew(13)) add("Mahavir Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Gazetted Holiday", "Birth anniversary of Bhagwan Mahavira")
        if (isNew(15)) add("Hanuman Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Pan-India", "Birth celebration of Lord Hanuman on Chaitra Purnima")
      }
      1 -> { // Vaishakha
        if (isNew(3)) add("Akshaya Tritiya", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Pan-India", "Auspicious Vaishakha Shukla Tritiya of unending prosperity")
        if (isNew(14)) add("Narasimha Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Pan-India", "Appearance day of Lord Narasimha on Vaishakha Shukla Chaturdashi")
        if (isNew(15)) add("Buddha Purnima", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Gazetted Holiday", "Birth, enlightenment, and mahaparinirvana of Gautama Buddha")
      }
      2 -> { // Jyeshtha
        if (isNew(10)) add("Ganga Dussehra", HolidayCategory.FESTIVAL, IndiaRegion.NORTH, "North & Central India", "Celebrates the descent of sacred River Ganga to Earth")
      }
      3 -> { // Ashadha
        if (isNew(2)) add("Jagannath Rath Yatra", HolidayCategory.REGIONAL, IndiaRegion.EAST, "Odisha & Gujarat", "Grand chariot procession of Lord Jagannath in Puri")
        if (isNew(15)) add("Guru Purnima", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Pan-India", "Ashadha Purnima honoring spiritual gurus and Ved Vyasa")
      }
      4 -> { // Shravana
        if (isNew(3)) add("Hariyali Teej", HolidayCategory.REGIONAL, IndiaRegion.NORTH, "Rajasthan, UP, Haryana, MP", "Monsoon festival of greenery celebrating Shiva and Parvati")
        if (isNew(5)) add("Nag Panchami", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Pan-India", "Traditional Shravana Panchami observance")
        if (isNew(15)) add("Raksha Bandhan", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Pan-India", "Celebration of sibling bond on Shravana Purnima")
        if (day.nishita.tithi == 23 && !hadTithiAtHour(date.minusDays(1), 23.75, 4, 23)) {
          add("Krishna Janmashtami", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Gazetted Holiday", "Midnight birth celebration of Lord Krishna (Ashtami Rohini)")
        }
      }
      5 -> { // Bhadrapada
        if (isNew(3)) add("Hartalika Teej", HolidayCategory.REGIONAL, IndiaRegion.NORTH, "UP, Bihar, MP, Rajasthan", "Traditional fasting festival of Goddess Parvati")
        if (day.noon.tithi == 4 && !hadTithiAtHour(date.minusDays(1), 12.0, 5, 4)) add("Ganesh Chaturthi", HolidayCategory.FESTIVAL, IndiaRegion.WEST, "Maharashtra, Goa, Karnataka, TS", "Arrival of Lord Ganesha during Madhyahna")
        if (isNew(14)) add("Anant Chaturdashi", HolidayCategory.FESTIVAL, IndiaRegion.WEST, "Maharashtra & Pan-India", "Ganesh Visarjan and worship of Lord Ananta")
        if (day.pradosh.tithi == 30 && !hadTithiAtHour(date.minusDays(1), 18.5, 5, 30)) add("Mahalaya Amavasya", HolidayCategory.REGIONAL, IndiaRegion.EAST, "West Bengal & Pan-India", "Sarva Pitru Amavasya & beginning of Devi Paksha")
      }
      6 -> { // Ashwin
        if (isNew(1)) add("Sharad Navratri Begins", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Pan-India", "Ghatasthapana & nine sacred nights of Goddess Durga")
        if (isNew(8)) add("Durga Ashtami", HolidayCategory.FESTIVAL, IndiaRegion.EAST, "West Bengal & Pan-India", "Maha Ashtami of Durga Puja and Sharad Navratri")
        if (isNew(10)) add("Dussehra (Vijayadashami)", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "Gazetted Holiday", "Triumph of good over evil on Ashwin Shukla Dashami")
        if (isNew(15)) add("Sharad Purnima / Valmiki Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Pan-India", "Kojagiri Purnima & birth anniversary of Maharishi Valmiki")
        if (day.moonrise.tithi == 19 && !hadTithiAtHour(date.minusDays(1), 20.5, 6, 19)) add("Karwa Chauth", HolidayCategory.REGIONAL, IndiaRegion.NORTH, "North & West India", "Traditional moonrise fasting observance")
        if (day.pradosh.tithi == 28 && !hadTithiAtHour(date.minusDays(1), 18.5, 6, 28)) add("Dhanteras", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Pan-India", "First day of Deepavali honoring Dhanvantari & Lakshmi")
        if (isNew(29)) add("Naraka Chaturdashi (Choti Diwali)", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Pan-India", "Morning Abhyanga Snan & eve of Diwali")
        if (day.pradosh.tithi == 30 && !hadTithiAtHour(date.minusDays(1), 18.5, 6, 30)) {
          add("Diwali (Deepavali)", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "Gazetted Holiday", "Festival of lights & Lakshmi Puja on Kartik Amavasya")
          add("Bandi Chhor Divas", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Sikh • All India", "Sikh festival of liberation honoring Sri Guru Hargobind Sahib Ji")
        }
      }
      7 -> { // Kartika
        if (isNew(1)) add("Govardhan Puja / Balipratipada", HolidayCategory.FESTIVAL, IndiaRegion.NORTH, "North & West India", "Annakut celebration and Gujarati New Year")
        if (isNew(2)) add("Bhai Dooj", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Pan-India", "Yama Dwitiya celebrating the brother-sister bond")
        if (isNew(6)) add("Chhath Puja", HolidayCategory.REGIONAL, IndiaRegion.EAST, "Bihar, Jharkhand, Eastern UP", "Vedic sun worship festival (Sandhya Arghya to Surya)")
        if (isNew(12)) add("Tulsi Vivah", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Pan-India", "Ceremonial wedding of Goddess Tulsi and Lord Shaligram on Prabodhini Dwadashi")
        if (isNew(15)) add("Guru Nanak Jayanti / Kartik Purnima", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Sikh & Hindu • Gazetted Holiday", "Gurpurab of Guru Nanak Dev Ji & Dev Deepawali")
      }
      8 -> { // Margashirsha
        if (isNew(5)) add("Vivah Panchami", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Pan-India", "Sacred wedding anniversary of Lord Rama and Goddess Sita")
        if (isNew(11)) add("Gita Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Pan-India", "Sacred anniversary of the Bhagavad Gita discourse")
        if (isNew(15)) add("Dattatreya Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Pan-India", "Birth anniversary of Lord Dattatreya on Margashirsha Purnima")
      }
      9 -> { // Pausha
        if (isNew(7)) add("Guru Gobind Singh Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Sikh • Parkash Purab", "Birth anniversary of the tenth Sikh Guru, Sri Guru Gobind Singh Ji")
      }
      10 -> { // Magha
        if (isNew(5)) {
          val tag = if (ctx.prayagrajKumbh != null) "${ctx.prayagrajKumbh} • Sangam Snan" else "All India • Prayagraj Sangam Snan"
          val summary = if (ctx.prayagrajKumbh != null) "Worship of Goddess Saraswati and ${ctx.prayagrajKumbh} Shahi Sangam Snan" else "Worship of Goddess Saraswati, arrival of spring & Magh Mela Sangam Snan"
          add("Basant Panchami / Saraswati Puja", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, tag, summary)
        }
        if (isNew(7)) add("Ratha Saptami", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Pan-India • Surya Jayanti", "Magha Shukla Saptami honoring Lord Surya")
        if (isNew(15)) {
          val tag = if (ctx.prayagrajKumbh != null) "${ctx.prayagrajKumbh} • Sangam Snan" else "All India • Prayagraj Sangam Snan"
          val summary = if (ctx.prayagrajKumbh != null) "Sant Guru Ravidas Jayanti & ${ctx.prayagrajKumbh} Magha Purnima Sangam Snan" else "Birth anniversary of Sant Guru Ravidas & Magh Mela Triveni Sangam Snan"
          add("Guru Ravidas Jayanti / Magha Purnima", HolidayCategory.JAYANTI, IndiaRegion.NORTH, tag, summary)
        }
        if (day.nishita.tithi == 29 && !hadTithiAtHour(date.minusDays(1), 23.75, 10, 29)) {
          val tag =
            when {
              ctx.prayagrajKumbh != null -> "${ctx.prayagrajKumbh} • Closing Sangam Snan"
              ctx.haridwarKumbh != null -> "${ctx.haridwarKumbh} • First Amrit Snan"
              else -> "Gazetted Holiday • Sangam Snan"
            }
          add("Maha Shivaratri", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, tag, "Great sacred night dedicated to Lord Shiva & holy Kumbh/Sangam Snan")
        }
      }
      11 -> { // Phalguna
        if (day.pradosh.tithi == 15 && !hadTithiAtHour(date.minusDays(1), 18.5, 11, 15)) add("Holika Dahan", HolidayCategory.FESTIVAL, IndiaRegion.NORTH, "North & West India", "Sacred bonfire evening on Phalguna Purnima")
        if (isNew(16)) add("Holi (Dhulandi)", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "Gazetted Holiday", "Festival of colors celebrating spring")
        if (isNew(17)) add("Hola Mohalla", HolidayCategory.FESTIVAL, IndiaRegion.NORTH, "Sikh • Punjab & All India", "Three-day Sikh festival celebrating courage, martial arts, and community")
      }
    }
  }

  fun addSikhAndKumbhEvents(
    day: DaySnapshots,
    ctx: YearContext,
    out: MutableList<IndianHoliday>,
  ) {
    val date = day.date
    val matches = { m: Int, t: Int ->
      isUdayaOrKshayaTithiDay(date, m, t, day.sunrise, day.noon, day.pradosh, day.prevSunriseTithi)
    }

    // Sikh lunar observances checked with Kshaya-tithi & masa-boundary fallback
    if (matches(2, 4)) {
      out.add(IndianHoliday(date, "Guru Arjan Dev Martyrdom Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Sikh • Shaheedi Diwas", "Martyrdom remembrance of the fifth Sikh Guru, Sri Guru Arjan Dev Ji"))
    }
    if (matches(5, 1)) {
      out.add(IndianHoliday(date, "Parkash Purab Guru Granth Sahib", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Sikh • All India", "First installation anniversary of Sri Guru Granth Sahib Ji at Harmandir Sahib"))
    }

    // Prayagraj Magh Mela & Kumbh Mela Sangam Snan
    if (matches(9, 15)) {
      val title = if (ctx.prayagrajKumbh != null) "Pausha Purnima (${ctx.prayagrajKumbh} Snan)" else "Pausha Purnima (Sangam Snan)"
      val tag = if (ctx.prayagrajKumbh != null) "${ctx.prayagrajKumbh} • Opening Snan" else "Prayagraj • Magh Mela Opening Snan"
      out.add(IndianHoliday(date, title, HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, tag, "Opening sacred Triveni Sangam Snan of Magh Mela / Kumbh Mela on Pausha Purnima"))
    }
    // Magha Amavasya (Purnimanta) == Pausha Amavasya (Amanta index 9)
    if (matches(9, 30)) {
      val title = if (ctx.prayagrajKumbh != null) "Mauni Amavasya — ${ctx.prayagrajKumbh} Snan" else "Mauni Amavasya (Sangam Snan)"
      val tag = if (ctx.prayagrajKumbh != null) "${ctx.prayagrajKumbh} • Main Shahi Snan" else "Prayagraj • Main Magh Mela Snan"
      out.add(IndianHoliday(date, title, HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, tag, "Most auspicious silent bath (Mauni Amavasya) at Triveni Sangam, Prayagraj"))
    }

    // Haridwar Kumbh / Ardh Kumbh
    ctx.haridwarKumbh?.let { label ->
      // Phalguna Amavasya (Purnimanta) == Magha Amavasya (Amanta index 10)
      if (matches(10, 30)) {
        val somvatiSuffix = if (date.dayOfWeek == DayOfWeek.MONDAY) " (Somvati Amavasya)" else ""
        out.add(IndianHoliday(date, "$label — Phalguna Amavasya Snan", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Haridwar • Har Ki Pauri (Amrit Snan)", "Sacred $label Amrit Snan on Phalguna Amavasya$somvatiSuffix"))
      }
      if (matches(0, 15)) {
        out.add(IndianHoliday(date, "$label — Chaitra Purnima Snan", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Haridwar • Concluding Snan", "Concluding $label Snan on Chaitra Purnima at Har Ki Pauri"))
      }
    }

    if (ctx.isUjjainSimhastha) {
      if (matches(0, 15)) out.add(IndianHoliday(date, "Ujjain Simhastha Kumbh — First Shahi Snan", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Ujjain • Shipra River (Chaitra Purnima)", "First Shahi / Amrit Snan of Ujjain Simhastha Kumbh Mela"))
      if (matches(0, 30)) out.add(IndianHoliday(date, "Ujjain Simhastha Kumbh — Second Shahi Snan", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Ujjain • Shipra River (Vaishakha Amavasya)", "Second Shahi / Amrit Snan of Ujjain Simhastha Kumbh Mela"))
      if (matches(1, 15)) out.add(IndianHoliday(date, "Ujjain Simhastha Kumbh — Main Shahi Snan", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Ujjain • Shipra River (Vaishakha Purnima)", "Concluding principal Shahi Snan of Ujjain Simhastha Kumbh Mela"))
    }

    if (ctx.isNashikDynamic) {
      if (matches(4, 30)) out.add(IndianHoliday(date, "Nashik-Trimbakeshwar Kumbh — Main Amrit Snan", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Simhastha Kumbh • Godavari Sangam", "Principal Shahi / Amrit Snan on Shravana Amavasya at Nashik & Trimbakeshwar"))
      if (matches(5, 11)) out.add(IndianHoliday(date, "Nashik Simhastha Kumbh — Amrit Snan", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Simhastha Kumbh • Ramkund, Nashik", "Vaishnava Akhadas Amrit Snan on Bhadrapada Shukla Ekadashi"))
      if (matches(5, 12)) out.add(IndianHoliday(date, "Trimbakeshwar Simhastha Kumbh — Amrit Snan", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Simhastha Kumbh • Kushavarta Kund", "Shaiva Akhadas Amrit Snan on Bhadrapada Shukla Dwadashi"))
    }
  }

  fun addDailyPanchangVrats(
    day: DaySnapshots,
    state: IndiaState,
    out: MutableList<IndianHoliday>,
  ) {
    val date = day.date
    val masa = day.sunrise.amantaMasaIndex
    val isAdhika = day.sunrise.isAdhikaMasa
    val displayMasaIdx =
      if (state.lunarSystem == LunarSystem.PURNIMANTA && day.sunrise.tithi > 15 && !isAdhika) {
        (masa + 1) % 12
      } else masa
    val masaLabel = MASA_NAMES[displayMasaIdx]
    val hasNamedFestivalOnDate = out.any { it.date == date && it.category != HolidayCategory.PANCHANG }

    if ((day.sunrise.tithi == 11 || day.sunrise.tithi == 26) && day.prevSunriseTithi != day.sunrise.tithi && !hasNamedFestivalOnDate) {
      val ekadashiTitle =
        if (isAdhika) {
          if (day.sunrise.tithi == 11) "Padmini Ekadashi (Adhika)" else "Parama Ekadashi (Adhika)"
        } else {
          if (day.sunrise.tithi == 11) SHUKLA_EKADASHI_NAMES[masa] else KRISHNA_EKADASHI_NAMES[masa]
        }
      val pakshaLabel = if (day.sunrise.tithi == 11) "Shukla" else "Krishna"
      out.add(IndianHoliday(date, ekadashiTitle, HolidayCategory.PANCHANG, IndiaRegion.ALL_INDIA, "$masaLabel $pakshaLabel Ekadashi", "Sacred Ekadashi Vrat & Daan dedicated to Lord Vishnu"))
    }

    if ((day.pradosh.tithi == 13 || day.pradosh.tithi == 28) && !hadTithiAtHour(date.minusDays(1), 18.5, day.pradosh.amantaMasaIndex, day.pradosh.tithi)) {
      val prefix =
        when (date.dayOfWeek) {
          DayOfWeek.MONDAY -> "Soma Pradosh Vrat"
          DayOfWeek.TUESDAY -> "Bhauma Pradosh Vrat"
          DayOfWeek.SATURDAY -> "Shani Pradosh Vrat"
          else -> "Pradosh Vrat"
        }
      val pakshaLabel = if (day.pradosh.tithi == 13) "Shukla" else "Krishna"
      val pradoshMasaIdx =
        if (state.lunarSystem == LunarSystem.PURNIMANTA && day.pradosh.tithi > 15 && !day.pradosh.isAdhikaMasa) {
          (day.pradosh.amantaMasaIndex + 1) % 12
        } else day.pradosh.amantaMasaIndex
      out.add(IndianHoliday(date, prefix, HolidayCategory.PANCHANG, IndiaRegion.ALL_INDIA, "${MASA_NAMES[pradoshMasaIdx]} $pakshaLabel Trayodashi", "Evening Shiva-Parvati Vrat during Pradosh Kaal"))
    }

    if (day.moonrise.tithi == 19 && !hadTithiAtHour(date.minusDays(1), 20.5, day.moonrise.amantaMasaIndex, 19)) {
      val title = if (date.dayOfWeek == DayOfWeek.TUESDAY) "Angarki Sankashti Chaturthi" else "Sankashti Chaturthi"
      out.add(IndianHoliday(date, title, HolidayCategory.PANCHANG, IndiaRegion.ALL_INDIA, "Panchang Vrat • Moonrise", "Monthly Ganesha Vrat concluding at moonrise"))
    }

    if (day.sunrise.tithi == 15 && day.prevSunriseTithi != 15 && !hasNamedFestivalOnDate) {
      out.add(IndianHoliday(date, "${MASA_NAMES[masa]} Purnima (Snan-Daan)", HolidayCategory.PANCHANG, IndiaRegion.ALL_INDIA, "Full Moon • Satyanarayan Vrat", "Full moon Snan & Daan in ${MASA_NAMES[masa]} Masa (${state.sacredRiver})"))
    }

    if (day.sunrise.tithi == 30 && day.prevSunriseTithi != 30 && !hasNamedFestivalOnDate) {
      val amavasyaTitle =
        when (date.dayOfWeek) {
          DayOfWeek.MONDAY -> "Somvati Amavasya (Snan-Daan)"
          DayOfWeek.SATURDAY -> "Shani Amavasya (Snan-Daan)"
          else -> "$masaLabel Amavasya (Snan-Daan)"
        }
      out.add(IndianHoliday(date, amavasyaTitle, HolidayCategory.PANCHANG, IndiaRegion.ALL_INDIA, "New Moon • Pitru Tarpan", "Amavasya Snan & Daan (${state.sacredRiver}) and ancestral remembrance"))
    }
  }
}
