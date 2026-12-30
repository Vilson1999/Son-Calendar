package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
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
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.launch

private val SUNDAY_FIRST_HEADERS = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
private const val FLIP_SWIPE_THRESHOLD_PX = 85f
private const val FLIP_HALF_DURATION_MS = 190
private const val MAX_DRAG_TILT_DEG = 20f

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
  val latestHolidays by rememberUpdatedState(holidaysByDate)
  val scope = rememberCoroutineScope()
  val density = LocalDensity.current.density

  // Snapshot the visible month/holidays so the outgoing face stays intact until edge-on (90°).
  var displayedYearMonth by remember { mutableStateOf(yearMonth) }
  var displayedHolidays by remember { mutableStateOf(holidaysByDate) }
  var flipDirection by remember { mutableFloatStateOf(1f) } // +1 next (left swipe), -1 prev (right swipe)

  val flipProgress = remember { Animatable(0f) } // 0° -> 90° (out) -> 180° (in)
  val dragTilt = remember { Animatable(0f) } // subtle live tilt while dragging horizontally

  LaunchedEffect(yearMonth, holidaysByDate) {
    if (yearMonth == displayedYearMonth) {
      displayedHolidays = holidaysByDate
    }
  }

  LaunchedEffect(yearMonth) {
    if (yearMonth == displayedYearMonth) return@LaunchedEffect
    val direction = if (yearMonth.isAfter(displayedYearMonth)) 1f else -1f
    flipDirection = direction
    // Carry any live finger tilt smoothly into the outgoing half of the flip.
    val initialOut = (abs(dragTilt.value)).coerceIn(0f, 30f)
    dragTilt.snapTo(0f)
    flipProgress.snapTo(initialOut)
    flipProgress.animateTo(
      targetValue = 90f,
      animationSpec = tween(durationMillis = FLIP_HALF_DURATION_MS, easing = FastOutSlowInEasing),
    )
    displayedYearMonth = yearMonth
    displayedHolidays = latestHolidays
    flipProgress.animateTo(
      targetValue = 180f,
      animationSpec = tween(durationMillis = FLIP_HALF_DURATION_MS + 30, easing = FastOutSlowInEasing),
    )
    flipProgress.snapTo(0f)
  }

  val progress = flipProgress.value
  val isFlipping = progress > 0f && progress < 180f
  val activeRotationY =
    if (isFlipping) {
      if (progress <= 90f) -flipDirection * progress
      else flipDirection * (180f - progress)
    } else {
      dragTilt.value
    }
  // Subtle depth shrink & alpha fade right near edge-on (90°) for crisp 3D polish.
  val edgeFactor =
    if (isFlipping) sin((progress * Math.PI / 180.0)).toFloat().coerceIn(0f, 1f) else 0f
  val activeScale = 1f - 0.055f * edgeFactor
  val activeAlpha = if (isFlipping) (1f - 0.35f * edgeFactor).coerceIn(0.6f, 1f) else 1f
  val grid = remember(displayedYearMonth) { buildVerticalWeekdayGrid(displayedYearMonth) }

  Box(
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
                val tiltTarget = (totalDragX / 12f).coerceIn(-MAX_DRAG_TILT_DEG, MAX_DRAG_TILT_DEG)
                scope.launch {
                  if (!flipProgress.isRunning) {
                    dragTilt.snapTo(tiltTarget)
                  }
                }
              }
              when {
                totalDragX > FLIP_SWIPE_THRESHOLD_PX -> currentOnPreviousMonth()
                totalDragX < -FLIP_SWIPE_THRESHOLD_PX -> currentOnNextMonth()
                else ->
                  scope.launch {
                    dragTilt.animateTo(
                      targetValue = 0f,
                      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    )
                  }
              }
            } else {
              scope.launch {
                dragTilt.animateTo(
                  targetValue = 0f,
                  animationSpec = tween(durationMillis = 120, easing = LinearEasing),
                )
              }
            }
          }
        }
        .testTag("calendar_month_card"),
  ) {
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
      elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
      modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)),
    ) {
      Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
        Column(
          verticalArrangement = Arrangement.spacedBy(5.dp),
          modifier =
            Modifier.fillMaxWidth()
              .graphicsLayer {
                rotationY = activeRotationY
                scaleX = activeScale
                scaleY = activeScale
                alpha = activeAlpha
                cameraDistance = 14f * density
              }
              .testTag("vertical_weekday_grid"),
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
                  val dayHolidays = displayedHolidays[date].orEmpty()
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
