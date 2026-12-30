package com.example.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ColorIntensity
import com.example.model.HolidayCategory
import com.example.model.IndianHoliday
import com.example.model.PanchangDayInfo
import com.example.ui.theme.categoryAccentColor
import com.example.ui.theme.resolveDayColorStyle
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

@DrawableRes
internal fun resolveHolidayIconRes(holiday: IndianHoliday): Int {
  val title = holiday.title.lowercase(Locale.ENGLISH)
  val tag = holiday.stateTag.lowercase(Locale.ENGLISH)
  return when {
    "grahan" in title -> R.drawable.ic_event_eclipse
    "kumbh" in title ||
      "sangam snan" in title ||
      "amrit snan" in title ||
      "shahi snan" in title -> R.drawable.ic_event_snan
    "eid" in title ||
      "ramadan" in title ||
      "muharram" in title ||
      "ashura" in title ||
      "milad" in title ||
      "shab-e-" in title ||
      "jamat-ul-vida" in title ||
      "muslim" in tag ||
      "islamic" in tag -> R.drawable.ic_event_muslim
    "christmas" in title ||
      "good friday" in title ||
      "easter" in title ||
      "ash wednesday" in title ||
      "palm sunday" in title ||
      "maundy thursday" in title ||
      "ascension" in title ||
      "pentecost" in title ||
      "epiphany" in title ||
      "all saints" in title ||
      "all souls" in title ||
      "christian" in tag -> R.drawable.ic_event_christian
    "republic day" in title ||
      "independence day" in title ||
      "gandhi jayanti" in title ||
      "new year's day" in title -> R.drawable.ic_event_national
    holiday.category == HolidayCategory.JAYANTI -> R.drawable.ic_event_jayanti
    holiday.category == HolidayCategory.DAYS -> R.drawable.ic_event_day
    holiday.category == HolidayCategory.PANCHANG -> R.drawable.ic_event_panchang
    holiday.category == HolidayCategory.FESTIVAL || holiday.category == HolidayCategory.NATIONAL ->
      R.drawable.ic_event_diya
    else -> R.drawable.ic_celebration
  }
}

@Composable
internal fun CalendarDetailsAndHolidaysList(
  currentYearMonth: YearMonth,
  today: LocalDate,
  selectedDate: LocalDate,
  selectedDayHolidays: List<IndianHoliday>,
  selectedPanchang: PanchangDayInfo?,
  showPanchang: Boolean,
  monthHolidays: List<IndianHoliday>,
  isDark: Boolean,
  onSelectDate: (LocalDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val pagerState = rememberPagerState(initialPage = 0, pageCount = { DetailsTab.entries.size })
  val scope = rememberCoroutineScope()
  val selectedTab = DetailsTab.entries[pagerState.currentPage]

  Column(modifier = modifier.fillMaxWidth()) {
    CalendarTabPills(
      selectedTab = selectedTab,
      onSelectTab = { tab ->
        scope.launch { pagerState.animateScrollToPage(tab.ordinal) }
      },
    )

    HorizontalPager(
      state = pagerState,
      modifier = Modifier.weight(1f).fillMaxWidth().testTag("details_tab_pager"),
      verticalAlignment = Alignment.Top,
    ) { page ->
      when (DetailsTab.entries[page]) {
        DetailsTab.TODAY -> {
          Column(
            modifier =
              Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 4.dp, bottom = 20.dp),
          ) {
            SelectedDayCard(
              selectedDate = selectedDate,
              holidays = selectedDayHolidays,
              panchang = selectedPanchang,
              showPanchang = showPanchang,
              isDark = isDark,
            )
          }
        }
        DetailsTab.ALL -> {
          AllHolidaysTabContent(
            currentYearMonth = currentYearMonth,
            today = today,
            selectedDate = selectedDate,
            monthHolidays = monthHolidays,
            isDark = isDark,
            onSelectDate = onSelectDate,
            modifier = Modifier.fillMaxSize().padding(top = 4.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun AllHolidaysTabContent(
  currentYearMonth: YearMonth,
  today: LocalDate,
  selectedDate: LocalDate,
  monthHolidays: List<IndianHoliday>,
  isDark: Boolean,
  onSelectDate: (LocalDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val groupedByDate =
    remember(monthHolidays) {
      monthHolidays
        .groupBy { it.date }
        .entries
        .sortedBy { it.key }
        .map { it.key to it.value }
    }

  val targetScrollIndex =
    remember(currentYearMonth, today, groupedByDate) {
      firstUpcomingHolidayGroupIndex(
        currentYearMonth = currentYearMonth,
        today = today,
        groupedDates = groupedByDate.map { it.first },
      )
    }
  val listState = rememberLazyListState(initialFirstVisibleItemIndex = targetScrollIndex)
  LaunchedEffect(currentYearMonth, targetScrollIndex) {
    listState.scrollToItem(targetScrollIndex)
  }

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.festivals_and_holidays),
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, lineHeight = 22.sp),
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = "${monthHolidays.size}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
      )
    }

    LazyColumn(
      state = listState,
      modifier = Modifier.weight(1f).fillMaxWidth().testTag("month_holidays_list"),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        if (groupedByDate.isEmpty()) {
          item(key = "empty_month") {
            Text(
              text = stringResource(R.string.no_holidays_month),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(vertical = 12.dp),
            )
          }
        } else {
          items(
            items = groupedByDate,
            key = { (date, _) -> date.toString() },
          ) { (date, dayHolidays) ->
            val primaryHoliday =
              dayHolidays.minByOrNull { it.category.priority } ?: dayHolidays.first()
            val style =
              resolveDayColorStyle(
                primaryCategory = primaryHoliday.category,
                isSunday = date.dayOfWeek.value == 7,
                isDark = isDark,
                intensity = ColorIntensity.SOFT,
              )
            val isDateSelected = date == selectedDate

            Surface(
              onClick = { onSelectDate(date) },
              shape = RoundedCornerShape(10.dp),
              color =
                if (isDateSelected) {
                  style?.background ?: MaterialTheme.colorScheme.primaryContainer
                } else {
                  MaterialTheme.colorScheme.surface
                },
              border =
                BorderStroke(
                  width = if (isDateSelected) 1.5.dp else 1.dp,
                  color =
                    if (isDateSelected) {
                      style?.accent ?: MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    },
                ),
              modifier = Modifier.fillMaxWidth().testTag("holiday_date_card_$date"),
            ) {
              val hasMultiple = dayHolidays.size > 1
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .then(if (hasMultiple) Modifier.height(IntrinsicSize.Min) else Modifier)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = style?.badgeBackground ?: MaterialTheme.colorScheme.surfaceVariant,
                  modifier =
                    if (hasMultiple) {
                      Modifier.width(46.dp)
                        .fillMaxHeight()
                        .heightIn(min = 46.dp)
                        .testTag("holiday_date_badge_$date")
                    } else {
                      Modifier.size(width = 46.dp, height = 46.dp)
                        .testTag("holiday_date_badge_$date")
                    },
                ) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize(),
                  ) {
                    Text(
                      text = date.dayOfMonth.toString(),
                      style =
                        MaterialTheme.typography.titleMedium.copy(
                          fontSize = 16.sp,
                          fontWeight = FontWeight.Bold,
                        ),
                      color = style?.dateText ?: MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text =
                        date.dayOfWeek
                          .getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                          .uppercase(Locale.ENGLISH),
                      style =
                        MaterialTheme.typography.labelSmall.copy(
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Bold,
                        ),
                      color = style?.dateText ?: MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }

                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  dayHolidays.forEachIndexed { idx, holiday ->
                    if (idx > 0) {
                      HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                      )
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Text(
                        text = holiday.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                      )

                      Icon(
                        painter = painterResource(resolveHolidayIconRes(holiday)),
                        contentDescription = null,
                        tint = categoryAccentColor(holiday.category, isDark),
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
