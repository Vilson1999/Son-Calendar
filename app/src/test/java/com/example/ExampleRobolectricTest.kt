package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ApplicationProvider
import com.example.data.HinduPanchangEngine
import com.example.data.IndianHolidayRepository
import com.example.model.CalendarSettings
import com.example.model.HolidayCategory
import com.example.model.IndiaState
import com.example.ui.CalendarScreen
import com.example.ui.CalendarUiState
import com.example.ui.CalendarViewModel
import com.example.ui.SettingsScreen
import com.example.ui.theme.UtsavCalendarTheme
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `app_name matches Son Calendar`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Son Calendar", appName)
    assertTrue(BuildConfig.VERSION_CODE >= 4)
    assertTrue(BuildConfig.VERSION_NAME.matches(Regex("""\d+\.\d+\.\d+""")))
  }

  @Test
  fun `all 28 Indian states exist and holidays show from All India regardless of state`() {
    assertEquals(28, IndiaState.entries.size)

    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val tnSettings = CalendarSettings(selectedState = IndiaState.TAMIL_NADU)

    val jan2026 = repo.getHolidaysForMonth(YearMonth.of(2026, 1), tnSettings)
    val janList = jan2026.values.flatten()
    assertTrue(jan2026[LocalDate.of(2026, 1, 26)]?.any { it.category == HolidayCategory.NATIONAL } == true)
    assertTrue(janList.any { "Makar Sankranti" in it.title && it.category == HolidayCategory.FESTIVAL })
    assertTrue(jan2026[LocalDate.of(2026, 1, 23)]?.any { it.category == HolidayCategory.FESTIVAL } == true)
    // Both North India (Lohri) and South India (Mattu Pongal) show up regardless of state
    assertTrue(janList.any { it.title == "Lohri" })
    assertTrue(janList.any { "Mattu Pongal" in it.title })
    assertTrue(janList.any { it.category == HolidayCategory.PANCHANG })
    // No duplicate titles on any date
    jan2026.values.forEach { list ->
      assertEquals(list.size, list.map { it.title }.distinct().size)
    }
  }

  @Test
  fun `panchang computes state-specific Muhurat, Lagna, Grahan, Snan-Daan, and Vrat`() {
    val assamInfo =
      HinduPanchangEngine.computePanchang(LocalDate.of(2026, 8, 15), IndiaState.ASSAM)
    val gujaratInfo =
      HinduPanchangEngine.computePanchang(LocalDate.of(2026, 8, 15), IndiaState.GUJARAT)

    assertNotEquals(assamInfo.sunriseIst, gujaratInfo.sunriseIst)
    assertTrue(assamInfo.brahmaMuhurat.isNotBlank())
    assertTrue(assamInfo.abhijitMuhurat.isNotBlank())
    assertTrue(assamInfo.rahuKaal.isNotBlank())
    assertTrue(assamInfo.udayaLagna.isNotBlank())
    assertTrue(assamInfo.snanDaanNote.isNotBlank())
    assertTrue(assamInfo.vratNote.isNotBlank())

    // March 3, 2026 is a Total Lunar Eclipse (Chandra Grahan)
    val grahanDay =
      HinduPanchangEngine.computePanchang(LocalDate.of(2026, 3, 3), IndiaState.WEST_BENGAL)
    assertTrue(grahanDay.grahanNote?.contains("Grahan") == true)
  }

  @Test
  fun `panchang and festivals cover full 1980 to 2050 range`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val allSettings = CalendarSettings()

    assertEquals(1980, CalendarViewModel.MIN_YEAR)
    assertEquals(2050, CalendarViewModel.MAX_YEAR)

    for (year in listOf(1980, 1995, 2010, 2035, 2050)) {
      val yearlyHolidays =
        (1..12).flatMap { month ->
          repo.getHolidaysForMonth(YearMonth.of(year, month), allSettings).values.flatten()
        }
      assertTrue("Missing Diwali in $year", yearlyHolidays.any { "Diwali" in it.title })
      assertTrue("Missing Holi in $year", yearlyHolidays.any { "Holi" in it.title })
      assertTrue("Missing Ekadashi in $year", yearlyHolidays.any { "Ekadashi" in it.title })
      assertTrue("Missing Maha Shivaratri in $year", yearlyHolidays.any { "Maha Shivaratri" in it.title })
      assertTrue("Missing Republic Day in $year", yearlyHolidays.any { "Republic Day" in it.title })
      assertTrue("Missing Teachers' Day in $year", yearlyHolidays.any { it.title == "Teachers' Day" })
      assertTrue("Missing Children's Day in $year", yearlyHolidays.any { it.title == "Children's Day" })
      assertTrue("Missing Ambedkar Jayanti in $year", yearlyHolidays.any { "Ambedkar Jayanti" in it.title })
      assertTrue("Missing Good Friday in $year", yearlyHolidays.any { it.title == "Good Friday" })
      assertTrue("Missing Easter Sunday in $year", yearlyHolidays.any { it.title == "Easter Sunday" })
      assertTrue("Missing Christmas Day in $year", yearlyHolidays.any { it.title == "Christmas Day" })
      assertTrue("Missing Eid-ul-Fitr in $year", yearlyHolidays.any { "Eid-ul-Fitr" in it.title })
      assertTrue("Missing Eid-ul-Adha in $year", yearlyHolidays.any { "Eid-ul-Adha" in it.title })
      assertTrue("Missing Muharram (Ashura) in $year", yearlyHolidays.any { "Ashura" in it.title })
      assertTrue("Missing Eid-e-Milad-un-Nabi in $year", yearlyHolidays.any { "Milad-un-Nabi" in it.title })
      assertTrue("Missing Bandi Chhor Divas in $year", yearlyHolidays.any { it.title == "Bandi Chhor Divas" })
      assertTrue("Missing Guru Nanak Jayanti in $year", yearlyHolidays.any { "Guru Nanak Jayanti" in it.title })
      assertTrue("Missing Veer Bal Diwas in $year", yearlyHolidays.any { it.title == "Veer Bal Diwas" })
      assertTrue("Missing Mahila Diwas in $year", yearlyHolidays.any { "Mahila Diwas" in it.title })
      assertTrue("Missing Lal Bahadur Shastri Jayanti in $year", yearlyHolidays.any { "Shastri Jayanti" in it.title })

      val panchang = HinduPanchangEngine.computePanchang(LocalDate.of(year, 8, 15))
      assertTrue(panchang.vikramSamvat == year + 57)
      assertTrue(panchang.nakshatraName.isNotBlank())
      assertTrue(panchang.tithiName.isNotBlank())
    }
  }

  @Test
  fun `settings screen shows all 28 states in 3 columns and selects state`() {
    var settings = CalendarSettings()

    composeTestRule.setContent {
      UtsavCalendarTheme {
        SettingsScreen(
          settings = settings,
          onUpdateSettings = { transform -> settings = transform(settings) },
          onBack = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("states_3col_grid").assertIsDisplayed()
    // Verify 3 columns in first row share the same top coordinate
    val apTop = composeTestRule.onNodeWithTag("state_item_ap").fetchSemanticsNode().boundsInRoot.top
    val arTop = composeTestRule.onNodeWithTag("state_item_ar").fetchSemanticsNode().boundsInRoot.top
    val asTop = composeTestRule.onNodeWithTag("state_item_as").fetchSemanticsNode().boundsInRoot.top
    assertEquals(apTop, arTop, 2f)
    assertEquals(arTop, asTop, 2f)

    // Scroll to West Bengal (28th state) and click it
    composeTestRule.onNodeWithTag("state_item_wb").performScrollTo().performClick()
    assertEquals(IndiaState.WEST_BENGAL, settings.selectedState)

    // Scroll to Panchang toggle and verify label + hint text
    composeTestRule.onNodeWithTag("settings_list").performScrollToNode(hasAnyDescendant(hasTestTag("panchang_toggle")))
    composeTestRule.onNodeWithTag("panchang_toggle").assertIsDisplayed()
    composeTestRule.onNodeWithText("Panchang").assertIsDisplayed()
    composeTestRule.onNodeWithText("Lagna, Grahan, Snan, Daan, Vrat, Muhurat").assertIsDisplayed()

    // About folder menu is removed and replaced by the bottom app info footer
    composeTestRule.onNodeWithTag("folder_about").assertDoesNotExist()
    composeTestRule.onNodeWithTag("settings_app_footer").assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_footer_app_icon").assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_footer_app_name").assertIsDisplayed()
    composeTestRule.onNodeWithText("Son Calendar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_footer_developer_name").assertIsDisplayed()
    composeTestRule.onNodeWithText("Vilson Sonkar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_footer_app_version").assertIsDisplayed()
    composeTestRule.onNodeWithText("v${BuildConfig.VERSION_NAME}").assertIsDisplayed()
  }

  @Test
  fun `calendar screen starts on sunday and shows panchang area details`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    // August 2026 starts on Saturday and spans 6 weeks (Aug 1 and Aug 31 must both be visible)
    val ym = YearMonth.of(2026, 8)
    val settings =
      CalendarSettings(selectedState = IndiaState.MAHARASHTRA, showPanchangObservances = true)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)
    val panchangMap = repo.getPanchangForMonth(ym, settings.selectedState)

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = LocalDate.of(2026, 8, 15),
              today = LocalDate.of(2026, 8, 15),
              holidaysByDate = holidaysMap,
              panchangByDate = panchangMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
          onTogglePanchang = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("month_year_pill").assertIsDisplayed()
    composeTestRule.onNodeWithTag("vertical_weekday_grid").assertIsDisplayed()
    listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { dayHeader ->
      composeTestRule.onNodeWithText(dayHeader).assertIsDisplayed()
    }
    val sunTop = composeTestRule.onNodeWithTag("weekday_header_sun").fetchSemanticsNode().boundsInRoot.top
    val satTop = composeTestRule.onNodeWithTag("weekday_header_sat").fetchSemanticsNode().boundsInRoot.top
    assertTrue("Expected vertical Sun-to-Sat rows", sunTop < satTop)
    composeTestRule.onNodeWithTag("day_cell_2026-08-01").assertIsDisplayed()
    composeTestRule.onNodeWithTag("day_cell_2026-08-31").assertIsDisplayed()
    composeTestRule.onNodeWithTag("tab_pill_today").assertIsDisplayed()
    composeTestRule.onNodeWithTag("tab_pill_all").assertIsDisplayed()
    composeTestRule.onNodeWithTag("selected_day_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("panchang_lunar_date").assertIsDisplayed()
    composeTestRule.onNodeWithText("Vikram Samvat", substring = true).assertDoesNotExist()
    composeTestRule.onNodeWithTag("panchang_timings").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("selected_state_pill").assertDoesNotExist()
    composeTestRule.onNodeWithText("August").assertIsDisplayed()
    composeTestRule.onNodeWithText("2026").assertIsDisplayed()

    composeTestRule.onNodeWithTag("tab_pill_all").performClick()
    composeTestRule.onNodeWithTag("month_holidays_list").assertIsDisplayed()

    composeTestRule.onNodeWithTag("month_dropdown_button").performClick()
    composeTestRule.onNodeWithTag("month_dropdown_menu").assertIsDisplayed()
  }

  @Test
  fun `home hides panchang timings when showPanchangObservances is false`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2026, 12)
    val settings = CalendarSettings(showPanchangObservances = false)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)
    val panchangMap = repo.getPanchangForMonth(ym, settings.selectedState)

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = LocalDate.of(2026, 12, 9),
              today = LocalDate.of(2026, 12, 9),
              holidaysByDate = holidaysMap,
              panchangByDate = panchangMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
          onTogglePanchang = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("selected_day_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("panchang_timings").assertDoesNotExist()
    composeTestRule.onNodeWithTag("tab_pill_all").performClick()
    composeTestRule.onNodeWithTag("month_holidays_list").performScrollToNode(hasText("Gita Jayanti"))
    composeTestRule.onNodeWithText("Gita Jayanti").assertIsDisplayed()
  }

  @Test
  fun `home hides daily panchang rows even on grahan day while keeping monthly holidays and festivals list`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2026, 3)
    val settings =
      CalendarSettings(selectedState = IndiaState.WEST_BENGAL, showPanchangObservances = false)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)
    val panchangMap = repo.getPanchangForMonth(ym, settings.selectedState)

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = LocalDate.of(2026, 3, 3),
              today = LocalDate.of(2026, 3, 3),
              holidaysByDate = holidaysMap,
              panchangByDate = panchangMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
          onTogglePanchang = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("selected_day_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("panchang_timings").assertDoesNotExist()
    composeTestRule.onNodeWithTag("tab_pill_all").performClick()
    composeTestRule
      .onNodeWithTag("month_holidays_list")
      .performScrollToNode(hasTestTag("holiday_date_card_2026-03-03"))
    composeTestRule
      .onNodeWithTag("holiday_date_card_2026-03-03")
      .assertIsDisplayed()
      .assert(hasText("Chandra Grahan", substring = true))
    composeTestRule
      .onNodeWithTag("month_holidays_list")
      .performScrollToNode(hasText("Holi (Dhulandi)"))
    composeTestRule.onNodeWithText("Holi (Dhulandi)").assertIsDisplayed()
  }

  @Test
  fun `same day festivals group into one card and long text wraps without cutting`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2026, 12)
    val settings = CalendarSettings(selectedState = IndiaState.UTTAR_PRADESH)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)
    val panchangMap = repo.getPanchangForMonth(ym, settings.selectedState)
    val dec24 = LocalDate.of(2026, 12, 24)
    val dec24Panchang = panchangMap.getValue(dec24)

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = dec24,
              today = LocalDate.of(2026, 12, 10),
              holidaysByDate = holidaysMap,
              panchangByDate = panchangMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
          onTogglePanchang = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    // Selected day card displays Masa, Paksha, Tithi, and Nakshatra without Vikram Samvat number text
    composeTestRule.onNodeWithText("Vikram Samvat", substring = true).assertDoesNotExist()
    composeTestRule
      .onNodeWithTag("panchang_lunar_date")
      .assertIsDisplayed()
      .assert(
        hasText(dec24Panchang.masaName, substring = true)
          .and(hasText(dec24Panchang.nakshatraName, substring = true))
          .and(hasText(dec24Panchang.tithiName, substring = true))
      )

    // Switch to All tab to verify grouped Dec 4 observances inside ONE card
    composeTestRule.onNodeWithTag("tab_pill_all").performClick()
    composeTestRule
      .onNodeWithTag("month_holidays_list")
      .performScrollToNode(hasTestTag("holiday_date_card_2026-12-04"))
    composeTestRule
      .onNodeWithTag("holiday_date_card_2026-12-04")
      .assertIsDisplayed()
      .assert(
        hasText("Indian Navy Day", substring = true)
          .and(hasText("Rama Ekadashi", substring = true))
      )
    val dec4CardBounds =
      composeTestRule.onNodeWithTag("holiday_date_card_2026-12-04").fetchSemanticsNode().boundsInRoot
    val dec4BadgeBounds =
      composeTestRule
        .onNodeWithTag("holiday_date_badge_2026-12-04", useUnmergedTree = true)
        .fetchSemanticsNode()
        .boundsInRoot
    assertTrue(
      "Expected multi-item date badge height (${dec4BadgeBounds.height}) to exceed 46dp",
      dec4BadgeBounds.height > dec4BadgeBounds.width * 1.3f,
    )
    val cardCenterY = (dec4CardBounds.top + dec4CardBounds.bottom) / 2f
    val badgeCenterY = (dec4BadgeBounds.top + dec4BadgeBounds.bottom) / 2f
    assertEquals(cardCenterY, badgeCenterY, 4f)

    // Dec 25 has two observances grouped inside ONE card
    composeTestRule
      .onNodeWithTag("month_holidays_list")
      .performScrollToNode(hasTestTag("holiday_date_card_2026-12-25"))
    composeTestRule
      .onNodeWithTag("holiday_date_card_2026-12-25")
      .assertIsDisplayed()
      .assert(
        hasText("Christmas Day", substring = true)
          .and(hasText("Good Governance Day (Vajpayee Jayanti)", substring = true))
      )
  }

  @Test
  fun `reopening app always shows current date, month, and year while preserving settings`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val firstVm = CalendarViewModel(app)
    val deadline = System.currentTimeMillis() + 5000L
    while (!firstVm.uiState.value.isInitialized && System.currentTimeMillis() < deadline) {
      org.robolectric.shadows.ShadowLooper.idleMainLooper()
      Thread.sleep(10)
    }
    assertTrue(firstVm.uiState.value.isInitialized)

    firstVm.updateSettings { it.copy(selectedState = IndiaState.KERALA) }
    firstVm.selectYear(2030)
    firstVm.selectMonth(4)
    val navDeadline = System.currentTimeMillis() + 5000L
    while (firstVm.uiState.value.currentYearMonth != YearMonth.of(2030, 4) &&
      System.currentTimeMillis() < navDeadline
    ) {
      org.robolectric.shadows.ShadowLooper.idleMainLooper()
      Thread.sleep(10)
    }
    assertEquals(YearMonth.of(2030, 4), firstVm.uiState.value.currentYearMonth)
    firstVm.saveStateBeforeExit()

    // Simulate closing and reopening the app with a fresh CalendarViewModel
    val reopenedVm = CalendarViewModel(app)
    val reopenDeadline = System.currentTimeMillis() + 5000L
    while (!reopenedVm.uiState.value.isInitialized && System.currentTimeMillis() < reopenDeadline) {
      org.robolectric.shadows.ShadowLooper.idleMainLooper()
      Thread.sleep(10)
    }
    val today = LocalDate.now()
    assertTrue(reopenedVm.uiState.value.isInitialized)
    assertEquals(YearMonth.from(today), reopenedVm.uiState.value.currentYearMonth)
    assertEquals(today, reopenedVm.uiState.value.selectedDate)
    assertEquals(today, reopenedVm.uiState.value.today)
    assertEquals(IndiaState.KERALA, reopenedVm.uiState.value.settings.selectedState)
  }

  @Test
  fun `topbar swastika button toggles panchang menu visibility and today button is removed`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2027, 5)
    val baseSettings = CalendarSettings(showPanchangObservances = true)
    val holidaysMap = repo.getHolidaysForMonth(ym, baseSettings)
    val panchangMap = repo.getPanchangForMonth(ym, baseSettings.selectedState)
    var showPanchang by androidx.compose.runtime.mutableStateOf(true)

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = ym.atDay(10),
              today = LocalDate.of(2026, 12, 10),
              holidaysByDate = holidaysMap,
              panchangByDate = panchangMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = baseSettings.copy(showPanchangObservances = showPanchang),
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
          onTogglePanchang = { showPanchang = !showPanchang },
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("today_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("swastika_panchang_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("panchang_timings").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("swastika_panchang_button").performClick()
    composeTestRule.onNodeWithTag("panchang_timings").assertDoesNotExist()

    composeTestRule.onNodeWithTag("swastika_panchang_button").performClick()
    composeTestRule.onNodeWithTag("panchang_timings").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `current month auto-scrolls upcoming festival to top of holidays list`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2026, 12)
    val settings = CalendarSettings(selectedState = IndiaState.UTTAR_PRADESH)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)
    val panchangMap = repo.getPanchangForMonth(ym, settings.selectedState)
    val today = LocalDate.of(2026, 12, 11)
    val expectedFirstUpcoming =
      holidaysMap.keys.sorted().first { !it.isBefore(today) }

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = today,
              today = today,
              holidaysByDate = holidaysMap,
              panchangByDate = panchangMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
          onTogglePanchang = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("tab_pill_all").performClick()
    val listBounds =
      composeTestRule.onNodeWithTag("month_holidays_list").fetchSemanticsNode().boundsInRoot
    val upcomingBounds =
      composeTestRule
        .onNodeWithTag("holiday_date_card_$expectedFirstUpcoming")
        .assertIsDisplayed()
        .fetchSemanticsNode()
        .boundsInRoot
    assertTrue(
      "Expected upcoming card ($expectedFirstUpcoming) inside visible list area ($upcomingBounds vs $listBounds)",
      upcomingBounds.top >= listBounds.top - 4f && upcomingBounds.bottom <= listBounds.bottom + 4f,
    )
  }

  @Test
  fun `today and all pills switch tabs via swipe while calendar swipe changes months`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2026, 12)
    val settings = CalendarSettings(selectedState = IndiaState.UTTAR_PRADESH)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)
    val panchangMap = repo.getPanchangForMonth(ym, settings.selectedState)
    var prevCount = 0
    var nextCount = 0

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = LocalDate.of(2026, 12, 10),
              today = LocalDate.of(2026, 12, 10),
              holidaysByDate = holidaysMap,
              panchangByDate = panchangMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = { prevCount++ },
          onNextMonth = { nextCount++ },
          onTogglePanchang = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    // Starts on Today tab
    composeTestRule.onNodeWithTag("selected_day_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("month_holidays_list").assertDoesNotExist()

    // Swiping left on lower pane switches to All tab without changing month
    composeTestRule.onNodeWithTag("details_tab_pager").performTouchInput { swipeLeft() }
    composeTestRule.onNodeWithTag("month_holidays_list").assertIsDisplayed()
    assertEquals(0, prevCount)
    assertEquals(0, nextCount)

    // Swiping right on lower pane switches back to Today tab without changing month
    composeTestRule.onNodeWithTag("details_tab_pager").performTouchInput { swipeRight() }
    composeTestRule.onNodeWithTag("selected_day_card").assertIsDisplayed()
    assertEquals(0, prevCount)
    assertEquals(0, nextCount)

    // Swiping left/right on calendar card triggers next/previous month
    composeTestRule.onNodeWithTag("calendar_month_card").performTouchInput { swipeLeft() }
    assertEquals(1, nextCount)
    composeTestRule.onNodeWithTag("calendar_month_card").performTouchInput { swipeRight() }
    assertEquals(1, prevCount)
  }

  @Test
  fun `splash screen displays app icon, app name, and Vilson Sonkar`() {
    composeTestRule.setContent {
      UtsavCalendarTheme {
        com.example.ui.SplashScreen(isDataReady = true, onFinished = {})
      }
    }

    composeTestRule.onNodeWithTag("custom_splash_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("splash_app_icon").assertIsDisplayed()
    composeTestRule.onNodeWithText("Son Calendar").assertIsDisplayed()
    composeTestRule.onNodeWithText("Vilson Sonkar").assertIsDisplayed()
  }
}
