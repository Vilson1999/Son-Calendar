package com.example

import android.content.Context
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
    assertEquals(3, BuildConfig.VERSION_CODE)
    assertEquals("2.0.1", BuildConfig.VERSION_NAME)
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
      assertTrue("Missing Christmas Day in $year", yearlyHolidays.any { it.title == "Christmas Day" })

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
  }

  @Test
  fun `calendar screen starts on sunday and shows panchang area details`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    // August 2026 starts on Saturday and spans 6 weeks (Aug 1 and Aug 31 must both be visible)
    val ym = YearMonth.of(2026, 8)
    val settings = CalendarSettings(selectedState = IndiaState.MAHARASHTRA)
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
          onGoToToday = {},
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
    composeTestRule.onNodeWithTag("month_holidays_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("selected_day_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("vikram_samvat_date").assertIsDisplayed()
    composeTestRule.onNodeWithText("Vikram Samvat 2083", substring = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("panchang_timings").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("selected_state_pill").assertDoesNotExist()
    composeTestRule.onNodeWithText("August").assertIsDisplayed()
    composeTestRule.onNodeWithText("2026").assertIsDisplayed()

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
          onGoToToday = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("selected_day_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("panchang_timings").assertDoesNotExist()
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
          onGoToToday = {},
          onSelectDate = {},
          onOpenSettings = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("selected_day_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("panchang_timings").assertDoesNotExist()
    composeTestRule
      .onNodeWithTag("month_holidays_list")
      .performScrollToNode(hasText("Chandra Grahan", substring = true))
    composeTestRule.onNodeWithText("Chandra Grahan", substring = true).assertIsDisplayed()
    composeTestRule
      .onNodeWithTag("month_holidays_list")
      .performScrollToNode(hasText("Holi (Dhulandi)"))
    composeTestRule.onNodeWithText("Holi (Dhulandi)").assertIsDisplayed()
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
