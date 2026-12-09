package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.HinduPanchangEngine
import com.example.data.IndianHolidayRepository
import com.example.model.CalendarSettings
import com.example.model.HolidayCategory
import com.example.model.IndiaRegion
import com.example.ui.CalendarScreen
import com.example.ui.CalendarUiState
import com.example.ui.CalendarViewModel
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
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `app_name matches Son Calendar`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Son Calendar", appName)
    assertEquals(2, BuildConfig.VERSION_CODE)
    assertEquals("2.0.0", BuildConfig.VERSION_NAME)
  }

  @Test
  fun `repository loads national holidays, festivals, jayantis, regional, and panchang events`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    val allSettings = CalendarSettings()

    val jan2026 = repo.getHolidaysForMonth(YearMonth.of(2026, 1), allSettings)
    assertTrue(jan2026[LocalDate.of(2026, 1, 26)]?.any { it.category == HolidayCategory.NATIONAL } == true)
    assertTrue(jan2026[LocalDate.of(2026, 1, 14)]?.any { it.category == HolidayCategory.FESTIVAL } == true)
    assertTrue(jan2026[LocalDate.of(2026, 1, 12)]?.any { it.category == HolidayCategory.JAYANTI } == true)
    assertTrue(jan2026[LocalDate.of(2026, 1, 13)]?.any { it.category == HolidayCategory.REGIONAL } == true)
    assertTrue(jan2026.values.flatten().any { it.category == HolidayCategory.PANCHANG })

    val southSettings = CalendarSettings(selectedRegion = IndiaRegion.SOUTH)
    val janSouth = repo.getHolidaysForMonth(YearMonth.of(2026, 1), southSettings)
    assertFalse(janSouth.containsKey(LocalDate.of(2026, 1, 13)))
    assertTrue(janSouth.containsKey(LocalDate.of(2026, 1, 15)))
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
      assertTrue("Missing Eid in $year", yearlyHolidays.any { "Eid-ul-Fitr" in it.title })

      val panchang = HinduPanchangEngine.computePanchang(LocalDate.of(year, 8, 15))
      assertTrue(panchang.vikramSamvat == year + 57)
      assertTrue(panchang.nakshatraName.isNotBlank())
      assertTrue(panchang.tithiName.isNotBlank())
    }
  }

  @Test
  fun `calendar screen starts on sunday and opens month and year dropdowns`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = IndianHolidayRepository(context)
    // August 2026 starts on Saturday and spans 6 weeks (Aug 1 and Aug 31 must both be visible)
    val ym = YearMonth.of(2026, 8)
    val holidaysMap = repo.getHolidaysForMonth(ym, CalendarSettings())
    val panchangMap = repo.getPanchangForMonth(ym)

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
    composeTestRule.onNodeWithText("VS 2083", substring = true).assertDoesNotExist()
    composeTestRule.onNodeWithText("August").assertIsDisplayed()
    composeTestRule.onNodeWithText("2026").assertIsDisplayed()

    composeTestRule.onNodeWithTag("month_dropdown_button").performClick()
    composeTestRule.onNodeWithTag("month_dropdown_menu").assertIsDisplayed()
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
