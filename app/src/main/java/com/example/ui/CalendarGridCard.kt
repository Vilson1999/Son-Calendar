package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CalendarSettings
import com.example.model.IndianHoliday
import com.example.ui.theme.categoryAccentColor
import com.example.ui.theme.resolveDayColorStyle
import com.example.ui.theme.resolveWeekdayHeaderColors
import java.time.LocalDate
import java.time.YearMonth

private val SUNDAY_FIRST_HEADERS = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@Composable
internal fun SingleMonthCalendarCard(
  yearMonth: YearMonth,
  selectedDate: LocalDate,
  today: LocalDate,
  holidaysByDate: Map<LocalDate, List<IndianHoliday>>,
  settings: CalendarSettings,
  isDark: Boolean,
  onSelectDate: (LocalDate) -> Unit,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
) {
  val currentOnPreviousMonth by rememberUpdatedState(onPreviousMonth)
  val currentOnNextMonth by rememberUpdatedState(onNextMonth)

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier =
      Modifier.fillMaxWidth()
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var totalDragX = 0f
            val dragStart =
              awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                totalDragX += over
                change.consume()
              }
            if (dragStart != null) {
              horizontalDrag(dragStart.id) { change ->
                totalDragX += change.positionChange().x
                change.consume()
              }
              if (totalDragX > 85f) {
                currentOnPreviousMonth()
              } else if (totalDragX < -85f) {
                currentOnNextMonth()
              }
            }
          }
        }
        .testTag("calendar_month_card"),
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
      AnimatedContent(
        targetState = yearMonth,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "SingleMonthTransition",
      ) { activeYm ->
        val grid = remember(activeYm) { buildVerticalWeekdayGrid(activeYm) }

        Column(
          verticalArrangement = Arrangement.spacedBy(5.dp),
          modifier = Modifier.fillMaxWidth().testTag("vertical_weekday_grid"),
        ) {
          SUNDAY_FIRST_HEADERS.forEachIndexed { dayRowIndex, dayLabel ->
            val isSunday = dayRowIndex == 0
            val headerColors = resolveWeekdayHeaderColors(isSunday = isSunday, isDark = isDark)
            val rowDates = grid[dayRowIndex]

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = headerColors.background,
                modifier =
                  Modifier.width(48.dp)
                    .height(43.dp)
                    .testTag("weekday_header_${dayLabel.lowercase()}"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = dayLabel,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    style =
                      MaterialTheme.typography.titleSmall.copy(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Bold,
                      ),
                    color = headerColors.text,
                  )
                }
              }

              rowDates.forEach { date ->
                if (date == null) {
                  Spacer(modifier = Modifier.weight(1f).height(43.dp))
                } else {
                  val dayHolidays = holidaysByDate[date].orEmpty()
                  DayCell(
                    date = date,
                    isToday = date == today,
                    isSelected = date == selectedDate,
                    isSunday = isSunday,
                    holidays = dayHolidays,
                    settings = settings,
                    isDark = isDark,
                    onClick = { onSelectDate(date) },
                    modifier = Modifier.weight(1f).height(43.dp),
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

@Composable
private fun DayCell(
  date: LocalDate,
  isToday: Boolean,
  isSelected: Boolean,
  isSunday: Boolean,
  holidays: List<IndianHoliday>,
  settings: CalendarSettings,
  isDark: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primaryCategory = holidays.minByOrNull { it.category.priority }?.category
  val colorStyle =
    resolveDayColorStyle(
      primaryCategory = primaryCategory,
      isSunday = isSunday,
      isDark = isDark,
      intensity = settings.colorIntensity,
    )

  val backgroundColor =
    colorStyle?.background ?: MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
  val dateTextColor = colorStyle?.dateText ?: MaterialTheme.colorScheme.onSurface
  val borderStroke =
    when {
      isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
      isToday -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
      else -> null
    }

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(8.dp))
        .background(backgroundColor)
        .then(
          if (borderStroke != null) Modifier.border(borderStroke, RoundedCornerShape(8.dp))
          else Modifier
        )
        .clickable(onClick = onClick)
        .testTag("day_cell_$date"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.fillMaxSize().padding(2.dp),
    ) {
      val dateTextStyle =
        MaterialTheme.typography.titleSmall.copy(
          fontFamily = FontFamily.SansSerif,
          fontSize = 16.sp,
          lineHeight = 20.sp,
          fontWeight = FontWeight.Bold,
        )
      Box(
        modifier =
          if (isToday) {
            Modifier.size(26.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
          } else {
            Modifier
          },
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = date.dayOfMonth.toString(),
          style = dateTextStyle,
          color = if (isToday) MaterialTheme.colorScheme.onPrimary else dateTextColor,
        )
      }

      if (holidays.isNotEmpty()) {
        Spacer(modifier = Modifier.height(2.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          holidays.map { it.category }.distinct().take(3).forEach { category ->
            Box(
              modifier =
                Modifier.size(5.dp)
                  .clip(CircleShape)
                  .background(categoryAccentColor(category, isDark))
            )
          }
        }
      }
    }
  }
}

/**
 * Builds a 7-row (Sunday..Saturday) by N-week-column grid for vertical Indian wall-calendar layout.
 */
private fun buildVerticalWeekdayGrid(yearMonth: YearMonth): List<List<LocalDate?>> {
  val firstDay = yearMonth.atDay(1)
  val leadingBlanks = firstDay.dayOfWeek.value % 7
  val totalDays = yearMonth.lengthOfMonth()
  val totalWeeks = (leadingBlanks + totalDays + 6) / 7
  val grid = List(7) { MutableList<LocalDate?>(totalWeeks) { null } }

  for (day in 1..totalDays) {
    val linearIndex = leadingBlanks + day - 1
    val weekdayRow = linearIndex % 7
    val weekCol = linearIndex / 7
    grid[weekdayRow][weekCol] = yearMonth.atDay(day)
  }
  return grid
}
