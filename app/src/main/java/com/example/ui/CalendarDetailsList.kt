package com.example.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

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
private fun SelectedDayCard(
  selectedDate: LocalDate,
  holidays: List<IndianHoliday>,
  panchang: PanchangDayInfo?,
  showPanchang: Boolean,
  isDark: Boolean,
) {
  val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH) }
  val primaryCategory = holidays.minByOrNull { it.category.priority }?.category
  val style =
    resolveDayColorStyle(
      primaryCategory = primaryCategory,
      isSunday = selectedDate.dayOfWeek.value == 7,
      isDark = isDark,
      intensity = ColorIntensity.SOFT,
    )

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = style?.background ?: MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    border =
      BorderStroke(1.dp, (style?.accent ?: MaterialTheme.colorScheme.outline).copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("selected_day_card"),
  ) {
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
      Text(
        text = selectedDate.format(dateFormatter),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = style?.dateText ?: MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (panchang != null) {
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text =
            "${panchang.masaName} ${panchang.paksha} ${panchang.tithiName} • ${panchang.nakshatraName}",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.testTag("panchang_lunar_date"),
        )
      }

      val dayFestivals =
        remember(holidays) { holidays.filter { it.category != HolidayCategory.PANCHANG } }
      if (dayFestivals.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(6.dp))
        dayFestivals.forEachIndexed { idx, holiday ->
          if (idx > 0) Spacer(modifier = Modifier.height(6.dp))
          Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier.padding(top = 6.dp)
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(categoryAccentColor(holiday.category, isDark))
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = holiday.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${holiday.category.label} • ${holiday.stateTag}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      if (panchang != null && showPanchang) {
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(6.dp))
        Column(
          verticalArrangement = Arrangement.spacedBy(2.dp),
          modifier = Modifier.fillMaxWidth().testTag("panchang_timings"),
        ) {
          PanchangTimingRow(
            label = "Grahan",
            value = panchang.grahanNote ?: "None",
            highlight = panchang.grahanNote != null,
          )
          PanchangTimingRow(
            label = "Muhurat",
            value =
              "Abhijit ${panchang.abhijitMuhurat} • Brahma ${panchang.brahmaMuhurat} • Rahu ${panchang.rahuKaal}",
          )
          PanchangTimingRow(
            label = "Lagna",
            value = "${panchang.udayaLagna} • ${panchang.lagnaMuhuratNote}",
          )
          PanchangTimingRow(
            label = "Snan/Daan",
            value = panchang.snanDaanNote,
          )
          PanchangTimingRow(
            label = "Vrat",
            value = panchang.vratNote,
          )
        }
      }
    }
  }
}

@Composable
private fun PanchangTimingRow(
  label: String,
  value: String,
  highlight: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      text = "$label:",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = if (highlight) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.width(66.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall,
      color =
        if (highlight) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f),
    )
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
  val pinLastItemAtTop =
    currentYearMonth == YearMonth.from(today) &&
      groupedByDate.isNotEmpty() &&
      targetScrollIndex == groupedByDate.lastIndex
  val listState = rememberLazyListState(initialFirstVisibleItemIndex = targetScrollIndex)
  LaunchedEffect(currentYearMonth, targetScrollIndex, pinLastItemAtTop) {
    listState.scrollToItem(targetScrollIndex)
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(max = 220.dp)
          .verticalScroll(rememberScrollState()),
    ) {
      SelectedDayCard(
        selectedDate = selectedDate,
        holidays = selectedDayHolidays,
        panchang = selectedPanchang,
        showPanchang = showPanchang,
        isDark = isDark,
      )
    }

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

    BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
      val bottomPadding =
        if (pinLastItemAtTop) {
          (maxHeight - 66.dp).coerceAtLeast(20.dp)
        } else {
          20.dp
        }
      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().testTag("month_holidays_list"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = bottomPadding),
      ) {
      if (groupedByDate.isNotEmpty()) {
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
}
