package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CalendarSettings
import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.model.IndiaState
import com.example.model.IndianHoliday
import com.example.model.PanchangDayInfo
import java.time.LocalDate
import java.time.YearMonth
import org.json.JSONArray

class IndianHolidayRepository(private val context: Context) {

  private data class FixedHolidayRule(
    val month: Int,
    val day: Int,
    val title: String,
    val category: HolidayCategory,
    val region: IndiaRegion,
    val stateTag: String,
    val summary: String,
  )

  private val fixedRecurringRules =
    listOf(
      FixedHolidayRule(
        month = 1,
        day = 1,
        title = "New Year's Day",
        category = HolidayCategory.REGIONAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Restricted Holiday",
        summary = "Gregorian New Year celebration across India",
      ),
      FixedHolidayRule(
        month = 1,
        day = 12,
        title = "Swami Vivekananda Jayanti",
        category = HolidayCategory.JAYANTI,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "National Youth Day",
        summary = "Birth anniversary of Swami Vivekananda",
      ),
      FixedHolidayRule(
        month = 1,
        day = 23,
        title = "Netaji Subhas Chandra Bose Jayanti",
        category = HolidayCategory.JAYANTI,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Parakram Diwas",
        summary = "Honoring Netaji Subhas Chandra Bose",
      ),
      FixedHolidayRule(
        month = 1,
        day = 26,
        title = "Republic Day",
        category = HolidayCategory.NATIONAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "National Holiday",
        summary = "Commemorating the Constitution of India (1950)",
      ),
      FixedHolidayRule(
        month = 2,
        day = 19,
        title = "Chhatrapati Shivaji Maharaj Jayanti",
        category = HolidayCategory.JAYANTI,
        region = IndiaRegion.WEST,
        stateTag = "Maharashtra",
        summary = "Birth anniversary of Chhatrapati Shivaji Maharaj",
      ),
      FixedHolidayRule(
        month = 2,
        day = 28,
        title = "National Science Day",
        category = HolidayCategory.REGIONAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Pan-India Observance",
        summary = "Celebrating Sir C.V. Raman's Raman Effect discovery",
      ),
      FixedHolidayRule(
        month = 3,
        day = 22,
        title = "Bihar Diwas",
        category = HolidayCategory.REGIONAL,
        region = IndiaRegion.EAST,
        stateTag = "Bihar",
        summary = "State formation day of Bihar",
      ),
      FixedHolidayRule(
        month = 3,
        day = 30,
        title = "Rajasthan Day",
        category = HolidayCategory.REGIONAL,
        region = IndiaRegion.NORTH,
        stateTag = "Rajasthan",
        summary = "Statehood celebration of Rajasthan",
      ),
      FixedHolidayRule(
        month = 4,
        day = 1,
        title = "Utkala Dibasa (Odisha Day)",
        category = HolidayCategory.REGIONAL,
        region = IndiaRegion.EAST,
        stateTag = "Odisha",
        summary = "Foundation day of the state of Odisha",
      ),
      FixedHolidayRule(
        month = 4,
        day = 14,
        title = "Dr. B.R. Ambedkar Jayanti",
        category = HolidayCategory.JAYANTI,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "National Observance",
        summary = "Birth anniversary of Dr. Bhimrao Ramji Ambedkar",
      ),
      FixedHolidayRule(
        month = 5,
        day = 1,
        title = "Maharashtra & Gujarat Day",
        category = HolidayCategory.REGIONAL,
        region = IndiaRegion.WEST,
        stateTag = "Maharashtra & Gujarat",
        summary = "Formation day of Maharashtra and Gujarat states",
      ),
      FixedHolidayRule(
        month = 5,
        day = 7,
        title = "Rabindranath Tagore Jayanti",
        category = HolidayCategory.JAYANTI,
        region = IndiaRegion.EAST,
        stateTag = "West Bengal & Pan-India",
        summary = "Birth anniversary of Gurudev Rabindranath Tagore",
      ),
      FixedHolidayRule(
        month = 6,
        day = 2,
        title = "Telangana Formation Day",
        category = HolidayCategory.REGIONAL,
        region = IndiaRegion.SOUTH,
        stateTag = "Telangana",
        summary = "State formation day of Telangana",
      ),
      FixedHolidayRule(
        month = 8,
        day = 15,
        title = "Independence Day",
        category = HolidayCategory.NATIONAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "National Holiday",
        summary = "Celebrating India's Independence (1947)",
      ),
      FixedHolidayRule(
        month = 9,
        day = 5,
        title = "Teachers' Day (Dr. Radhakrishnan Jayanti)",
        category = HolidayCategory.JAYANTI,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Pan-India",
        summary = "Birth anniversary of Dr. Sarvepalli Radhakrishnan",
      ),
      FixedHolidayRule(
        month = 10,
        day = 2,
        title = "Gandhi Jayanti & Shastri Jayanti",
        category = HolidayCategory.NATIONAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "National Holiday",
        summary = "Birth anniversaries of Mahatma Gandhi & Lal Bahadur Shastri",
      ),
      FixedHolidayRule(
        month = 10,
        day = 31,
        title = "Sardar Vallabhbhai Patel Jayanti",
        category = HolidayCategory.JAYANTI,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Rashtriya Ekta Diwas",
        summary = "National Unity Day honoring Sardar Patel",
      ),
      FixedHolidayRule(
        month = 11,
        day = 1,
        title = "Karnataka Rajyotsava & Kerala Piravi",
        category = HolidayCategory.REGIONAL,
        region = IndiaRegion.SOUTH,
        stateTag = "KA, KL, AP, HR, MP, CG",
        summary = "State formation celebrations across multiple Indian states",
      ),
      FixedHolidayRule(
        month = 11,
        day = 14,
        title = "Children's Day (Nehru Jayanti)",
        category = HolidayCategory.JAYANTI,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Bal Diwas",
        summary = "Birth anniversary of Pt. Jawaharlal Nehru",
      ),
      FixedHolidayRule(
        month = 11,
        day = 15,
        title = "Birsa Munda Jayanti & Jharkhand Day",
        category = HolidayCategory.JAYANTI,
        region = IndiaRegion.EAST,
        stateTag = "Janjatiya Gaurav Diwas",
        summary = "Honoring Bhagwan Birsa Munda & Jharkhand foundation",
      ),
      FixedHolidayRule(
        month = 12,
        day = 25,
        title = "Christmas Day",
        category = HolidayCategory.NATIONAL,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Gazetted Holiday",
        summary = "Celebration of the birth of Jesus Christ",
      ),
      FixedHolidayRule(
        month = 12,
        day = 25,
        title = "Atal Bihari Vajpayee Jayanti",
        category = HolidayCategory.JAYANTI,
        region = IndiaRegion.ALL_INDIA,
        stateTag = "Good Governance Day",
        summary = "Birth anniversary of former PM Atal Bihari Vajpayee",
      ),
    )

  private val curatedHolidaysByYearMonth: Map<YearMonth, List<IndianHoliday>> by lazy {
    loadBundledHolidays()
  }

  private val curatedKeysByYear: Map<Int, Set<String>> by lazy {
    val map = mutableMapOf<Int, MutableSet<String>>()
    curatedHolidaysByYearMonth.forEach { (ym, list) ->
      val set = map.getOrPut(ym.year) { mutableSetOf() }
      list.forEach { holiday ->
        canonicalFestivalKey(holiday.title)?.let { key -> set.add(key) }
      }
    }
    map
  }

  private fun loadBundledHolidays(): Map<YearMonth, List<IndianHoliday>> {
    val grouped = mutableMapOf<YearMonth, MutableList<IndianHoliday>>()
    runCatching {
      val jsonText =
        context.resources.openRawResource(R.raw.indian_holidays).bufferedReader().use {
          it.readText()
        }
      val array = JSONArray(jsonText)
      for (i in 0 until array.length()) {
        val obj = array.getJSONObject(i)
        val date = LocalDate.parse(obj.getString("d"))
        val holiday =
          IndianHoliday(
            date = date,
            title = obj.getString("t"),
            category = HolidayCategory.valueOf(obj.getString("c")),
            region = IndiaRegion.valueOf(obj.getString("r")),
            stateTag = obj.getString("s"),
            summary = obj.getString("n"),
          )
        val ym = YearMonth.from(date)
        grouped.getOrPut(ym) { mutableListOf() }.add(holiday)
      }
    }
    return grouped
  }

  fun getPanchangForMonth(
    yearMonth: YearMonth,
    state: IndiaState = IndiaState.UTTAR_PRADESH,
  ): Map<LocalDate, PanchangDayInfo> {
    val result = mutableMapOf<LocalDate, PanchangDayInfo>()
    for (day in 1..yearMonth.lengthOfMonth()) {
      val date = yearMonth.atDay(day)
      result[date] = HinduPanchangEngine.computePanchang(date, state)
    }
    return result
  }

  fun getHolidaysForMonth(
    yearMonth: YearMonth,
    settings: CalendarSettings,
  ): Map<LocalDate, List<IndianHoliday>> {
    val combined = mutableListOf<IndianHoliday>()

    fixedRecurringRules
      .filter { it.month == yearMonth.monthValue }
      .forEach { rule ->
        val date = LocalDate.of(yearMonth.year, rule.month, rule.day)
        combined.add(
          IndianHoliday(
            date = date,
            title = rule.title,
            category = rule.category,
            region = rule.region,
            stateTag = rule.stateTag,
            summary = rule.summary,
          )
        )
      }

    val curatedForMonth = curatedHolidaysByYearMonth[yearMonth].orEmpty()
    combined.addAll(curatedForMonth)

    val curatedKeysForYear = curatedKeysByYear[yearMonth.year].orEmpty()
    val computedForMonth = HinduPanchangEngine.computeMonthHolidays(yearMonth, settings.selectedState)
    computedForMonth.forEach { computed ->
      val key = canonicalFestivalKey(computed.title)
      if (key == null || key !in curatedKeysForYear) {
        combined.add(computed)
      }
    }

    return combined
      .filter { settings.matches(it) }
      .distinctBy { it.date to it.title }
      .sortedWith(compareBy<IndianHoliday> { it.date }.thenBy { it.category.priority })
      .groupBy { it.date }
  }

  private fun canonicalFestivalKey(title: String): String? {
    val lower = title.lowercase()
    return when {
      "makar sankranti" in lower || "pongal" in lower && "mattu" !in lower -> "makar_sankranti"
      "mattu pongal" in lower -> "mattu_pongal"
      "lohri" in lower -> "lohri"
      "basant panchami" in lower -> "basant_panchami"
      "ravidas" in lower -> "ravidas_jayanti"
      "maha shivaratri" in lower -> "maha_shivaratri"
      "holika dahan" in lower -> "holika_dahan"
      "holi" in lower && "holika" !in lower -> "holi"
      "ugadi" in lower || "gudi padwa" in lower -> "ugadi"
      "ram navami" in lower -> "ram_navami"
      "mahavir jayanti" in lower -> "mahavir_jayanti"
      "hanuman jayanti" in lower -> "hanuman_jayanti"
      "good friday" in lower -> "good_friday"
      "easter" in lower -> "easter"
      "vaisakhi" in lower -> "vaisakhi"
      "pohela boishakh" in lower -> "pohela_boishakh"
      "akshaya tritiya" in lower -> "akshaya_tritiya"
      "buddha purnima" in lower -> "buddha_purnima"
      "eid-ul-fitr" in lower -> "eid_ul_fitr"
      "eid-ul-adha" in lower -> "eid_ul_adha"
      "muharram" in lower -> "muharram"
      "rath yatra" in lower -> "rath_yatra"
      "guru purnima" in lower -> "guru_purnima"
      "hariyali teej" in lower -> "hariyali_teej"
      "nag panchami" in lower -> "nag_panchami"
      "onam" in lower || "thiruvonam" in lower -> "onam"
      "milad-un-nabi" in lower -> "milad_un_nabi"
      "raksha bandhan" in lower -> "raksha_bandhan"
      "janmashtami" in lower -> "janmashtami"
      "ganesh chaturthi" in lower -> "ganesh_chaturthi"
      "mahalaya" in lower -> "mahalaya"
      "sharad navratri" in lower -> "sharad_navratri"
      "durga ashtami" in lower -> "durga_ashtami"
      "dussehra" in lower -> "dussehra"
      "valmiki jayanti" in lower -> "valmiki_jayanti"
      "karwa chauth" in lower -> "karwa_chauth"
      "dhanteras" in lower -> "dhanteras"
      "naraka chaturdashi" in lower -> "naraka_chaturdashi"
      "diwali" in lower && "choti" !in lower -> "diwali"
      "govardhan" in lower -> "govardhan"
      "bhai dooj" in lower -> "bhai_dooj"
      "chhath" in lower -> "chhath"
      "guru nanak" in lower -> "guru_nanak"
      "gita jayanti" in lower -> "gita_jayanti"
      else -> null
    }
  }
}
