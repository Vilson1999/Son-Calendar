package com.example

import android.content.Context
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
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
import org.junit.Assert.assertFalse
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
  fun `all india shows all regions while state selection filters regional events`() {
    assertEquals(28, IndiaState.entries.size)

    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)

    val allIndiaList =
      repo.getHolidaysForMonth(YearMonth.of(2026, 1), CalendarSettings(showAllIndia = true))
        .values.flatten()
    assertTrue(allIndiaList.any { it.title == "Lohri" })
    assertTrue(allIndiaList.any { "Mattu Pongal" in it.title })
    assertTrue(allIndiaList.any { it.title == "Bhogi" })
    assertTrue(allIndiaList.any { it.title == "Kaanum Pongal" })
    assertTrue(allIndiaList.none { it.category == HolidayCategory.PANCHANG })

    val tnList =
      repo.getHolidaysForMonth(
        YearMonth.of(2026, 1),
        CalendarSettings(showAllIndia = false, selectedState = IndiaState.TAMIL_NADU),
      ).values.flatten()
    assertTrue(tnList.any { it.category == HolidayCategory.NATIONAL })
    assertTrue(tnList.any { "Mattu Pongal" in it.title })
    assertTrue(tnList.any { it.title == "Bhogi" })
    assertFalse("Expected North-only Lohri hidden for Tamil Nadu", tnList.any { it.title == "Lohri" })

    val decAllIndia =
      repo.getHolidaysForMonth(YearMonth.of(2026, 12), CalendarSettings(showAllIndia = true))
        .values.flatten()
    assertTrue(decAllIndia.any { it.title == "Hornbill Festival" })
  }

  @Test
  fun `festivals and days cover full 1980 to 2050 range`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val allSettings = CalendarSettings(showAllIndia = true)

    assertEquals(1980, CalendarViewModel.MIN_YEAR)
    assertEquals(2050, CalendarViewModel.MAX_YEAR)

    for (year in listOf(1980, 1995, 2010, 2035, 2050)) {
      val yearlyHolidays =
        (1..12).flatMap { month ->
          repo.getHolidaysForMonth(YearMonth.of(year, month), allSettings).values.flatten()
        }
      assertTrue("Missing Diwali in $year", yearlyHolidays.any { "Diwali" in it.title })
      assertTrue("Missing Holi in $year", yearlyHolidays.any { "Holi" in it.title })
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
      assertTrue("Unexpected PANCHANG item in $year", yearlyHolidays.none { it.category == HolidayCategory.PANCHANG })
    }
  }

  @Test
  fun `settings screen shows all india option, all 28 states in 3 columns, and no panchang toggle`() {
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

    composeTestRule.onNodeWithTag("state_item_all_india").assertIsDisplayed()
    composeTestRule.onNodeWithTag("states_3col_grid").assertIsDisplayed()
    val apTop = composeTestRule.onNodeWithTag("state_item_ap").fetchSemanticsNode().boundsInRoot.top
    val arTop = composeTestRule.onNodeWithTag("state_item_ar").fetchSemanticsNode().boundsInRoot.top
    val asTop = composeTestRule.onNodeWithTag("state_item_as").fetchSemanticsNode().boundsInRoot.top
    assertEquals(apTop, arTop, 2f)
    assertEquals(arTop, asTop, 2f)

    // Selecting West Bengal clears All India flag
    composeTestRule.onNodeWithTag("state_item_wb").performScrollTo().performClick()
    assertEquals(false, settings.showAllIndia)
    assertEquals(IndiaState.WEST_BENGAL, settings.selectedState)

    // Selecting All India sets flag back to true
    composeTestRule.onNodeWithTag("state_item_all_india").performScrollTo().performClick()
    assertEquals(true, settings.showAllIndia)

    // Panchang toggle is completely removed
    composeTestRule.onNodeWithTag("panchang_toggle").assertDoesNotExist()
    composeTestRule.onNodeWithText("Panchang").assertDoesNotExist()

    // Footer remains intact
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
  fun `calendar screen starts on sunday with no panchang UI and shows today and all tabs`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2026, 8)
    val settings = CalendarSettings(showAllIndia = true)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = LocalDate.of(2026, 8, 15),
              today = LocalDate.of(2026, 8, 15),
              holidaysByDate = holidaysMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("month_year_pill").assertIsDisplayed()
    composeTestRule.onNodeWithTag("swastika_panchang_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("panchang_lunar_date").assertDoesNotExist()
    composeTestRule.onNodeWithTag("panchang_timings").assertDoesNotExist()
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
    composeTestRule.onNodeWithText("August").assertIsDisplayed()
    composeTestRule.onNodeWithText("2026").assertIsDisplayed()

    composeTestRule.onNodeWithTag("tab_pill_all").performClick()
    composeTestRule.onNodeWithTag("month_holidays_list").assertIsDisplayed()

    composeTestRule.onNodeWithTag("month_dropdown_button").performClick()
    composeTestRule.onNodeWithTag("month_dropdown_menu").assertIsDisplayed()
  }

  @Test
  fun `swastika menu opens hindu months and sacred periods sheet`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2026, 8)
    val settings = CalendarSettings(showAllIndia = true)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = LocalDate.of(2026, 8, 15),
              today = LocalDate.of(2026, 8, 15),
              holidaysByDate = holidaysMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("swastika_menu_button").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("hindu_months_sheet").assertIsDisplayed()
    composeTestRule.onNodeWithText("Hindu Months & Periods • 2026").assertIsDisplayed()
    composeTestRule.onNodeWithText("Khar Maas (Meena)").assertIsDisplayed()
  }

  @Test
  fun `today tab displays hindu month and active periods below selected day card`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2026, 8)
    val selectedDate = LocalDate.of(2026, 8, 15)
    val settings = CalendarSettings(showAllIndia = true)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = selectedDate,
              today = selectedDate,
              holidaysByDate = holidaysMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    val dayCardBounds =
      composeTestRule.onNodeWithTag("selected_day_card").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
    val monthCardNode = composeTestRule.onNodeWithTag("selected_day_hindu_month_card")
    val monthCardBounds = monthCardNode.fetchSemanticsNode().boundsInRoot
    assertTrue(
      "Expected Hindu Month card below selected day card ($monthCardBounds vs $dayCardBounds)",
      monthCardBounds.top >= dayCardBounds.bottom - 2f,
    )
    monthCardNode.performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Hindu Month", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("selected_day_hindu_month_name", useUnmergedTree = true).assertIsDisplayed()
    val expectedPeriods =
      com.example.data.HinduMonthPeriodEngine
        .getYearPeriods(selectedDate.year, com.example.model.LunarSystem.PURNIMANTA)
        .sacredPeriods
        .filter { !selectedDate.isBefore(it.startDate) && !selectedDate.isAfter(it.endDate) }
    assertTrue("Expected at least one active period on 2026-08-15", expectedPeriods.isNotEmpty())
    composeTestRule
      .onNodeWithTag("selected_day_period_${expectedPeriods.first().title}", useUnmergedTree = true)
      .performScrollTo()
      .assertIsDisplayed()
  }

  @Test
  fun `grahan day and holi still show in monthly holidays list without panchang rows`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2026, 3)
    val settings = CalendarSettings(showAllIndia = false, selectedState = IndiaState.WEST_BENGAL)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = LocalDate.of(2026, 3, 3),
              today = LocalDate.of(2026, 3, 3),
              holidaysByDate = holidaysMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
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
  fun `same day festivals group into one card with centered vertically stretched badge`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2026, 12)
    val settings = CalendarSettings(showAllIndia = true)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = LocalDate.of(2026, 12, 25),
              today = LocalDate.of(2026, 12, 10),
              holidaysByDate = holidaysMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("tab_pill_all").performClick()
    composeTestRule
      .onNodeWithTag("month_holidays_list")
      .performScrollToNode(hasTestTag("holiday_date_card_2026-12-01"))
    composeTestRule
      .onNodeWithTag("holiday_date_card_2026-12-01")
      .assertIsDisplayed()
      .assert(
        hasText("Hornbill Festival", substring = true)
          .and(hasText("World AIDS Day", substring = true))
      )
    val dec1CardBounds =
      composeTestRule.onNodeWithTag("holiday_date_card_2026-12-01").fetchSemanticsNode().boundsInRoot
    val dec1BadgeBounds =
      composeTestRule
        .onNodeWithTag("holiday_date_badge_2026-12-01", useUnmergedTree = true)
        .fetchSemanticsNode()
        .boundsInRoot
    assertTrue(
      "Expected multi-item date badge height (${dec1BadgeBounds.height}) to exceed 46dp",
      dec1BadgeBounds.height > dec1BadgeBounds.width * 1.3f,
    )
    assertEquals(
      (dec1CardBounds.top + dec1CardBounds.bottom) / 2f,
      (dec1BadgeBounds.top + dec1BadgeBounds.bottom) / 2f,
      4f,
    )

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

    firstVm.updateSettings { it.copy(showAllIndia = false, selectedState = IndiaState.KERALA) }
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
    assertEquals(false, reopenedVm.uiState.value.settings.showAllIndia)
    assertEquals(IndiaState.KERALA, reopenedVm.uiState.value.settings.selectedState)
  }

  @Test
  fun `current month auto-scrolls upcoming festival into visible list area`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val ym = YearMonth.of(2026, 12)
    val settings = CalendarSettings(showAllIndia = true)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)
    val today = LocalDate.of(2026, 12, 11)
    val expectedFirstUpcoming = holidaysMap.keys.sorted().first { !it.isBefore(today) }

    composeTestRule.setContent {
      UtsavCalendarTheme {
        CalendarScreen(
          uiState =
            CalendarUiState(
              currentYearMonth = ym,
              selectedDate = today,
              today = today,
              holidaysByDate = holidaysMap,
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = {},
          onNextMonth = {},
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
    val settings = CalendarSettings(showAllIndia = true)
    val holidaysMap = repo.getHolidaysForMonth(ym, settings)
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
              monthHolidays = holidaysMap.values.flatten(),
              settings = settings,
              isInitialized = true,
            ),
          selectableYears = (1980..2050).toList(),
          onSelectMonth = {},
          onSelectYear = {},
          onPreviousMonth = { prevCount++ },
          onNextMonth = { nextCount++ },
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("selected_day_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("month_holidays_list").assertDoesNotExist()

    composeTestRule.onNodeWithTag("details_tab_pager").performTouchInput { swipeLeft() }
    composeTestRule.onNodeWithTag("month_holidays_list").assertIsDisplayed()
    assertEquals(0, prevCount)
    assertEquals(0, nextCount)

    composeTestRule.onNodeWithTag("details_tab_pager").performTouchInput { swipeRight() }
    composeTestRule.onNodeWithTag("selected_day_card").assertIsDisplayed()
    assertEquals(0, prevCount)
    assertEquals(0, nextCount)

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
