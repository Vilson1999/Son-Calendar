package com.example.data

import android.content.Context
import com.example.model.CalendarSettings
import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.model.IndiaState
import com.example.model.IndianHoliday
import com.example.model.PanchangDayInfo
import java.time.LocalDate
import java.time.YearMonth

class IndianHolidayRepository(@Suppress("UNUSED_PARAMETER") private val context: Context) {

  private data class FixedHolidayRule(
    val month: Int,
    val day: Int,
    val title: String,
    val category: HolidayCategory,
    val region: IndiaRegion,
    val stateTag: String,
    val summary: String,
  )

  private val allIndiaFixedRules =
    listOf(
      // January
      FixedHolidayRule(1, 1, "New Year's Day", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "Restricted Holiday", "Beginning of the Gregorian calendar year"),
      FixedHolidayRule(1, 6, "Epiphany", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Christian • All India", "Christian feast commemorating the visit of the Magi"),
      FixedHolidayRule(1, 12, "Swami Vivekananda Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "National Youth Day", "Birth anniversary of Swami Vivekananda"),
      FixedHolidayRule(1, 14, "Maghi", HolidayCategory.FESTIVAL, IndiaRegion.NORTH, "Sikh • Punjab & North India", "Sikh remembrance of the Chali Mukte and winter harvest"),
      FixedHolidayRule(1, 15, "Indian Army Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring the Indian Army and Field Marshal K.M. Cariappa"),
      FixedHolidayRule(1, 23, "Netaji Subhas Chandra Bose Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Parakram Diwas", "Birth anniversary of Netaji Subhas Chandra Bose"),
      FixedHolidayRule(1, 24, "National Girl Child Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Rashtriya Balika Diwas", "Celebrating and empowering the girl child in India"),
      FixedHolidayRule(1, 25, "National Voters' Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Promoting voter awareness and democracy"),
      FixedHolidayRule(1, 26, "Republic Day", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "National Holiday", "Commemorating the Constitution of India (1950)"),
      FixedHolidayRule(1, 30, "Martyrs' Day (Shaheed Diwas)", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Tribute to Mahatma Gandhi and freedom martyrs"),
      // February
      FixedHolidayRule(2, 4, "World Cancer Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Raising awareness about cancer prevention and care"),
      FixedHolidayRule(2, 13, "Sarojini Naidu Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "National Women's Day", "Birth anniversary of Sarojini Naidu, Nightingale of India"),
      FixedHolidayRule(2, 19, "Chhatrapati Shivaji Maharaj Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Maharashtra & Pan-India", "Birth anniversary of Chhatrapati Shivaji Maharaj"),
      FixedHolidayRule(2, 21, "International Mother Language Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating linguistic and cultural diversity"),
      FixedHolidayRule(2, 28, "National Science Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Commemorating the discovery of the Raman Effect"),
      // March
      FixedHolidayRule(3, 8, "International Women's Day (Mahila Diwas)", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating women's achievements and equality"),
      FixedHolidayRule(3, 21, "World Forestry Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Promoting conservation of forests and ecosystems"),
      FixedHolidayRule(3, 22, "World Water Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Highlighting the importance of freshwater conservation"),
      FixedHolidayRule(3, 23, "Shaheed Diwas (Bhagat Singh)", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Martyrdom day of Bhagat Singh, Rajguru & Sukhdev"),
      // April
      FixedHolidayRule(4, 7, "World Health Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Global health and well-being awareness day"),
      FixedHolidayRule(4, 14, "Dr. B.R. Ambedkar Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Gazetted Holiday", "Birth anniversary of Babasaheb Dr. B.R. Ambedkar"),
      FixedHolidayRule(4, 22, "Earth Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Environmental awareness and conservation day"),
      FixedHolidayRule(4, 24, "National Panchayati Raj Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Commemorating grassroots local self-governance in India"),
      // May
      FixedHolidayRule(5, 1, "Labour Day / May Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "International Workers' Day (Mazdoor Diwas)"),
      FixedHolidayRule(5, 7, "Rabindranath Tagore Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "West Bengal & Pan-India", "Birth anniversary of Gurudev Rabindranath Tagore"),
      FixedHolidayRule(5, 11, "National Technology Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating Indian scientific and technological achievements"),
      FixedHolidayRule(5, 12, "International Nurses Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring nurses and healthcare caregivers"),
      FixedHolidayRule(5, 21, "Anti-Terrorism Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Promoting peace, harmony, and unity against terrorism"),
      FixedHolidayRule(5, 31, "World No Tobacco Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Public health awareness against tobacco use"),
      // June
      FixedHolidayRule(6, 5, "World Environment Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Action for environmental protection"),
      FixedHolidayRule(6, 14, "World Blood Donor Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Thanking voluntary blood donors worldwide"),
      FixedHolidayRule(6, 21, "International Yoga Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating Yoga for health and well-being"),
      // July
      FixedHolidayRule(7, 1, "National Doctors' Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring doctors and Dr. Bidhan Chandra Roy"),
      FixedHolidayRule(7, 11, "World Population Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Awareness on sustainable population and development"),
      FixedHolidayRule(7, 26, "Kargil Vijay Diwas", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring Indian Armed Forces victory in Kargil (1999)"),
      // August
      FixedHolidayRule(8, 7, "National Handloom Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring India's traditional handloom weavers"),
      FixedHolidayRule(8, 9, "Quit India Movement Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "August Kranti Diwas", "Commemorating the 1942 Quit India Movement"),
      FixedHolidayRule(8, 12, "International Youth Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating the role and potential of youth"),
      FixedHolidayRule(8, 15, "Independence Day", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "National Holiday", "Celebrating India's Independence (1947)"),
      FixedHolidayRule(8, 20, "Sadbhavna Diwas", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Rajiv Gandhi Jayanti", "Promoting national integration and communal harmony"),
      FixedHolidayRule(8, 29, "National Sports Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Major Dhyan Chand Jayanti", "Celebrating sports and Major Dhyan Chand"),
      // September
      FixedHolidayRule(9, 5, "Teachers' Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Dr. S. Radhakrishnan Jayanti", "Honoring teachers across India (Shikshak Diwas)"),
      FixedHolidayRule(9, 8, "International Literacy Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Promoting literacy and lifelong learning"),
      FixedHolidayRule(9, 14, "Hindi Diwas", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating Hindi as an official language of India"),
      FixedHolidayRule(9, 15, "Engineers' Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "M. Visvesvaraya Jayanti", "Honoring Bharat Ratna Sir M. Visvesvaraya"),
      FixedHolidayRule(9, 16, "World Ozone Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Awareness on protecting the Earth's ozone layer"),
      FixedHolidayRule(9, 27, "World Tourism Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating cultural heritage and responsible tourism"),
      // October
      FixedHolidayRule(10, 2, "Gandhi Jayanti", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "National Holiday", "Birth anniversary of Mahatma Gandhi"),
      FixedHolidayRule(10, 2, "Lal Bahadur Shastri Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "All India", "Birth anniversary of former PM Lal Bahadur Shastri"),
      FixedHolidayRule(10, 8, "Indian Air Force Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Celebrating the Indian Air Force"),
      FixedHolidayRule(10, 11, "International Day of the Girl Child", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Promoting girls' rights and education"),
      FixedHolidayRule(10, 15, "World Students' Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Dr. A.P.J. Abdul Kalam Jayanti", "Birth anniversary of Dr. A.P.J. Abdul Kalam"),
      FixedHolidayRule(10, 16, "World Food Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Awareness on food security and ending hunger"),
      FixedHolidayRule(10, 24, "United Nations Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Commemorating the founding of the United Nations"),
      FixedHolidayRule(10, 31, "National Unity Day (Patel Jayanti)", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Rashtriya Ekta Diwas", "Birth anniversary of Sardar Vallabhbhai Patel"),
      // November
      FixedHolidayRule(11, 1, "All Saints' Day", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Christian • All India", "Christian solemnity honoring all saints"),
      FixedHolidayRule(11, 2, "All Souls' Day", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Christian • All India", "Christian day of remembrance for departed souls"),
      FixedHolidayRule(11, 7, "National Cancer Awareness Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Encouraging early detection and cancer awareness"),
      FixedHolidayRule(11, 9, "National Legal Services Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Promoting free legal aid and justice for all"),
      FixedHolidayRule(11, 11, "National Education Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Maulana Azad Jayanti", "Birth anniversary of Maulana Abul Kalam Azad"),
      FixedHolidayRule(11, 14, "Children's Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Bal Diwas • Nehru Jayanti", "Birth anniversary of Pandit Jawaharlal Nehru"),
      FixedHolidayRule(11, 15, "Birsa Munda Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "Janjatiya Gaurav Diwas", "Birth anniversary of Bhagwan Birsa Munda"),
      FixedHolidayRule(11, 19, "Rani Lakshmibai Jayanti", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "All India", "Birth anniversary of Veerangana Rani Lakshmibai of Jhansi"),
      FixedHolidayRule(11, 24, "Guru Tegh Bahadur Martyrdom Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Sikh • Shaheedi Diwas", "Martyrdom remembrance of the ninth Sikh Guru"),
      FixedHolidayRule(11, 26, "Constitution Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Samvidhan Divas", "Adoption of the Constitution of India (1949)"),
      // December
      FixedHolidayRule(12, 1, "Hornbill Festival", HolidayCategory.REGIONAL, IndiaRegion.CENTRAL_NE, "Nagaland", "Annual festival showcasing Naga heritage, culture, and music"),
      FixedHolidayRule(12, 1, "World AIDS Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Awareness and solidarity for HIV/AIDS prevention"),
      FixedHolidayRule(12, 4, "Indian Navy Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring the Indian Navy"),
      FixedHolidayRule(12, 7, "Armed Forces Flag Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring soldiers and veterans of India"),
      FixedHolidayRule(12, 10, "Human Rights Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Promoting universal human rights and dignity"),
      FixedHolidayRule(12, 14, "National Energy Conservation Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Promoting energy efficiency and sustainability"),
      FixedHolidayRule(12, 16, "Vijay Diwas", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Commemorating India's 1971 victory"),
      FixedHolidayRule(12, 18, "Minorities Rights Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Safeguarding the rights and harmony of minority communities"),
      FixedHolidayRule(12, 22, "National Mathematics Day", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Srinivasa Ramanujan Jayanti", "Honoring mathematician Srinivasa Ramanujan"),
      FixedHolidayRule(12, 23, "Kisan Diwas (Farmers' Day)", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "All India", "Honoring Indian farmers and Chaudhary Charan Singh"),
      FixedHolidayRule(12, 24, "Christmas Eve", HolidayCategory.FESTIVAL, IndiaRegion.ALL_INDIA, "Christian • All India", "Evening celebration preceding Christmas Day"),
      FixedHolidayRule(12, 25, "Christmas Day", HolidayCategory.NATIONAL, IndiaRegion.ALL_INDIA, "Christian • Gazetted Holiday", "Christmas celebrations across India"),
      FixedHolidayRule(12, 25, "Good Governance Day (Vajpayee Jayanti)", HolidayCategory.JAYANTI, IndiaRegion.ALL_INDIA, "All India", "Birth anniversary of Shri Atal Bihari Vajpayee"),
      FixedHolidayRule(12, 26, "Veer Bal Diwas", HolidayCategory.DAYS, IndiaRegion.ALL_INDIA, "Sikh • All India", "Tribute to the courage of the Sahibzade of Guru Gobind Singh Ji"),
    )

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

    allIndiaFixedRules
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

    combined.addAll(MultiFaithFestivalEngine.computeMonthEvents(yearMonth))
    combined.addAll(KumbhMelaEngine.computeVerifiedMonthEvents(yearMonth))
    combined.addAll(HinduPanchangEngine.computeMonthHolidays(yearMonth, settings.selectedState))

    return combined
      .filter {
        settings.showAllIndia ||
          it.region == IndiaRegion.ALL_INDIA ||
          it.region == settings.selectedState.region
      }
      .distinctBy { it.date to it.title }
      .sortedWith(compareBy<IndianHoliday> { it.date }.thenBy { it.category.priority })
      .groupBy { it.date }
  }
}
